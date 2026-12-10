@file:Suppress("FunctionName", "unused")

/* Some methods are implemented in C++ and is marked as unused because
* the K2 compiler cannot trace its usage hence the above unused suppression.
*/

package com.starlight.nvstream.jni

import com.starlight.nvstream.NvConnectionListener
import com.starlight.nvstream.av.audio.AudioRenderer
import com.starlight.nvstream.av.video.VideoDecoderRenderer
import com.starlight.utils.Constants.DR_OK
import com.starlight.utils.StreamLocation


object StarBridge {

    /* See documentation in Limelight.h for information about these functions and constants */
    val AUDIO_CONFIGURATION_STEREO = AudioConfiguration(2, 0x3)
    val AUDIO_CONFIGURATION_51_SURROUND = AudioConfiguration(6, 0x3F)
    val AUDIO_CONFIGURATION_71_SURROUND = AudioConfiguration(8, 0x63F)

    private var audioRenderer: AudioRenderer? = null
    private var videoRenderer: VideoDecoderRenderer? = null
    private var connectionListener: NvConnectionListener? = null

    init {
        System.loadLibrary("moonlight-core")
        init()
    }

    @JvmStatic
    fun CAPABILITY_SLICES_PER_FRAME(slices: Byte): Int {
        return slices.toInt() shl 24
    }

    @JvmStatic
    fun bridgeDrSetup(videoFormat: Int, width: Int, height: Int, redrawRate: Int): Int {
        return videoRenderer?.setup(
            videoFormat,
            width,
            height,
            redrawRate
        ) ?: -1
    }

    @JvmStatic
    fun bridgeDrStart() {
        videoRenderer?.launchRenderer()
    }

    @JvmStatic
    fun bridgeDrStop() {
        videoRenderer?.stop()
    }

    @JvmStatic
    fun bridgeDrCleanup() {
        videoRenderer?.release()
    }

    @JvmStatic
    fun bridgeDrSubmitDecodeUnit(
        decodeUnitData: ByteArray?, decodeUnitLength: Int, decodeUnitType: Int,
        frameNumber: Int, frameType: Int, frameHostProcessingLatency: Char,
        receiveTimeUs: Long, enqueueTimeUs: Long
    ): Int {
        return videoRenderer?.submitDecodeUnit(
            decodeUnitData!!,
            decodeUnitLength,
            decodeUnitType,
            frameNumber,
            frameType,
            frameHostProcessingLatency,
            receiveTimeUs,
            enqueueTimeUs
        ) ?: DR_OK

    }

    @JvmStatic
    fun bridgeArInit(audioConfiguration: Int, sampleRate: Int, samplesPerFrame: Int): Int {
        return audioRenderer?.setup(
            sampleRate,
            AudioConfiguration.fromEncodedValue(audioConfiguration),
            samplesPerFrame
        ) ?: -1
    }

    @JvmStatic
    fun bridgeArStart() {
        audioRenderer?.let {
            audioRenderer!!.start()
        }
    }

    @JvmStatic
    fun bridgeArStop() {
        audioRenderer?.let {
            audioRenderer!!.stop()
        }
    }

    @JvmStatic
    fun bridgeArCleanup() {
        audioRenderer?.let {
            audioRenderer!!.cleanup()
        }
    }

    @JvmStatic
    fun bridgeArPlaySample(pcmData: ShortArray?) {
        audioRenderer?.let {
            audioRenderer!!.playEncodedAudio(pcmData)
        }
    }

    @JvmStatic
    fun bridgeClStageStarting(stage: Int) {
        connectionListener?.onStageStarting(getStageName(stage)!!)
    }

    @JvmStatic
    fun bridgeClStageComplete(stage: Int) {
        connectionListener?.onStageComplete(getStageName(stage)!!)
    }

    @JvmStatic
    fun bridgeClStageFailed(stage: Int, errorCode: Int) {
        connectionListener?.onStageFailed(
            getStageName(stage)!!,
            getPortFlagsFromStage(stage),
            errorCode
        )
    }

