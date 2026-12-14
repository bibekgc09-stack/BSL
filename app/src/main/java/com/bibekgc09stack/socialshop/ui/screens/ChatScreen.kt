package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.data.ChatMessage
import com.bibekgc09stack.socialshop.ui.CallingViewModel
import com.bibekgc09stack.socialshop.ui.components.AvatarCircle
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.GradientPrimary
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@Composable
fun ChatScreen(viewModel: CallingViewModel, contactId: String, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val contact = viewModel.contactById(contactId) ?: return
    val messages = uiState.chats[contactId] ?: emptyList()

    var text by remember { mutableStateOf("") }
    var attachOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    // Gallery se asal photo / video chunne ke launchers
    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        attachOpen = false
        if (uri != null) viewModel.sendMedia(contactId, uri.toString(), isVideo = false)
    }
    val videoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        attachOpen = false
        if (uri != null) viewModel.sendMedia(contactId, uri.toString(), isVideo = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFECE5DD)),
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(GradientPrimary),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                AvatarCircle(url = contact.avatar, sizeDp = 40)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = contact.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(
                        text = if (contact.isOnline) "online" else contact.status,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
                IconButton(onClick = { viewModel.startCall(contact, isVideo = true) }) {
                    Icon(imageVector = Icons.Filled.Videocam, contentDescription = "Video call", tint = Color.White)
                }
                IconButton(onClick = { viewModel.startCall(contact, isVideo = false) }) {
                    Icon(imageVector = Icons.Filled.Call, contentDescription = "Voice call", tint = Color.White)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(text = "Say hello to ${contact.name}", color = TextGrey, fontSize = 14.sp)
                    }
                }
            }
            items(messages, key = { it.id }) { message ->
                MessageBubble(message = message, contactAvatar = contact.avatar)
            }
        }

        // Attach options (photo / video bhejne ke liye)
        AnimatedVisibility(visible = attachOpen) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(50.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.bouncyClick { photoLauncher.launch("image/*") },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(imageVector = Icons.Filled.PhotoCamera, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(text = "Photo", color = InkText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(50.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.bouncyClick { videoLauncher.launch("video/*") },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(imageVector = Icons.Filled.Videocam, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(text = "Video", color = InkText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Input bar
        Surface(color = Color.White, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .bouncyClick { attachOpen = !attachOpen }
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD9FDD3)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "Attach photo or video", tint = PrimaryBlue, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    color = Color(0xFFF1F2FA),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        maxLines = 4,
                        textStyle = TextStyle(color = InkText, fontSize = 15.sp),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                        decorationBox = { inner ->
                            Box {
                                if (text.isEmpty()) {
                                    Text(text = "Message...", color = TextGrey, fontSize = 15.sp)
                                }
                                inner()
                            }
                        },
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .bouncyClick {
                            if (text.isNotBlank()) {
                                viewModel.sendText(contactId, text)
                                text = ""
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else {
                                viewModel.showToast("Hold the mic to record a voice message")
                            }
                        }
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(PrimaryBlue),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (text.isBlank()) Icons.Filled.Mic else Icons.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage, contactAvatar: String) {
    val fromMe = message.fromMe
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (fromMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (!fromMe) {
            AvatarCircle(url = contactAvatar, sizeDp = 28)
            Spacer(modifier = Modifier.width(8.dp))
        }
        Surface(
            color = if (fromMe) PrimaryBlue else Color.White,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (fromMe) 18.dp else 4.dp,
                bottomEnd = if (fromMe) 4.dp else 18.dp,
            ),
            shadowElevation = if (fromMe) 1.dp else 1.dp,
            modifier = Modifier.sizeIn(maxWidth = 300.dp),
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                if (message.imageUri != null) {
                    AsyncImage(
                        model = message.imageUri,
                        contentDescription = "Shared photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .sizeIn(maxWidth = 220.dp, maxHeight = 220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEDEFF7)),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                if (message.videoUri != null) {
                    Box(
                        modifier = Modifier
                            .size(210.dp, 130.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Shared video",
                            tint = Color.White,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "🎬 Video", color = if (fromMe) Color.White.copy(alpha = 0.85f) else TextGrey, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                }
                if (message.text.isNotEmpty()) {
                    Text(
                        text = message.text,
                        color = if (fromMe) Color.White else InkText,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = message.timeLabel,
                    color = if (fromMe) Color.White.copy(alpha = 0.75f) else TextGrey,
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.End),
                )
            }
        }
    }
}
