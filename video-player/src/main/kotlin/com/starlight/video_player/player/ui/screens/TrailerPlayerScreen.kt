package com.starlight.video_player.player.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.tv.material3.Text
import com.starlight.video_player.player.YouTubePlayer
import com.starlight.video_player.player.listeners.AbstractYouTubePlayerListener
import com.starlight.video_player.player.options.IFramePlayerOptions
import com.starlight.video_player.player.views.YouTubePlayerView
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds


/**
 * Created by Kevin Andrews on 30/08/2026.
 */

@Composable
fun YouTubePlayerScreen(
    videoId: String,
    areCaptionsVisible: Boolean,
    language: String,
    setBackInProgress: (Boolean) -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    var playerRef by remember { mutableStateOf<YouTubePlayer?>(null) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentSecond by remember { mutableFloatStateOf(0f) }
    var totalDuration by remember { mutableFloatStateOf(0f) }
    var showControls by remember { mutableStateOf(true) }
    var interactionTrigger by remember { mutableIntStateOf(0) }
    val youTubePlayerView = remember { YouTubePlayerView(context) }

    LaunchedEffect(key1 = interactionTrigger) {
        if (showControls) {
            delay(2500.milliseconds)
            showControls = false
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .onKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {

                    val wasHidden = !showControls
                    showControls = true
                    interactionTrigger++

                    when (keyEvent.key) {
                        Key.DirectionCenter, Key.MediaPlayPause -> {
                            playerRef?.let { player ->
                                if (isPlaying) player.pause() else player.play()
                                isPlaying = !isPlaying
                            }
                            true
                        }

                        Key.MediaStop -> {
                            playerRef?.pause()
                            isPlaying = false
                            true
                        }

                        Key.DirectionRight -> {
                            if (wasHidden) {
                                true
                            } else {
                                playerRef?.seekTo(time = currentSecond + 10f)
                                true
                            }
                        }

                        Key.DirectionLeft -> {
                            if (wasHidden) {
                                true
                            } else {
                                playerRef?.seekTo(time = maxOf(0f, currentSecond - 10f))
                                true
                            }
                        }

                        else -> false
                    }
                } else false
            }
            .background(Color.Black)
            .focusable()
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .onFocusChanged {
                    if (it.hasFocus) {
                        setBackInProgress(false)
                    }
                }
                .aspectRatio(16f / 9f)
                .align(Alignment.Center)
                .focusable(),
            factory = { context ->
                youTubePlayerView.apply {
                    lifecycleOwner.lifecycle.addObserver(observer = this)

                    enableAutomaticInitialization = false

                    val options = IFramePlayerOptions.Builder(context = context)
                        .controls(0) // Hide controls, we have our own seekbar
                        .rel(0) // Set none but will still display from channel
                        .ivLoadPolicy(3) // No annotations
                        .ccLoadPolicy(1) // Set captions enabled so we can disable all if needed. See below setCaptionsState
                        .ccLangPref(languageCode = language) // Set the language for captions, may be ignored, see below setCaptionsState
                        .hl(languageCode = language) // Set the language for the interface
                        .build()

                    this.initialize(youTubePlayerListener = object :
                        AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            playerRef = youTubePlayer
                            youTubePlayer.setPlaybackQuality(quality = "hd1080")
                            // Enforce captions state and language based on app settings
                            youTubePlayer.setCaptionsState(
                                disabled = areCaptionsVisible,
                                lang = language
                            )
                            youTubePlayer.loadVideo(videoId = videoId, startSeconds = 0f)
                        }

                        override fun onStateChange(
                            youTubePlayer: YouTubePlayer,
                            state: com.starlight.video_player.player.PlayerConstants.PlayerState
                        ) {
                            when (state) {
                                com.starlight.video_player.player.PlayerConstants.PlayerState.PLAYING -> isPlaying = true
                                com.starlight.video_player.player.PlayerConstants.PlayerState.PAUSED,
                                com.starlight.video_player.player.PlayerConstants.PlayerState.ENDED -> isPlaying = false
                                else -> Unit
                            }
                        }
                        override fun onCurrentSecond(
                            youTubePlayer: YouTubePlayer,
                            second: Float
                        ) {
                            currentSecond = second
                        }

                        override fun onVideoDuration(
                            youTubePlayer: YouTubePlayer,
                            duration: Float
                        ) {
                            totalDuration = duration
                        }
                    }, playerOptions = options)
                }
            },
            onRelease = { view ->
                lifecycleOwner.lifecycle.removeObserver(view)
                view.release()
            }
        )

        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            TvPlayerControlsOverlay(
                currentSecond = currentSecond,
                totalDuration = totalDuration,
                isPlaying = isPlaying
            )
        }
    }
}

@Composable
fun TvPlayerControlsOverlay(
    currentSecond: Float,
    totalDuration: Float,
    isPlaying: Boolean
) {
    val progress = if (totalDuration > 0) currentSecond / totalDuration else 0f

    fun formatTime(seconds: Float): String {
        val mins = (seconds / 60).toInt()
        val secs = (seconds % 60).toInt()
        return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(start = 32.dp, end = 32.dp, top = 32.dp, bottom = 74.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${if (isPlaying) "Playing" else "Paused"} | ${formatTime(currentSecond)}",
                    color = Color.White,
                    fontSize = 14.sp
                )
                Text(
                    text = formatTime(totalDuration),
                    color = Color.White,
                    fontSize = 14.sp
                )
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = Color.Red,
                trackColor = Color.Gray.copy(alpha = 0.5f)
            )
        }
    }
}