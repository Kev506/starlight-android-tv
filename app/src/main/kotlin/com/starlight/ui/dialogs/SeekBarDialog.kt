package com.starlight.ui.dialogs

import android.view.KeyEvent
import androidx.compose.foundation.Image
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.tv.material3.Button
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.starlight.R
import com.starlight.utils.ConnectionType
import com.starlight.utils.NetworkBitrateHelper
import com.starlight.utils.NetworkBitrateInfo
import kotlin.math.roundToInt

/**
 * Created by Kevin Andrews on 03/03/2026.
 */

@Composable
fun SeekBarDialog(
    currentPrefValue: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit,
    confirm: String,
    dismiss: String,
    icon: Int,
    dialogTitle: String,
    networkBitrateInfo: NetworkBitrateInfo? = null,
) {
    val context = LocalContext.current
    val bitrateInfo = remember(context, networkBitrateInfo) {
        networkBitrateInfo ?: NetworkBitrateHelper.detectMaxBitrate(context)
    }

    val min = NetworkBitrateHelper.MIN_BITRATE_KBPS.toFloat()
    val max = bitrateInfo.maxBitrateKbps.toFloat()
    val dPadStep = 1000f
    val visualStep = 500f

    val initialValue = remember(currentPrefValue, min, max) {
        currentPrefValue.toFloat().coerceIn(min, max)
    }

    val maxMbps = bitrateInfo.maxBitrateKbps / 1000
    val connectionLabel = when (bitrateInfo.connectionType) {
        ConnectionType.ETHERNET -> stringResource(R.string.network_type_ethernet)
        ConnectionType.WIFI -> stringResource(R.string.network_type_wifi)
        ConnectionType.CELLULAR -> stringResource(R.string.network_type_cellular)
        ConnectionType.UNKNOWN -> null
    }
    val maxSubtitle = when {
        !connectionLabel.isNullOrEmpty() && bitrateInfo.detectedLinkSpeedMbps != null -> {
            stringResource(
                R.string.seekbar_bitrate_max_with_speed,
                connectionLabel,
                bitrateInfo.detectedLinkSpeedMbps,
                maxMbps
            )
        }

        !connectionLabel.isNullOrEmpty() -> {
            stringResource(
                R.string.seekbar_bitrate_max_with_type,
                connectionLabel,
                maxMbps
            )
        }

        else -> {
            stringResource(R.string.seekbar_bitrate_max_default, maxMbps)
        }
    }

    val interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
    val sliderState = rememberSliderState(
        value = initialValue,
        steps = 0,
        trackRange = min..max
    )
    val focusRequester = remember { FocusRequester() }
    var isFocused by remember { mutableStateOf(false) }

    ClassicAlertDialog(
        containerColor = Color(0xFF026D91),
        tonalElevation = 8.dp,
        titleContentColor = Color.White,
        textContentColor = Color.White,
        properties = DialogProperties(
            usePlatformDefaultWidth = true,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        ),
        onDismissRequest = onDismiss,
        icon = {
            Image(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(50.dp)
            )
        },
        title = { Text(text = dialogTitle, color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${sliderState.value / 1000.0} Mbps",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = maxSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
                Slider(
                    state = sliderState,
                    onValueChange = { rawValue ->
                        sliderState.value =
                            ((rawValue / visualStep).roundToInt() * visualStep).coerceIn(min, max)
                    },
                    modifier = Modifier
                        .onKeyEvent { event ->
                            event.type == KeyEventType.KeyDown && when (event.nativeKeyEvent.keyCode) {
                                KeyEvent.KEYCODE_DPAD_LEFT -> {
                                    sliderState.value =
                                        (sliderState.value - dPadStep).coerceAtLeast(min)
                                    true
                                }

                                KeyEvent.KEYCODE_DPAD_RIGHT -> {
                                    sliderState.value =
                                        (sliderState.value + dPadStep).coerceAtMost(max)
                                    true
                                }

                                else -> false
                            }
                        }
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused }
                        .focusable(),
                    enabled = true,
                    colors = SliderDefaults.colors(
                        thumbColor = if (isFocused) Color(0xFF97D3EC).copy(alpha = 0.5f) else Color.LightGray.copy(
                            alpha = 0.5f
                        ),
                        activeTrackColor = if (isFocused) Color.White.copy(alpha = 0.5f) else Color.LightGray.copy(
                            alpha = 0.5f
                        ),
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f),
                        activeTickColor = Color.White.copy(alpha = 0.5f),
                        inactiveTickColor = Color.White.copy(alpha = 0.1f)
                    ),
                    interactionSource = interactionSource
                )
            }
        },
        positiveButton = {
            Button(
                modifier = Modifier.padding(start = 10.dp),
                colors = ButtonDefaults.colors(
                    containerColor = Color(0x3433B5E5),
                    focusedContainerColor = Color(0xff33b5e5),
                    pressedContainerColor = Color(0x3433B5E5),
                    focusedContentColor = Color.White,
                    pressedContentColor = Color.White
                ),
                onClick = { onConfirm(sliderState.value.toInt()) }
            ) {
                Text(confirm, color = Color.White)
            }
        },
        negativeButton = {
            Button(
                colors = ButtonDefaults.colors(
                    containerColor = Color(0x3433B5E5),
                    focusedContainerColor = Color(0xff33b5e5),
                    pressedContainerColor = Color(0x3433B5E5),
                    focusedContentColor = Color.White,
                    pressedContentColor = Color.White
                ),
                onClick = {
                    onDismiss()
                }
            ) {
                Text(dismiss, color = Color.White)
            }
        }
    )

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}
