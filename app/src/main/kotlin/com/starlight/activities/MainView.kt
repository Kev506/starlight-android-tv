package com.starlight.activities

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.request.placeholder
import com.starlight.R
import com.starlight.computers.ComputerManagerService
import com.starlight.games.GameDataBaseManager
import com.starlight.models.MainViewModel
import com.starlight.navigation.MainNavigation
import com.starlight.navigation.TvNavigation
import com.starlight.preferences.PreferenceKeys
import com.starlight.preferences.PreferenceKeys.dataStoreConfigFlow
import com.starlight.ui.composables.AppDrawer
import com.starlight.ui.composables.ContextMenuOverlay
import com.starlight.ui.dialogs.AlertDialog
import com.starlight.ui.dialogs.ProgressDialog
import com.starlight.ui.helpers.ServerHelper
import com.starlight.ui.helpers.ShortcutHelper
import com.starlight.ui.helpers.TvHomeHelper
import com.starlight.ui.modifiers.LoadingOverlay
import com.starlight.ui.modifiers.handleKeyEvent
import com.starlight.ui.themes.StarlightTheme
import com.starlight.utils.AppComputerObject
import com.starlight.utils.Constants.DATABASE_PREF
import com.starlight.utils.LimeLog
import com.starlight.utils.LimeLog.info
import com.starlight.utils.Starlight.Companion.applicationScope
import com.starlight.utils.Starlight.Companion.dataStore
import com.starlight.utils.quitGameJob
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.time.Duration.Companion.milliseconds


