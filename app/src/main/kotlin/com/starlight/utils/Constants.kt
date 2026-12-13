package com.starlight.utils

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.LocaleList
import android.view.KeyEvent
import com.google.mlkit.nl.translate.TranslateLanguage
import com.starlight.utils.Starlight.Companion.instance
import kotlinx.coroutines.Job

/**
 * Created by Kevin Andrews on 26/11/2025.
 */
object Constants {

    const val SETUP_GUIDE_URL =
        "https://tiki.starlight-stream.com/tiki-index.php?page=Setup+Guide"
    const val TROUBLESHOOTING_URL =
        "https://tiki.starlight-stream.com/tiki-index.php?page=Troubleshooting"
    const val GAME_STREAM_EOL_FAQ_URL =
        "https://tiki.starlight-stream.com/tiki-read_article.php?articleId=2"
    const val IGDB_URL = "https://www.igdb.com/"
    const val IGDB_API_BASEURL = "https://api.igdb.com/v4/"
    const val TWITCH_AUTH_BASEURL = "https://id.twitch.tv/"
    const val BASE_COVER_URL = "https://images.igdb.com/igdb/image/upload/t_cover_big/"
    const val BASE_IMAGE_URL = "https://images.igdb.com/igdb/image/upload/t_1080p/"
    const val HQ_THUMBNAIL_URL = "https://img.youtube.com/vi/"
    const val PRIVACY_URL = "https://starlight-stream.com/Privacy-tv/"
    const val CONNECTION_TEST_SERVER = "android.con_test.starlight-stream.com"

    const val APPLICATION_ID = "com.starlight"
    const val STARLIGHT_PREF_NAME = "starlight_settings"

    var LAST_KEY_DOWN_TIME = 100L
    const val VIDEO_SELECTED_POSITION = "video_position"
    const val KEY_SELECTED_POSITION = "selected_position"
    const val KEY_FAV_SELECTED_POSITION = "favs_selected_position"

    const val START_OR_RESUME_ID = 1
    const val QUIT_ID = 2
    const val START_WITH_QUIT = 4
    const val HIDE_APP_ID = 7
    const val ADD_FAVORITE_ID = 8
    const val FULL_APP_LIST_ID = 9
    const val VIEW_DETAILS_ID = 5

    const val PAIR_ID = 2
    const val WOL_ID = 4
    const val DELETE_ID = 5
    const val VIEW_COMPUTER_DETAILS_ID = 8
    const val TEST_NETWORK_ID = 10
    const val GAMESTREAM_EOL_ID = 11

    const val ACTION_DOWN = KeyEvent.ACTION_DOWN
    const val ACTION_UP = KeyEvent.ACTION_UP

    @Suppress("DEPRECATION")
    const val ACTION_MULTIPLE = KeyEvent.ACTION_MULTIPLE

    const val CR_STABLE_FRAMES_TO_RESET = 60
    const val REFERENCE_HORIZ_RES = 1280
    const val REFERENCE_VERT_RES = 720
    const val STYLUS_DOWN_DEAD_ZONE_DELAY = 100
    const val STYLUS_DOWN_DEAD_ZONE_RADIUS = 20
    const val STYLUS_UP_DEAD_ZONE_DELAY = 150
    const val STYLUS_UP_DEAD_ZONE_RADIUS = 50
    const val THREE_FINGER_TAP_THRESHOLD = 300
    const val SAMSUNG_DEX_MOUSE_SOURCE = 12290

