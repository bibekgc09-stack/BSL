package com.bibekgc09stack.socialshop.data

import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import com.bibekgc09stack.socialshop.BuildConfig
import org.json.JSONObject
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.ScreenCapturerAndroid
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoSource
import org.webrtc.VideoTrack

/**
 * Native 1:1 WebRTC media engine. Pair with CloudflareSignalingClient.
 * The caller initiates an offer; the other participant answers. TURN credentials
 * are read from BuildConfig (Gradle properties / CI secrets) for reliability
 * across restrictive NATs.
 */
class WebRtcCallEngine(
    context: Context,
    private val signaling: CloudflareSignalingClient,
    private val enableVideo: Boolean,
    private val onState: (String) -> Unit = {},
    private val onScreenShareStopped: () -> Unit = {},
) {
    private val appContext = context.applicationContext
    private val egl = EglBase.create()
    private val factory: PeerConnectionFactory
    private var peer: PeerConnection? = null
    private var cameraCapturer: CameraVideoCapturer? = null
    private var screenCapturer: ScreenCapturerAndroid? = null
    private var screenShareActive = false
    private var textureHelper: SurfaceTextureHelper? = null
    private var videoSource: VideoSource? = null
    private var audioSource: AudioSource? = null
    private var localVideo: VideoTrack? = null
    private var remoteVideo: VideoTrack? = null
    private var localRenderer: SurfaceViewRenderer? = null
    private var remoteRenderer: SurfaceViewRenderer? = null
    private var localAudio: AudioTrack? = null
    private var offerStarted = false
    private var hasRemoteDescription = false
    private val pendingRemoteIce = mutableListOf<IceCandidate>()
    private var closed = false

    init {
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(appContext).createInitializationOptions(),
        )
        factory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(egl.eglBaseContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(egl.eglBaseContext))
            .createPeerConnectionFactory()
        peer = createPeerConnection()
        createLocalMedia()
    }

    fun connect(initiator: Boolean) {
        signaling.connect()
        onState("waiting for participant")
    }

    /** Feed every decoded Cloudflare room message here. */
    fun onSignal(message: JSONObject, initiator: Boolean) {
        when (message.optString("type")) {
            "room-state" -> {
                val peers = message.optJSONArray("peers")
                if (initiator && peers != null && peers.length() > 0) createOffer()
            }
            "peer-joined" -> if (initiator) createOffer()
            "offer" -> {
                // Caller creates the offer; ignore an echoed copy of our own offer.
                if (!initiator) {
                    val sdp = message.optString("sdp")
                    if (sdp.isNotBlank()) setRemoteAndAnswer(sdp)
                }
            }
            "answer" -> {
                if (initiator) {
                    val sdp = message.optString("sdp")
                    if (sdp.isNotBlank()) setRemote(sdp, SessionDescription.Type.ANSWER)
                }
            }
            "ice-candidate" -> {
                val sdpMid = if (message.isNull("sdpMid")) null else message.optString("sdpMid").takeIf { it.isNotBlank() }
                val candidate = IceCandidate(
                    sdpMid,
                    message.optInt("sdpMLineIndex", 0),
                    message.optString("candidate"),
                )
                if (candidate.sdp.isNotBlank()) {
                    if (hasRemoteDescription) peer?.addIceCandidate(candidate) else pendingRemoteIce.add(candidate)
                }
            }
            "peer-left" -> onState("participant left")
        }
    }

    fun attachLocalRenderer(renderer: SurfaceViewRenderer) {
        if (closed || localRenderer === renderer) return
        localRenderer?.let { old -> localVideo?.removeSink(old) }
        localRenderer = renderer
        renderer.init(egl.eglBaseContext, null)
        renderer.setMirror(true)
        localVideo?.addSink(renderer)
    }

    fun attachRemoteRenderer(renderer: SurfaceViewRenderer) {
        if (closed || remoteRenderer === renderer) return
        remoteRenderer?.let { old -> remoteVideo?.removeSink(old) }
        remoteRenderer = renderer
        renderer.init(egl.eglBaseContext, null)
        renderer.setMirror(false)
        remoteVideo?.addSink(renderer)
    }

    fun setMicrophoneEnabled(enabled: Boolean) { localAudio?.setEnabled(enabled) }

    fun setCameraEnabled(enabled: Boolean) {
        if (!screenShareActive) localVideo?.setEnabled(enabled)
    }

    fun switchCamera() {
        if (!screenShareActive) cameraCapturer?.switchCamera(null)
    }

    /**
     * Replaces camera frames with Android MediaProjection frames on the same video track.
     * Returns false when video is not available for this call.
     */
    fun startScreenShare(permissionData: Intent?): Boolean {
        if (closed || !enableVideo || permissionData == null) return false
        if (screenShareActive) return true
        val source = videoSource ?: return false
        val helper = textureHelper ?: return false
        val screen = ScreenCapturerAndroid(permissionData, object : MediaProjection.Callback() {
            override fun onStop() {
                if (closed || !screenShareActive) return
                stopScreenShareInternal(restartCamera = true)
                onState("screen share stopped")
                onScreenShareStopped()
            }
        })
        runCatching { cameraCapturer?.stopCapture() }
        cameraCapturer?.dispose()
        cameraCapturer = null
        localVideo?.setEnabled(true)
        val started = runCatching {
            screen.initialize(helper, appContext, source.capturerObserver)
            screen.startCapture(1280, 720, 24)
        }.getOrDefault(false)
        if (!started) {
            runCatching { screen.stopCapture() }
            screen.dispose()
            startCameraCapture()
            onState("screen share failed to start")
            return false
        }
        screenCapturer = screen
        screenShareActive = true
        onState("screen sharing")
        return true
    }

    fun stopScreenShare() {
        if (!screenShareActive) return
        stopScreenShareInternal(restartCamera = true)
        onState("screen share stopped")
    }

    private fun stopScreenShareInternal(restartCamera: Boolean) {
        screenShareActive = false
        val screen = screenCapturer
        screenCapturer = null
        runCatching { screen?.stopCapture() }
        runCatching { screen?.dispose() }
        if (restartCamera && !closed) startCameraCapture()
    }

    private fun buildIceServers(): List<PeerConnection.IceServer> {
        val servers = mutableListOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        )
        if (BuildConfig.TURN_CONFIGURED) {
            BuildConfig.TURN_URL.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { url ->
                    servers.add(
                        PeerConnection.IceServer.builder(url)
                            .setUsername(BuildConfig.TURN_USERNAME)
                            .setPassword(BuildConfig.TURN_CREDENTIAL)
                            .createIceServer(),
                    )
                }
        }
        return servers
    }

    private fun createPeerConnection(): PeerConnection? {
        val config = PeerConnection.RTCConfiguration(buildIceServers()).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
        }
        return factory.createPeerConnection(config, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState) = Unit
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState) {
                onState("ICE: ${state.name.lowercase()}")
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) = Unit
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState) = Unit
            override fun onIceCandidate(candidate: IceCandidate) {
                signaling.send(
                    "ice-candidate",
                    payload = JSONObject()
                        .put("candidate", candidate.sdp)
                        .put("sdpMid", candidate.sdpMid)
                        .put("sdpMLineIndex", candidate.sdpMLineIndex),
                )
            }
            override fun onIceCandidatesRemoved(candidates: Array<IceCandidate>) = Unit
            override fun onAddStream(stream: org.webrtc.MediaStream) = Unit
            override fun onRemoveStream(stream: org.webrtc.MediaStream) = Unit
            override fun onDataChannel(channel: org.webrtc.DataChannel) = Unit
            override fun onRenegotiationNeeded() = Unit
            override fun onAddTrack(receiver: org.webrtc.RtpReceiver, streams: Array<out org.webrtc.MediaStream>) {
                (receiver.track() as? VideoTrack)?.let { track ->
                    remoteVideo = track
                    remoteRenderer?.let(track::addSink)
                }
            }
        })
    }

    private fun createLocalMedia() {
        val audio = factory.createAudioSource(MediaConstraints())
        audioSource = audio
        val audioTrack = factory.createAudioTrack("bsl-audio", audio)
        localAudio = audioTrack
        peer?.addTrack(audioTrack, listOf("bsl-stream"))

        if (enableVideo) {
            val source = factory.createVideoSource(false)
            videoSource = source
            val videoTrack = factory.createVideoTrack("bsl-video", source)
            localVideo = videoTrack
            peer?.addTrack(videoTrack, listOf("bsl-stream"))
            if (!startCameraCapture()) {
                onState("camera unavailable")
            }
        }
    }

    private fun startCameraCapture(): Boolean {
        if (closed) return false
        val source = videoSource ?: return false
        val enumerator = Camera2Enumerator(appContext)
        val cameraName = enumerator.deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
            ?: enumerator.deviceNames.firstOrNull() ?: return false
        val cam = enumerator.createCapturer(cameraName, null) ?: return false
        val helper = textureHelper
            ?: SurfaceTextureHelper.create("BSL-Camera", egl.eglBaseContext).also { textureHelper = it }
        cam.initialize(helper, appContext, source.capturerObserver)
        val started = runCatching { cam.startCapture(1280, 720, 24) }.getOrDefault(false)
        if (!started) {
            cam.dispose()
            onState("camera failed to start")
            return false
        }
        cameraCapturer = cam
        return true
    }

    private fun createOffer() {
        if (offerStarted || closed) return
        offerStarted = true
        peer?.createOffer(object : SdpObserver {
            override fun onCreateSuccess(description: SessionDescription) {
                peer?.setLocalDescription(object : SdpObserver {
                    override fun onSetSuccess() { signaling.send("offer", payload = JSONObject().put("sdp", description.description)) }
                    override fun onCreateSuccess(value: SessionDescription) = Unit
                    override fun onCreateFailure(error: String) = Unit
                    override fun onSetFailure(error: String) { onState("local offer failed: $error") }
                }, description)
            }
            override fun onSetSuccess() = Unit
            override fun onCreateFailure(error: String) { onState("offer failed: $error") }
            override fun onSetFailure(error: String) { onState("local SDP failed: $error") }
        }, MediaConstraints())
    }

    private fun setRemoteAndAnswer(sdp: String) {
        val description = SessionDescription(SessionDescription.Type.OFFER, sdp)
        peer?.setRemoteDescription(object : SdpObserver {
            override fun onSetSuccess() {
                hasRemoteDescription = true
                flushPendingIce()
                peer?.createAnswer(object : SdpObserver {
                    override fun onCreateSuccess(answer: SessionDescription) {
                        peer?.setLocalDescription(object : SdpObserver {
                            override fun onSetSuccess() { signaling.send("answer", payload = JSONObject().put("sdp", answer.description)) }
                            override fun onCreateSuccess(value: SessionDescription) = Unit
                            override fun onCreateFailure(error: String) = Unit
                            override fun onSetFailure(error: String) { onState("local answer failed: $error") }
                        }, answer)
                    }
                    override fun onSetSuccess() = Unit
                    override fun onCreateFailure(error: String) { onState("answer failed: $error") }
                    override fun onSetFailure(error: String) { onState("answer SDP failed: $error") }
                }, MediaConstraints())
            }
            override fun onCreateSuccess(description: SessionDescription) = Unit
            override fun onCreateFailure(error: String) { onState("remote offer failed: $error") }
            override fun onSetFailure(error: String) { onState("remote offer failed: $error") }
        }, description)
    }

    private fun setRemote(sdp: String, type: SessionDescription.Type) {
        peer?.setRemoteDescription(object : SdpObserver {
            override fun onSetSuccess() { hasRemoteDescription = true; flushPendingIce() }
            override fun onCreateSuccess(description: SessionDescription) = Unit
            override fun onCreateFailure(error: String) = Unit
            override fun onSetFailure(error: String) { onState("remote SDP failed: $error") }
        }, SessionDescription(type, sdp))
    }

    private fun flushPendingIce() {
        pendingRemoteIce.toList().forEach { peer?.addIceCandidate(it) }
        pendingRemoteIce.clear()
    }

    fun close() {
        if (closed) return
        closed = true
        screenShareActive = false
        runCatching { screenCapturer?.stopCapture() }
        screenCapturer?.dispose()
        screenCapturer = null
        runCatching { cameraCapturer?.stopCapture() }
        cameraCapturer?.dispose()
        cameraCapturer = null
        textureHelper?.dispose()
        pendingRemoteIce.clear()
        localVideo?.let { track -> localRenderer?.let(track::removeSink) }
        remoteVideo?.let { track -> remoteRenderer?.let(track::removeSink) }
        localRenderer?.release()
        remoteRenderer?.release()
        localVideo?.dispose()
        localAudio?.dispose()
        videoSource?.dispose()
        audioSource?.dispose()
        peer?.close()
        peer?.dispose()
        factory.dispose()
        egl.release()
        signaling.disconnect()
    }

    private object SimpleSdpObserver : SdpObserver {
        override fun onCreateSuccess(description: SessionDescription) = Unit
        override fun onSetSuccess() = Unit
        override fun onCreateFailure(error: String) = Unit
        override fun onSetFailure(error: String) = Unit
    }
}
