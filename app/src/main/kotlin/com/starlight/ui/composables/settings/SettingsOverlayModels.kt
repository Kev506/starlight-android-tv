package com.starlight.ui.composables.settings

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.view.Display
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.hardware.display.DisplayManagerCompat
import androidx.core.view.DisplayCompat
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.tv.material3.ListItem
import androidx.tv.material3.ListItemDefaults
import androidx.tv.material3.Text
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.starlight.R
import com.starlight.binding.video.MediaCodecHelper
import com.starlight.games.GameDataBaseManager
import com.starlight.models.MainViewModel
import com.starlight.navigation.Screens
import com.starlight.preferences.DataStoreConfiguration
import com.starlight.preferences.PreferenceKeys
import com.starlight.ui.dialogs.AlertDialog
import com.starlight.ui.dialogs.ButtonListAlertDialog
import com.starlight.ui.dialogs.DeadZoneDialog
import com.starlight.ui.dialogs.DownloadDialog
import com.starlight.ui.dialogs.SeekBarDialog
import com.starlight.ui.helpers.UiHelper.setLocale
import com.starlight.utils.Constants.AAUDIO_PREF_STRING
import com.starlight.utils.Constants.ANALOG_SCROLLING_PREF_STRING
import com.starlight.utils.Constants.AUDIO_CONFIG_PREF_STRING
import com.starlight.utils.Constants.AUDIO_OUTPUT_MODE_PREF_STRING
import com.starlight.utils.Constants.BITRATE_PREF_STRING
import com.starlight.utils.Constants.DEADZONE_PREF_STRING
import com.starlight.utils.Constants.DEFAULT_LANGUAGE_STRING
import com.starlight.utils.Constants.FPS_PREF_STRING
import com.starlight.utils.Constants.FRAME_PACING_PREF_STRING
import com.starlight.utils.Constants.LANGUAGE_PREF_STRING
import com.starlight.utils.Constants.ML_DOWNLOADED
import com.starlight.utils.Constants.RESOLUTION_PREF_STRING
import com.starlight.utils.Constants.TROUBLESHOOTING_URL
import com.starlight.utils.Constants.VIDEO_FORMAT_PREF_STRING
import com.starlight.utils.LimeLog
import com.starlight.utils.Starlight.Companion.dataStore
import com.starlight.utils.normalizeLanguageCode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

sealed interface SettingsPage {
    data object Options : SettingsPage
    data object Categories : SettingsPage
    data class Category(val category: SettingsCategory) : SettingsPage

    val depth: Int
        get() = when (this) {
            Options -> 0
            Categories -> 1
            is Category -> 2
        }
}

enum class SettingsCategory(
    @param:StringRes val titleRes: Int,
    @param:StringRes val summaryRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    PRIVACY(
        titleRes = R.string.privacy,
        summaryRes = R.string.settings_cat_privacy_summary,
        iconRes = R.drawable.ic_lock
    ),
    BASIC(
        titleRes = R.string.category_basic_settings,
        summaryRes = R.string.settings_cat_basic_summary,
        iconRes = R.drawable.baseline_video_settings_24
    ),
    AUDIO(
        titleRes = R.string.category_audio_settings,
        summaryRes = R.string.settings_cat_audio_summary,
        iconRes = R.drawable.outline_edit_audio_24
    ),
    GAMEPAD(
        titleRes = R.string.category_gamepad_settings,
        summaryRes = R.string.settings_cat_gamepad_summary,
        iconRes = R.drawable.ic_baseline_videogame_asset_24
    ),
    INPUT(
        titleRes = R.string.category_input_settings,
        summaryRes = R.string.settings_cat_input_summary,
        iconRes = R.drawable.ic_baseline_sports_esports_24
    ),
    UI(
        titleRes = R.string.category_ui_settings,
        summaryRes = R.string.settings_cat_ui_summary,
        iconRes = R.drawable.outline_language_24
    ),
    ADVANCED(
        titleRes = R.string.category_advanced_settings,
        summaryRes = R.string.settings_cat_advanced_summary,
        iconRes = R.drawable.baseline_settings_24
    ),
}