    @JvmStatic
    fun bridgeClConnectionStarted() {
        connectionListener?.onConnectionStarted()
    }

    @JvmStatic
    fun bridgeClConnectionTerminated(errorCode: Int) {
        connectionListener?.onConnectionTerminated(errorCode)
    }

    @JvmStatic
    fun bridgeClRumble(controllerNumber: Short, lowFreqMotor: Short, highFreqMotor: Short) {
        connectionListener?.onRumble(controllerNumber, lowFreqMotor, highFreqMotor)
    }

    @JvmStatic
    fun bridgeClConnectionStatusUpdate(connectionStatus: Int) {
        connectionListener?.onConnectionStatusUpdate(connectionStatus)
    }

    @JvmStatic
    fun bridgeClSetHdrMode(enabled: Boolean, hdrMetadata: ByteArray?) {
        connectionListener?.onSetHdrMode(enabled, hdrMetadata)
    }

    @JvmStatic
    fun bridgeClRumbleTriggers(controllerNumber: Short, leftTrigger: Short, rightTrigger: Short) {
        connectionListener?.onRumbleTriggers(controllerNumber, leftTrigger, rightTrigger)
    }

    @JvmStatic
    fun bridgeClSetMotionEventState(controllerNumber: Short, eventType: Byte, sampleRateHz: Short) {
        connectionListener?.onSetMotionEventState(controllerNumber, eventType, sampleRateHz)
    }

    @JvmStatic
    fun bridgeClSetControllerLED(controllerNumber: Short, r: Byte, g: Byte, b: Byte) {
        connectionListener?.onSetControllerLED(controllerNumber, r, g, b)
    }

    @JvmStatic
    fun setupBridge(
        videoRenderer: VideoDecoderRenderer?,
        audioRenderer: AudioRenderer?,
        connectionListener: NvConnectionListener?
    ) {
        StarBridge.videoRenderer = videoRenderer
        StarBridge.audioRenderer = audioRenderer
        StarBridge.connectionListener = connectionListener
    }

    @JvmStatic
    fun cleanupBridge() {
        videoRenderer = null
        audioRenderer = null
        connectionListener = null
    }

    @JvmStatic
    external fun startConnection(
        address: String?, appVersion: String?, gfeVersion: String?,
        rtspSessionUrl: String?, serverCodecModeSupport: Int,
        width: Int, height: Int, fps: Int,
        bitrate: Int, packetSize: Int, streamingRemotely: StreamLocation,
        audioConfiguration: Int, supportedVideoFormats: Int,
        clientRefreshRateX100: Int,
        riAesKey: ByteArray?, riAesIv: ByteArray?,
        videoCapabilities: Int,
        colorSpace: Int, colorRange: Int
    ): Int

    @JvmStatic
    external fun stopConnection()

    @JvmStatic
    external fun interruptConnection()

    @JvmStatic
    external fun sendMouseMove(deltaX: Short, deltaY: Short)

    @JvmStatic
    external fun sendMousePosition(
        x: Short,
        y: Short,
        referenceWidth: Short,
        referenceHeight: Short
    )

    @JvmStatic
    external fun sendMouseMoveAsMousePosition(
        deltaX: Short,
        deltaY: Short,
        referenceWidth: Short,
        referenceHeight: Short
    )

    @JvmStatic
    external fun sendMouseButton(buttonEvent: Byte, mouseButton: Byte)

    @JvmStatic
    external fun sendMultiControllerInput(
        controllerNumber: Short,
        activeGamepadMask: Short, buttonFlags: Int,
        leftTrigger: Byte, rightTrigger: Byte,
        leftStickX: Short, leftStickY: Short,
        rightStickX: Short, rightStickY: Short
    )

    @JvmStatic
    external fun sendTouchEvent(
        eventType: Byte, pointerId: Int, x: Float, y: Float, pressure: Float,
        contactAreaMajor: Float, contactAreaMinor: Float, rotation: Short
    ): Int

