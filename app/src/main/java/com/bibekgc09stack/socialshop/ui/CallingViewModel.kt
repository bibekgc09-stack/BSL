package com.bibekgc09stack.socialshop.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bibekgc09stack.socialshop.data.ActiveCall
import com.bibekgc09stack.socialshop.data.CallLog
import com.bibekgc09stack.socialshop.data.CallMockData
import com.bibekgc09stack.socialshop.data.CallSettings
import com.bibekgc09stack.socialshop.data.ChatMessage
import com.bibekgc09stack.socialshop.data.Contact
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CallingUiState(
    val contacts: List<Contact> = CallMockData.contacts,
    val chats: Map<String, List<ChatMessage>> = CallMockData.initialChats,
    val callLogs: List<CallLog> = CallMockData.initialCallLogs,
    val activeCall: ActiveCall? = null,
    val incomingCall: Contact? = null,
    val settings: CallSettings = CallSettings(),
    val toastMessage: String? = null,
    val toastId: Int = 0,
)

/**
 * VideoCall app ka ViewModel — contacts, chats, call logs, active call aur
 * settings sab yahan StateFlow me rehte hain. Screens sirf observe karti hain.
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

    fun contactById(id: String): Contact? =
        _uiState.value.contacts.find { it.id == id }

    fun messagesFor(contactId: String): List<ChatMessage> =
        _uiState.value.chats[contactId] ?: emptyList()

    // ---------- Chat ----------

    fun sendText(contactId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        appendMessage(contactId, ChatMessage(id = newId(), fromMe = true, text = trimmed, timeLabel = nowTime()))
        scheduleReply(contactId, wasMedia = false)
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
        scheduleReply(contactId, wasMedia = true)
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
        _uiState.update { it.copy(activeCall = ActiveCall(contactId = contact.id, isVideo = isVideo)) }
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
        val log = CallLog(
            id = newId(),
            contactId = active.contactId,
            isVideo = active.isVideo,
            direction = "Outgoing",
            dateLabel = "Just now",
            durationLabel = durationLabel,
        )
        _uiState.update { it.copy(activeCall = null, callLogs = listOf(log) + it.callLogs) }
    }

    // ---------- Incoming call (demo simulation) ----------

    fun simulateIncoming() {
        if (_uiState.value.activeCall != null || _uiState.value.incomingCall != null) return
        val contact = _uiState.value.contacts.firstOrNull { it.id == "c2" }
            ?: _uiState.value.contacts.firstOrNull()
            ?: return
        _uiState.update { it.copy(incomingCall = contact) }
    }

    fun acceptIncoming() {
        val contact = _uiState.value.incomingCall ?: return
        _uiState.update {
            it.copy(
                incomingCall = null,
                activeCall = ActiveCall(contactId = contact.id, isVideo = true),
            )
        }
    }

    fun declineIncoming() {
        val contact = _uiState.value.incomingCall ?: return
        val log = CallLog(
            id = newId(),
            contactId = contact.id,
            isVideo = true,
            direction = "Missed",
            dateLabel = "Just now",
            durationLabel = "Missed",
        )
        _uiState.update { it.copy(incomingCall = null, callLogs = listOf(log) + it.callLogs) }
        showToast("Call declined")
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

    private fun newId(): String = System.nanoTime().toString()

    private fun nowTime(): String =
        SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Calendar.getInstance().time)
}
