package com.bibekgc09stack.socialshop.data

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * WebSocket signaling transport for the BSL Cloudflare Durable Object room.
 * Exchanges room presence, SDP and ICE JSON only; audio/video still needs a
 * WebRTC PeerConnection on both devices.
 */
class CloudflareSignalingClient(
    private val baseUrl: String,
    private val roomId: String,
    private val displayName: String,
    private val peerId: String = UUID.randomUUID().toString(),
    private val onMessage: (JSONObject) -> Unit,
    private val onState: (String) -> Unit = {},
) {
    private val http = OkHttpClient.Builder()
        .pingInterval(25, TimeUnit.SECONDS)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    @Volatile private var socket: WebSocket? = null

    fun connect() {
        val base = baseUrl.toHttpUrlOrNull()
            ?: throw IllegalArgumentException("Invalid Cloudflare signaling URL")
        val url = base.newBuilder()
            .scheme("https")
            .encodedPath("/")
            .addPathSegment("ws")
            .addPathSegment(roomId)
            .addQueryParameter("peer", peerId)
            .addQueryParameter("name", displayName.take(48))
            .build()

        onState("connecting")
        socket = http.newWebSocket(Request.Builder().url(url.toString().replaceFirst("https://", "wss://")).build(), object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                socket = webSocket
                onState("connected")
                send("peer-ready")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                runCatching { JSONObject(text) }
                    .onSuccess(onMessage)
                    .onFailure { onState("invalid signaling message") }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                socket = null
                onState("closed")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                socket = null
                onState("error: ${t.message ?: "connection failed"}")
            }
        })
    }

    fun send(type: String, to: String? = null, payload: JSONObject = JSONObject()): Boolean {
        val message = JSONObject(payload.toString()).put("type", type)
        if (!to.isNullOrBlank()) message.put("to", to)
        return socket?.send(message.toString()) == true
    }

    fun disconnect() {
        socket?.let {
            it.send(JSONObject().put("type", "leave").toString())
            it.close(1000, "Leaving BSL call room")
        }
        socket = null
    }
}