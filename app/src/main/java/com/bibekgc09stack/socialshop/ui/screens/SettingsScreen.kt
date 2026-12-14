package com.bibekgc09stack.socialshop.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings as AndroidSettings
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.bibekgc09stack.socialshop.BuildConfig
import com.bibekgc09stack.socialshop.ui.CallingViewModel
import com.bibekgc09stack.socialshop.ui.components.AppHeader
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.theme.InkText
import com.bibekgc09stack.socialshop.ui.theme.LightGreyBg
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SuccessGreen
import com.bibekgc09stack.socialshop.ui.theme.TextGrey

@Composable
fun SettingsScreen(viewModel: CallingViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val settings = uiState.settings
    val context = LocalContext.current
    var selectedMenu by remember { mutableStateOf<String?>(null) }
    var showLogout by remember { mutableStateOf(false) }
    var showRingtone by remember { mutableStateOf(false) }

    val cameraGranted = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
    }
    val micGranted = remember {
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightGreyBg),
    ) {
        AppHeader(title = "Settings", subtitle = "App settings")

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = "https://ui-avatars.com/api/?name=You&background=128C7E&color=fff",
                            contentDescription = "Your profile",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEDEFF7)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "You", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = InkText)
                            Text(text = "+91 98111 22334", fontSize = 13.sp, color = TextGrey)
                        }
                        TextButton(onClick = { selectedMenu = "Edit Profile" }) {
                            Text(text = "Edit", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        SettingSwitchRow(
                            emoji = "🌙",
                            title = "Dark mode",
                            subtitle = "Easy on the eyes at night",
                            checked = settings.darkMode,
                            onCheckedChange = { checked ->
                                viewModel.updateSettings { it.copy(darkMode = checked) }
                            },
                        )
                        HorizontalDivider(color = Color(0xFFEEF0F6), modifier = Modifier.padding(horizontal = 18.dp))
                        SettingSwitchRow(
                            icon = Icons.Filled.Notifications,
                            title = "Notifications",
                            subtitle = "Get alerts for incoming calls",
                            checked = settings.notifications,
                            onCheckedChange = { checked ->
                                viewModel.updateSettings { it.copy(notifications = checked) }
                            },
                        )
                        HorizontalDivider(color = Color(0xFFEEF0F6), modifier = Modifier.padding(horizontal = 18.dp))
                        SettingSwitchRow(
                            icon = Icons.Filled.VolumeUp,
                            title = "Call sounds",
                            subtitle = "Ringtone and call tones",
                            checked = settings.sounds,
                            onCheckedChange = { checked ->
                                viewModel.updateSettings { it.copy(sounds = checked) }
                            },
                        )
                        HorizontalDivider(color = Color(0xFFEEF0F6), modifier = Modifier.padding(horizontal = 18.dp))
                        SettingSwitchRow(
                            emoji = "📳",
                            title = "Vibration",
                            subtitle = "Vibrate on incoming calls",
                            checked = settings.vibration,
                            onCheckedChange = { checked ->
                                viewModel.updateSettings { it.copy(vibration = checked) }
                            },
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD9FDD3)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(text = "🗄️", fontSize = 18.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Supabase backend", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = InkText)
                            Text(
                                text = if (BuildConfig.SUPABASE_CONFIGURED) "Connected — live data mode" else "Demo mode — add keys in local.properties",
                                fontSize = 12.sp,
                                color = if (BuildConfig.SUPABASE_CONFIGURED) SuccessGreen else TextGrey,
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .bouncyClick { showRingtone = true }
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 15.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE0E7FF)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = "🎵", fontSize = 18.sp)
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Ringtone", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = InkText)
                                Text(text = settings.ringtone, fontSize = 12.sp, color = TextGrey)
                            }
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = TextGrey,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        HorizontalDivider(color = Color(0xFFEEF0F6), modifier = Modifier.padding(horizontal = 18.dp))
                        PermissionRow(label = "Camera", granted = cameraGranted)
                        HorizontalDivider(color = Color(0xFFEEF0F6), modifier = Modifier.padding(horizontal = 18.dp))
                        PermissionRow(label = "Microphone", granted = micGranted)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null),
                                )
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(50.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .height(50.dp),
                        ) {
                            Text(text = "Open app settings", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                    }
                }
            }

            item {
                Text(
                    text = "VideoCall v1.0.0",
                    fontSize = 13.sp,
                    color = TextGrey,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }

            item {
                OutlinedButton(
                    onClick = { showLogout = true },
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(text = "Log out", color = Color(0xFFDC2626), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (selectedMenu != null) {
        AlertDialog(
            onDismissRequest = { selectedMenu = null },
            title = { Text(text = selectedMenu ?: "") },
            text = { Text("This feature is coming soon.") },
            confirmButton = {
                TextButton(onClick = { selectedMenu = null }) { Text("OK") }
            },
        )
    }

    if (showRingtone) {
        val options = listOf("Default", "Classic", "Marimba", "None")
        AlertDialog(
            onDismissRequest = { showRingtone = false },
            title = { Text("Choose ringtone") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    options.forEach { option ->
                        val selectedRingtone = settings.ringtone == option
                        Row(
                            modifier = Modifier
                                .bouncyClick {
                                    viewModel.updateSettings { it.copy(ringtone = option) }
                                    showRingtone = false
                                }
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (selectedRingtone) PrimaryBlue else Color.White)
                                    .border(
                                        androidx.compose.ui.unit.Dp(1.5f),
                                        if (selectedRingtone) PrimaryBlue else TextGrey,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (selectedRingtone) {
                                    Text(text = "✓", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = option,
                                fontSize = 15.sp,
                                fontWeight = if (selectedRingtone) FontWeight.Bold else FontWeight.Normal,
                                color = InkText,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRingtone = false }) { Text("Close") }
            },
        )
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text("Log out?") },
            text = { Text("You will be logged out of VideoCall on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogout = false
                        viewModel.showToast("Logged out (demo)")
                    },
                ) { Text("Log out") }
            },
            dismissButton = {
                TextButton(onClick = { showLogout = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector? = null,
    emoji: String? = null,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0E7FF)),
            contentAlignment = Alignment.Center,
        ) {
            if (emoji != null) {
                Text(text = emoji, fontSize = 18.sp)
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = InkText)
            if (subtitle != null) {
                Text(text = subtitle, fontSize = 12.sp, color = TextGrey)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun PermissionRow(label: String, granted: Boolean) {
    Row(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = InkText)
            Text(text = if (granted) "Permission granted" else "Permission not granted", fontSize = 12.sp, color = TextGrey)
        }
        Surface(
            color = if (granted) Color(0xFFDCFCE7) else Color(0xFFF3F4F6),
            shape = RoundedCornerShape(50.dp),
        ) {
            Text(
                text = if (granted) "Granted" else "Denied",
                color = if (granted) SuccessGreen else TextGrey,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}