sealed interface SettingsDialogRequest {
    data object ResolutionPicker : SettingsDialogRequest
    data object FpsPicker : SettingsDialogRequest
    data object BitrateSeekBar : SettingsDialogRequest
    data object FramePacingPicker : SettingsDialogRequest
    data object AudioConfigPicker : SettingsDialogRequest
    data object AudioOutputPicker : SettingsDialogRequest
    data object AaudioWarning : SettingsDialogRequest
    data object DeadZoneSeekBar : SettingsDialogRequest
    data object AnalogScrollingPicker : SettingsDialogRequest
    data object LanguagePicker : SettingsDialogRequest
    data object VideoFormatPicker : SettingsDialogRequest
    data class UnsupportedFpsWarning(val fpsValue: String) : SettingsDialogRequest
    data class ClearTranslationsWarning(val languageTag: String) : SettingsDialogRequest
}

data class SettingsCapabilities(
    val isApiLevelSupported: Boolean,
    val isFireOS: Boolean,
    val hasUsbHost: Boolean,
    val hasPip: Boolean,
    val isShield: Boolean,
    val maxSupportedResW: Int,
    val maxSupportedFps: Float,
    val supportedResolutions: List<Pair<String, String>>,
    val supportedFpsOptions: List<Pair<String, String>>,
    val framePacingOptions: List<Pair<String, String>>,
    val audioConfigOptions: List<Pair<String, String>>,
    val audioOutputOptions: List<Pair<String, String>>,
    val languageOptions: List<Pair<String, String>>,
    val videoFormatOptions: List<Pair<String, String>>,
    val analogOptions: List<Pair<String, String>>,
)

