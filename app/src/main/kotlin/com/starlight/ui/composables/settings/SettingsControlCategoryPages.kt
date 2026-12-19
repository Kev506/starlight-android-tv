package com.starlight.ui.composables.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.starlight.R
import com.starlight.models.MainViewModel
import com.starlight.preferences.DataStoreConfiguration
import com.starlight.ui.composables.QuickSettingsToggleItem
import com.starlight.utils.Constants.ABSOLUTE_MOUSE_MODE_PREF_STRING
import com.starlight.utils.Constants.BIND_ALL_USB_STRING
import com.starlight.utils.Constants.DEFAULT_CAPTIONS_STRING
import com.starlight.utils.Constants.DISABLE_TOASTS_PREF_STRING
import com.starlight.utils.Constants.ENABLE_PERF_OVERLAY_STRING
import com.starlight.utils.Constants.ENABLE_PIP_PREF_STRING
import com.starlight.utils.Constants.FULL_RANGE_PREF_STRING
import com.starlight.utils.Constants.GAMEPAD_TOUCHPAD_AS_MOUSE_PREF_STRING
import com.starlight.utils.Constants.LATENCY_TOAST_PREF_STRING
import com.starlight.utils.Constants.MOUSE_EMULATION_STRING
import com.starlight.utils.Constants.MOUSE_NAV_BUTTONS_STRING
import com.starlight.utils.Constants.MULTI_CONTROLLER_PREF_STRING
import com.starlight.utils.Constants.REDUCE_REFRESH_RATE_PREF_STRING
import com.starlight.utils.Constants.REMAP_DPAD_CENTER_TO_SPACE_PREF_STRING
import com.starlight.utils.Constants.UNLOCK_FPS_STRING
import com.starlight.utils.Constants.USB_DRIVER_PREF_SRING

@Composable
fun GamepadSettingsPage(
    currentConfig: DataStoreConfiguration,
    capabilities: SettingsCapabilities,
    isDialogOpen: Boolean,
    onToggleBooleanPref: (String, Boolean) -> Unit,
    onOpenDialog: (SettingsDialogRequest) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val focusState = rememberCategoryFocusState(
        firstKey = "deadzone",
        isDialogOpen = isDialogOpen,
    )

    val analogScrollingLabel = capabilities.analogOptions
        .firstOrNull { it.second == currentConfig.analogScrolling }
        ?.first

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "deadzone") {
            SettingsActionItem(
                title = stringResource(R.string.title_seekbar_deadzone),
                summary = stringResource(R.string.summary_seekbar_deadzone),
                currentValue = "${currentConfig.deadzonePercentage}%",
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "deadzone",
                        dialog = SettingsDialogRequest.DeadZoneSeekBar,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("deadzone")),
            )
        }

        item(key = "multi_controller") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_multi_controller),
                summary = stringResource(R.string.summary_checkbox_multi_controller),
                checked = currentConfig.multiController,
                onToggle = { newValue ->
                    onToggleBooleanPref(MULTI_CONTROLLER_PREF_STRING, newValue)
                },
            )
        }

        if (capabilities.hasUsbHost) {
            item(key = "usb_driver") {
                QuickSettingsToggleItem(
                    title = stringResource(R.string.title_checkbox_xb1_driver),
                    summary = stringResource(R.string.summary_checkbox_xb1_driver),
                    checked = currentConfig.usbDriver,
                    onToggle = { newValue ->
                        onToggleBooleanPref(USB_DRIVER_PREF_SRING, newValue)
                    },
                )
            }

            if (currentConfig.usbDriver) {
                item(key = "bind_all_usb") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_checkbox_usb_bind_all),
                        summary = stringResource(R.string.summary_checkbox_usb_bind_all),
                        checked = currentConfig.bindAllUsb,
                        onToggle = { newValue ->
                            onToggleBooleanPref(BIND_ALL_USB_STRING, newValue)
                        },
                    )
                }
            }
        }

        item(key = "mouse_emulation") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_mouse_emulation),
                summary = stringResource(R.string.summary_checkbox_mouse_emulation),
                checked = currentConfig.mouseEmulation,
                onToggle = { newValue ->
                    onToggleBooleanPref(MOUSE_EMULATION_STRING, newValue)
                },
            )
        }

        if (currentConfig.mouseEmulation) {
            item(key = "analog_scrolling") {
                SettingsActionItem(
                    title = stringResource(R.string.title_analog_scrolling),
                    summary = stringResource(R.string.summary_analog_scrolling),
                    currentValue = analogScrollingLabel,
                    showChevron = true,
                    onClick = {
                        focusState.openDialogFrom(
                            key = "analog_scrolling",
                            dialog = SettingsDialogRequest.AnalogScrollingPicker,
                            onOpenDialog = onOpenDialog,
                        )
                    },
                    modifier = Modifier.focusRequester(focusState.requesterFor("analog_scrolling")),
                )
            }
        }

        item(key = "touchpad_as_mouse") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_gamepad_touchpad_as_mouse),
                summary = stringResource(R.string.summary_checkbox_gamepad_touchpad_as_mouse),
                checked = currentConfig.gamepadTouchpadAsMouse,
                onToggle = { newValue ->
                    onToggleBooleanPref(GAMEPAD_TOUCHPAD_AS_MOUSE_PREF_STRING, newValue)
                },
            )
        }
    }
}

