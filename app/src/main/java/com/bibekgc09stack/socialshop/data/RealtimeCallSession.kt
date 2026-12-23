package com.bibekgc09stack.socialshop.data

import android.content.Context
import android.content.Intent
import org.json.JSONObject
import org.webrtc.SurfaceViewRenderer

/** Owns one Cloudflare signaling socket and one native WebRTC peer connection. */
class RealtimeCallSession(
    context: Context,
    roomId: String,
    displayName: String,
    private val initiator: Boolean,
    isVideo: Boolean,
    onState: (String) -> Unit = {},
    onScreenShareStopped: () -> Unit = {},
) {
    private lateinit var engine: WebRtcCallEngine
    private val signaling = CloudflareSignalingClient(
        baseUrl = "https://bsl-video-call.bsl-video-call.workers.dev",
        roomId = roomId,
        displayName = displayName,
        onMessage = { message -> if (::engine.isInitialized) engine.onSignal(message, initiator) },
        onState = onState,
    )

    init {
        engine = WebRtcCallEngine(context, signaling, isVideo, onState, onScreenShareStopped)
        engine.connect(initiator)
    }

    fun attachLocalRenderer(renderer: SurfaceViewRenderer) = engine.attachLocalRenderer(renderer)
    fun attachRemoteRenderer(renderer: SurfaceViewRenderer) = engine.attachRemoteRenderer(renderer)
    fun setMicrophoneEnabled(enabled: Boolean) = engine.setMicrophoneEnabled(enabled)
    fun setCameraEnabled(enabled: Boolean) = engine.setCameraEnabled(enabled)
    fun switchCamera() = engine.switchCamera()
    fun startScreenShare(permissionData: Intent?): Boolean = engine.startScreenShare(permissionData)
    fun stopScreenShare() = engine.stopScreenShare()
    fun close() = engine.close()
}
