package com.bibekgc09stack.socialshop.data

import android.content.Context
import org.json.JSONObject

/** Owns one Cloudflare signaling socket and one native WebRTC peer connection. */
class RealtimeCallSession(
    context: Context,
    roomId: String,
    displayName: String,
    private val initiator: Boolean,
    onState: (String) -> Unit = {},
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
        engine = WebRtcCallEngine(context, signaling, onState)
        engine.connect(initiator)
    }

    fun setMicrophoneEnabled(enabled: Boolean) = engine.setMicrophoneEnabled(enabled)
    fun setCameraEnabled(enabled: Boolean) = engine.setCameraEnabled(enabled)
    fun switchCamera() = engine.switchCamera()
    fun close() = engine.close()
}