    const val HEADER_PREF = "headerWritten"
    const val DEFAULT_HEADER_PREF = false
    const val ACCESS_TOKEN_KEY = "access_token"
    const val EXPIRATION_TIME_KEY = "expiration_timestamp"
    const val GLES_PREF_STRING = "system_gles_version"
    const val VIDEO_SR_STRING = "checkbox_video_sr"
    const val DEFAULT_VIDEO_SR = false
    const val AAUDIO_PREF_STRING = "checkbox_aaudio"
    const val DEFAULT_AAUDIO = false
    const val DEFAULT_CAPTIONS_STRING = "checkbox_captions"
    const val DEFAULT_CAPTIONS = false
    const val PREF_KEY_LAST_NOTIFIED_CRASH_COUNT = "LastNotifiedCrashCount"
    const val DEFAULT_DATABASE_ENABLED = false
    const val RENDERER_PREF = "Renderer"
    const val DEFAULT_RENDERER_PREF = ""
    const val FINGERPRINT_PREF = "Fingerprint"
    const val DEFAULT_FINGERPRINT_PREF = ""
    const val DATABASE_PREF = "database"
    const val FAVORITES_DEFAULT_PREF = ""
    const val SUN_FAVORITES_DEFAULT_PREF = ""
    const val FAVORITES_PREF = "favorites"
    const val SUN_FAVORITES_PREF = "sun_favorites"
    const val STRETCH_PREF_STRING = "checkbox_stretch_video"
    const val DISABLE_TOASTS_PREF_STRING = "checkbox_disable_warnings"
    const val HOST_AUDIO_PREF_STRING = "checkbox_host_audio"
    const val DEADZONE_PREF_STRING = "seekbar_deadzone"
    const val OSC_OPACITY_PREF_STRING = "seekbar_osc_opacity"
    const val MULTI_CONTROLLER_PREF_STRING = "checkbox_multi_controller"
    const val USB_DRIVER_PREF_SRING = "checkbox_usb_driver"
    const val ONSCREEN_CONTROLLER_PREF_STRING = "checkbox_show_onscreen_controls"
    const val ONLY_L3_R3_PREF_STRING = "checkbox_only_show_L3R3"
    const val ENABLE_HDR_PREF_STRING = "hdr_switch"
    const val DEFAULT_ENABLE_HDR = false
    const val ENABLE_PIP_PREF_STRING = "checkbox_enable_pip"
    const val ENABLE_PERF_OVERLAY_STRING = "checkbox_enable_perf_overlay"
    const val BIND_ALL_USB_STRING = "checkbox_usb_bind_all"
    const val MOUSE_EMULATION_STRING = "checkbox_mouse_emulation"
    const val MOUSE_NAV_BUTTONS_STRING = "checkbox_mouse_nav_buttons"
    const val REMAP_DPAD_CENTER_TO_SPACE_PREF_STRING = "checkbox_remap_dpad_center_to_space"
    const val VIBRATE_OSC_PREF_STRING = "checkbox_vibrate_osc"
    const val VIBRATE_FALLBACK_PREF_STRING = "checkbox_vibrate_fallback"
    const val FLIP_FACE_BUTTONS_PREF_STRING = "checkbox_flip_face_buttons"
    const val TOUCHSCREEN_TRACKPAD_PREF_STRING = "checkbox_touchscreen_trackpad"
    const val LATENCY_TOAST_PREF_STRING = "checkbox_enable_post_stream_toast"
    const val ABSOLUTE_MOUSE_MODE_PREF_STRING = "checkbox_absolute_mouse_mode"
    const val ENABLE_AUDIO_FX_PREF_STRING = "checkbox_enable_audiofx"
    const val REDUCE_REFRESH_RATE_PREF_STRING = "checkbox_reduce_refresh_rate"
    const val FULL_RANGE_PREF_STRING = "checkbox_full_range"
    const val GAMEPAD_TOUCHPAD_AS_MOUSE_PREF_STRING =
        "checkbox_gamepad_touchpad_as_mouse"
    const val GAMEPAD_MOTION_SENSORS_PREF_STRING = "checkbox_gamepad_motion_sensors"
    const val GAMEPAD_MOTION_FALLBACK_PREF_STRING = "checkbox_gamepad_motion_fallback"
    const val DEFAULT_VIDEO_FORMAT = "auto"
    const val DEFAULT_ANALOG_STICK_FOR_SCROLLING = "right"
    const val DEFAULT_FRAME_PACING = "latency"
    const val VIBRATE_FALLBACK_STRENGTH_PREF_STRING =
        "seekbar_vibrate_fallback_strength"
    const val VIDEO_FORMAT_PREF_STRING = "video_format"
    const val ANALOG_SCROLLING_PREF_STRING = "analog_scrolling"
    const val FRAME_PACING_PREF_STRING = "frame_pacing"
    const val AUDIO_CONFIG_PREF_STRING = "list_audio_config"
    const val RESOLUTION_PREF_STRING = "list_resolution"
    const val FPS_PREF_STRING = "list_fps"
    const val BITRATE_PREF_STRING = "seekbar_bitrate_kbps"
    const val LANGUAGE_PREF_STRING = "list_languages"
    const val UNLOCK_FPS_STRING = "checkbox_unlock_fps"
    const val STATS_PREF_STRING = "checkbox_enable_stats"
    const val AUDIO_OUTPUT_MODE_PREF_STRING = "list_audio_output_mode"
    const val DEFAULT_AUDIO_MODE = "pcm"
    const val DEFAULT_RESOLUTION = "1920x1080"
    const val STANDARD_RESOLUTION = "1280x720"
    const val DEFAULT_FPS = "60"
    const val ML_DOWNLOADED = "mldownloaded"

