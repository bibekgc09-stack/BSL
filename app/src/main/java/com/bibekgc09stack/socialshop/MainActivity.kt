package com.bibekgc09stack.socialshop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bibekgc09stack.socialshop.data.SupabaseRepository
import com.bibekgc09stack.socialshop.ui.CallingViewModel
import com.bibekgc09stack.socialshop.ui.screens.CallScreen
import com.bibekgc09stack.socialshop.ui.screens.CallsListScreen
import com.bibekgc09stack.socialshop.ui.screens.ChatScreen
import com.bibekgc09stack.socialshop.ui.screens.ChatsListScreen
import com.bibekgc09stack.socialshop.ui.screens.ContactsScreen
import com.bibekgc09stack.socialshop.ui.screens.IncomingCallScreen
import com.bibekgc09stack.socialshop.ui.screens.SettingsScreen
import com.bibekgc09stack.socialshop.ui.screens.SplashScreen
import com.bibekgc09stack.socialshop.ui.theme.PrimaryBlue
import com.bibekgc09stack.socialshop.ui.theme.SocialShopTheme
import com.bibekgc09stack.socialshop.ui.theme.TextGrey
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: CallingViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()

            // Supabase: keys configured hon to live data/realtime, warna demo mode
            val appContext = LocalContext.current.applicationContext
            val supabaseRepository = remember { SupabaseRepository(appContext) }
            LaunchedEffect(supabaseRepository) {
                viewModel.bindSupabase(supabaseRepository)
            }

            SocialShopTheme(dark = uiState.settings.darkMode) {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    delay(1900)
                    showSplash = false
                }
                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(350))
                    },
                    label = "splash-transition",
                ) { splash ->
                    if (splash) {
                        SplashScreen()
                    } else {
                        CallingApp(viewModel)
                    }
                }
            }
        }
    }
}

private data class TabItem(
    val label: String,
    val icon: ImageVector,
)

@Composable
fun CallingApp(viewModel: CallingViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var tabIndex by remember { mutableStateOf(0) }
    var openChatId by remember { mutableStateOf<String?>(null) }

    // App khulne ke 6 second baad demo incoming call aati hai (ek baar)
    LaunchedEffect(Unit) {
        delay(6000)
        viewModel.simulateIncoming()
    }

    BackHandler(
        enabled = uiState.activeCall != null || uiState.incomingCall != null || openChatId != null,
    ) {
        when {
            openChatId != null -> openChatId = null
            uiState.incomingCall != null -> viewModel.declineIncoming()
            else -> Unit // call chal rahi hai — back se band nahi hogi, End button dabao
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when {
            uiState.activeCall != null -> CallScreen(viewModel)
            uiState.incomingCall != null -> IncomingCallScreen(viewModel, uiState.incomingCall!!)
            openChatId != null -> ChatScreen(viewModel, openChatId!!) { openChatId = null }
            else -> {
                val tabs = listOf(
                    TabItem("Calls", Icons.Filled.Call),
                    TabItem("Contacts", Icons.Filled.Person),
                    TabItem("Chats", Icons.Filled.ChatBubble),
                    TabItem("Settings", Icons.Filled.Settings),
                )
                val missedCount = uiState.callLogs.count { it.direction == "Missed" }
                Scaffold(
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color.White,
                            tonalElevation = 8.dp,
                        ) {
                            tabs.forEachIndexed { index, item ->
                                NavigationBarItem(
                                    selected = tabIndex == index,
                                    onClick = { tabIndex = index },
                                    icon = {
                                        if (index == 0 && missedCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(
                                                            text = missedCount.toString(),
                                                            modifier = Modifier.animateContentSize(
                                                                spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
                                                            ),
                                                        )
                                                    }
                                                },
                                            ) {
                                                Icon(imageVector = item.icon, contentDescription = item.label)
                                            }
                                        } else {
                                            Icon(imageVector = item.icon, contentDescription = item.label)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            fontWeight = if (tabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = PrimaryBlue,
                                        indicatorColor = PrimaryBlue,
                                        unselectedIconColor = TextGrey,
                                        unselectedTextColor = TextGrey,
                                    ),
                                )
                            }
                        }
                    },
                ) { paddingValues ->
                    Box(modifier = Modifier.padding(paddingValues)) {
                        AnimatedContent(
                            targetState = tabIndex,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                            },
                            label = "call-tab-transition",
                        ) { currentTab ->
                            when (currentTab) {
                                0 -> CallsListScreen(viewModel) { openChatId = it }
                                1 -> ContactsScreen(viewModel) { openChatId = it }
                                2 -> ChatsListScreen(viewModel) { openChatId = it }
                                else -> SettingsScreen(viewModel)
                            }
                        }
                    }
                }
            }
        }

        // Toast — neeche gol pill, 2.6 second me khud gayab
        LaunchedEffect(uiState.toastId) {
            if (uiState.toastMessage != null) {
                delay(2600)
                viewModel.clearToast()
            }
        }
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = if (uiState.activeCall != null) 190.dp else 92.dp,
                ),
        ) {
            Surface(
                color = Color(0xFF111B21),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(50.dp),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = uiState.toastMessage ?: "",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                )
            }
        }
    }
}