@Composable
fun rememberSettingsCapabilities(
    activity: AppCompatActivity,
    renderer: String,
    resolutionValue: String,
    unlockFpsValue: Boolean,
): SettingsCapabilities {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val isApiLevelSupported = remember { Build.VERSION.SDK_INT >= Build.VERSION_CODES.S_V2 }
    val isFireOS = remember {
        activity.packageManager.hasSystemFeature("com.amazon.software.fireos")
    }
    val hasUsbHost = remember {
        activity.packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
    }
    val hasPip = remember {
        activity.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }
    val isShield = remember {
        activity.packageManager.hasSystemFeature("com.nvidia.feature.shield")
    }

    val resolutionNames = stringArrayResource(R.array.resolution_names)
    val resolutionValuesArray = stringArrayResource(R.array.resolution_values)
    val fpsNames = stringArrayResource(R.array.fps_names)
    val fpsValues = stringArrayResource(R.array.fps_values)
    val framePacingNames = stringArrayResource(R.array.video_frame_pacing_names)
    val framePacingValues = stringArrayResource(R.array.video_frame_pacing_values)
    val audioNames = stringArrayResource(R.array.audio_config_names)
    val audioValues = stringArrayResource(R.array.audio_config_values)
    val languageNames = stringArrayResource(R.array.language_names)
    val languageValues = stringArrayResource(R.array.language_values)
    val videoFormatNames = stringArrayResource(R.array.video_format_names)
    val videoFormatValues = stringArrayResource(R.array.video_format_values)
    val analogNames = stringArrayResource(R.array.analog_scrolling_names)
    val analogValues = stringArrayResource(R.array.analog_scrolling_values)
    val audioOutputNames = stringArrayResource(R.array.audio_output_mode_names)
    val audioOutputValues = stringArrayResource(R.array.audio_output_mode_values)

    var maxSupportedResW by remember { mutableIntStateOf(1920) }
    var maxSupportedFps by remember { mutableFloatStateOf(60f) }
    var isDetectionFinished by remember { mutableStateOf(false) }

    LaunchedEffect(renderer) {
        val displayManager = DisplayManagerCompat.getInstance(activity.applicationContext)
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY)

        var detectedMaxFps = display?.let {
            DisplayCompat.getMode(activity, it).toMode()?.refreshRate
        } ?: 60f
        var detectedMaxResW = 1920

        if (display != null) {
            for (candidate in DisplayCompat.getSupportedModes(activity.applicationContext, display)) {
                val width = candidate.physicalWidth.coerceAtLeast(candidate.physicalHeight)
                val height = candidate.physicalWidth.coerceAtMost(candidate.physicalHeight)

                if (width >= 3840 || height >= 2160) {
                    detectedMaxResW = detectedMaxResW.coerceAtLeast(3840)
                } else if (width >= 2560 || height >= 1440) {
                    detectedMaxResW = detectedMaxResW.coerceAtLeast(2560)
                } else if (width >= 1920 || height >= 1080) {
                    detectedMaxResW = detectedMaxResW.coerceAtLeast(1920)
                }

                val refreshRate = candidate.toMode()?.refreshRate ?: 0f
                if (refreshRate > detectedMaxFps) {
                    detectedMaxFps = refreshRate
                }
            }
        }

        MediaCodecHelper.initialize(activity.applicationContext, renderer)
        val avcDecoder = MediaCodecHelper.findProbableSafeDecoder("video/avc", -1)
        val hevcDecoder = MediaCodecHelper.findProbableSafeDecoder("video/hevc", -1)

        fun updateResWFromDecoder(decoder: android.media.MediaCodecInfo?, mime: String) {
            decoder?.let {
                val caps = it.getCapabilitiesForType(mime).videoCapabilities
                if (caps?.supportedWidths?.contains(1280) == true) {
                    if (caps.supportedWidths.contains(3840)) {
                        detectedMaxResW = detectedMaxResW.coerceAtLeast(3840)
                    } else if (caps.supportedWidths.contains(1920)) {
                        detectedMaxResW = detectedMaxResW.coerceAtLeast(1920)
                    }
                }
            }
        }

        updateResWFromDecoder(avcDecoder, "video/avc")
        updateResWFromDecoder(hevcDecoder, "video/hevc")

        maxSupportedResW = detectedMaxResW
        maxSupportedFps = detectedMaxFps
        isDetectionFinished = true

        LimeLog.info("Maximum resolution slot: $maxSupportedResW, Max FPS: $maxSupportedFps")
    }

    val supportedResolutions = remember(maxSupportedResW, resolutionNames, resolutionValuesArray) {
        resolutionNames.zip(resolutionValuesArray).filter { pair ->
            val resWidth = pair.second.split("x").firstOrNull()?.toIntOrNull() ?: 0
            resWidth <= maxSupportedResW
        }
    }

    val supportedFpsOptions = remember(maxSupportedFps, unlockFpsValue, fpsNames, fpsValues) {
        fpsNames.zip(fpsValues).filter { pair ->
            if (unlockFpsValue) true
            else {
                val fps = pair.second.toFloatOrNull() ?: 0f
                fps <= (maxSupportedFps + 2f)
            }
        }
    }

    LaunchedEffect(supportedResolutions, isDetectionFinished) {
        if (isDetectionFinished &&
            supportedResolutions.isNotEmpty() &&
            supportedResolutions.none { it.second == resolutionValue }
        ) {
            coroutineScope.launch(Dispatchers.IO) {
                context.dataStore.edit { preferences ->
                    preferences[stringPreferencesKey(RESOLUTION_PREF_STRING)] =
                        supportedResolutions.first().second
                }
            }
        }
    }

    return remember(
        isApiLevelSupported,
        isFireOS,
        hasUsbHost,
        hasPip,
        isShield,
        maxSupportedResW,
        maxSupportedFps,
        supportedResolutions,
        supportedFpsOptions,
        framePacingNames,
        framePacingValues,
        audioNames,
        audioValues,
        audioOutputNames,
        audioOutputValues,
        languageNames,
        languageValues,
        videoFormatNames,
        videoFormatValues,
        analogNames,
        analogValues,
    ) {
        SettingsCapabilities(
            isApiLevelSupported = isApiLevelSupported,
            isFireOS = isFireOS,
            hasUsbHost = hasUsbHost,
            hasPip = hasPip,
            isShield = isShield,
            maxSupportedResW = maxSupportedResW,
            maxSupportedFps = maxSupportedFps,
            supportedResolutions = supportedResolutions,
            supportedFpsOptions = supportedFpsOptions,
            framePacingOptions = framePacingNames.zip(framePacingValues),
            audioConfigOptions = audioNames.zip(audioValues),
            audioOutputOptions = audioOutputNames.zip(audioOutputValues),
            languageOptions = languageNames.zip(languageValues),
            videoFormatOptions = videoFormatNames.zip(videoFormatValues),
            analogOptions = analogNames.zip(analogValues),
        )
    }
}