    @JvmStatic
    external fun sendPenEvent(
        eventType: Byte, toolType: Byte, penButtons: Byte, x: Float, y: Float,
        pressure: Float, contactAreaMajor: Float, contactAreaMinor: Float,
        rotation: Short, tilt: Byte
    ): Int

    @JvmStatic
    external fun sendControllerArrivalEvent(
        controllerNumber: Byte,
        activeGamepadMask: Short,
        type: Byte,
        supportedButtonFlags: Int,
        capabilities: Short
    ): Int

    @JvmStatic
    external fun sendControllerTouchEvent(
        controllerNumber: Byte,
        eventType: Byte,
        pointerId: Int,
        x: Float,
        y: Float,
        pressure: Float
    ): Int

    @JvmStatic
    external fun sendControllerMotionEvent(
        controllerNumber: Byte,
        motionType: Byte,
        x: Float,
        y: Float,
        z: Float
    ): Int

    @JvmStatic
    external fun sendControllerBatteryEvent(
        controllerNumber: Byte,
        batteryState: Byte,
        batteryPercentage: Byte
    ): Int

    @JvmStatic
    external fun sendKeyboardInput(keyMap: Short, keyDirection: Byte, modifier: Byte, flags: Byte)

    @JvmStatic
    external fun sendMouseHighResScroll(scrollAmount: Short)

    @JvmStatic
    external fun sendMouseHighResHScroll(scrollAmount: Short)

    @JvmStatic
    external fun sendUtf8Text(text: String?)

    @JvmStatic
    external fun getStageName(stage: Int): String?

    @JvmStatic
    external fun findExternalAddressIP4(stunHostName: String?, stunPort: Int): String?

    @JvmStatic
    external fun getPendingAudioDuration(): Int

    @JvmStatic
    external fun getPendingVideoFrames(): Int

    @JvmStatic
    external fun testClientConnectivity(
        testServerHostName: String?,
        referencePort: Int,
        testFlags: Int
    ): Int

    @JvmStatic
    external fun getPortFlagsFromStage(stage: Int): Int

    @JvmStatic
    external fun getPortFlagsFromTerminationErrorCode(errorCode: Int): Int

    @JvmStatic
    external fun stringifyPortFlags(portFlags: Int, separator: String?): String?

    @JvmStatic
    external fun getEstimatedRttInfo(): Long

    @JvmStatic
    external fun getLaunchUrlQueryParameters(): String?

    @JvmStatic
    external fun guessControllerType(vendorId: Int, productId: Int): Byte

    @JvmStatic
    external fun guessControllerHasPaddles(vendorId: Int, productId: Int): Boolean

    @JvmStatic
    external fun guessControllerHasShareButton(vendorId: Int, productId: Int): Boolean

    @JvmStatic
    external fun init()

    class AudioConfiguration(val channelCount: Int, private val channelMask: Int) {

        companion object {
            private const val MAGIC_BYTE = 0xCA

            // Creates an AudioConfiguration from the integer value returned by moonlight-common-c
            @JvmStatic
            fun fromEncodedValue(audioConfiguration: Int): AudioConfiguration {
                // Check the magic byte before decoding
                require(audioConfiguration and 0xFF == MAGIC_BYTE) { "Audio configuration has invalid magic byte!" }
                val channelCount = audioConfiguration shr 8 and 0xFF
                val channelMask = audioConfiguration shr 16 and 0xFFFF
                return AudioConfiguration(channelCount, channelMask)
            }
        }

        // Function to get surround audio info
        fun surroundAudioInfo(): Int {
            return channelMask shl 16 or channelCount
        }

        // Override equals and hashCode for proper object comparison
        override fun equals(other: Any?): Boolean {
            return other is AudioConfiguration && this.toEncodedValue() == other.toEncodedValue()
        }

        override fun hashCode(): Int {
            return toEncodedValue()
        }

        // Returns the integer value expected by moonlight-common-c
        fun toEncodedValue(): Int {
            return channelMask shl 16 or (channelCount shl 8) or MAGIC_BYTE
        }
    }
}