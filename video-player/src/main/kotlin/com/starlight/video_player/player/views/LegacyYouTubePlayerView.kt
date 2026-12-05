package com.starlight.video_player.player.views

import android.Manifest
import android.content.Context
import android.util.AttributeSet
import android.view.View
import androidx.annotation.LayoutRes
import androidx.annotation.RequiresPermission
import com.starlight.video_player.player.PlayerConstants
import com.starlight.video_player.player.YouTubePlayer
import com.starlight.video_player.player.listeners.AbstractYouTubePlayerListener
import com.starlight.video_player.player.listeners.FullscreenListener
import com.starlight.video_player.player.listeners.YouTubePlayerCallback
import com.starlight.video_player.player.listeners.YouTubePlayerListener
import com.starlight.video_player.player.options.IFramePlayerOptions
import com.starlight.video_player.player.utils.NetworkObserver
import com.starlight.video_player.player.utils.PlaybackResumer

/**
 * Legacy internal implementation of YouTubePlayerView. The user facing YouTubePlayerView delegates
 * most of its actions to this one.
 */
internal class LegacyYouTubePlayerView(
    context: Context,
    listener: FullscreenListener,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : SixteenByNineFrameLayout(context, attrs, defStyleAttr) {

    constructor(context: Context) : this(context, FakeWebViewYouTubeListener, null, 0)

    internal val webViewYouTubePlayer = WebViewYouTubePlayer(context, listener)

    private val networkObserver = NetworkObserver(context.applicationContext)
    private val playbackResumer = PlaybackResumer()

    internal var isYouTubePlayerReady = false
    private var initialize = { }
    private val youTubePlayerCallbacks = mutableSetOf<YouTubePlayerCallback>()

    internal var canPlay = true
        private set

    init {
        addView(
            webViewYouTubePlayer,
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        )
        webViewYouTubePlayer.addListener(playbackResumer)

        // stop playing if the user loads a video but then leaves the app before the video starts playing.
        webViewYouTubePlayer.addListener(object : AbstractYouTubePlayerListener() {
            override fun onStateChange(
                youTubePlayer: YouTubePlayer,
                state: PlayerConstants.PlayerState
            ) {
                if (state == PlayerConstants.PlayerState.PLAYING && !isEligibleForPlayback()) {
                    youTubePlayer.pause()
                }
            }
        })

        webViewYouTubePlayer.addListener(object : AbstractYouTubePlayerListener() {
            override fun onReady(youTubePlayer: YouTubePlayer) {
                isYouTubePlayerReady = true

                youTubePlayerCallbacks.forEach { it.onYouTubePlayer(youTubePlayer) }
                youTubePlayerCallbacks.clear()

                youTubePlayer.removeListener(this)
            }
        })

        networkObserver.listeners.add(object : NetworkObserver.Listener {
            override fun onNetworkAvailable() {
                if (!isYouTubePlayerReady) {
                    initialize()
                } else {
                    playbackResumer.resume(webViewYouTubePlayer.youtubePlayer)
                }
            }

            override fun onNetworkUnavailable() {}
        })
    }

    /**
     * Initialize the player. You must call this method before using the player.
     * @param youTubePlayerListener listener for player events
     * @param handleNetworkEvents if set to true a broadcast receiver will be registered and network events will be handled automatically.
     * @param handleFocusableEvents if set to true (default), the user can interact with the window. If set to false, focus would not be granted to the user at all.
     * @param playerOptions customizable options for the embedded video player.
     * @param videoId optional, used to load a video right after initialization.
     */
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    @JvmOverloads
    fun initialize(
        youTubePlayerListener: YouTubePlayerListener,
        handleNetworkEvents: Boolean = true,
        handleFocusableEvents: Boolean = true,
        playerOptions: IFramePlayerOptions = IFramePlayerOptions.getDefault(context),
        videoId: String? = null
    ) {
        if (isYouTubePlayerReady) {
            throw IllegalStateException("This YouTubePlayerView has already been initialized.")
        }

        if (handleNetworkEvents) {
            networkObserver.observeNetwork()
        }

        initialize = {
            if (handleFocusableEvents) {
                webViewYouTubePlayer.initialize(
                    { it.addListener(youTubePlayerListener) },
                    playerOptions,
                    videoId
                )
            } else {
                webViewYouTubePlayer.initializeWithoutFocus(
                    { it.addListener(youTubePlayerListener) },
                    playerOptions,
                    videoId
                )
            }
        }

        if (!handleNetworkEvents) {
            initialize()
        }
    }

    /**
     * @param youTubePlayerCallback A callback that will be called when the YouTubePlayer is ready.
     * If the player is ready when the function is called, the callback is called immediately.
     * This function is called only once.
     */
    fun getYouTubePlayerWhenReady(youTubePlayerCallback: YouTubePlayerCallback) {
        if (isYouTubePlayerReady) {
            youTubePlayerCallback.onYouTubePlayer(webViewYouTubePlayer.youtubePlayer)
        } else {
            youTubePlayerCallbacks.add(youTubePlayerCallback)
        }
    }

    /**
     * Use this method to replace the default Ui of the player with a custom Ui.
     *
     * You will be responsible to manage the custom Ui from your application,
     * the default controller won't be available anymore.
     * @param layoutId the ID of the layout defining the custom Ui.
     * @return The inflated View
     */
    fun inflateCustomPlayerUi(@LayoutRes layoutId: Int): View {
        removeViews(1, childCount - 1)
        return inflate(context, layoutId, this)
    }

    fun setCustomPlayerUi(view: View) {
        removeViews(1, childCount - 1)
        addView(view)
    }

    /**
     * Call this method before destroying the host Fragment/Activity, or register this View as an observer of its host lifecycle
     */
    fun release() {
        networkObserver.destroy()
        removeView(webViewYouTubePlayer)
        webViewYouTubePlayer.removeAllViews()
        webViewYouTubePlayer.destroy()
    }

    internal fun onResume() {
        playbackResumer.onLifecycleResume()
        canPlay = true
    }

    internal fun onStop() {
        webViewYouTubePlayer.youtubePlayer.pause()
        playbackResumer.onLifecycleStop()
        canPlay = false
    }

    /**
     * Checks whether the player is in an eligible state for playback in
     * respect of the {@link WebViewYouTubePlayer#isBackgroundPlaybackEnabled}
     * property.
     */
    internal fun isEligibleForPlayback(): Boolean {
        return canPlay || webViewYouTubePlayer.isBackgroundPlaybackEnabled
    }

    /**
     * Don't use this method if you want to publish your app on the PlayStore. Background playback is against YouTube terms of service.
     */
    fun enableBackgroundPlayback(enable: Boolean) {
        webViewYouTubePlayer.isBackgroundPlaybackEnabled = enable
    }
}