@Composable
fun InputSettingsPage(
    currentConfig: DataStoreConfiguration,
    capabilities: SettingsCapabilities,
    isDialogOpen: Boolean,
    onToggleBooleanPref: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val focusState = rememberCategoryFocusState(
        firstKey = "mouse_nav_buttons",
        isDialogOpen = isDialogOpen,
    )

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "mouse_nav_buttons") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_mouse_nav_buttons),
                summary = stringResource(R.string.summary_checkbox_mouse_nav_buttons),
                checked = currentConfig.mouseNavButtons,
                onToggle = { newValue ->
                    onToggleBooleanPref(MOUSE_NAV_BUTTONS_STRING, newValue)
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("mouse_nav_buttons")),
            )
        }

        if (!capabilities.isShield) {
            item(key = "absolute_mouse_mode") {
                QuickSettingsToggleItem(
                    title = stringResource(R.string.title_checkbox_absolute_mouse_mode),
                    summary = stringResource(R.string.summary_checkbox_absolute_mouse_mode),
                    checked = currentConfig.absoluteMouseMode,
                    onToggle = { newValue ->
                        onToggleBooleanPref(ABSOLUTE_MOUSE_MODE_PREF_STRING, newValue)
                    },
                )
            }
        }

        item(key = "remap_dpad_center") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_remap_dpad_center_to_space),
                summary = stringResource(R.string.summary_checkbox_remap_dpad_center_to_space),
                checked = currentConfig.remapDpadCenterToSpace,
                onToggle = { newValue ->
                    onToggleBooleanPref(REMAP_DPAD_CENTER_TO_SPACE_PREF_STRING, newValue)
                },
            )
        }
    }
}