class MainView : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var pendingConfigurationReload = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.showOptions.observe(this) { showOptions ->
            if (!showOptions && pendingConfigurationReload) {
                pendingConfigurationReload = false
                viewModel.triggerReload()
            }
        }

        val bundle = intent.getBundleExtra("appBundle")
        viewModel.setIsDatabaseCleared(bundle?.getBoolean("DATABASE_CLEARED") == true)
        viewModel.setComputerChanged(bundle?.getBoolean("COMPUTER_CHANGED") == true)

        viewModel.setAppId(intent.getStringExtra("AppId") ?: "")
        viewModel.setUuidString(intent.getStringExtra("UUID") ?: "")
        viewModel.setIsHdrSupported(intent.getBooleanExtra("HDR", false))
        viewModel.setAppName(intent.getStringExtra("AppName") ?: "")

        setContent {

            val isNotDeepLink by viewModel.isNotDeepLink.observeAsState(false)

            if (!viewModel.appId.value.isNullOrEmpty() && !isNotDeepLink) {
                val tvHomeHelper = remember {
                    TvHomeHelper(
                        viewModel = viewModel,
                        activity = this@MainView
                    )
                }
                viewModel.setTvHelper(tvHomeHelper)
                viewModel.setTVScreenState(true)

                LaunchedEffect(key1 = Unit) {
                    this@MainView.bindService(
                        Intent(
                            this@MainView,
                            ComputerManagerService::class.java
                        ), tvHomeHelper.serviceConnection, BIND_AUTO_CREATE
                    )
                }
            }

            val mainContentRequester = remember { FocusRequester() }
            var isSideMenuOpen by remember { mutableStateOf(false) }
            val showLoader by viewModel.showAppLoaderState.observeAsState(false)
            val isMenuRequired by viewModel.isMenuRequired.observeAsState(true)
            val isBackInProgress by viewModel.isBackInProgress.observeAsState(false)
            val tvHelper by viewModel.tvHelper.observeAsState()
            val databaseEnabled by viewModel.hasDataBase.observeAsState(false)
            val isMainView by viewModel.isMainView.observeAsState(false)
            val showProgressLoader by viewModel.showProgressDialog.observeAsState(false)
            val isQuitting by viewModel.isQuitting.observeAsState(false)
            val showDialog by viewModel.tvOpenAlertDialog.observeAsState(false)
            val isRequired by viewModel.isCancelRequired.observeAsState(false)
            val message by viewModel.dialogMessage.observeAsState("")
            val title by viewModel.dialogTitle.observeAsState("")
            val buttonLabel by viewModel.cancelButtonText.observeAsState("")
            val icon by viewModel.image.observeAsState(R.drawable.baseline_error_outline_24)
            val tvState by viewModel.isTVScreen.observeAsState(false)
            val resumedSession by viewModel.resumeSession.observeAsState(false)
            val canGoBack by viewModel.canGoBack.observeAsState(true)
            val isFavs by viewModel.isFavs.observeAsState(false)
            val name by viewModel.name.observeAsState("")
            val showContextMenu by viewModel.showContextMenu.observeAsState(false)
            val coroutineScope = rememberCoroutineScope()
            val context = LocalContext.current

            val config by context.dataStoreConfigFlow.collectAsStateWithLifecycle(initialValue = null)

            LaunchedEffect(Unit) {
                if (!doesDatabaseExist(this@MainView) && databaseEnabled) {
                    this@MainView.dataStore.edit { preferences ->
                        preferences[booleanPreferencesKey(name = DATABASE_PREF)] = false
                    }
                }
            }

            LaunchedEffect(showLoader) {
                if (showLoader) {
                    delay(2500.milliseconds)
                    viewModel.setAppLoaderValue(false)
                }
            }

            LaunchedEffect(Unit) {
                viewModel.setAppLoaderValue(true)
            }

            config?.let { currentConfig ->

                LaunchedEffect(isSideMenuOpen) {
                    if (!isSideMenuOpen) {
                        mainContentRequester.requestFocus()
                    }
                }

                viewModel.setFavoritesVisibility(
                    if (name == "Sunshine") {
                        currentConfig.sunFavorites.isNotEmpty()
                    } else {
                        currentConfig.favorites.isNotEmpty()
                    }
                )

                dataBaseManager = GameDataBaseManager.getInstance(this@MainView)

                viewModel.setIsStatsEnabled(currentConfig.statsEnabled)
                viewModel.setHasDataBase(currentConfig.databaseEnabled)

                if (!tvState) {

                    viewModel.setIsNotDeepLink(true)

                    StarlightTheme {
                        AppDrawer(
                            viewModel = viewModel,
                            mainContentRequester = mainContentRequester,
                            modifier = Modifier.focusProperties {
                                canFocus = isMenuRequired && !isBackInProgress
                            },
                            content = {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(start = if (isMenuRequired) 70.dp else 0.dp)
                                        .handleKeyEvent(
                                            viewModel = viewModel,
                                            parent = this,
                                            isSideMenuOpen = isSideMenuOpen,
                                            canGoBack = canGoBack,
                                            isFavs = isFavs
                                        )
                                        .focusRequester(mainContentRequester)
                                        .focusable(),
                                    colors = SurfaceDefaults.colors(containerColor = Color.Transparent)
                                ) {

                                    if (!isMainView) {
                                        val backgroundImage = R.drawable.gaming_background

                                        // Background Image
                                        AsyncImage(
                                            model = ImageRequest.Builder(this@MainView)
                                                .data(backgroundImage)
                                                .placeholder(R.drawable.portrait_mode)
                                                .crossfade(false)
                                                .allowHardware(true)
                                                .build(),
                                            error = painterResource(id = R.drawable.portrait_mode),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black)
                                        )
                                    }

                                    if (isMainView) {
                                        LoadingOverlay(isLoading = showLoader)
                                    }

                                    MainNavigation(viewModel = viewModel)

                                    if (showContextMenu) {
                                        ContextMenuOverlay(
                                            viewModel = viewModel,
                                            onDismiss = { viewModel.setShowContextMenu(false) }
                                        )
                                    }
                                }
                            }
                        )
                    }
                } else {

                    StarlightTheme {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.portrait_mode),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .aspectRatio(16f / 9f)
                            ) {
                                if (tvHelper?.hostComputer != null && tvHelper?.managerBinder != null) {
                                    if (!showDialog) {
                                        TvNavigation(
                                            app = AppComputerObject(viewModel.app.value),
                                            computer = tvHelper?.hostComputer!!,
                                            managerBinder = tvHelper?.managerBinder!!,
                                            resumedSession = resumedSession,
                                            viewModel = viewModel
                                        )
                                    }
                                }
                            }
                        }
                    }

                    viewModel.setIsMainView(false)
                }

                if (tvState) {
                    when {
                        showDialog -> {
                            AlertDialog(
                                dialogTitle = title,
                                dialogText = message,
                                confirm = buttonLabel,
                                icon = icon,
                                isNeutralRequired = false,
                                isCancelRequired = isRequired,
                                onConfirmation = {
                                    if (isQuitting) {
                                        viewModel.setIsQuitting(false)
                                        viewModel.setTvAlertDialog(false)
                                        coroutineScope.launch {
                                            val nvApp =
                                                PreferenceKeys.getParcelable(
                                                    key = stringPreferencesKey("App"),
                                                    default = null,
                                                    context = this@MainView
                                                )

                                            withContext(Dispatchers.Main) {
                                                if (nvApp != null) {
                                                    viewModel.setCachedAppName(nvApp.appName)
                                                }
                                            }

                                            ServerHelper.doQuit(
                                                parent = this@MainView,
                                                computer = tvHelper?.hostComputer!!,
                                                app = viewModel.app.value!!,
                                                binder = tvHelper?.managerBinder!!,
                                                onComplete = tvHelper?.quitAndStartJob(),
                                                viewModel = viewModel
                                            )
                                        }
                                    }
                                },
                                onDismissRequest = {
                                    viewModel.setTvAlertDialog(false)
                                    viewModel.setIsQuitting(false)
                                },
                                onNeutralRequest = {},
                                dismiss = getString(R.string.cancel),
                                neutral = "",
                                dismissOnBackPress = false,
                                viewModel = viewModel
                            )
                        }
                    }

                    when {
                        showProgressLoader -> {
                            ProgressDialog(
                                title = stringResource(R.string.conn_establishing_msg),
                                message = stringResource(R.string.applist_connect_msg),
                                icon = R.drawable.baseline_private_connectivity_24,
                                onDismissRequest = { viewModel.setProgressDialog(false) },
                                viewModel = viewModel
                            )
                        }
                    }

                    LaunchedEffect(showProgressLoader) {
                        if (showProgressLoader) {
                            delay(3000.milliseconds)
                            viewModel.setProgressDialog(false)
                        }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (viewModel.isTVScreen.value == true) {
            viewModel.setProgressDialog(false)
            viewModel.setResumeSession(false)
            viewModel.setAppRunning(false)
            viewModel.setTVScreenState(false)
            finish()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()

        if (viewModel.screen.value == "GameStreamingScreen" && !isInPictureInPictureMode) {
            val shortcutHelper = ShortcutHelper(this)
            val elapsedSeconds = viewModel.getElapsedSessionTimeSeconds()

            if (elapsedSeconds >= 300) {
                viewModel.isQuitting.value?.let {
                    if (!it) {
                        shortcutHelper.addWatchNextShortcut(
                            activity = this,
                            gameScreenHelper = viewModel.gameScreenHelper.value!!,
                            viewModel = viewModel,
                            computer = viewModel.computer.value!!,
                            app = viewModel.app.value!!
                        )

                        applicationScope.launch {
                            PreferenceKeys.putParcelableObject(
                                key = stringPreferencesKey("App"),
                                nvApp = viewModel.app.value,
                                context = applicationContext
                            )
                        }
                    }
                }
            } else {
                viewModel.clearSessionTimer()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.setIsMainView(false)
        viewModel.setIsNotDeepLink(false)

        // Close database
        GameDataBaseManager.getInstance(this)?.close()

        // Close log
        if (viewModel.isStatsEnabled.value == true) {
            lifecycleScope.launch(Dispatchers.IO) {
                delay(2000.milliseconds)
                LimeLog.writeLog("CLEANUP: Closing log")
                LimeLog.close()
            }
        }
        quitGameJob?.cancel()
        info("QuitGameJob cancelled")
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)

        val screenState = viewModel.screen.value

        when (screenState) {
            "MainScreen", "FavoritesScreen", "ComputerScreen" -> {
                if (viewModel.showOptions.value == true) {
                    pendingConfigurationReload = true
                } else {
                    viewModel.triggerReload()
                }
            }
        }

    }

    override fun onSaveInstanceState(outState: Bundle) {
        // Save instance state
        outState.putString("NAME", viewModel.name.value)
        outState.putBoolean("PAIR", viewModel.pairState.value == true)
        outState.putString("UUID", viewModel.uuidString.value)
        outState.putBoolean("HIDDEN", viewModel.showHiddenApps.value == true)

        super.onSaveInstanceState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)

        viewModel.setName(savedInstanceState.getString("NAME") ?: "")
        viewModel.setPairState(savedInstanceState.getBoolean("PAIR"))
        viewModel.setUuidString(savedInstanceState.getString("UUID") ?: "")
        viewModel.setShowHiddenApps(savedInstanceState.getBoolean("HIDDEN"))
    }

    // Helper function to check if the database exists
    private fun doesDatabaseExist(context: Context): Boolean {
        val dbFile: File = context.getDatabasePath(GameDataBaseManager.DB_NAME)
        return dbFile.exists()
    }

    companion object {
        var dataBaseManager: GameDataBaseManager? = null
            private set
    }

}
