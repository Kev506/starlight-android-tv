package com.starlight.ui.composables

import android.app.ActivityManager
import android.view.KeyEvent
import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Border
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Switch
import androidx.tv.material3.SwitchDefaults
import androidx.tv.material3.Text
import com.starlight.R
import com.starlight.models.MainViewModel
import com.starlight.navigation.Screens
import com.starlight.nvstream.http.ComputerDetails
import com.starlight.nvstream.http.PairingManager
import com.starlight.ui.adapters.AppAdapter.Companion.favAppIds
import com.starlight.ui.adapters.AppAdapter.Companion.sunFavAppIds
import com.starlight.ui.helpers.ServerHelper
import com.starlight.utils.Constants.GAME_STREAM_EOL_FAQ_URL
import com.starlight.utils.LimeLog.info
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Created by Kevin Andrews on 22/12/2026.
 */

private data class ContextMenuAction(
    val id: String,
    val title: String,
    val isCheckable: Boolean = false,
    val isChecked: Boolean = false,
    val onClick: () -> Unit,
)

private data class ContextMenuSpec(
    val title: String,
    @param:DrawableRes val iconRes: Int,
    val tintIcon: Boolean,
    val actions: List<ContextMenuAction>,
)

@Composable
fun ContextMenuOverlay(
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
) {
    val activity = LocalActivity.current as? AppCompatActivity ?: return
    val resources = LocalResources.current
    val screenState by viewModel.screen.observeAsState("")
    val selectedApp by viewModel.selectedApp.observeAsState(null)
    val selectedPc by viewModel.selectedPc.observeAsState(null)
    val navController by viewModel.navController.observeAsState()
    val launcherName by viewModel.name.observeAsState("")
    val restartPolling = remember(screenState) { mutableStateOf(true) }
    val computerHelper = viewModel.computerHelper.value
    val pollingStop = remember(screenState, computerHelper) { mutableStateOf<Job?>(null) }

    DisposableEffect (screenState, computerHelper) {
       val stopJob = if (screenState == "ComputerScreen") {
           computerHelper?.stopPollingForOverlay()
       } else {
           null
       }
       pollingStop.value = stopJob
       onDispose {
           if (restartPolling.value && stopJob != null) {
               computerHelper?.restartPollingAfterOverlay(stopJob)
           }
       }
    }

    val spec: ContextMenuSpec? = when (screenState) {
        "ComputerScreen" -> {
            val computerDetails = selectedPc
            if (computerDetails == null || computerHelper == null) {
                null
            } else {
                val statusLabel = when (computerDetails.state) {
                    ComputerDetails.State.ONLINE -> resources.getString(R.string.pcview_menu_header_online)
                    ComputerDetails.State.OFFLINE -> resources.getString(R.string.pcview_menu_header_offline)
                    else -> resources.getString(R.string.pcview_menu_header_unknown)
                }
                val headerIcon =
                    if (computerDetails.state == ComputerDetails.State.OFFLINE) {
                        R.drawable.ic_pc_offline_gamer
                    } else {
                        R.drawable.ic_computer_small
                    }

                val detailsText = mapOf(
                    "Name" to computerDetails.name,
                    "Status" to computerDetails.state,
                    "Paired Status" to computerDetails.pairState,
                    "Active Address" to computerDetails.activeAddress,
                    "IPv6 Address" to computerDetails.ipv6Address,
                    "Remote Address" to computerDetails.remoteAddress,
                    "Manual Address" to computerDetails.manualAddress,
                    "MAC Address" to computerDetails.macAddress,
                    "HTTPS Port" to if (computerDetails.httpsPort != 0) {
                        computerDetails.httpsPort.toString()
                    } else {
                        null
                    },
                )
                    .filterValues { it != null }
                    .map { (key, value) -> "$key: $value" }
                    .joinToString("\n")

                val actions = buildList {
                    when {
                        computerDetails.state == ComputerDetails.State.OFFLINE ||
                                computerDetails.state == ComputerDetails.State.UNKNOWN -> {
                            add(
                                ContextMenuAction(
                                    id = "wol",
                                    title = resources.getString(R.string.pcview_menu_send_wol),
                                    onClick = {
                                        onDismiss()
                                        computerHelper.doWakeOnLan(computerDetails)
                                    },
                                )
                            )
                            add(
                                ContextMenuAction(
                                    id = "eol",
                                    title = resources.getString(R.string.pcview_menu_eol),
                                    onClick = {
                                        onDismiss()
                                        viewModel.setUrl(GAME_STREAM_EOL_FAQ_URL)
                                        navController?.navigate(Screens.HelpScreen.route) {
                                            launchSingleTop = true
                                        }
                                    },
                                )
                            )
                        }

                        computerDetails.pairState != PairingManager.PairState.PAIRED -> {
                            add(
                                ContextMenuAction(
                                    id = "pair",
                                    title = resources.getString(R.string.pcview_menu_pair_pc),
                                    onClick = {
                                        restartPolling.value = !computerHelper.doPair(computerDetails, pollingStop.value)
                                        onDismiss()
                                    },
                                )
                            )
                            if (computerDetails.nvidiaServer) {
                                add(
                                    ContextMenuAction(
                                        id = "eol",
                                        title = resources.getString(R.string.pcview_menu_eol),
                                        onClick = {
                                            onDismiss()
                                            viewModel.setUrl(GAME_STREAM_EOL_FAQ_URL)
                                            navController?.navigate(Screens.HelpScreen.route) {
                                                launchSingleTop = true
                                            }
                                        },
                                    )
                                )
                            }
                        }

                        else -> {
                            if (computerDetails.nvidiaServer) {
                                add(
                                    ContextMenuAction(
                                        id = "eol",
                                        title = resources.getString(R.string.pcview_menu_eol),
                                        onClick = {
                                            onDismiss()
                                            viewModel.setUrl(GAME_STREAM_EOL_FAQ_URL)
                                            navController?.navigate(Screens.HelpScreen.route) {
                                                launchSingleTop = true
                                            }
                                        },
                                    )
                                )
                            }
                            add(
                                ContextMenuAction(
                                    id = "full_app_list",
                                    title = resources.getString(R.string.pcview_menu_app_list),
                                    onClick = {
                                        onDismiss()
                                        activity.lifecycleScope.launch {
                                            computerHelper.doAppList(
                                                computer = computerDetails,
                                                newlyPaired = false,
                                                showHiddenGames = true,
                                            )
                                        }
                                    },
                                )
                            )
                        }
                    }

                    add(
                        ContextMenuAction(
                            id = "test_network",
                            title = resources.getString(R.string.pcview_menu_test_network),
                            onClick = {
                                onDismiss()
                                viewModel.setDoNetTest(true)
                                viewModel.setDismissOnBack(false)
                            },
                        )
                    )

                    if (computerDetails.pairState == PairingManager.PairState.PAIRED) {
                        add(
                            ContextMenuAction(
                                id = "delete_pc",
                                title = resources.getString(R.string.pcview_menu_delete_pc),
                                onClick = {
                                    onDismiss()
                                    if (ActivityManager.isUserAMonkey()) {
                                        info("Ignoring delete PC request from monkey")
                                    }
                                    viewModel.setDialogImage(R.drawable.baseline_delete_forever_24)
                                    viewModel.setDialogMessage(resources.getString(R.string.delete_pc_msg))
                                    viewModel.setDialogTitle(computerDetails.name.toString())
                                    viewModel.setConfirmButtonLabel(resources.getString(R.string.yes))
                                    viewModel.setCancelButtonLabel(resources.getString(R.string.cancel))
                                    viewModel.setIsDelete(true)
                                    viewModel.setIsPairing(false)
                                    viewModel.setIsCrash(false)
                                    viewModel.setIsHelp(false)
                                    viewModel.setDialogValue(true)
                                    viewModel.setDismissOnBack(true)
                                    viewModel.setIsCancelRequired(true)
                                    viewModel.setSelectedPc(computerDetails)
                                },
                            )
                        )
                    }

                    add(
                        ContextMenuAction(
                            id = "pc_details",
                            title = resources.getString(R.string.pcview_menu_details),
                            onClick = {
                                onDismiss()
                                viewModel.setDialogImage(R.drawable.ic_computer_small)
                                viewModel.setDialogTitle(resources.getString(R.string.title_details))
                                viewModel.setDialogMessage(detailsText)
                                viewModel.setConfirmButtonLabel(resources.getString(R.string.confirm))
                                viewModel.setCancelButtonLabel(resources.getString(R.string.help))
                                viewModel.setIsDelete(false)
                                viewModel.setIsPairing(false)
                                viewModel.setIsCrash(false)
                                viewModel.setIsHelp(true)
                                viewModel.setDialogValue(true)
                                viewModel.setDismissOnBack(false)
                                viewModel.setIsCancelRequired(true)
                            },
                        )
                    )
                }

                ContextMenuSpec(
                    title = "${computerDetails.name} - $statusLabel",
                    iconRes = headerIcon,
                    tintIcon = false,
                    actions = actions,
                )
            }
        }

        "FavoritesScreen" -> {
            val appObj = selectedApp
            val favsHelper = viewModel.favsHelper.value
            val computer = viewModel.computer.value
            if (appObj == null || favsHelper == null || computer == null) {
                null
            } else {
                val isSunshine = launcherName == "Sunshine"
                val isFavorite = (if (isSunshine) sunFavAppIds else favAppIds)
                    .any { it.id == appObj.app?.id }

                val actions = buildList {
                    if (favsHelper.lastRunningAppId != 0) {
                        if (favsHelper.lastRunningAppId == appObj.app?.id) {
                            add(
                                ContextMenuAction(
                                    id = "resume",
                                    title = resources.getString(R.string.applist_menu_resume),
                                    onClick = {
                                        onDismiss()
                                        appObj.app?.let { app ->
                                            favsHelper.managerBinder?.let { binder ->
                                                ServerHelper.doStartStream(
                                                    activity,
                                                    app,
                                                    computer,
                                                    binder,
                                                    viewModel,
                                                )
                                            }
                                        }
                                    },
                                )
                            )
                            add(
                                ContextMenuAction(
                                    id = "quit",
                                    title = resources.getString(R.string.applist_menu_quit),
                                    onClick = {
                                        onDismiss()
                                        favsHelper.suspendGridUpdates = true
                                        viewModel.setSelectedApp(appObj)
                                        viewModel.setComputerDetails(computer)
                                        viewModel.setBinder(favsHelper.managerBinder)
                                        viewModel.setDialogValue(true)
                                        viewModel.setDialogMessage(
                                            resources.getString(R.string.applist_quit_confirmation)
                                        )
                                        viewModel.setDialogTitle(resources.getString(R.string.confirm_quit))
                                        viewModel.setDialogImage(R.drawable.baseline_stop_circle_24)
                                        viewModel.setCancelButtonLabel(resources.getString(R.string.cancel))
                                        viewModel.setIsCancelRequired(true)
                                        viewModel.setIsNeutralRequired(false)
                                        viewModel.setConfirmButtonLabel(resources.getString(R.string.quit))
                                        viewModel.setIsQuitting(true)
                                        viewModel.setStartWithQuit(false)
                                    },
                                )
                            )
                        } else {
                            add(
                                ContextMenuAction(
                                    id = "quit_and_start",
                                    title = resources.getString(R.string.applist_menu_quit_and_start),
                                    onClick = {
                                        onDismiss()
                                        viewModel.setSelectedApp(appObj)
                                        viewModel.setComputerDetails(computer)
                                        viewModel.setBinder(favsHelper.managerBinder)
                                        viewModel.setDialogValue(true)
                                        viewModel.setDialogMessage(
                                            resources.getString(R.string.applist_quit_confirmation)
                                        )
                                        viewModel.setDialogTitle(resources.getString(R.string.confirm_quit))
                                        viewModel.setDialogImage(R.drawable.baseline_stop_circle_24)
                                        viewModel.setCancelButtonLabel(resources.getString(R.string.cancel))
                                        viewModel.setIsCancelRequired(true)
                                        viewModel.setIsNeutralRequired(false)
                                        viewModel.setConfirmButtonLabel(resources.getString(R.string.quit))
                                        viewModel.setIsQuitting(false)
                                        viewModel.setStartWithQuit(true)
                                    },
                                )
                            )
                        }
                    }

                    if (favsHelper.lastRunningAppId == 0) {
                        add(
                            ContextMenuAction(
                                id = "details",
                                title = resources.getString(R.string.applist_menu_details),
                                onClick = {
                                    onDismiss()
                                    favsHelper.showDetails(
                                        appObj,
                                        favsHelper.managerBinder,
                                        computer,
                                        viewModel.uuidString.value,
                                    )
                                },
                            )
                        )
                    }

                    if (favsHelper.lastRunningAppId != appObj.app?.id) {
                        add(
                            ContextMenuAction(
                                id = "favorite",
                                title = resources.getString(R.string.favorites),
                                isCheckable = true,
                                isChecked = isFavorite,
                                onClick = {
                                    onDismiss()
                                    activity.lifecycleScope.launch(Dispatchers.Main) {
                                        favsHelper.handleToggleFavorite(isFavorite, appObj)
                                    }
                                },
                            )
                        )
                    }
                }

                ContextMenuSpec(
                    title = appObj.app?.appName.orEmpty(),
                    iconRes = R.drawable.baseline_apps_24,
                    tintIcon = true,
                    actions = actions,
                )
            }
        }

        "MainScreen" -> {
            val appObj = selectedApp
            val homeViewHelper = viewModel.homeViewHelper.value
            val computer = viewModel.computer.value
            if (appObj == null || homeViewHelper == null || computer == null) {
                null
            } else {
                val isSunshine = launcherName == "Sunshine"
                val isFavorite = (if (isSunshine) sunFavAppIds else favAppIds)
                    .any { it.id == appObj.app?.id }
                val isHidden = homeViewHelper.hiddenAppIds.contains(appObj.app?.id)
                val shouldShowHideApp =
                    homeViewHelper.lastRunningAppId != appObj.app?.id || isHidden

                val actions = buildList {
                    if (homeViewHelper.lastRunningAppId != 0) {
                        if (homeViewHelper.lastRunningAppId == appObj.app?.id) {
                            add(
                                ContextMenuAction(
                                    id = "resume",
                                    title = resources.getString(R.string.applist_menu_resume),
                                    onClick = {
                                        onDismiss()
                                        appObj.app?.let { app ->
                                            homeViewHelper.managerBinder?.let { binder ->
                                                ServerHelper.doStartStream(
                                                    activity,
                                                    app,
                                                    computer,
                                                    binder,
                                                    viewModel,
                                                )
                                            }
                                        }
                                    },
                                )
                            )
                            add(
                                ContextMenuAction(
                                    id = "quit",
                                    title = resources.getString(R.string.applist_menu_quit),
                                    onClick = {
                                        onDismiss()
                                        homeViewHelper.suspendGridUpdates = true
                                        viewModel.setSelectedApp(appObj)
                                        viewModel.setComputerDetails(computer)
                                        viewModel.setBinder(homeViewHelper.managerBinder)
                                        viewModel.setDialogValue(true)
                                        viewModel.setDialogMessage(
                                            resources.getString(R.string.applist_quit_confirmation)
                                        )
                                        viewModel.setDialogTitle(resources.getString(R.string.confirm_quit))
                                        viewModel.setDialogImage(R.drawable.baseline_stop_circle_24)
                                        viewModel.setCancelButtonLabel(resources.getString(R.string.cancel))
                                        viewModel.setIsCancelRequired(true)
                                        viewModel.setIsNeutralRequired(false)
                                        viewModel.setConfirmButtonLabel(resources.getString(R.string.quit))
                                        viewModel.setIsQuitting(true)
                                        viewModel.setStartWithQuit(false)
                                    },
                                )
                            )
                        } else {
                            add(
                                ContextMenuAction(
                                    id = "quit_and_start",
                                    title = resources.getString(R.string.applist_menu_quit_and_start),
                                    onClick = {
                                        onDismiss()
                                        viewModel.setSelectedApp(appObj)
                                        viewModel.setComputerDetails(computer)
                                        viewModel.setBinder(homeViewHelper.managerBinder)
                                        viewModel.setDialogValue(true)
                                        viewModel.setDialogMessage(
                                            resources.getString(R.string.applist_quit_confirmation)
                                        )
                                        viewModel.setDialogTitle(resources.getString(R.string.confirm_quit))
                                        viewModel.setDialogImage(R.drawable.baseline_stop_circle_24)
                                        viewModel.setCancelButtonLabel(resources.getString(R.string.cancel))
                                        viewModel.setIsCancelRequired(true)
                                        viewModel.setIsNeutralRequired(false)
                                        viewModel.setConfirmButtonLabel(resources.getString(R.string.quit))
                                        viewModel.setIsQuitting(false)
                                        viewModel.setStartWithQuit(true)
                                    },
                                )
                            )
                        }
                    }

                    if (homeViewHelper.lastRunningAppId == 0) {
                        add(
                            ContextMenuAction(
                                id = "details",
                                title = resources.getString(R.string.applist_menu_details),
                                onClick = {
                                    onDismiss()
                                    homeViewHelper.showDetails(
                                        appObj,
                                        homeViewHelper.managerBinder,
                                        computer,
                                        computer.uuid,
                                    )
                                },
                            )
                        )
                    }

                    add(
                        ContextMenuAction(
                            id = "full_app_list",
                            title = resources.getString(R.string.pcview_menu_app_list),
                            onClick = {
                                onDismiss()
                                homeViewHelper.refreshAppList()
                            },
                        )
                    )

                    if (shouldShowHideApp && (!isSunshine || !isFavorite)) {
                        add(
                            ContextMenuAction(
                                id = "hide_app",
                                title = resources.getString(R.string.applist_menu_hide_app),
                                isCheckable = true,
                                isChecked = isHidden,
                                onClick = {
                                    onDismiss()
                                    activity.lifecycleScope.launch {
                                        homeViewHelper.handleHideApp(appObj, isHidden)
                                    }
                                },
                            )
                        )
                    }

                    if (homeViewHelper.lastRunningAppId != appObj.app?.id) {
                        add(
                            ContextMenuAction(
                                id = "favorite",
                                title = resources.getString(R.string.favorites),
                                isCheckable = true,
                                isChecked = isFavorite,
                                onClick = {
                                    onDismiss()
                                    activity.lifecycleScope.launch(Dispatchers.Main) {
                                        homeViewHelper.handleToggleFavorite(isFavorite, appObj)
                                    }
                                },
                            )
                        )
                    }
                }

                ContextMenuSpec(
                    title = appObj.app?.appName.orEmpty(),
                    iconRes = R.drawable.baseline_apps_24,
                    tintIcon = true,
                    actions = actions,
                )
            }
        }

        else -> null
    }

    if (spec == null || spec.actions.isEmpty()) {
        LaunchedEffect(Unit) {
            onDismiss()
        }
        return
    }

    val firstItemFocusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()

    // TV Material 3 fires Card.onLongClick on ACTION_DOWN (repeatCount == 1) while the
    // confirm key is still held. Without requiring a fresh KeyDown inside the dialog first,
    // releasing the long-press sends an orphaned ACTION_UP straight to ListItem #0 and clicks it.
    var hasSeenConfirmKeyDown by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        try {
            firstItemFocusRequester.requestFocus()
        } catch (_: Exception) {
            // Focus requester may not be attached yet
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Surface(
            modifier = Modifier
                .width(400.dp)
                .heightIn(max = 520.dp)
                .onPreviewKeyEvent { event ->
                    val keyCode = event.nativeKeyEvent.keyCode
                    val isConfirmKey = keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
                        keyCode == KeyEvent.KEYCODE_ENTER ||
                        keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER ||
                        keyCode == KeyEvent.KEYCODE_BUTTON_A

                    if (isConfirmKey) {
                        return@onPreviewKeyEvent when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (event.nativeKeyEvent.repeatCount == 0) {
                                    hasSeenConfirmKeyDown = true
                                    false
                                } else {
                                    // Swallow auto-repeat events from the triggering long-press
                                    !hasSeenConfirmKeyDown
                                }
                            }

                            KeyEventType.KeyUp -> {
                                if (!hasSeenConfirmKeyDown) {
                                    // Swallow the orphaned KeyUp from releasing the long-press
                                    true
                                } else {
                                    hasSeenConfirmKeyDown = false
                                    false
                                }
                            }

                            else -> false
                        }
                    }

                    if (event.type == KeyEventType.KeyDown &&
                        event.nativeKeyEvent.repeatCount == 0 &&
                        (keyCode == KeyEvent.KEYCODE_BACK || keyCode == KeyEvent.KEYCODE_BUTTON_B)
                    ) {
                        onDismiss()
                        return@onPreviewKeyEvent true
                    }

                    false
                },
            colors = SurfaceDefaults.colors(
                containerColor = Color(0xFF014259).copy(alpha = 0.8f)
            ),
            shape = RoundedCornerShape(16.dp),
            border = Border(
                border = BorderStroke(1.dp, Color(0x6633B5E5)),
                shape = RoundedCornerShape(16.dp),
            ),
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                ) {
                    Image(
                        painter = painterResource(spec.iconRes),
                        contentDescription = null,
                        colorFilter = if (spec.tintIcon) {
                            ColorFilter.tint(Color(0xFF25B9EF))
                        } else {
                            null
                        },
                        modifier = Modifier.size(28.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = spec.title,
                            color = White,
                            fontSize = 16.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.context_menu_hint),
                            color = Color(0xFFB0BEC5),
                            fontSize = 12.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup(),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    itemsIndexed(
                        items = spec.actions,
                        key = { _, action -> action.id },
                    ) { index, action ->
                        ListItem(
                            modifier = if (index == 0) {
                                Modifier.focusRequester(firstItemFocusRequester)
                            } else {
                                Modifier
                            },
                            headlineContent = {
                                Text(
                                    text = action.title,
                                    color = Color(0xFFCAEFF4),
                                    fontSize = 14.sp,
                                )
                            },
                            trailingContent = if (action.isCheckable) {
                                {
                                    Switch(
                                        checked = action.isChecked,
                                        onCheckedChange = null,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = White,
                                            checkedTrackColor = Color(0xFF25B9EF),
                                            uncheckedThumbColor = Color(0xFFB0BEC5),
                                            uncheckedTrackColor = Color(0xFF263238),
                                        ),
                                    )
                                }
                            } else {
                                null
                            },
                            onClick = action.onClick,
                            selected = false,
                            scale = ListItemDefaults.scale(
                                focusedScale = 1f,
                                selectedScale = 1f,
                            ),
                            colors = ListItemDefaults.colors(
                                containerColor = Color.Transparent,
                                focusedContainerColor = Color(0x6633B5E5),
                                pressedContainerColor = Color(0x9933B5E5),
                                pressedContentColor = White,
                            ),
                        )
                    }
                }
            }
        }
    }
}
