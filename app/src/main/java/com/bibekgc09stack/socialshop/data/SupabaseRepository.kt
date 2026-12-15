package com.bibekgc09stack.socialshop.data

import android.content.Context
import android.net.Uri
import com.bibekgc09stack.socialshop.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.realtime.broadcast
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Locale

// ---------- Supabase table DTOs (schema: supabase/schema.sql dekho) ----------

@Serializable
data class ProfileDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String = "",
    @SerialName("avatar_url") val avatarUrl: String = "",
    @SerialName("phone") val phone: String = "",
    @SerialName("is_online") val isOnline: Boolean = false,
    @SerialName("last_seen") val lastSeen: String = "",
)

@Serializable
data class MessageDto(
    @SerialName("id") val id: String? = null,
    @SerialName("sender_id") val senderId: String,
    @SerialName("receiver_id") val receiverId: String,
    @SerialName("text") val text: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("video_url") val videoUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class CallLogDto(
    @SerialName("id") val id: String? = null,
    @SerialName("caller_id") val callerId: String,
    @SerialName("receiver_id") val receiverId: String,
    @SerialName("is_video") val isVideo: Boolean = false,
    @SerialName("direction") val direction: String = "Outgoing",
    @SerialName("duration_sec") val durationSec: Int = 0,
    @SerialName("created_at") val createdAt: String? = null,
)

/** Realtime broadcast se call signaling (offer/accept/decline/end). */
@Serializable
data class CallSignal(
    val type: String,
    val senderId: String,
    val senderName: String = "",
    val senderAvatar: String = "",
    val isVideo: Boolean = true,
    val roomId: String = "",
)

/**
 * Supabase data layer.
 *
 * Keys configured nahi hain to [isConfigured] false rehta hai aur saare calls
 * no-op / empty return karte hain — app demo mode me bina kisi error ke chalta hai.
 * Keys set hote hi contacts, messages, call logs database se aate hain,
 * photo/video Storage me upload hote hain, aur chat/call events Realtime
 * broadcast se dusre phone tak turant pahunchte hain.
 *
 * Supabase-kt 3.9 API notes:
 * - Extension properties `SupabaseClient.postgrest` / `.realtime` / `.storage`
 *   ko import karna padta hai (plugin class import kaafi nahi hai).
 * - Typed broadcast ke liye `channel.broadcast(event, value)` aur
 *   `channel.broadcastFlow<T>(event)` reified extensions use hoti hain.
 * - `realtime.channel(id)` ke liye `io.github.jan.supabase.realtime.channel`
 *   extension import chahiye (default builder {} ke saath).
 */
class SupabaseRepository(private val context: Context) {

    val client = if (BuildConfig.SUPABASE_CONFIGURED) {
        createSupabaseClient(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY) {
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    } else {
        null
    }

    val isConfigured: Boolean get() = client != null

    suspend fun fetchProfiles(): List<Contact> {
        val supabase = client ?: return emptyList()
        val profiles = supabase.postgrest["profiles"].select().decodeList<ProfileDto>()
        return profiles.map { dto ->
            Contact(
                id = dto.id,
                name = dto.name,
                avatar = dto.avatarUrl,
                phone = dto.phone,
                status = if (dto.isOnline) "online" else dto.lastSeen.ifBlank { "offline" },
                isOnline = dto.isOnline,
            )
        }
    }

    suspend fun fetchMessages(): Map<String, List<ChatMessage>> {
        val supabase = client ?: return emptyMap()
        val all = supabase.postgrest["messages"].select().decodeList<MessageDto>()
            .filter { it.senderId == ME_ID || it.receiverId == ME_ID }
            .sortedBy { it.createdAt ?: "" }
        return all.groupBy { dto -> if (dto.senderId == ME_ID) dto.receiverId else dto.senderId }
            .mapValues { (_, list) ->
                list.map { dto -> dto.toChatMessage(fromMe = dto.senderId == ME_ID) }
            }
    }

    suspend fun fetchCallLogs(): List<CallLog> {
        val supabase = client ?: return emptyList()
        val all = supabase.postgrest["call_logs"].select().decodeList<CallLogDto>()
            .filter { it.callerId == ME_ID || it.receiverId == ME_ID }
            .sortedByDescending { it.createdAt ?: "" }
        return all.map { dto ->
            CallLog(
                id = dto.id ?: "log-${dto.createdAt}",
                contactId = if (dto.callerId == ME_ID) dto.receiverId else dto.callerId,
                isVideo = dto.isVideo,
                direction = dto.direction,
                dateLabel = formatDate(dto.createdAt),
                durationLabel = if (dto.direction == "Missed") "Missed" else formatDuration(dto.durationSec),
            )
        }
    }

    suspend fun insertMessage(dto: MessageDto) {
        val supabase = client ?: return
        supabase.postgrest["messages"].insert(dto)
    }

    suspend fun insertCallLog(dto: CallLogDto) {
        val supabase = client ?: return
        supabase.postgrest["call_logs"].insert(dto)
    }

    /** Gallery wali photo/video ko Storage bucket me upload karke public URL deta hai. */
    suspend fun uploadMedia(uriString: String, isVideo: Boolean): String? {
        val supabase = client ?: return null
        val bytes = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriString))?.readBytes()
            }.getOrNull()
        } ?: return null
        val extension = if (isVideo) "mp4" else "jpg"
        val path = "$ME_ID/${System.currentTimeMillis()}.$extension"
        supabase.storage.from(BUCKET_CHAT_MEDIA).upload(path, bytes)
        return supabase.storage.from(BUCKET_CHAT_MEDIA).publicUrl(path)
    }

    suspend fun broadcastMessage(dto: MessageDto) {
        val supabase = client ?: return
        val channel = supabase.realtime.channel("chat:${dto.receiverId}")
        channel.subscribe()
        channel.broadcast("message", dto)
    }

    /** Dusre phone se aaye hue chat messages ka flow. */
    fun incomingMessagesFlow(): Flow<MessageDto>? {
        val supabase = client ?: return null
        val channel = supabase.realtime.channel("chat:$ME_ID")
        return channel.broadcastFlow<MessageDto>("message")
    }

    suspend fun subscribeIncomingMessages() {
        val supabase = client ?: return
        supabase.realtime.channel("chat:$ME_ID").subscribe()
    }

    suspend fun broadcastSignal(receiverId: String, signal: CallSignal) {
        val supabase = client ?: return
        val channel = supabase.realtime.channel("calls:$receiverId")
        channel.subscribe()
        channel.broadcast("signal", signal)
    }

    fun incomingSignalsFlow(): Flow<CallSignal>? {
        val supabase = client ?: return null
        val channel = supabase.realtime.channel("calls:$ME_ID")
        return channel.broadcastFlow<CallSignal>("signal")
    }

    suspend fun subscribeIncomingSignals() {
        val supabase = client ?: return
        supabase.realtime.channel("calls:$ME_ID").subscribe()
    }

    private fun MessageDto.toChatMessage(fromMe: Boolean): ChatMessage =
        ChatMessage(
            id = id ?: "msg-${createdAt}-${senderId}",
            fromMe = fromMe,
            text = text,
            imageUri = imageUrl,
            videoUri = videoUrl,
            timeLabel = formatTime(createdAt),
        )

    private fun formatTime(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.ENGLISH).parse(iso) ?: return ""
            SimpleDateFormat("HH:mm", Locale.ENGLISH).format(parsed)
        } catch (e: Exception) {
            ""
        }
    }

    private fun formatDate(iso: String?): String {
        if (iso.isNullOrBlank()) return ""
        return try {
            val parsed = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.ENGLISH).parse(iso) ?: return ""
            SimpleDateFormat("d MMM, HH:mm", Locale.ENGLISH).format(parsed)
        } catch (e: Exception) {
            ""
        }
    }

    private fun formatDuration(totalSeconds: Int): String =
        "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)

    companion object {
        // Demo identity — schema.sql me isi fixed UUID ke saath "You" profile seed ki hai.
        // Asal app me ye logged-in user ki auth UUID hogi.
        const val ME_ID = "11111111-1111-1111-1111-111111111111"
        const val ME_NAME = "Alex Johnson"
        const val BUCKET_CHAT_MEDIA = "chat-media"
    }
}