    val DEFAULT_LANGUAGE = LocaleList.getDefault().toLanguageTags()
    const val DEFAULT_LANGUAGE_STRING = "default"

    const val DEFAULT_ML_DOWNLOADED = false
    const val DEFAULT_STRETCH = false
    const val DEFAULT_DISABLE_TOASTS = false
    const val DEFAULT_HOST_AUDIO = false
    const val DEFAULT_MULTI_CONTROLLER = true
    const val DEFAULT_USB_DRIVER = true
    const val ONSCREEN_CONTROLLER_DEFAULT = false
    const val ONLY_L3_R3_DEFAULT = false
    const val DEFAULT_ENABLE_PIP = false
    const val DEFAULT_ENABLE_PERF_OVERLAY = false
    const val DEFAULT_BIND_ALL_USB = false
    const val DEFAULT_MOUSE_EMULATION = false
    const val DEFAULT_MOUSE_NAV_BUTTONS = false
    const val DEFAULT_REMAP_DPAD_CENTER_TO_SPACE = false
    const val DEFAULT_UNLOCK_FPS = false
    const val STATS_ENABLED = false
    const val DEFAULT_VIBRATE_OSC = true
    const val DEFAULT_VIBRATE_FALLBACK = false
    const val DEFAULT_FLIP_FACE_BUTTONS = false
    const val DEFAULT_TOUCHSCREEN_TRACKPAD = true
    const val DEFAULT_LATENCY_TOAST = false
    const val DEFAULT_ABSOLUTE_MOUSE_MODE = false
    const val DEFAULT_ENABLE_AUDIO_FX = false
    const val DEFAULT_REDUCE_REFRESH_RATE = false
    const val DEFAULT_FULL_RANGE = false
    const val DEFAULT_GAMEPAD_TOUCHPAD_AS_MOUSE = false
    const val DEFAULT_GAMEPAD_MOTION_SENSORS = true
    const val DEFAULT_GAMEPAD_MOTION_FALLBACK = false

    const val DEFAULT_AUDIO_CONFIG = "2" // Stereo
    const val DEFAULT_VIBRATE_FALLBACK_STRENGTH = 100
    const val DEFAULT_DEADZONE = 7
    const val DEFAULT_OPACITY = 90

    const val SQUARISH_SCREEN_ASPECT_RATIO_THRESHOLD = 1.3f
    const val FRAME_PACING_MIN_LATENCY = 0
    const val FRAME_PACING_BALANCED = 1
    const val FRAME_PACING_CAP_FPS = 2
    const val FRAME_PACING_MAX_SMOOTHNESS = 3

    const val NVIDIA_MANUFACTURER = "NVIDIA"
    const val BROKEN_HDR_FIRMWARE_FINGERPRINT = "PPR1.180610.011/4079208_2235.1395"

    const val PREF_KEY_CRASH_COUNT = "CrashCount"
    const val INVALID_APP_ID = 0