@Composable
fun UiSettingsPage(
    currentConfig: DataStoreConfiguration,
    capabilities: SettingsCapabilities,
    isDialogOpen: Boolean,
    onToggleBooleanPref: (String, Boolean) -> Unit,
    onOpenDialog: (SettingsDialogRequest) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val showPip = !capabilities.isFireOS && capabilities.hasPip
    val focusState = rememberCategoryFocusState(
        firstKey = if (showPip) "pip" else "captions",
        isDialogOpen = isDialogOpen,
    )

    val languageLabel = capabilities.languageOptions
        .firstOrNull { it.second == currentConfig.language }
        ?.first

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (showPip) {
            item(key = "pip") {
                QuickSettingsToggleItem(
                    title = stringResource(R.string.title_checkbox_enable_pip),
                    summary = stringResource(R.string.summary_checkbox_enable_pip),
                    checked = currentConfig.enablePip,
                    onToggle = { newValue ->
                        onToggleBooleanPref(ENABLE_PIP_PREF_STRING, newValue)
                    },
                    modifier = Modifier.focusRequester(focusState.requesterFor("pip")),
                )
            }
        }

        item(key = "captions") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.captions),
                summary = stringResource(R.string.captions_text),
                checked = currentConfig.areCaptionsVisible,
                onToggle = { newValue ->
                    onToggleBooleanPref(DEFAULT_CAPTIONS_STRING, newValue)
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("captions")),
            )
        }

        item(key = "language") {
            SettingsActionItem(
                title = stringResource(R.string.title_language_list),
                summary = stringResource(R.string.summary_language_list),
                currentValue = languageLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "language",
                        dialog = SettingsDialogRequest.LanguagePicker,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("language")),
            )
        }
    }
}

@Composable
fun AdvancedSettingsPage(
    currentConfig: DataStoreConfiguration,
    capabilities: SettingsCapabilities,
    viewModel: MainViewModel,
    isDialogOpen: Boolean,
    onToggleBooleanPref: (String, Boolean) -> Unit,
    onOpenDialog: (SettingsDialogRequest) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val focusState = rememberCategoryFocusState(
        firstKey = "unlock_fps",
        isDialogOpen = isDialogOpen,
    )

    val videoFormatLabel = capabilities.videoFormatOptions
        .firstOrNull { it.second == currentConfig.videoFormatConfig }
        ?.first

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "unlock_fps") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_unlock_fps),
                summary = stringResource(R.string.summary_unlock_fps),
                checked = currentConfig.unlockFps,
                onToggle = { newValue ->
                    onToggleBooleanPref(UNLOCK_FPS_STRING, newValue)
                    viewModel.triggerReload()
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("unlock_fps")),
            )
        }

        item(key = "reduce_refresh_rate") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_reduce_refresh_rate),
                summary = stringResource(R.string.summary_checkbox_reduce_refresh_rate),
                checked = currentConfig.reduceRefreshRate,
                onToggle = { newValue ->
                    onToggleBooleanPref(REDUCE_REFRESH_RATE_PREF_STRING, newValue)
                },
            )
        }

        item(key = "disable_warnings") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_disable_warnings),
                summary = stringResource(R.string.summary_checkbox_disable_warnings),
                checked = currentConfig.disableWarnings,
                onToggle = { newValue ->
                    onToggleBooleanPref(DISABLE_TOASTS_PREF_STRING, newValue)
                },
            )
        }

        item(key = "video_format") {
            SettingsActionItem(
                title = stringResource(R.string.title_video_format),
                summary = stringResource(R.string.summary_video_format),
                currentValue = videoFormatLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "video_format",
                        dialog = SettingsDialogRequest.VideoFormatPicker,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("video_format")),
            )
        }

        item(key = "full_range") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_full_range),
                summary = stringResource(R.string.summary_full_range),
                checked = currentConfig.fullRange,
                onToggle = { newValue ->
                    onToggleBooleanPref(FULL_RANGE_PREF_STRING, newValue)
                },
            )
        }

        item(key = "perf_overlay") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_enable_perf_overlay),
                summary = stringResource(R.string.summary_enable_perf_overlay),
                checked = currentConfig.enablePerfOverlay,
                onToggle = { newValue ->
                    onToggleBooleanPref(ENABLE_PERF_OVERLAY_STRING, newValue)
                },
            )
        }

        item(key = "latency_toast") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_enable_post_stream_toast),
                summary = stringResource(R.string.summary_enable_post_stream_toast),
                checked = currentConfig.enableLatencyToast,
                onToggle = { newValue ->
                    onToggleBooleanPref(LATENCY_TOAST_PREF_STRING, newValue)
                },
            )
        }
    }
}
