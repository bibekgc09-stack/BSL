package com.bibekgc09stack.socialshop.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.bibekgc09stack.socialshop.ScreenShareService
import com.bibekgc09stack.socialshop.data.Contact
import com.bibekgc09stack.socialshop.data.RealtimeCallSession
import com.bibekgc09stack.socialshop.ui.CallingViewModel
import com.bibekgc09stack.socialshop.ui.components.AvatarCircle
import com.bibekgc09stack.socialshop.ui.components.bouncyClick
import com.bibekgc09stack.socialshop.ui.formatCallDuration
import com.bibekgc09stack.socialshop.ui.saveScreenshot
import com.bibekgc09stack.socialshop.ui.theme.GradientPrimary
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import kotlinx.coroutines.delay
import org.webrtc.SurfaceViewRenderer

/**
 * 1-to-1 call screen — video aur voice dono ke liye.
 * Native WebRTC media Cloudflare signaling room se connect hota hai; MediaProjection
 * screen share video track par chadhta hai. Controls asal state/media track controls hain.
 */
@Composable
fun CallScreen(viewModel: CallingViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val call = uiState.activeCall ?: return
    val contact = viewModel.contactById(call.contactId) ?: Contact(
        id = call.contactId,
        name = "Unknown",
        avatar = "",
        phone = "",
        status = "",
        isOnline = false,
    )
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    LaunchedEffect(call.isSpeakerOn) {
        audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
        audioManager.isSpeakerphoneOn = call.isSpeakerOn
    }
    DisposableEffect(Unit) {
        onDispose {
            ScreenShareService.stop(context)
            audioManager.isSpeakerphoneOn = false
            audioManager.mode = AudioManager.MODE_NORMAL
        }
    }

    var seconds by remember(call.contactId) { mutableStateOf(0) }
    LaunchedEffect(call.contactId) {
        while (true) {
            delay(1000)
            seconds++
        }
    }

    // Camera/mic permissions — zarurat ho to system dialog, deny ho to app toast karke aage badhta hai
    var permissionsGranted by remember(call.contactId, call.isVideo) {
        mutableStateOf(
            (!call.isVideo || ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        permissionsGranted = result.values.all { it }
        if (!permissionsGranted) viewModel.showToast("Camera and microphone permission are required for calls")
    }
    LaunchedEffect(call.contactId, call.isVideo) {
        val needed = mutableListOf<String>()
        if (call.isVideo && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.CAMERA)
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            needed.add(Manifest.permission.RECORD_AUDIO)
        }
        if (needed.isNotEmpty()) permissionLauncher.launch(needed.toTypedArray())
    }

    var connectionStatus by remember(call.roomId) { mutableStateOf("Preparing call") }
    var realtimeSession by remember(call.roomId) { mutableStateOf<RealtimeCallSession?>(null) }
    var remoteRenderer by remember(call.roomId) { mutableStateOf<SurfaceViewRenderer?>(null) }
    var localRenderer by remember(call.roomId) { mutableStateOf<SurfaceViewRenderer?>(null) }
    LaunchedEffect(call.roomId, permissionsGranted) {
        if (permissionsGranted && call.roomId.isNotBlank() && realtimeSession == null) {
            runCatching {
                RealtimeCallSession(
                    context = context,
                    roomId = call.roomId,
                    displayName = "BSL user",
                    initiator = call.isCaller,
                    isVideo = call.isVideo,
                    onState = { status -> mainHandler.post { connectionStatus = status } },
                    onScreenShareStopped = {
                        mainHandler.post {
                            ScreenShareService.stop(context)
                            viewModel.setScreenSharing(false)
                            viewModel.showToast("Screen sharing stopped")
                        }
                    },
                )
            }.onSuccess { realtimeSession = it }
                .onFailure { connectionStatus = "Call setup failed: ${it.message}" }
        } else if (call.roomId.isBlank()) {
            connectionStatus = "Call room is missing — update the app and try again"
        }
    }
    DisposableEffect(realtimeSession) {
        onDispose { realtimeSession?.close() }
    }
    LaunchedEffect(realtimeSession, remoteRenderer, localRenderer) {
        remoteRenderer?.let { realtimeSession?.attachRemoteRenderer(it) }
        localRenderer?.let { realtimeSession?.attachLocalRenderer(it) }
    }
    LaunchedEffect(realtimeSession, call.isMuted, call.isCameraOff, call.isScreenSharing) {
        realtimeSession?.setMicrophoneEnabled(!call.isMuted)
        if (!call.isScreenSharing) realtimeSession?.setCameraEnabled(!call.isCameraOff)
    }

    // Screen share: pehle MediaProjection consent, phir foreground service start (Android 14+ rule)
    val projectionManager = remember {
        context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
    }
    val screenShareLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val permissionData = result.data
            if (permissionData == null) {
                viewModel.showToast("Screen share cancelled")
            } else {
                ScreenShareService.start(context) {
                    mainHandler.post {
                        val started = realtimeSession?.startScreenShare(permissionData) == true
                        if (started) {
                            viewModel.setScreenSharing(true)
                            viewModel.showToast("Screen sharing started")
                        } else {
                            ScreenShareService.stop(context)
                            viewModel.showToast("Screen sharing is not available for this call")
                        }
                    }
                }
            }
        } else {
            viewModel.showToast("Screen share cancelled")
        }
    }
    fun onShareClick() {
        if (call.isScreenSharing) {
            realtimeSession?.stopScreenShare()
            viewModel.setScreenSharing(false)
            ScreenShareService.stop(context)
            viewModel.showToast("Screen sharing stopped")
        } else if (!call.isVideo) {
            viewModel.showToast("Screen sharing is available in video calls")
        } else {
            screenShareLauncher.launch(projectionManager.createScreenCaptureIntent())
        }
    }
    fun onScreenshot() {
        val activity = context as? Activity
        val saved = if (activity != null) saveScreenshot(activity) else false
        viewModel.showToast(if (saved) "Screenshot saved to Gallery" else "Screenshot failed")
    }

    // Partner video slow zoom entrance
    val videoScale = remember(call.contactId) { Animatable(1.12f) }
    LaunchedEffect(call.contactId) {
        videoScale.animateTo(
            1f,
            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // ---- Background layer ----
        when {
            call.isVideo -> {
                AndroidView(
                    factory = { viewContext -> SurfaceViewRenderer(viewContext).also { remoteRenderer = it } },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(scaleX = videoScale.value, scaleY = videoScale.value),
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                            )
                        ),
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF075E54), Color(0xFF0B141A))
                            )
                        ),
                )
            }
        }

        // ---- Top info: video me naam + timer, voice me center avatar ----
        if (call.isVideo) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 44.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = contact.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = formatCallDuration(seconds), color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
                Text(text = connectionStatus, color = Color.White.copy(alpha = 0.75f), fontSize = 11.sp)
                if (call.isScreenSharing) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(50.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ScreenShare,
                                contentDescription = null,
                                tint = Color(0xFF25D366),
                                modifier = Modifier.size(14.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "You are sharing your screen",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AvatarCircle(url = contact.avatar, sizeDp = 130)
                Spacer(modifier = Modifier.height(18.dp))
                Text(text = contact.name, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatCallDuration(seconds),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 15.sp,
                )
                Text(text = connectionStatus, color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                if (!call.isMuted) {
                    Spacer(modifier = Modifier.height(18.dp))
                    VoiceWaveform()
                }
            }
        }

        // ---- Self view (PiP) — sirf video call me, screen share ke time nahi ----
        if (call.isVideo && !call.isScreenSharing) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 110.dp, end = 16.dp)
                    .size(104.dp, 140.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF1F2C34))
                    .border(2.dp, Color.White, RoundedCornerShape(22.dp)),
            ) {
                if (call.isCameraOff) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VideocamOff,
                            contentDescription = "Camera off",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "Camera off", color = Color.White, fontSize = 10.sp)
                    }
                } else {
                    AndroidView(
                        factory = { viewContext -> SurfaceViewRenderer(viewContext).also { localRenderer = it } },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(50.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = "You",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }

        // ---- Controls ----
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ControlButton(
                    icon = if (call.isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                    label = "Mute",
                    backgroundColor = if (call.isMuted) Color(0xFFE11D48) else Color.White.copy(alpha = 0.22f),
                    onClick = {
                        viewModel.toggleMute()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                )
                if (call.isVideo && !call.isScreenSharing) {
                    ControlButton(
                        icon = Icons.Filled.Refresh,
                        label = "Flip",
                        backgroundColor = Color.White.copy(alpha = 0.22f),
                        onClick = { realtimeSession?.switchCamera() },
                    )
                }
                ControlButton(
                    icon = if (call.isSpeakerOn) Icons.Filled.VolumeUp else Icons.Filled.VolumeOff,
                    label = "Speaker",
                    backgroundColor = if (call.isSpeakerOn) PrimaryBlue else Color.White.copy(alpha = 0.22f),
                    onClick = {
                        viewModel.toggleSpeaker()
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                )
                ControlButton(
                    icon = Icons.Filled.ScreenShare,
                    label = "Share",
                    backgroundColor = if (call.isScreenSharing) PrimaryBlue else Color.White.copy(alpha = 0.22f),
                    onClick = { onShareClick() },
                )
                ControlButton(
                    icon = Icons.Filled.PhotoCamera,
                    label = "Screenshot",
                    backgroundColor = Color.White.copy(alpha = 0.22f),
                    onClick = { onScreenshot() },
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (call.isVideo && !call.isScreenSharing) {
                    ControlButton(
                        icon = if (call.isCameraOff) Icons.Filled.VideocamOff else Icons.Filled.Videocam,
                        label = "Video",
                        backgroundColor = if (call.isCameraOff) Color(0xFFE11D48) else Color.White.copy(alpha = 0.22f),
                        onClick = {
                            viewModel.toggleCamera()
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                    )
                }
                Box(
                    modifier = Modifier
                        .bouncyClick {
                            viewModel.endCall(formatCallDuration(seconds))
                        }
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE11D48)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CallEnd,
                        contentDescription = "End call",
                        tint = Color.White,
                        modifier = Modifier
                            .size(30.dp)
                            .graphicsLayer(rotationZ = 135f),
                    )
                }
                if (call.isVideo && !call.isScreenSharing) {
                    Box(modifier = Modifier.size(56.dp))
                }
            }
        }
    }
}

@Composable
private fun ControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    backgroundColor: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .bouncyClick { onClick() }
                .size(56.dp)
                .clip(CircleShape)
                .background(backgroundColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(25.dp),
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(text = label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun VoiceWaveform() {
    val infinite = rememberInfiniteTransition(label = "voiceWave")
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(7) { index ->
            val value by infinite.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = androidx.compose.animation.core.tween(
                        durationMillis = 420,
                        delayMillis = index * 90,
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "bar$index",
            )
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(36.dp)
                    .clip(RoundedCornerShape(50.dp))
                    .background(Color(0xFF25D366))
                    .graphicsLayer(scaleY = value),
            )
        }
    }
}

/**
 * Aane wali call ki screen — avatar pulse ring, bada naam, Accept/Decline.
 */
@Composable
fun IncomingCallScreen(viewModel: CallingViewModel, contact: Contact) {
    val infinite = rememberInfiniteTransition(label = "incomingPulse")
    val pulse1 by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse1",
    )
    val pulse2 by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = androidx.compose.animation.core.tween(durationMillis = 900, delayMillis = 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse2",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GradientPrimary),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(text = "Incoming call", color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)
            Spacer(modifier = Modifier.height(28.dp))
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .graphicsLayer(scaleX = pulse1, scaleY = pulse1),
                )
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                        .graphicsLayer(scaleX = pulse2, scaleY = pulse2),
                )
                AvatarCircle(url = contact.avatar, sizeDp = 120)
            }
            Spacer(modifier = Modifier.height(22.dp))
            Text(text = contact.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = contact.phone, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(56.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .bouncyClick { viewModel.declineIncoming() }
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE11D48)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = "Decline",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Decline", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .bouncyClick { viewModel.acceptIncoming() }
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF25D366)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = "Accept",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Accept", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