    const val VIDEO_FORMAT_H264 = 0x0001
    const val VIDEO_FORMAT_H265 = 0x0100
    const val VIDEO_FORMAT_H265_MAIN10 = 0x0200
    const val VIDEO_FORMAT_AV1_MAIN8 = 0x1000
    const val VIDEO_FORMAT_AV1_MAIN10 = 0x2000
    const val VIDEO_FORMAT_MASK_H264 = 0x000F
    const val VIDEO_FORMAT_MASK_H265 = 0x0F00
    const val VIDEO_FORMAT_MASK_AV1 = 0xF000
    const val VIDEO_FORMAT_MASK_10BIT = 0x2200
    const val BUFFER_TYPE_SPS = 1
    const val BUFFER_TYPE_PPS = 2
    const val BUFFER_TYPE_VPS = 3
    const val FRAME_TYPE_IDR = 1
    const val COLORSPACE_REC_709 = 1
    const val COLORSPACE_REC_2020 = 2
    const val COLOR_RANGE_LIMITED = 0
    const val COLOR_RANGE_FULL = 1
    const val CAPABILITY_DIRECT_SUBMIT = 1
    const val CAPABILITY_REFERENCE_FRAME_INVALIDATION_AVC = 2
    const val CAPABILITY_REFERENCE_FRAME_INVALIDATION_HEVC = 4
    const val CAPABILITY_REFERENCE_FRAME_INVALIDATION_AV1 = 0x40
    const val DR_OK = 0
    const val DR_NEED_IDR = -1
    const val CONN_STATUS_OKAY = 0
    const val CONN_STATUS_POOR = 1
    const val ML_ERROR_GRACEFUL_TERMINATION = 0
    const val ML_ERROR_NO_VIDEO_TRAFFIC = -100
    const val ML_ERROR_NO_VIDEO_FRAME = -101
    const val ML_ERROR_UNEXPECTED_EARLY_TERMINATION = -102
    const val ML_ERROR_PROTECTED_CONTENT = -103
    const val ML_ERROR_FRAME_CONVERSION = -104
    const val ML_PORT_FLAG_ALL = -0x1
    const val ML_PORT_FLAG_TCP_47984 = 0x0001
    const val ML_PORT_FLAG_TCP_47989 = 0x0002
    const val ML_TEST_RESULT_INCONCLUSIVE = -0x1
    const val SS_KBE_FLAG_NON_NORMALIZED: Byte = 0x01
    const val LI_ERR_UNSUPPORTED = -5501
    const val LI_TOUCH_EVENT_HOVER: Byte = 0x00
    const val LI_TOUCH_EVENT_UNKNOWN: Byte = -1
    const val LI_TOUCH_EVENT_DOWN: Byte = 0x01
    const val LI_TOUCH_EVENT_UP: Byte = 0x02
    const val LI_TOUCH_EVENT_MOVE: Byte = 0x03
    const val LI_TOUCH_EVENT_CANCEL: Byte = 0x04
    const val LI_TOUCH_EVENT_BUTTON_ONLY: Byte = 0x05
    const val LI_TOUCH_EVENT_HOVER_LEAVE: Byte = 0x06
    const val LI_TOUCH_EVENT_CANCEL_ALL: Byte = 0x07
    const val LI_TOOL_TYPE_UNKNOWN: Byte = 0x00
    const val LI_TOOL_TYPE_PEN: Byte = 0x01
    const val LI_TOOL_TYPE_ERASER: Byte = 0x02
    const val LI_PEN_BUTTON_PRIMARY: Byte = 0x01
    const val LI_PEN_BUTTON_SECONDARY: Byte = 0x02
    const val LI_TILT_UNKNOWN = 0xFF.toByte()
    const val LI_ROT_UNKNOWN = 0xFFFF.toShort()
    const val LI_CTYPE_UNKNOWN: Byte = 0x00
    const val LI_CTYPE_XBOX: Byte = 0x01
    const val LI_CTYPE_PS: Byte = 0x02
    const val LI_CTYPE_NINTENDO: Byte = 0x03
    const val LI_CCAP_ANALOG_TRIGGERS: Short = 0x01
    const val LI_CCAP_RUMBLE: Short = 0x02
    const val LI_CCAP_TRIGGER_RUMBLE: Short = 0x04
    const val LI_CCAP_TOUCHPAD: Short = 0x08
    const val LI_CCAP_ACCEL: Short = 0x10
    const val LI_CCAP_GYRO: Short = 0x20
    const val LI_CCAP_BATTERY_STATE: Short = 0x40
    const val LI_CCAP_RGB_LED: Short = 0x80
    const val LI_MOTION_TYPE_ACCEL: Byte = 0x01
    const val LI_MOTION_TYPE_GYRO: Byte = 0x02
    const val LI_BATTERY_STATE_UNKNOWN: Byte = 0x00
    const val LI_BATTERY_STATE_DISCHARGING: Byte = 0x02
    const val LI_BATTERY_STATE_CHARGING: Byte = 0x03
    const val LI_BATTERY_STATE_NOT_CHARGING: Byte = 0x04 // Connected to power but not charging
    const val LI_BATTERY_STATE_FULL: Byte = 0x05
    const val LI_BATTERY_PERCENTAGE_UNKNOWN = 0xFF.toByte()
    const val MAXIMUM_BUMPER_UP_DELAY_MS = 100
    const val START_DOWN_TIME_MOUSE_MODE_MS = 750
    const val EMULATING_SPECIAL = 0x1
    const val EMULATING_SELECT = 0x2
    const val EMULATING_TOUCHPAD = 0x4
    const val MAX_GAMEPADS: Short = 16 // Limited by bits in activeGamepadMask
    const val BATTERY_RECHECK_INTERVAL_MS = 120 * 1000
    const val MAX_STICK_VALUE = 0x7FFE
    const val MAX_TRIGGER_VALUE = 0xFF
    const val HAT_THRESHOLD = 0.5f
    const val BASE_SPEED = 4.0

