package com.starlight.ui.composables

import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.tv.material3.Border
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Surface
import androidx.tv.material3.SurfaceDefaults
import androidx.tv.material3.Switch
import androidx.tv.material3.SwitchDefaults
import androidx.tv.material3.Text
import com.starlight.R
import com.starlight.binding.input.ControllerHandler
import com.starlight.models.MainViewModel
import com.starlight.preferences.DataStoreConfiguration
import com.starlight.ui.dialogs.DeadZoneDialog
import com.starlight.utils.Constants.ABSOLUTE_MOUSE_MODE_PREF_STRING
import com.starlight.utils.Constants.DEADZONE_PREF_STRING
import com.starlight.utils.Constants.DISABLE_TOASTS_PREF_STRING
import com.starlight.utils.Constants.ENABLE_PERF_OVERLAY_STRING
import com.starlight.utils.Constants.GAMEPAD_TOUCHPAD_AS_MOUSE_PREF_STRING
import com.starlight.utils.Constants.LATENCY_TOAST_PREF_STRING
import com.starlight.utils.Constants.MOUSE_EMULATION_STRING
import com.starlight.utils.Constants.MOUSE_NAV_BUTTONS_STRING
import com.starlight.utils.Constants.REMAP_DPAD_CENTER_TO_SPACE_PREF_STRING
import com.starlight.utils.Constants.STRETCH_PREF_STRING
import com.starlight.utils.Starlight.Companion.dataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun InStreamSettingsOverlay(
    currentConfig: DataStoreConfiguration,
    perfOverlayActive: Boolean,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onPause: () -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val firstItemFocusRequester = remember { FocusRequester() }
    val deadzoneFocusRequester = remember { FocusRequester() }
    var showDeadZoneDialog by remember { mutableStateOf(false) }
    var restoreDeadzoneFocus by remember { mutableStateOf(false) }

    BackHandler(enabled = !showDeadZoneDialog) {
        onDismiss()
    }

    LaunchedEffect(Unit) {
        firstItemFocusRequester.requestFocus()
    }

    LaunchedEffect(showDeadZoneDialog) {
        if (!showDeadZoneDialog && restoreDeadzoneFocus) {
            restoreDeadzoneFocus = false
            deadzoneFocusRequester.requestFocus()
        }
    }

    fun toggleBooleanPref(prefKey: String, newValue: Boolean) {
        coroutineScope.launch(Dispatchers.IO) {
            context.dataStore.edit { preferences ->
                preferences[booleanPreferencesKey(prefKey)] = newValue
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(420.dp)
            .onPreviewKeyEvent { event ->
                if (showDeadZoneDialog) return@onPreviewKeyEvent false
                if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) {
                    val keyCode = event.nativeKeyEvent.keyCode
                    val isRemoteMenu = keyCode == KeyEvent.KEYCODE_MENU &&
                            !ControllerHandler.isGameControllerDevice(event.nativeKeyEvent.device)
                    if (keyCode == KeyEvent.KEYCODE_BACK ||
                        keyCode == KeyEvent.KEYCODE_BUTTON_B ||
                        keyCode == KeyEvent.KEYCODE_SETTINGS ||
                        keyCode == KeyEvent.KEYCODE_PROG_YELLOW ||
                        isRemoteMenu
                    ) {
                        onDismiss()
                        return@onPreviewKeyEvent true
                    }
                }
                false
            },
        colors = SurfaceDefaults.colors(
            containerColor = Color(0xFF014259).copy(alpha = 0.9f)
        ),
        shape = RoundedCornerShape(16.dp),
        border = Border(
            border = BorderStroke(1.dp, Color(0x6633B5E5)),
            shape = RoundedCornerShape(16.dp)
        ),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.baseline_settings_24),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(Color(0xFF25B9EF)),
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.quick_settings_title),
                        color = White,
                        fontSize = 16.sp,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.quick_settings_hint),
                        color = Color(0xFFB0BEC5),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(firstItemFocusRequester),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0x3433B5E5),
                        focusedContainerColor = Color(0xFF33B5E5),
                        pressedContainerColor = Color(0x6633B5E5),
                        contentColor = White,
                        focusedContentColor = White,
                        pressedContentColor = White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.resume),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onPause,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0x3433B5E5),
                        focusedContainerColor = Color(0xFF33B5E5),
                        pressedContainerColor = Color(0x6633B5E5),
                        contentColor = White,
                        focusedContentColor = White,
                        pressedContentColor = White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.pause),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = onQuit,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    colors = ButtonDefaults.colors(
                        containerColor = Color(0x34E53935),
                        focusedContainerColor = Color(0xFFE53935),
                        pressedContainerColor = Color(0x66E53935),
                        contentColor = White,
                        focusedContentColor = White,
                        pressedContentColor = White
                    )
                ) {
                    Text(
                        text = stringResource(R.string.quit),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(thickness = 1.dp, color = Color(0x44FFFFFF))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .selectableGroup(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item(key = "header_display") {
                    QuickSettingsSectionHeader(
                        title = stringResource(R.string.quick_settings_category_display)
                    )
                }

                item(key = "quick_perf_overlay") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_enable_perf_overlay),
                        summary = stringResource(R.string.summary_enable_perf_overlay),
                        checked = perfOverlayActive,
                        onToggle = { newValue ->
                            toggleBooleanPref(ENABLE_PERF_OVERLAY_STRING, newValue)
                            viewModel.setPerfOverlay(newValue)
                            viewModel.setStatsRequired(newValue)
                        }
                    )
                }

                item(key = "quick_stretch_video") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_stretch_video),
                        summary = stringResource(R.string.title_checkbox_stretch_video),
                        checked = currentConfig.stretchVideo,
                        onToggle = { newValue ->
                            toggleBooleanPref(STRETCH_PREF_STRING, newValue)
                        }
                    )
                }

                item(key = "quick_disable_warnings") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_checkbox_disable_warnings),
                        summary = stringResource(R.string.summary_checkbox_disable_warnings),
                        checked = currentConfig.disableWarnings,
                        onToggle = { newValue ->
                            toggleBooleanPref(DISABLE_TOASTS_PREF_STRING, newValue)
                        }
                    )
                }

                item(key = "quick_latency_toast") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_enable_post_stream_toast),
                        summary = stringResource(R.string.summary_enable_post_stream_toast),
                        checked = currentConfig.enableLatencyToast,
                        onToggle = { newValue ->
                            toggleBooleanPref(LATENCY_TOAST_PREF_STRING, newValue)
                        }
                    )
                }

                item(key = "header_gamepad") {
                    QuickSettingsSectionHeader(
                        title = stringResource(R.string.category_gamepad_settings)
                    )
                }

                item(key = "quick_deadzone") {
                    ListItem(
                        modifier = Modifier.focusRequester(deadzoneFocusRequester),
                        overlineContent = {
                            Text(
                                text = stringResource(R.string.title_seekbar_deadzone),
                                color = Color(0xFFCAEFF4),
                                fontSize = 15.sp,
                                modifier = Modifier.padding(bottom = 10.dp),
                            )
                        },
                        headlineContent = {
                            Text(
                                text = stringResource(
                                    R.string.current_value,
                                    "${currentConfig.deadzonePercentage}${stringResource(R.string.suffix_seekbar_deadzone)}"
                                ),
                                color = Color(0xFFC0DFF8),
                                fontSize = 13.sp
                            )
                        },
                        onClick = { showDeadZoneDialog = true },
                        selected = false,
                        scale = ListItemDefaults.scale(
                            focusedScale = 1f,
                            selectedScale = 1f
                        ),
                        colors = ListItemDefaults.colors(
                            containerColor = Color.Transparent,
                            focusedContainerColor = Color(0x6633B5E5),
                            pressedContainerColor = Color(0x9933B5E5),
                            pressedContentColor = White
                        )
                    )
                }

                item(key = "quick_mouse_emulation") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_checkbox_mouse_emulation),
                        summary = stringResource(R.string.summary_checkbox_mouse_emulation),
                        checked = currentConfig.mouseEmulation,
                        onToggle = { newValue ->
                            toggleBooleanPref(MOUSE_EMULATION_STRING, newValue)
                        }
                    )
                }

                item(key = "quick_gamepad_touchpad") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_checkbox_gamepad_touchpad_as_mouse),
                        summary = stringResource(R.string.summary_checkbox_gamepad_touchpad_as_mouse),
                        checked = currentConfig.gamepadTouchpadAsMouse,
                        onToggle = { newValue ->
                            toggleBooleanPref(GAMEPAD_TOUCHPAD_AS_MOUSE_PREF_STRING, newValue)
                        }
                    )
                }

                item(key = "header_input") {
                    QuickSettingsSectionHeader(
                        title = stringResource(R.string.category_input_settings)
                    )
                }

                item(key = "quick_absolute_mouse") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_checkbox_absolute_mouse_mode),
                        summary = stringResource(R.string.summary_checkbox_absolute_mouse_mode),
                        checked = currentConfig.absoluteMouseMode,
                        onToggle = { newValue ->
                            toggleBooleanPref(ABSOLUTE_MOUSE_MODE_PREF_STRING, newValue)
                        }
                    )
                }

                item(key = "quick_mouse_nav_buttons") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_checkbox_mouse_nav_buttons),
                        summary = stringResource(R.string.summary_checkbox_mouse_nav_buttons),
                        checked = currentConfig.mouseNavButtons,
                        onToggle = { newValue ->
                            toggleBooleanPref(MOUSE_NAV_BUTTONS_STRING, newValue)
                        }
                    )
                }

                item(key = "quick_remap_dpad_center") {
                    QuickSettingsToggleItem(
                        title = stringResource(R.string.title_checkbox_remap_dpad_center_to_space),
                        summary = stringResource(R.string.summary_checkbox_remap_dpad_center_to_space),
                        checked = currentConfig.remapDpadCenterToSpace,
                        onToggle = { newValue ->
                            toggleBooleanPref(REMAP_DPAD_CENTER_TO_SPACE_PREF_STRING, newValue)
                        }
                    )
                }
            }
        }
    }

    if (showDeadZoneDialog) {
        DeadZoneDialog(
            currentPrefValue = currentConfig.deadzonePercentage,
            onConfirm = { newDeadZone ->
                coroutineScope.launch(Dispatchers.IO) {
                    context.dataStore.edit { preferences ->
                        preferences[intPreferencesKey(DEADZONE_PREF_STRING)] = newDeadZone
                    }
                }
                restoreDeadzoneFocus = true
                showDeadZoneDialog = false
            },
            onDismiss = {
                restoreDeadzoneFocus = true
                showDeadZoneDialog = false
            },
            confirm = stringResource(R.string.confirm),
            dismiss = stringResource(R.string.cancel),
            icon = R.drawable.ic_baseline_sports_esports_24,
            dialogTitle = stringResource(R.string.title_seekbar_deadzone)
        )
    }
}

