package com.bibekgc09stack.socialshop.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bibekgc09stack.socialshop.data.CallLog
import com.bibekgc09stack.socialshop.data.Contact
import com.bibekgc09stack.socialshop.ui.CallingViewModel
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.AvatarCircle
import com.bibekgc09stack.socialshop.ui.components.EntranceBox
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CallsListScreen(viewModel: CallingViewModel, onOpenChat: (String) -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val firstOnline = uiState.contacts.firstOrNull { it.isOnline } ?: uiState.contacts.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(title = "VideoCall", subtitle = "Recent calls")

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                color = PrimaryBlue,
                shape = RoundedCornerShape(50.dp),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .weight(1f)
                    .bouncyClick {
                        if (firstOnline != null) viewModel.startCall(firstOnline, isVideo = true)
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(text = "New video call", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(50.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .bouncyClick { viewModel.simulateIncoming() },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = PrimaryBlue,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(text = "Incoming demo", color = InkText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text(
                    text = "Recent",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkText,
                    modifier = Modifier.padding(vertical = 6.dp),
                )
            }
            if (uiState.callLogs.isEmpty()) {
                item {
                    Text(
                        text = "No calls yet. Start a call from Contacts.",
                        color = TextGrey,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                }
            }
            itemsIndexed(uiState.callLogs, key = { _, log -> log.id }) { index, log ->
                val contact = viewModel.contactById(log.contactId)
                if (contact != null) {
                    EntranceBox(index = index, modifier = Modifier.animateItem()) {
                        CallLogRow(
                            contact = contact,
                            log = log,
                            onRowClick = { onOpenChat(contact.id) },
                            onVideoCall = { viewModel.startCall(contact, isVideo = true) },
                            onVoiceCall = { viewModel.startCall(contact, isVideo = false) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CallLogRow(
    contact: Contact,
    log: CallLog,
    onRowClick: () -> Unit,
    onVideoCall: () -> Unit,
    onVoiceCall: () -> Unit,
) {
    val missed = log.direction == "Missed"
    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick { onRowClick() },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                AvatarCircle(url = contact.avatar, sizeDp = 52)
                if (contact.isOnline) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF25D366))
                            .padding(2.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (missed) Color(0xFFDC2626) else InkText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = when (log.direction) {
                            "Missed" -> "↙"
                            "Incoming" -> "↓"
                            else -> "↑"
                        },
                        color = if (missed) Color(0xFFDC2626) else Color(0xFF128C7E),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (missed) "${log.dateLabel} • Missed" else "${log.dateLabel} • ${log.durationLabel}",
                        fontSize = 12.sp,
                        color = TextGrey,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(onClick = onVideoCall) {
                Icon(
                    imageVector = Icons.Filled.Videocam,
                    contentDescription = "Video call",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(onClick = onVoiceCall) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = "Voice call",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