    // kEYBOARD PACKETS
    const val KEY_DOWN: Byte = 0x03
    const val KEY_UP: Byte = 0x04
    const val MODIFIER_SHIFT: Byte = 0x01
    const val MODIFIER_CTRL: Byte = 0x02
    const val MODIFIER_ALT: Byte = 0x04
    const val MODIFIER_META: Byte = 0x08

    // MOUSE PACKETS
    const val PRESS: Byte = 0x07
    const val RELEASE: Byte = 0x08
    const val BUTTON_LEFT: Byte = 0x01
    const val BUTTON_MIDDLE: Byte = 0x02
    const val BUTTON_RIGHT: Byte = 0x03
    const val BUTTON_X1: Byte = 0x04
    const val BUTTON_X2: Byte = 0x05

    // CONTROLLER BUTTONS
    const val A = 0x1000
    const val B = 0x2000
    const val X = 0x4000
    const val Y = 0x8000

    // D-Pad
    const val UP = 0x0001
    const val DOWN = 0x0002
    const val LEFT = 0x0004
    const val RIGHT = 0x0008

    // Shoulder buttons
    const val LB = 0x0100
    const val RB = 0x0200

    // System Buttons
    const val PLAY = 0x0010
    const val BACK = 0x0020

    // Analog Stick Clicks
    const val LS_CLICK = 0x0040
    const val RS_CLICK = 0x0080

    // Special Buttons
    const val START_SELECT = 0x0400

    // SUNSHINE ONLY CONTROLLER BUTTONS
    const val PADDLE1 = 0x010000
    const val PADDLE2 = 0x020000
    const val PADDLE3 = 0x040000
    const val PADDLE4 = 0x080000
    const val TOUCHPAD = 0x100000 // Touchpad buttons on Sony controllers
    const val MISC = 0x200000 // Share/Mic/Capture/Mute buttons on various controllers

    // USB constants
    const val XB360_INTERFACE_SUBCLASS = 93
    const val XB360_INTERFACE_PROTOCOL = 1 // Wired only
    const val XB360W_IFACE_SUBCLASS = 93
    const val XB360W_IFACE_PROTOCOL = 129
    const val XB1_IFACE_SUBCLASS = 71
    const val XB1_IFACE_PROTOCOL = 208

    // Absolute touch constants
    const val SCROLL_SPEED_FACTOR = 3
    const val LONG_PRESS_TIME_THRESHOLD = 650
    const val LONG_PRESS_DISTANCE_THRESHOLD = 30
    const val DOUBLE_TAP_TIME_THRESHOLD = 250
    const val DOUBLE_TAP_DISTANCE_THRESHOLD = 60
    const val TOUCH_DOWN_DEAD_ZONE_TIME_THRESHOLD = 100
    const val TOUCH_DOWN_DEAD_ZONE_DISTANCE_THRESHOLD = 20

    const val TAP_MOVEMENT_THRESHOLD = 20
    const val TAP_DISTANCE_THRESHOLD = 25
    const val TAP_TIME_THRESHOLD = 250
    const val DRAG_TIME_THRESHOLD = 650
    const val ABSCROLL_SPEED_FACTOR = 5

    // ANALOG STICK
    const val TIME0UT_DOUBLE_CLICK: Long = 350
    const val TIMEOUT_DEADZONE: Long = 150

    // DIGITAL BUTTON
    const val LONG_CLICK_TIMEOUT = 3000L

    // DIGITAL PAD
    const val DIGITAL_PAD_DIRECTION_NO_DIRECTION = 0
    const val DIGITAL_PAD_DIRECTION_LEFT = 1
    const val DIGITAL_PAD_DIRECTION_UP = 2
    const val DIGITAL_PAD_DIRECTION_RIGHT = 4
    const val DIGITAL_PAD_DIRECTION_DOWN = 8
    const val DPAD_MARGIN = 5

    // LEFT ANALOG STICK
    const val MAX_ANALOG_VALUE = 0x7FFE
    const val LS_CLICK_FLAG = LS_CLICK