@Composable
fun QuickSettingsSectionHeader(title: String) {
    Column(modifier = Modifier.padding(top = 10.dp, bottom = 4.dp, start = 8.dp, end = 8.dp)) {
        Text(
            text = title,
            color = Color(0xFF25B9EF),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        HorizontalDivider(
            thickness = 1.dp,
            color = Color(0x33FFFFFF),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun QuickSettingsToggleItem(
    title: String,
    summary: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    ListItem(
        modifier = modifier,
        overlineContent = {
            Text(
                text = title,
                color = Color(0xFFCAEFF4),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 10.dp),
            )
        },
        headlineContent = {
            Text(
                text = summary,
                color = White,
                fontSize = 12.sp,
                lineHeight = 16.sp
            )
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF25B9EF),
                    checkedTrackColor = Color(0xFFC0E6EC),
                    uncheckedThumbColor = Color(0xFF858484),
                    uncheckedTrackColor = Color(0xFFBDBDBD)
                )
            )
        },
        onClick = { onToggle(!checked) },
        selected = false,
        scale = ListItemDefaults.scale(
            focusedScale = 1f,
            selectedScale = 1f
        ),
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            focusedContainerColor = Color(0x6633B5E5),
            pressedContainerColor = Color(0x9933B5E5),
            pressedContentColor = White
        )
    )
}
