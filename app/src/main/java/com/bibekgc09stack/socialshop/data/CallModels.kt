package com.bibekgc09stack.socialshop.data

data class Contact(
    val id: String,
    val name: String,
    val avatar: String,
    val phone: String,
    val status: String,
    val isOnline: Boolean,
)

data class ChatMessage(
    val id: String,
    val fromMe: Boolean,
    val text: String = "",
    val imageUri: String? = null,
    val videoUri: String? = null,
    val timeLabel: String,
)

data class CallLog(
    val id: String,
    val contactId: String,
    val isVideo: Boolean,
    val direction: String, // "Incoming" | "Outgoing" | "Missed"
    val dateLabel: String,
    val durationLabel: String,
)

data class ActiveCall(
    val contactId: String,
    val isVideo: Boolean,
    val isMuted: Boolean = false,
    val isCameraOff: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isScreenSharing: Boolean = false,
    val roomId: String = "",
    val isCaller: Boolean = false,
)

data class CallSettings(
    val darkMode: Boolean = false,
    val notifications: Boolean = true,
    val sounds: Boolean = true,
    val vibration: Boolean = false,
    val ringtone: String = "Default",
)

object CallMockData {

    val contacts: List<Contact> = listOf(
        Contact(
            id = "c1", name = "Mom", phone = "+91 98111 22334",
            avatar = "https://ui-avatars.com/api/?name=Mom&background=128C7E&color=fff",
            status = "online", isOnline = true,
        ),
        Contact(
            id = "c2", name = "Priya Sharma", phone = "+91 99887 77665",
            avatar = "https://ui-avatars.com/api/?name=Priya+Sharma&background=E91E63&color=fff",
            status = "online", isOnline = true,
        ),
        Contact(
            id = "c3", name = "Rahul Verma", phone = "+91 98765 43210",
            avatar = "https://ui-avatars.com/api/?name=Rahul+Verma&background=F97316&color=fff",
            status = "last seen today at 9:41 AM", isOnline = false,
        ),
        Contact(
            id = "c4", name = "Sneha Patel", phone = "+91 97654 32109",
            avatar = "https://ui-avatars.com/api/?name=Sneha+Patel&background=7C3AED&color=fff",
            status = "online", isOnline = true,
        ),
        Contact(
            id = "c5", name = "Amit Kumar", phone = "+91 96543 21098",
            avatar = "https://ui-avatars.com/api/?name=Amit+Kumar&background=2196F3&color=fff",
            status = "last seen yesterday", isOnline = false,
        ),
        Contact(
            id = "c6", name = "Dad", phone = "+91 95432 10987",
            avatar = "https://ui-avatars.com/api/?name=Dad&background=16A34A&color=fff",
            status = "last seen today at 8:15 AM", isOnline = false,
        ),
    )

    val initialChats: Map<String, List<ChatMessage>> = mapOf(
        "c2" to listOf(
            ChatMessage(id = "m1", fromMe = false, text = "Hi! Are you free to talk?", timeLabel = "10:02"),
            ChatMessage(id = "m2", fromMe = true, text = "Yes, video call me in 10 minutes", timeLabel = "10:04"),
            ChatMessage(id = "m3", fromMe = false, text = "Done! Waiting for your call", timeLabel = "10:05"),
        ),
        "c3" to listOf(
            ChatMessage(id = "m4", fromMe = false, text = "Bhai photo bhej de", timeLabel = "09:15"),
            ChatMessage(id = "m5", fromMe = true, text = "Bhej diya, check kar", timeLabel = "09:21"),
        ),
        "c1" to listOf(
            ChatMessage(id = "m6", fromMe = false, text = "Beta khana kha liya?", timeLabel = "08:30"),
        ),
    )

    val initialCallLogs: List<CallLog> = listOf(
        CallLog(id = "log1", contactId = "c2", isVideo = true, direction = "Outgoing", dateLabel = "Today, 10:24 AM", durationLabel = "12:40"),
        CallLog(id = "log2", contactId = "c1", isVideo = false, direction = "Incoming", dateLabel = "Today, 9:02 AM", durationLabel = "03:15"),
        CallLog(id = "log3", contactId = "c3", isVideo = true, direction = "Missed", dateLabel = "Yesterday", durationLabel = "Missed"),
        CallLog(id = "log4", contactId = "c4", isVideo = false, direction = "Outgoing", dateLabel = "Yesterday", durationLabel = "07:52"),
        CallLog(id = "log5", contactId = "c5", isVideo = false, direction = "Incoming", dateLabel = "12 Dec", durationLabel = "01:20"),
    )
}
