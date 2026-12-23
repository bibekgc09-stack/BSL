package com.bibekgc09stack.socialshop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibekgc09stack.socialshop.data.ActiveCall
import com.bibekgc09stack.socialshop.data.CallLog
import com.bibekgc09stack.socialshop.data.CallLogDto
import com.bibekgc09stack.socialshop.data.CallMockData
import com.bibekgc09stack.socialshop.data.CallSettings
import com.bibekgc09stack.socialshop.data.CallSignal
import com.bibekgc09stack.socialshop.data.ChatMessage
import com.bibekgc09stack.socialshop.data.Contact
import com.bibekgc09stack.socialshop.data.MessageDto
import com.bibekgc09stack.socialshop.data.SupabaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

data class CallingUiState(
    val contacts: List<Contact> = CallMockData.contacts,
    val chats: Map<String, List<ChatMessage>> = CallMockData.initialChats,
    val callLogs: List<CallLog> = CallMockData.initialCallLogs,
    val activeCall: ActiveCall? = null,
    val incomingCall: Contact? = null,
    val incomingRoomId: String = "",
    val incomingIsVideo: Boolean = true,
    val settings: CallSettings = CallSettings(),
    val toastMessage: String? = null,
    val toastId: Int = 0,
)

/**
 * VideoCall app ka ViewModel.
 *
 * Supabase keys configured hon to [bindSupabase] database se contacts/messages/
 * call-logs load karta hai, Realtime se naye messages aur call signals sunta hai,
 * aur bheje gaye messages/photo/video + call events database/broadcast par daalta hai.
 * Keys na hon to sab kuch pehle jaise demo mode me chalta hai (koi crash nahi).
 */
class CallingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CallingUiState())
    val uiState: StateFlow<CallingUiState> = _uiState.asStateFlow()

    private var replyIndex = 0
    private val replies = listOf(
        "Got it!",
        "Awesome, thanks for sharing!",
        "Let's talk on call in a bit",
        "Nice photo!",
        "Done, received it.",
    )

    private var supabaseRepo: SupabaseRepository? = null
    private var supabaseBound = false

    val isLiveSupabase: Boolean get() = supabaseRepo?.isConfigured == true

    fun bindSupabase(repository: SupabaseRepository) {
        if (supabaseBound) return
        supabaseBound = true
        supabaseRepo = repository
        if (!repository.isConfigured) return
        viewModelScope.launch {
            try {
                val profiles = repository.fetchProfiles()
                if (profiles.isNotEmpty()) {
                    _uiState.update { it.copy(contacts = profiles) }
                }
                val chats = repository.fetchMessages()
                if (chats.isNotEmpty()) {
                    _uiState.update { it.copy(chats = chats) }
                }
                val logs = repository.fetchCallLogs()
                if (logs.isNotEmpty()) {
                    _uiState.update { it.copy(callLogs = logs) }
                }
                launch {
                    repository.subscribeIncomingMessages()
                    repository.incomingMessagesFlow()?.collect { dto ->
                        if (dto.senderId == SupabaseRepository.ME_ID) return@collect
                        appendMessage(
                            dto.senderId,
                            ChatMessage(
                                id = dto.id ?: newId(),
                                fromMe = false,
                                text = dto.text,
                                imageUri = dto.imageUrl,
                                videoUri = dto.videoUrl,
                                timeLabel = nowTime(),
                            ),
                        )
                    }
                }
                launch {
                    repository.subscribeIncomingSignals()
                    repository.incomingSignalsFlow()?.collect { signal ->
                        handleSignal(signal)
                    }
                }
            } catch (e: Exception) {
                showToast("Supabase load failed — continuing in demo mode")
            }
        }
    }

    fun contactById(id: String): Contact? =
        _uiState.value.contacts.find { it.id == id }

    fun messagesFor(contactId: String): List<ChatMessage> =
        _uiState.value.chats[contactId] ?: emptyList()

    // ---------- Chat ----------

    fun sendText(contactId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        appendMessage(contactId, ChatMessage(id = newId(), fromMe = true, text = trimmed, timeLabel = nowTime()))
        val repo = supabaseRepo
        if (repo != null && repo.isConfigured) {
            viewModelScope.launch {
                runCatching {
                    val dto = MessageDto(senderId = SupabaseRepository.ME_ID, receiverId = contactId, text = trimmed)
                    repo.insertMessage(dto)
                    repo.broadcastMessage(dto)
                }
            }
        } else {
            scheduleReply(contactId, wasMedia = false)
        }
    }

    fun sendMedia(contactId: String, uri: String, isVideo: Boolean) {
        appendMessage(
            contactId,
            ChatMessage(
                id = newId(),
                fromMe = true,
                imageUri = if (isVideo) null else uri,
                videoUri = if (isVideo) uri else null,
                timeLabel = nowTime(),
            ),
        )
        val repo = supabaseRepo
        if (repo != null && repo.isConfigured) {
            viewModelScope.launch {
                runCatching {
                    val publicUrl = withContext(Dispatchers.IO) { repo.uploadMedia(uri, isVideo) } ?: uri
                    val dto = MessageDto(
                        senderId = SupabaseRepository.ME_ID,
                        receiverId = contactId,
                        text = "",
                        imageUrl = if (isVideo) null else publicUrl,
                        videoUrl = if (isVideo) publicUrl else null,
                    )
                    repo.insertMessage(dto)
                    repo.broadcastMessage(dto)
                }
            }
        } else {
            scheduleReply(contactId, wasMedia = true)
        }
    }

    private fun appendMessage(contactId: String, message: ChatMessage) {
        _uiState.update { state ->
            val updated = (state.chats[contactId] ?: emptyList()) + message
            state.copy(chats = state.chats + (contactId to updated))
        }
    }

    private fun scheduleReply(contactId: String, wasMedia: Boolean) {
        viewModelScope.launch {
            delay(1300)
            val reply = if (wasMedia) {
                "Got it, thanks for sharing!"
            } else {
                val text = replies[replyIndex % replies.size]
                replyIndex += 1
                text
            }
            appendMessage(
                contactId,
                ChatMessage(id = newId(), fromMe = false, text = reply, timeLabel = nowTime()),
            )
        }
    }

    // ---------- Calls ----------

    fun startCall(contact: Contact, isVideo: Boolean) {
        val roomId = UUID.randomUUID().toString()
        _uiState.update { it.copy(activeCall = ActiveCall(contactId = contact.id, isVideo = isVideo, roomId = roomId, isCaller = true)) }
        broadcastSignalTo(contact.id, CallSignal(
            type = "offer",
            senderId = SupabaseRepository.ME_ID,
            senderName = SupabaseRepository.ME_NAME,
            senderAvatar = "https://ui-avatars.com/api/?name=Alex+Johnson&background=128C7E&color=fff",
            isVideo = isVideo,
            roomId = roomId,
        ))
    }

    fun toggleMute() = updateActiveCall { it.copy(isMuted = !it.isMuted) }

    fun toggleCamera() = updateActiveCall { it.copy(isCameraOff = !it.isCameraOff) }

    fun toggleSpeaker() = updateActiveCall { it.copy(isSpeakerOn = !it.isSpeakerOn) }

    fun setScreenSharing(sharing: Boolean) =
        updateActiveCall { it.copy(isScreenSharing = sharing) }

    private fun updateActiveCall(transform: (ActiveCall) -> ActiveCall) {
        _uiState.update { state ->
            val current = state.activeCall ?: return@update state
            state.copy(activeCall = transform(current))
        }
    }

    fun endCall(durationLabel: String) {
        val active = _uiState.value.activeCall ?: return
        val direction = if (active.isCaller) "Outgoing" else "Incoming"
        val log = CallLog(
            id = newId(),
            contactId = active.contactId,
            isVideo = active.isVideo,
            direction = direction,
            dateLabel = "Just now",
            durationLabel = durationLabel,
        )
        _uiState.update { it.copy(activeCall = null, callLogs = listOf(log) + it.callLogs) }
        val repo = supabaseRepo
        if (repo != null && repo.isConfigured) {
            viewModelScope.launch {
                runCatching {
                    repo.insertCallLog(
                        CallLogDto(
                            callerId = SupabaseRepository.ME_ID,
                            receiverId = active.contactId,
                            isVideo = active.isVideo,
                            direction = direction,
                            durationSec = parseDurationSeconds(durationLabel),
                        )
                    )
                    repo.broadcastSignal(
                        active.contactId,
                        CallSignal(
                            type = "end",
                            senderId = SupabaseRepository.ME_ID,
                            senderName = SupabaseRepository.ME_NAME,
                            isVideo = active.isVideo,
                            roomId = active.roomId,
                        ),
                    )
                }
            }
        }
    }

    // ---------- Incoming call ----------

    fun simulateIncoming() {
        if (_uiState.value.activeCall != null || _uiState.value.incomingCall != null) return
        val contact = _uiState.value.contacts.firstOrNull { it.id == "c2" }
            ?: _uiState.value.contacts.firstOrNull()
            ?: return
        _uiState.update { it.copy(incomingCall = contact) }
    }

    fun acceptIncoming() {
        val state = _uiState.value
        val contact = state.incomingCall ?: return
        val roomId = state.incomingRoomId
        val isVideo = state.incomingIsVideo
        val contactKnown = state.contacts.any { it.id == contact.id }
        _uiState.update {
            it.copy(
                contacts = if (contactKnown) it.contacts else it.contacts + contact,
                incomingCall = null,
                incomingRoomId = "",
                incomingIsVideo = true,
                activeCall = ActiveCall(
                    contactId = contact.id,
                    isVideo = isVideo,
                    roomId = roomId,
                    isCaller = false,
                ),
            )
        }
        broadcastSignalTo(
            contact.id,
            CallSignal(
                type = "accept",
                senderId = SupabaseRepository.ME_ID,
                senderName = SupabaseRepository.ME_NAME,
                isVideo = isVideo,
                roomId = roomId,
            ),
        )
    }

    fun declineIncoming() {
        val state = _uiState.value
        val contact = state.incomingCall ?: return
        val isVideo = state.incomingIsVideo
        val roomId = state.incomingRoomId
        val log = CallLog(
            id = newId(),
            contactId = contact.id,
            isVideo = isVideo,
            direction = "Missed",
            dateLabel = "Just now",
            durationLabel = "Missed",
        )
        _uiState.update {
            it.copy(
                incomingCall = null,
                incomingRoomId = "",
                incomingIsVideo = true,
                callLogs = listOf(log) + it.callLogs,
            )
        }
        broadcastSignalTo(
            contact.id,
            CallSignal(
                type = "decline",
                senderId = SupabaseRepository.ME_ID,
                senderName = SupabaseRepository.ME_NAME,
                isVideo = isVideo,
                roomId = roomId,
            ),
        )
        showToast("Call declined")
    }

    private fun handleSignal(signal: CallSignal) {
        when (signal.type) {
            "offer" -> {
                if (_uiState.value.activeCall == null && _uiState.value.incomingCall == null) {
                    val contact = _uiState.value.contacts.find { it.id == signal.senderId }
                        ?: Contact(
                            id = signal.senderId,
                            name = signal.senderName.ifBlank { "Unknown" },
                            avatar = signal.senderAvatar,
                            phone = "",
                            status = "online",
                            isOnline = true,
                        )
                    _uiState.update {
                        it.copy(
                            incomingCall = contact,
                            incomingRoomId = signal.roomId,
                            incomingIsVideo = signal.isVideo,
                        )
                    }
                }
            }
            "accept" -> showToast("Call connected")
            "decline" -> {
                _uiState.update { it.copy(activeCall = null) }
                showToast("Call declined")
            }
            "end" -> {
                _uiState.update { it.copy(activeCall = null) }
                showToast("Call ended")
            }
        }
    }

    private fun broadcastSignalTo(receiverId: String, signal: CallSignal) {
        val repo = supabaseRepo ?: return
        if (!repo.isConfigured) return
        viewModelScope.launch {
            runCatching { repo.broadcastSignal(receiverId, signal) }
        }
    }

    // ---------- Settings ----------

    fun updateSettings(transform: (CallSettings) -> CallSettings) {
        _uiState.update { it.copy(settings = transform(it.settings)) }
    }

    // ---------- Toast ----------

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message, toastId = it.toastId + 1) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun parseDurationSeconds(label: String): Int {
        val parts = label.split(":")
        if (parts.size != 2) return 0
        val minutes = parts[0].toIntOrNull() ?: 0
        val seconds = parts[1].toIntOrNull() ?: 0
        return minutes * 60 + seconds
    }

    private fun newId(): String = System.nanoTime().toString()

    private fun nowTime(): String =
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Calendar.getInstance().time)
}
