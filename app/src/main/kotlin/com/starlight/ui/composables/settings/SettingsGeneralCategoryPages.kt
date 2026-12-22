package com.starlight.ui.composables.settings

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.starlight.R
import com.starlight.models.MainViewModel
import com.starlight.navigation.Screens
import com.starlight.preferences.DataStoreConfiguration
import com.starlight.ui.composables.QuickSettingsToggleItem
import com.starlight.utils.Constants.AAUDIO_PREF_STRING
import com.starlight.utils.Constants.ENABLE_AUDIO_FX_PREF_STRING
import com.starlight.utils.Constants.PRIVACY_URL
import com.starlight.utils.Constants.STATS_PREF_STRING
import com.starlight.utils.Constants.STRETCH_PREF_STRING
import com.starlight.utils.Constants.VIDEO_SR_STRING
import java.util.Locale

@Stable
class CategoryFocusState {
    private val requesters = mutableMapOf<String, FocusRequester>()
    var pendingDialogKey by mutableStateOf<String?>(null)

    fun requesterFor(key: String): FocusRequester =
        requesters.getOrPut(key) { FocusRequester() }

    fun openDialogFrom(
        key: String,
        dialog: SettingsDialogRequest,
        onOpenDialog: (SettingsDialogRequest) -> Unit,
    ) {
        pendingDialogKey = key
        onOpenDialog(dialog)
    }

    fun requestFocusSafe(key: String) {
        try {
            requesters[key]?.requestFocus()
        } catch (_: Exception) {
            // Focus requester may not currently be attached
        }
    }
}

@Composable
fun rememberCategoryFocusState(
    firstKey: String,
    isDialogOpen: Boolean,
): CategoryFocusState {
    val state = remember { CategoryFocusState() }

    LaunchedEffect(Unit) {
        state.requestFocusSafe(firstKey)
    }

    LaunchedEffect(isDialogOpen) {
        if (!isDialogOpen) {
            val targetKey = state.pendingDialogKey
            if (!targetKey.isNullOrEmpty()) {
                state.pendingDialogKey = null
                state.requestFocusSafe(targetKey)
            }
        }
    }

    return state
}

@Composable
fun PrivacySettingsPage(
    currentConfig: DataStoreConfiguration,
    viewModel: MainViewModel,
    isDialogOpen: Boolean,
    onToggleBooleanPref: (String, Boolean) -> Unit,
    onCloseOverlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val navController by viewModel.navController.observeAsState()
    val listState = rememberLazyListState()
    val focusState = rememberCategoryFocusState(
        firstKey = "anonymous_stats",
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
        item(key = "anonymous_stats") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.anonymous_statistics),
                summary = stringResource(R.string.send_anonymous_statistics_to_improve_app_performance),
                checked = currentConfig.statsEnabled,
                onToggle = { newValue ->
                    onToggleBooleanPref(STATS_PREF_STRING, newValue)
                    Toast.makeText(
                        context,
                        resources.getString(
                            if (newValue) R.string.crashlytics_will_start_on_next_app_launch
                            else R.string.crashlytics_will_stop_on_next_app_launch
                        ),
                        Toast.LENGTH_LONG,
                    ).show()
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("anonymous_stats")),
            )
        }

        item(key = "privacy_policy") {
            SettingsActionItem(
                title = stringResource(R.string.title_privacy_policy),
                summary = stringResource(R.string.summary_privacy_policy),
                showChevron = true,
                onClick = {
                    viewModel.setIsMenuRequired(false)
                    viewModel.setUrl(PRIVACY_URL)
                    navController?.navigate(Screens.HelpScreen.route) {
                        launchSingleTop = true
                    }
                    onCloseOverlay()
                },
            )
        }
    }
}

