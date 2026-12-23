package com.starlight.ui.helpers

import android.content.ComponentName
import android.os.Build
import android.os.IBinder
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.starlight.R
import com.starlight.binding.crypto.AndroidCryptoProvider
import com.starlight.computers.ComputerManagerService
import com.starlight.models.MainViewModel
import com.starlight.navigation.Screens
import com.starlight.nvstream.http.ComputerDetails
import com.starlight.nvstream.http.NvHTTP
import com.starlight.nvstream.http.PairingManager
import com.starlight.nvstream.http.PairingManager.PairState
import com.starlight.nvstream.wol.WakeOnLanSender
import com.starlight.preferences.PreferenceKeys
import com.starlight.ui.adapters.PcAdapter
import com.starlight.ui.grids.assets.DiskAssetLoader
import com.starlight.utils.ComputerObject
import com.starlight.utils.ExtendedServiceConnection
import com.starlight.utils.Starlight.Companion.applicationScope
import com.starlight.utils.Starlight.Companion.dataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import java.io.IOException
import java.net.UnknownHostException

class ComputerHelper(
    private val viewModel: MainViewModel,
    private val activity: AppCompatActivity
) {

    private var shortcutHelper: ShortcutHelper? = null
    private var pcAdapter: PcAdapter? = null
    private var message: String? = null
    private var pauseUpdates = false
    private var success = false
    private val pollingStopMutex = Mutex()
    private var overlayStopJob: Job? = null
    private var overlayRestartJob: Job? = null
    var runningPolling = false
    var managerBinder: ComputerManagerService.ComputerManagerBinder? = null

    val serviceConnection: ExtendedServiceConnection =
        object : ExtendedServiceConnection() {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                val localBinder = service as ComputerManagerService.ComputerManagerBinder

                // Wait in a separate thread to avoid stalling the UI
                applicationScope.launch(Dispatchers.Default) {

                    // Wait for the binder to be ready
                    localBinder.waitForReady()

                    // Now make the binder visible
                    managerBinder = localBinder

                    // Start updates
                    startComputerUpdates()

                    // Force a keypair to be generated early to avoid discovery delays
                    AndroidCryptoProvider(activity, null, null).clientCertificate
                }
            }

            override fun onServiceDisconnected(name: ComponentName) {
                managerBinder = null
            }
        }

    init {

        pcAdapter = PcAdapter(viewModel)
        shortcutHelper = ShortcutHelper(activity)

        // Allow floating expanded PiP overlays while browsing PCs
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                activity.setShouldDockBigOverlays(false)
            }
        }

        if (pcAdapter?.getCount() == 0) {
            viewModel.updateNoPcFound(true)
        } else {
            viewModel.updateNoPcFound(false)
        }
    }

    // Start polling for computer updates
    fun startComputerUpdates() {
        managerBinder?.let { binder ->
            if (!runningPolling) {
                pauseUpdates = false
                binder.startPolling { details ->
                    if (!pauseUpdates) {

                        applicationScope.launch(Dispatchers.Main) {
                            updateComputer(details)
                            viewModel.setIsComputerScreen(true)
                        }
                    }
                }

                runningPolling = true
            }
        }
    }

    // Stop polling for computer updates
    fun stopPolling(wait: Boolean): Job =
        applicationScope.launch(Dispatchers.Default) { stopComputerUpdates(wait) }

    fun stopPollingForOverlay(): Job {
        overlayRestartJob?.cancel()
        val previousStop = overlayStopJob
        return applicationScope.launch(Dispatchers.Default) {
            previousStop?.join()
            stopComputerUpdates(false)
        }.also { overlayStopJob = it }
    }

    fun restartPollingAfterOverlay(stopJob: Job) {
        overlayRestartJob = applicationScope.launch(Dispatchers.Main) {
            stopJob.join()
            startComputerUpdates()
        }
    }

    // Stop polling for computer updates
    suspend fun stopComputerUpdates(wait: Boolean) {
        pollingStopMutex.withLock {
            managerBinder?.let { binder ->
                if (runningPolling) {
                    pauseUpdates = true
                    binder.stopPolling().join()
                    runningPolling = false
                }
                if (wait) {
                    binder.waitForPollingStopped()
                }
            }
        }
    }

    fun doPair(computer: ComputerDetails, pendingStop: Job? = null): Boolean {
        // Early return if conditions are not met
        if (computer.state == ComputerDetails.State.OFFLINE || computer.activeAddress == null) {
            Toast.makeText(activity, R.string.pair_pc_offline, Toast.LENGTH_SHORT).show()
            return false
        }

        val manager = managerBinder ?: run {
            Toast.makeText(activity, R.string.error_manager_not_running, Toast.LENGTH_LONG)
                .show()
            return false
        }

        Toast.makeText(activity, R.string.pairing, Toast.LENGTH_SHORT).show()

        applicationScope.launch(Dispatchers.Default) {
            try {
                // Stop updates and wait while pairing
                pendingStop?.join()
                stopComputerUpdates(true)

                val httpConn = NvHTTP(
                    ServerHelper.getCurrentAddressFromComputer(computer),
                    computer.httpsPort, manager.uniqueId,
                    computer.serverCert,
                    AndroidCryptoProvider.getCryptoProvider(activity, null, null)
                )

                when (httpConn.pairState()) {
                    PairState.PAIRED -> {
                        success = true
                        withContext(Dispatchers.Main) {
                            startComputerUpdates()
                        }
                    }

                    else -> {
                        val pinStr = PairingManager.generatePinString()
                        val pinMessage =
                            activity.resources.getString(R.string.pair_pairing_msg) + " " + pinStr + "\n\n"

                        // Show pairing dialog on the main thread
                        withContext(Dispatchers.Main) {

                            viewModel.setDialogValue(true)
                            viewModel.setDialogImage(R.drawable.baseline_private_connectivity_24)
                            viewModel.setDialogTitle(
                                activity.getString(R.string.pair_pairing_title)
                            )
                            viewModel.setDialogMessage(pinMessage)
                            viewModel.setConfirmButtonLabel(
                                activity.getString(R.string.confirm)
                            )
                            viewModel.setCancelButtonLabel(
                                activity.getString(R.string.cancel)
                            )
                            viewModel.setIsDelete(false)
                            viewModel.setIsPairing(true)
                            viewModel.setIsCrash(false)
                            viewModel.setIsHelp(false)
                            viewModel.setIsCancelRequired(true)
                            viewModel.setDismissOnBack(true)

                            // Continue pairing process after dialog is shown
                            launch(Dispatchers.IO) {
                                val pm = httpConn.getPairingManager()
                                when (pm.pair(httpConn.getServerInfo(true), pinStr)) {
                                    PairState.PIN_WRONG -> message =
                                        activity.resources.getString(R.string.pair_incorrect_pin)

                                    PairState.FAILED -> message = when {
                                        computer.runningGameId != 0 -> activity.resources.getString(
                                            R.string.pair_pc_ingame
                                        )

                                        else -> activity.resources.getString(R.string.pair_fail)
                                    }

                                    PairState.ALREADY_IN_PROGRESS -> message =
                                        activity.resources.getString(R.string.pair_already_in_progress)

                                    PairState.PAIRED -> {
                                        success = true
                                        // Pin certificate and invalidate state
                                        manager.getComputer(computer.uuid ?: "")?.serverCert =
                                            pm.getPairedCert()
                                        manager.invalidateStateForComputer(computer.uuid ?: "")
                                        // No toast needed, will open app list
                                    }

                                    else -> { /* Should be no other values */
                                    }
                                }

                                // Dismiss dialog and show toast or open app list on main thread
                                withContext(Dispatchers.Main) {
                                    viewModel.setDialogValue(false)
                                    message?.let {
                                        Toast.makeText(activity, it, Toast.LENGTH_LONG)
                                            .show()
                                    }
                                    if (success) {
                                        doAppList(
                                            computer,
                                            newlyPaired = true,
                                            showHiddenGames = false
                                        )
                                    } else {
                                        startComputerUpdates()
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    when (e) {
                        is UnknownHostException -> Toast.makeText(
                            activity,
                            R.string.error_unknown_host,
                            Toast.LENGTH_LONG
                        ).show()

                        is FileNotFoundException -> Toast.makeText(
                            activity,
                            R.string.error_404,
                            Toast.LENGTH_LONG
                        ).show()

                        else -> {
                            e.printStackTrace()
                            Toast.makeText(activity, e.message, Toast.LENGTH_LONG).show()
                        }
                    }
                    startComputerUpdates()
                }
            }
        }
        return true
    }

    fun doWakeOnLan(computer: ComputerDetails) {
        when {
            computer.state == ComputerDetails.State.ONLINE -> {
                Toast.makeText(
                    activity,
                    R.string.wol_pc_online,
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            computer.macAddress.isNullOrEmpty() -> {
                Toast.makeText(
                    activity,
                    R.string.wol_no_mac,
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            else -> {
                // Using a coroutine for more efficient background threading
                applicationScope.launch(Dispatchers.Default) {
                    val message = try {
                        WakeOnLanSender.sendWolPacket(computer)
                        R.string.wol_waking_msg // Directly use resource ID
                    } catch (_: IOException) {
                        R.string.wol_fail // Directly use resource ID
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(activity, message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    fun doAppList(
        computer: ComputerDetails, newlyPaired: Boolean,
        showHiddenGames: Boolean
    ) {

        val prefs = PreferenceKeys.fromPreferences(activity)

        // Early return for offline computer
        if (computer.state == ComputerDetails.State.OFFLINE) {
            Toast.makeText(
                activity,
                activity.resources.getString(R.string.error_pc_offline), Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Early return if managerBinder is null
        managerBinder ?: run {
            Toast.makeText(
                activity,
                activity.resources.getString(R.string.error_manager_not_running),
                Toast.LENGTH_LONG
            ).show()
            return
        }

        // Define a function to start MainView
        fun startMainView() {
            viewModel.setIsMainView(true)
            viewModel.setPairState(newlyPaired)
            viewModel.setComputer(computer)
            viewModel.setShowHiddenApps(showHiddenGames)
            viewModel.setUuidString(computer.uuid ?: "")
            viewModel.setName(computer.name ?: "")

            viewModel.navController.value
                ?.navigate(Screens.MainScreen.route)
        }

        prefs.databaseEnabled.let {
            if (!it) {
                viewModel.setIsMainView(false)
                startDataCollection(computer, newlyPaired)
            } else {
                startMainView()
            }
        }
    }

    fun startDataCollection(
        computer: ComputerDetails,
        pairState: Boolean
    ) {
        viewModel.setIsMenuRequired(false)
        viewModel.setUuidString(computer.uuid)
        viewModel.setPairState(pairState)
        viewModel.navController.value?.navigate(Screens.DataCollectionScreen.route) {
            launchSingleTop = true
        }
    }

    // Helper function to remove a computer
    suspend fun removeComputer(details: ComputerDetails) {

        // Remove the computer from the manager
        managerBinder?.removeComputer(details)
        DiskAssetLoader(activity).deleteAssetsForComputer(details.uuid)

        // Delete hidden games preference value
        activity.dataStore.edit { preferences ->
            details.uuid?.let { preferences.remove(stringPreferencesKey(it)) }
        }

        pcAdapter?.getCount()?.let {
            for (i in 0..<it) {
                val computer = pcAdapter?.get(i)

                if (details == computer?.details) {
                    // Disable or delete shortcuts referencing this PC
                    withContext(Dispatchers.Main) {
                        shortcutHelper?.disableComputerShortcut(
                            details
                        )
                    }

                    pcAdapter?.removeComputer(computer)

                    if (pcAdapter?.getCount() == 0) {
                        // Show no PCs found compose view
                        viewModel.updateNoPcFound(true)
                    }

                    viewModel.triggerReload()

                    break
                }
            }
        }
    }

    private fun updateComputer(details: ComputerDetails) {

        var existingEntry: ComputerObject? = null

        pcAdapter?.getCount()?.let {
            for (i in 0..<it) {
                val computer = pcAdapter?.get(i)

                // Check if this is the same computer
                if (details.uuid.equals(computer?.details?.uuid ?: "")) {
                    existingEntry = computer
                    break
                }
            }
        }

        if (existingEntry != null) {
            existingEntry.details = details
            viewModel.setComputer(details)
        } else {
            pcAdapter?.addComputer(ComputerObject(details))
            // Hide no PCs found compose view
            viewModel.updateNoPcFound(false)
            viewModel.setComputer(details)
        }
        pcAdapter?.updateComputer(details)
    }
}