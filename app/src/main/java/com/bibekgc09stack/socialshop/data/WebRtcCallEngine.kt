package com.bibekgc09stack.socialshop.data

import android.content.Context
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
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import org.webrtc.SurfaceViewRenderer

/**
 * Native 1:1 WebRTC media engine. Pair with CloudflareSignalingClient.
 * The caller initiates an offer; the other participant answers. TURN credentials
 * should be supplied by a trusted backend for reliable calls across restrictive NATs.
 */
class WebRtcCallEngine(
    context: Context,
    private val signaling: CloudflareSignalingClient,
    private val enableVideo: Boolean,
    private val onState: (String) -> Unit = {},
) {
    private val appContext = context.applicationContext
    private val egl = EglBase.create()
    private val factory: PeerConnectionFactory
    private var peer: PeerConnection? = null
    private var capturer: CameraVideoCapturer? = null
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
                val sdp = message.optString("sdp")
                if (sdp.isNotBlank()) setRemoteAndAnswer(sdp)
            }
            "answer" -> {
                val sdp = message.optString("sdp")
                if (sdp.isNotBlank()) setRemote(sdp, SessionDescription.Type.ANSWER)
            }
            "ice-candidate" -> {
                val candidate = IceCandidate(
                    message.optString("sdpMid").takeIf { it.isNotBlank() },
                    message.optInt("sdpMLineIndex"),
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
        localRenderer = renderer
        renderer.init(egl.eglBaseContext, null)
        renderer.setMirror(true)
        localVideo?.addSink(renderer)
    }

    fun attachRemoteRenderer(renderer: SurfaceViewRenderer) {
        remoteRenderer = renderer
        renderer.init(egl.eglBaseContext, null)
        renderer.setMirror(false)
        remoteVideo?.addSink(renderer)
    }

    fun setMicrophoneEnabled(enabled: Boolean) { localAudio?.setEnabled(enabled) }
    fun setCameraEnabled(enabled: Boolean) { localVideo?.setEnabled(enabled) }
    fun switchCamera() { capturer?.switchCamera(null) }

    private fun createPeerConnection(): PeerConnection? {
        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
        )
        val config = PeerConnection.RTCConfiguration(iceServers).apply {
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
        val enumerator = Camera2Enumerator(appContext)
        val cameraName = enumerator.deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
            ?: enumerator.deviceNames.firstOrNull()
        if (cameraName != null) {
            capturer = enumerator.createCapturer(cameraName, null)
            val source = factory.createVideoSource(false)
            videoSource = source
            val helper = SurfaceTextureHelper.create("BSL-Camera", egl.eglBaseContext)
            textureHelper = helper
            capturer?.initialize(helper, appContext, source.capturerObserver)
            capturer?.startCapture(1280, 720, 24)
            val videoTrack = factory.createVideoTrack("bsl-video", source)
            localVideo = videoTrack
            peer?.addTrack(videoTrack, listOf("bsl-stream"))
        }
        }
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
        runCatching { capturer?.stopCapture() }
        capturer?.dispose()
        textureHelper?.dispose()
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