@Composable
fun BasicSettingsPage(
    currentConfig: DataStoreConfiguration,
    capabilities: SettingsCapabilities,
    isDialogOpen: Boolean,
    onToggleBooleanPref: (String, Boolean) -> Unit,
    onOpenDialog: (SettingsDialogRequest) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val focusState = rememberCategoryFocusState(
        firstKey = "resolution",
        isDialogOpen = isDialogOpen,
    )

    val resolutionLabel = capabilities.supportedResolutions
        .firstOrNull { it.second == currentConfig.resolution }
        ?.first ?: currentConfig.resolution

    val fpsLabel = capabilities.supportedFpsOptions
        .firstOrNull { it.second == currentConfig.fps.toString() }
        ?.first ?: "${currentConfig.fps} FPS"

    val bitrateLabel = String.format(Locale.US, "%.1f Mbps", currentConfig.bitrate / 1000f)

    val framePacingLabel = capabilities.framePacingOptions
        .firstOrNull { it.second == currentConfig.framePacingString }
        ?.first

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "resolution") {
            SettingsActionItem(
                title = stringResource(R.string.title_resolution_list),
                summary = stringResource(R.string.summary_resolution_list),
                currentValue = resolutionLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "resolution",
                        dialog = SettingsDialogRequest.ResolutionPicker,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("resolution")),
            )
        }

        item(key = "fps") {
            SettingsActionItem(
                title = stringResource(R.string.title_fps_list),
                summary = stringResource(R.string.summary_fps_list),
                currentValue = fpsLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "fps",
                        dialog = SettingsDialogRequest.FpsPicker,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("fps")),
            )
        }

        item(key = "bitrate") {
            SettingsActionItem(
                title = stringResource(R.string.title_seekbar_bitrate),
                summary = stringResource(R.string.summary_seekbar_bitrate),
                currentValue = bitrateLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "bitrate",
                        dialog = SettingsDialogRequest.BitrateSeekBar,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("bitrate")),
            )
        }

        item(key = "frame_pacing") {
            SettingsActionItem(
                title = stringResource(R.string.title_frame_pacing),
                summary = stringResource(R.string.summary_frame_pacing),
                currentValue = framePacingLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "frame_pacing",
                        dialog = SettingsDialogRequest.FramePacingPicker,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("frame_pacing")),
            )
        }

        if (currentConfig.glesValue >= 0x30001) {
            item(key = "video_sr") {
                QuickSettingsToggleItem(
                    title = stringResource(R.string.title_video_sr),
                    summary = stringResource(R.string.summary_video_sr),
                    checked = currentConfig.videoSr,
                    onToggle = { newValue ->
                        onToggleBooleanPref(VIDEO_SR_STRING, newValue)
                    },
                )
            }
        }

        item(key = "stretch_video") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_stretch_video),
                summary = stringResource(R.string.title_checkbox_stretch_video),
                checked = currentConfig.stretchVideo,
                onToggle = { newValue ->
                    onToggleBooleanPref(STRETCH_PREF_STRING, newValue)
                },
            )
        }
    }
}

@Composable
fun AudioSettingsPage(
    currentConfig: DataStoreConfiguration,
    capabilities: SettingsCapabilities,
    isDialogOpen: Boolean,
    onToggleBooleanPref: (String, Boolean) -> Unit,
    onOpenDialog: (SettingsDialogRequest) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val focusState = rememberCategoryFocusState(
        firstKey = "audio_config",
        isDialogOpen = isDialogOpen,
    )

    val isPcmOutput = currentConfig.audioOutputMode.getPreferenceValue() == "pcm"

    // Automatically disable AAudio whenever output format is switched away from PCM
    LaunchedEffect(isPcmOutput, currentConfig.aaudio) {
        if (!isPcmOutput && currentConfig.aaudio) {
            onToggleBooleanPref(AAUDIO_PREF_STRING, false)
        }
    }

    val audioConfigLabel = capabilities.audioConfigOptions
        .firstOrNull { it.second == currentConfig.audioConfig }
        ?.first

    val audioOutputLabel = capabilities.audioOutputOptions
        .firstOrNull { it.second == currentConfig.audioOutputMode.getPreferenceValue() }
        ?.first

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .selectableGroup(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "audio_config") {
            SettingsActionItem(
                title = stringResource(R.string.title_audio_config_list),
                summary = stringResource(R.string.summary_audio_config_list),
                currentValue = audioConfigLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "audio_config",
                        dialog = SettingsDialogRequest.AudioConfigPicker,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("audio_config")),
            )
        }

        item(key = "audio_output") {
            SettingsActionItem(
                title = stringResource(R.string.title_audio_output_mode),
                summary = stringResource(R.string.summary_audio_output_mode),
                currentValue = audioOutputLabel,
                showChevron = true,
                onClick = {
                    focusState.openDialogFrom(
                        key = "audio_output",
                        dialog = SettingsDialogRequest.AudioOutputPicker,
                        onOpenDialog = onOpenDialog,
                    )
                },
                modifier = Modifier.focusRequester(focusState.requesterFor("audio_output")),
            )
        }

        if (isPcmOutput) {
            item(key = "aaudio") {
                QuickSettingsToggleItem(
                    title = stringResource(R.string.aaudio_title),
                    summary = stringResource(
                        if (capabilities.isApiLevelSupported) R.string.aaudio_summary
                        else R.string.aaudio_summary29
                    ),
                    checked = currentConfig.aaudio,
                    onToggle = { newValue ->
                        if (newValue) {
                            focusState.openDialogFrom(
                                key = "aaudio",
                                dialog = SettingsDialogRequest.AaudioWarning,
                                onOpenDialog = onOpenDialog,
                            )
                        } else {
                            onToggleBooleanPref(AAUDIO_PREF_STRING, false)
                        }
                    },
                    modifier = Modifier.focusRequester(focusState.requesterFor("aaudio")),
                )
            }
        }

        item(key = "audio_fx") {
            QuickSettingsToggleItem(
                title = stringResource(R.string.title_checkbox_enable_audiofx),
                summary = stringResource(R.string.summary_checkbox_enable_audiofx),
                checked = currentConfig.enableAudioFx,
                onToggle = { newValue ->
                    onToggleBooleanPref(ENABLE_AUDIO_FX_PREF_STRING, newValue)
                },
            )
        }
    }
}