@Composable
fun SettingsActionItem(
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    currentValue: String? = null,
    showChevron: Boolean = false,
    leadingContent: (@Composable BoxScope.() -> Unit)? = null,
) {
    ListItem(
        modifier = modifier,
        leadingContent = leadingContent,
        overlineContent = {
            Text(
                text = title,
                color = Color(0xFFCAEFF4),
                fontSize = 14.sp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        },
        headlineContent = {
            Text(
                text = summary,
                color = White,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            )
        },
        supportingContent = currentValue?.let { value ->
            {
                Text(
                    text = stringResource(R.string.current_value, value),
                    color = Color(0xFFC0DFF8),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        },
        trailingContent = if (showChevron) {
            {
                Text(
                    text = "›",
                    color = Color(0xFF25B9EF),
                    fontSize = 20.sp,
                )
            }
        } else {
            null
        },
        onClick = onClick,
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

@Composable
fun SettingsDialogsHost(
    activeDialog: SettingsDialogRequest?,
    currentConfig: DataStoreConfiguration,
    capabilities: SettingsCapabilities,
    viewModel: MainViewModel,
    activity: AppCompatActivity,
    onUpdateDialog: (SettingsDialogRequest?) -> Unit,
    onCloseOverlay: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val coroutineScope = rememberCoroutineScope()
    val navController by viewModel.navController.observeAsState()
    val showLoader by viewModel.showLoaderState.observeAsState(false)
    var downloadLanguage by remember { mutableStateOf("") }
    var downloadTitle by remember { mutableStateOf("") }
    var downloadMessage by remember { mutableStateOf("") }

    fun saveStringPref(key: String, value: String) {
        coroutineScope.launch(Dispatchers.IO) {
            context.dataStore.edit { preferences ->
                preferences[stringPreferencesKey(key)] = value
            }
        }
    }

    if (showLoader) {
        DownloadDialog(
            onDismissRequest = { /* Dialog will close when done */ },
            title = downloadTitle,
            message = downloadMessage,
            icon = R.drawable.baseline_download_24_small,
            language = downloadLanguage,
            viewModel = viewModel,
        )
    }

    when (activeDialog) {
        null -> Unit

        SettingsDialogRequest.ResolutionPicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    saveStringPref(RESOLUTION_PREF_STRING, selected)
                    onUpdateDialog(null)
                    resetBitrateToDefault(
                        context = context,
                        coroutineScope = coroutineScope,
                        resolutionValue = selected,
                        fpsValue = currentConfig.fps.toString(),
                    )
                },
                dialogTitle = resources.getString(R.string.title_resolution_list),
                icon = R.drawable.baseline_video_settings_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.supportedResolutions.map { it.first },
                entryValues = capabilities.supportedResolutions.map { it.second },
                initialSelection = currentConfig.resolution,
            )
        }

        SettingsDialogRequest.FpsPicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    val fpsFloat = selected.toFloatOrNull() ?: 0f
                    val isNativeSupported = fpsFloat <= (capabilities.maxSupportedFps + 2f)
                    if (currentConfig.unlockFps && !isNativeSupported) {
                        onUpdateDialog(SettingsDialogRequest.UnsupportedFpsWarning(selected))
                    } else {
                        saveStringPref(FPS_PREF_STRING, selected)
                        onUpdateDialog(null)
                        resetBitrateToDefault(
                            context = context,
                            coroutineScope = coroutineScope,
                            resolutionValue = currentConfig.resolution,
                            fpsValue = selected,
                        )
                    }
                },
                dialogTitle = resources.getString(R.string.title_fps_list),
                icon = R.drawable.baseline_video_settings_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.supportedFpsOptions.map { it.first },
                entryValues = capabilities.supportedFpsOptions.map { it.second },
                initialSelection = currentConfig.fps.toString(),
            )
        }

        is SettingsDialogRequest.UnsupportedFpsWarning -> {
            AlertDialog(
                onDismissRequest = {
                    viewModel.setIsMenuRequired(false)
                    viewModel.setUrl(TROUBLESHOOTING_URL)
                    navController?.navigate(Screens.HelpScreen.route) {
                        launchSingleTop = true
                    }
                    onUpdateDialog(null)
                    onCloseOverlay()
                },
                onConfirmation = {
                    saveStringPref(FPS_PREF_STRING, activeDialog.fpsValue)
                    onUpdateDialog(null)
                    resetBitrateToDefault(
                        context = context,
                        coroutineScope = coroutineScope,
                        resolutionValue = currentConfig.resolution,
                        fpsValue = activeDialog.fpsValue,
                    )
                },
                dialogTitle = resources.getString(R.string.title_native_fps_dialog),
                dialogText = resources.getString(R.string.text_native_res_dialog),
                icon = R.drawable.baseline_warning_amber_24,
                confirm = resources.getString(R.string.confirm),
                dismiss = resources.getString(R.string.help),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                onNeutralRequest = {},
                dismissOnBackPress = true,
                viewModel = viewModel,
            )
        }

        SettingsDialogRequest.BitrateSeekBar -> {
            SeekBarDialog(
                onDismiss = { onUpdateDialog(null) },
                onConfirm = { bitrate ->
                    coroutineScope.launch(Dispatchers.IO) {
                        context.dataStore.edit { preferences ->
                            preferences[intPreferencesKey(BITRATE_PREF_STRING)] = bitrate
                        }
                    }
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.title_seekbar_bitrate),
                icon = R.drawable.baseline_video_settings_24,
                confirm = resources.getString(R.string.confirm),
                dismiss = resources.getString(R.string.cancel),
                currentPrefValue = currentConfig.bitrate,
            )
        }

        SettingsDialogRequest.FramePacingPicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    saveStringPref(FRAME_PACING_PREF_STRING, selected)
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.title_frame_pacing),
                icon = R.drawable.baseline_video_settings_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.framePacingOptions.map { it.first },
                entryValues = capabilities.framePacingOptions.map { it.second },
                initialSelection = currentConfig.framePacingString,
            )
        }

        SettingsDialogRequest.AudioConfigPicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    saveStringPref(AUDIO_CONFIG_PREF_STRING, selected)
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.title_audio_config_list),
                icon = R.drawable.outline_edit_audio_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.audioConfigOptions.map { it.first },
                entryValues = capabilities.audioConfigOptions.map { it.second },
                initialSelection = currentConfig.audioConfig,
            )
        }

        SettingsDialogRequest.AudioOutputPicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    saveStringPref(AUDIO_OUTPUT_MODE_PREF_STRING, selected)
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.title_audio_output_mode),
                icon = R.drawable.outline_edit_audio_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.audioOutputOptions.map { it.first },
                entryValues = capabilities.audioOutputOptions.map { it.second },
                initialSelection = currentConfig.audioOutputMode.getPreferenceValue(),
            )
        }

        SettingsDialogRequest.AaudioWarning -> {
            AlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onConfirmation = {
                    coroutineScope.launch(Dispatchers.IO) {
                        context.dataStore.edit { preferences ->
                            preferences[booleanPreferencesKey(AAUDIO_PREF_STRING)] =
                                !currentConfig.aaudio
                        }
                    }
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.enable_aaudio),
                dialogText = resources.getString(R.string.aaudio),
                icon = R.drawable.baseline_warning_amber_24,
                confirm = resources.getString(R.string.yes),
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                onNeutralRequest = {},
                dismissOnBackPress = true,
                viewModel = viewModel,
            )
        }

        SettingsDialogRequest.DeadZoneSeekBar -> {
            DeadZoneDialog(
                onDismiss = { onUpdateDialog(null) },
                onConfirm = { deadzone ->
                    coroutineScope.launch(Dispatchers.IO) {
                        context.dataStore.edit { preferences ->
                            preferences[intPreferencesKey(DEADZONE_PREF_STRING)] = deadzone
                        }
                    }
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.title_seekbar_deadzone),
                icon = R.drawable.ic_baseline_videogame_asset_24,
                confirm = resources.getString(R.string.confirm),
                dismiss = resources.getString(R.string.cancel),
                currentPrefValue = currentConfig.deadzonePercentage,
            )
        }

        SettingsDialogRequest.AnalogScrollingPicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    saveStringPref(ANALOG_SCROLLING_PREF_STRING, selected)
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.title_analog_scrolling),
                icon = R.drawable.ic_baseline_videogame_asset_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.analogOptions.map { it.first },
                entryValues = capabilities.analogOptions.map { it.second },
                initialSelection = currentConfig.analogScrolling,
            )
        }

        SettingsDialogRequest.LanguagePicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    val dbHandler = GameDataBaseManager.getInstance(context)
                    if (dbHandler?.getColumnEntries() == true) {
                        onUpdateDialog(SettingsDialogRequest.ClearTranslationsWarning(selected))
                    } else if (selected != "default" && selected != "en") {
                        saveStringPref(LANGUAGE_PREF_STRING, selected)
                        setLocale(context = context, localeTag = selected)
                        downloadLanguage = selected
                        downloadTitle = resources.getString(R.string.download_translations_model)
                        downloadMessage =
                            resources.getString(R.string.download_locale_language_model_to_translate_game_data)
                        viewModel.setLoaderValue(true)
                        onUpdateDialog(null)
                    } else {
                        saveStringPref(
                            LANGUAGE_PREF_STRING,
                            if (selected == "default") DEFAULT_LANGUAGE_STRING else selected,
                        )
                        setLocale(context = context, localeTag = selected)
                        onUpdateDialog(null)
                    }
                },
                dialogTitle = resources.getString(R.string.title_language_list),
                icon = R.drawable.outline_language_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.languageOptions.map { it.first },
                entryValues = capabilities.languageOptions.map { it.second },
                initialSelection = currentConfig.language,
            )
        }

        is SettingsDialogRequest.ClearTranslationsWarning -> {
            val oldLanguage = currentConfig.language
            AlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onConfirmation = {
                    val chosenLanguage = activeDialog.languageTag
                    setLocale(context = context, localeTag = chosenLanguage)

                    coroutineScope.launch(Dispatchers.IO) {
                        context.dataStore.edit { preferences ->
                            preferences[stringPreferencesKey(LANGUAGE_PREF_STRING)] =
                                if (chosenLanguage == "default") DEFAULT_LANGUAGE_STRING else chosenLanguage
                        }

                        val modelManager = RemoteModelManager.getInstance()
                        val oldLanguageTarget = normalizeLanguageCode(oldLanguage)
                        val selectedLanguageTarget = normalizeLanguageCode(chosenLanguage)
                        if (oldLanguageTarget != selectedLanguageTarget) {
                            val oldRemoteModel =
                                TranslateRemoteModel.Builder(oldLanguageTarget).build()
                            try {
                                modelManager.deleteDownloadedModel(oldRemoteModel).await()
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(
                                        context,
                                        activity.getString(R.string.old_translation),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                LimeLog.warning("Failed to delete old translation model: ${e.message}")
                            }
                        }

                        context.dataStore.edit { preferences ->
                            preferences[booleanPreferencesKey(ML_DOWNLOADED)] = false
                        }

                        GameDataBaseManager.getInstance(context)?.clearAllTranslatedText()

                        if (chosenLanguage != "default" && chosenLanguage != "en") {
                            withContext(Dispatchers.Main) {
                                downloadLanguage = chosenLanguage
                                downloadTitle =
                                    resources.getString(R.string.download_translations_model)
                                downloadMessage =
                                    resources.getString(R.string.download_locale_language_model_to_translate_game_data)
                                viewModel.setLoaderValue(true)
                            }
                        }
                    }
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.clear_translations_title),
                dialogText = resources.getString(R.string.clear_translations),
                icon = R.drawable.baseline_warning_amber_24,
                confirm = resources.getString(R.string.confirm),
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                onNeutralRequest = {},
                dismissOnBackPress = true,
                viewModel = viewModel,
            )
        }

        SettingsDialogRequest.VideoFormatPicker -> {
            ButtonListAlertDialog(
                onDismissRequest = { onUpdateDialog(null) },
                onClick = { selected ->
                    saveStringPref(VIDEO_FORMAT_PREF_STRING, selected)
                    onUpdateDialog(null)
                },
                dialogTitle = resources.getString(R.string.title_video_format),
                icon = R.drawable.baseline_video_settings_24,
                confirm = "",
                dismiss = resources.getString(R.string.cancel),
                neutral = "",
                isNeutralRequired = false,
                isCancelRequired = true,
                isPositiveRequired = false,
                onNeutralRequest = {},
                entryNames = capabilities.videoFormatOptions.map { it.first },
                entryValues = capabilities.videoFormatOptions.map { it.second },
                initialSelection = currentConfig.videoFormatConfig,
            )
        }
    }
}

private fun resetBitrateToDefault(
    context: Context,
    coroutineScope: CoroutineScope,
    resolutionValue: String,
    fpsValue: String,
) {
    coroutineScope.launch(Dispatchers.IO) {
        context.dataStore.edit { preferences ->
            preferences[intPreferencesKey(name = BITRATE_PREF_STRING)] =
                PreferenceKeys.calculateBitrate(
                    resString = resolutionValue,
                    fpsString = fpsValue,
                    context = context,
                )
        }
    }
}