    // RIGHT ANALOG STICK
    const val RS_CLICK_FLAG = RS_CLICK

    // LEFT TRIGGER / RIGHT TRIGGER
    const val CLICK_BYTE = 0xFF.toByte()
    const val RELEASE_BYTE = 0x00.toByte()

    // VIRTUAL CONTROLLER
    const val PRINT_DEBUG_INFORMATION = false
    const val DEFAULT_PERCENT = 100f
    const val DEFAULT_SCREEN_HEIGHT = 72
    const val TRIGGER_L_BASE_X = 1
    const val TRIGGER_R_BASE_X = 92
    const val TRIGGER_DISTANCE = 23
    const val TRIGGER_BASE_Y = 31
    const val TRIGGER_WIDTH = 12
    const val TRIGGER_HEIGHT = 9

    // Face buttons are defined based on the Y button (button number 9)
    const val BUTTON_BASE_X = 106
    const val BUTTON_BASE_Y = 1
    const val BUTTON_SIZE = 10
    const val DPAD_BASE_X = 4
    const val DPAD_BASE_Y = 41
    const val DPAD_SIZE = 30
    const val ANALOG_L_BASE_X = 6
    const val ANALOG_L_BASE_Y = 4
    const val ANALOG_R_BASE_X = 98
    const val ANALOG_R_BASE_Y = 42
    const val ANALOG_SIZE = 26
    const val L3_R3_BASE_Y = 60
    const val START_X = 83
    const val BACK_X = 34
    const val START_BACK_Y = 64
    const val START_BACK_WIDTH = 12
    const val START_BACK_HEIGHT = 7
    const val EID_DPAD = 1
    const val EID_LT = 2
    const val EID_RT = 3
    const val EID_LB = 4
    const val EID_RB = 5
    const val EID_A = 6
    const val EID_B = 7
    const val EID_X = 8
    const val EID_Y = 9
    const val EID_BACK = 10
    const val EID_START = 11
    const val EID_LS = 12
    const val EID_RS = 13
    const val EID_LSB = 14
    const val EID_RSB = 15

    // KEYBOARD TRANSLATOR
    const val KEY_PREFIX = 0x80.toShort()

    // Constants for Windows VK codes.
    const val VK_0 = 48
    const val VK_A = 65
    const val VK_NUMPAD0 = 96
    const val VK_CAPS_LOCK = 20
    const val VK_CLEAR = 12
    const val VK_BACK_SPACE = 8
    const val VK_ESCAPE = 27
    const val VK_F1 = 112
    const val VK_END = 35
    const val VK_HOME = 36
    const val VK_NUM_LOCK = 144
    const val VK_PAGE_UP = 33
    const val VK_PAGE_DOWN = 34
    const val VK_SCROLL_LOCK = 145
    const val VK_SPACE = 32
    const val VK_PRINTSCREEN = 154
    const val VK_TAB = 9
    const val VK_LEFT = 37
    const val VK_RIGHT = 39
    const val VK_UP = 38
    const val VK_DOWN = 40
    const val VK_BACK_QUOTE = 192
    const val VK_PAUSE = 19
    const val VK_F13: Int = 0x7C
}

fun normalizeLanguageCode(langPref: String): String {
    return when (langPref) {
        "zh-rCN", "zh-rTW" -> TranslateLanguage.CHINESE
        "in" -> TranslateLanguage.INDONESIAN
        "default" -> TranslateLanguage.ENGLISH
        else -> langPref
    }
}

// Job and scope for quitting the game
var quitGameJob: Job? = null

fun isTvDevice(): Boolean {
    return instance.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
}

fun isGoogleTV(): Boolean {
    return isTvDevice() && try {
        instance.packageManager.getPackageInfoCompat(
            "com.google.android.apps.tv.launcherx",
            0
        )
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}

fun isClassicAndroidTV(): Boolean {
    return isTvDevice() && !isGoogleTV()
}

fun isProjectivyInstalled(): Boolean {
    return try {
        instance.packageManager.getPackageInfoCompat("com.spocky.projengmenu", 0)
        true
    } catch (_: PackageManager.NameNotFoundException) {
        false
    }
}

private fun PackageManager.getPackageInfoCompat(
    packageName: String,
    flags: Int = 0
): PackageInfo =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
    } else {
        @Suppress("DEPRECATION") getPackageInfo(packageName, flags)
    }

enum class StreamLocation { LOCAL, REMOTE, AUTO }