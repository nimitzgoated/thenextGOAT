package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.ChatEntity
import com.example.data.LedgerEntity
import com.example.data.RepairEntity
import com.example.data.TicketEntity
import com.example.ui.theme.*
import kotlinx.coroutines.launch

// ==========================================
// SCREEN NAVIGATION STATE
// ==========================================

enum class Screen(val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Dashboard("Dashboard", Icons.Default.Dashboard),
    CommunityChat("Community Chat", Icons.Default.Forum),
    BylawBot("Bylaw Bot", Icons.Default.Gavel),
    Accounts("Ledger & Finances", Icons.Default.AccountBalanceWallet)
}

// ==========================================
// MAIN APP CONTENT WITH ADAPTIVE NAV
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SevaSetuApp(viewModel: SevaSetuViewModel) {
    var currentScreen by remember { mutableStateOf(Screen.Dashboard) }
    var showRaiseComplaintDialog by remember { mutableStateOf(false) }
    var preFilledComplaintText by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isWideScreen = configuration.screenWidthDp >= 600

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "SevaSetu Icon",
                            tint = PurplePrimary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Column {
                            Text(
                                "SevaSetu",
                                color = TextWhite,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                            Text(
                                "Panchsheel Hynish • Gate Verified",
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            preFilledComplaintText = ""
                            showRaiseComplaintDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleContainer),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("raise_complaint_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Raise Complaint",
                            tint = TextWhite,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Raise Complaint", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PitchBlack,
                    titleContentColor = TextWhite
                )
            )
        },
        bottomBar = {
            if (!isWideScreen) {
                NavigationBar(
                    containerColor = SurfaceDarkCharcoal,
                    tonalElevation = 8.dp
                ) {
                    Screen.values().forEach { screen ->
                        NavigationBarItem(
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PitchBlack,
                                selectedTextColor = PurplePrimary,
                                indicatorColor = PurplePrimary,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }
        },
        containerColor = PitchBlack
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Adaptive Side Navigation Rail for tablets/large screens
            if (isWideScreen) {
                NavigationRail(
                    containerColor = SurfaceDarkCharcoal,
                    modifier = Modifier.fillMaxHeight(),
                    header = {
                        Spacer(modifier = Modifier.height(16.dp))
                        IconButton(onClick = {
                            ToastDefaults.showToast(context, "Emergency Alarm Triggered! Guards have been alerted.")
                        }) {
                            Icon(
                                imageVector = Icons.Default.NotificationImportant,
                                contentDescription = "Emergency Alert",
                                tint = ErrorRed,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text("SOS", color = ErrorRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Screen.values().forEach { screen ->
                        NavigationRailItem(
                            selected = currentScreen == screen,
                            onClick = { currentScreen = screen },
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = PitchBlack,
                                selectedTextColor = PurplePrimary,
                                indicatorColor = PurplePrimary,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted
                            )
                        )
                    }
                }
            }

            // Main Screen content switcher with subtle crossfade
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
            ) {
                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        Screen.Dashboard -> DashboardScreen(
                            viewModel = viewModel,
                            onNavigateToTickets = {
                                // Scroll or focus, or raise modal
                            },
                            onTriggerSOS = {
                                ToastDefaults.showToast(context, "⚠️ EMERGENCY ALERT SENT: Alpha security patrol dispatched to your Tower.")
                            }
                        )
                        Screen.CommunityChat -> CommunityChatScreen(
                            viewModel = viewModel,
                            onGenerateComplaint = { prefilledText ->
                                preFilledComplaintText = prefilledText
                                showRaiseComplaintDialog = true
                            }
                        )
                        Screen.BylawBot -> BylawBotScreen(viewModel = viewModel)
                        Screen.Accounts -> AccountsScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }

    // Raise Complaint Dialog (Form Modal)
    if (showRaiseComplaintDialog) {
        RaiseComplaintDialog(
            preFilledDescription = preFilledComplaintText,
            onDismiss = { showRaiseComplaintDialog = false },
            onSubmit = { category, description, priority ->
                viewModel.raiseTicket(category, description, priority)
                showRaiseComplaintDialog = false
                ToastDefaults.showToast(context, "Complaint raised successfully! Assigned to facility desk.")
                currentScreen = Screen.Dashboard // Switch to see active status
            }
        )
    }
}

// ==========================================
// TOAST UTILITY DEFAULTS
// ==========================================

object ToastDefaults {
    fun showToast(context: android.content.Context, message: String) {
        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_LONG).show()
    }
}

// ==========================================
// 1. DASHBOARD SCREEN
// ==========================================

@Composable
fun DashboardScreen(
    viewModel: SevaSetuViewModel,
    onNavigateToTickets: () -> Unit,
    onTriggerSOS: () -> Unit
) {
    val voiceState by viewModel.voiceState.collectAsState()
    val tickets by viewModel.ticketsState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Panoramic Smart City Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                // Background image loading
                Image(
                    painter = painterResource(id = R.drawable.img_dashboard_banner_1782913361735),
                    contentDescription = "Smart City Society",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // Dark translucent overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )
                // Welcome text over the banner
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Smart Society Portal",
                        color = TextWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Security, Financial Ledgers & AI-Managed Bylaws",
                        color = TextGray,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Global Highlights Metrics Grid
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HighlightCard(
                    title = "Security Status",
                    value = "SECURE",
                    icon = Icons.Default.Shield,
                    iconColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                HighlightCard(
                    title = "Active Tickets",
                    value = "${tickets.size}",
                    icon = Icons.Default.ConfirmationNumber,
                    iconColor = PurplePrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // VOICE-TO-TICKET PANELS (REAL-TIME TRANSCRIPTION AUTOMATION)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
                border = BorderStroke(1.dp, SurfaceBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = "Voice",
                            tint = PurplePrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Instant Voice-to-Ticket Panel",
                            color = TextWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .background(PurpleSecondary.copy(alpha = 0.3f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("AI Agent", color = PurplePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Voice State switcher
                    when (val state = voiceState) {
                        is VoiceStatus.Idle -> {
                            Text(
                                "No forms. No typing. Just hold to speak and raise complaints instantly. Auto-generates job cards and assigns plumbers or electricians.",
                                color = TextMuted,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            // Large speaking button
                            MicButton(
                                isRecording = false,
                                text = "TAP TO SPEAK",
                                onClick = { viewModel.startVoiceRecording() }
                            )
                        }
                        is VoiceStatus.Listening -> {
                            Text(
                                "Listening... Say your issue clearly",
                                color = ErrorRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            // Simple pulsing wave animation
                            VoicePulseAnimation(seconds = state.secondsRemaining)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Recording auto-submits in ${state.secondsRemaining}s...",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                        is VoiceStatus.Processing -> {
                            Text(
                                "Processing Audio Stream...",
                                color = PurplePrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            CircularProgressIndicator(
                                color = PurplePrimary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "\"${state.transcript}\"",
                                color = TextWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(CardDarkCharcoal, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            )
                        }
                        is VoiceStatus.TicketGenerated -> {
                            Text(
                                "🎉 Ticket Generated Automatically!",
                                color = SuccessGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Ticket Card details
                            TicketCard(ticket = state.ticket)

                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.resetVoiceState() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite),
                                    border = BorderStroke(1.dp, SurfaceBorder),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Done")
                                }
                                Button(
                                    onClick = { viewModel.startVoiceRecording() },
                                    colors = ButtonDefaults.buttonColors(containerColor = PurpleContainer),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Speak Again")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Emergency SOS & Hotlines
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
                border = BorderStroke(1.dp, SurfaceBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Instant Emergency SOS",
                            color = TextWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "One tap alerts main gate and Tower B guards",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Button(
                        onClick = onTriggerSOS,
                        colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Alert", tint = Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("TRIGGER SOS", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // List of Active Service Tickets
        item {
            Text(
                "Active Maintenance & Job Cards",
                color = TextWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (tickets.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
                    border = BorderStroke(1.dp, SurfaceBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No active service tickets. Tap the microphone above to speak and generate one!",
                        color = TextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                    )
                }
            }
        } else {
            items(tickets) { ticket ->
                TicketCard(ticket = ticket)
            }
        }
    }
}

// Highlights card
@Composable
fun HighlightCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
        border = BorderStroke(1.dp, SurfaceBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(value, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
            Box(
                modifier = Modifier
                    .background(iconColor.copy(alpha = 0.15f), CircleShape)
                    .padding(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(20.dp))
            }
        }
    }
}

// Custom mic tap-to-speak button
@Composable
fun MicButton(
    isRecording: Boolean,
    text: String,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.15f else 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .drawBehind {
                    drawCircle(
                        color = if (isRecording) ErrorRed.copy(alpha = 0.2f) else PurplePrimary.copy(alpha = 0.15f),
                        radius = (size.minDimension / 2) * scale
                    )
                }
                .background(
                    if (isRecording) ErrorRed else PurplePrimary,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Default.MicNone else Icons.Default.Mic,
                contentDescription = "Speak",
                tint = PitchBlack,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = text,
            color = if (isRecording) ErrorRed else PurplePrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp
        )
    }
}

// Voice Wave Animation during simulated recording
@Composable
fun VoicePulseAnimation(seconds: Int) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(40.dp)
    ) {
        val transition = rememberInfiniteTransition(label = "bars")
        
        for (i in 1..8) {
            val heightMultiplier by transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween((300..600).random(), easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$i"
            )
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight(heightMultiplier)
                    .background(ErrorRed, RoundedCornerShape(2.dp))
            )
        }
    }
}

// Individual Service Ticket Card Render
@Composable
fun TicketCard(ticket: TicketEntity) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardDarkCharcoal),
        border = BorderStroke(1.dp, SurfaceBorder.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ticket.ticketNumber,
                    color = PurplePrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .background(
                            when (ticket.priority.lowercase()) {
                                "high" -> ErrorContainer
                                "medium" -> OrangeContainer
                                else -> PurpleSecondary
                            },
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        ticket.priority,
                        color = TextWhite,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = ticket.status,
                    color = if (ticket.status.lowercase().contains("created")) SuccessGreen else TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = ticket.description,
                color = TextWhite,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = SurfaceBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Technician photo
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(ticket.technicianAvatar)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Technician Profile",
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .border(1.dp, PurplePrimary, CircleShape),
                    contentScale = ContentScale.Crop
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        ticket.technicianName,
                        color = TextWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Technician Assigned",
                        color = TextMuted,
                        fontSize = 9.sp
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.Engineering,
                    contentDescription = "Tech assigned",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// ==========================================
// 2. COMMUNITY CHAT SCREEN WITH AI FILTERS
// ==========================================

@Composable
fun CommunityChatScreen(
    viewModel: SevaSetuViewModel,
    onGenerateComplaint: (String) -> Unit
) {
    val chats by viewModel.chatsState.collectAsState()
    var messageText by remember { mutableStateOf("") }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 800

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Chat History Column (Primary)
        Column(
            modifier = Modifier
                .weight(1.5f)
                .fillMaxHeight()
                .background(SurfaceDarkCharcoal, RoundedCornerShape(14.dp))
                .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(imageVector = Icons.Default.Forum, contentDescription = "Chats", tint = PurplePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Resident Community Chat", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Tower A, B, C live feed", color = TextMuted, fontSize = 10.sp)
                }
            }
            Divider(color = SurfaceBorder)

            // Live messages list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(chats) { chat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(chat.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile",
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(1.dp, SurfaceBorder, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    chat.senderName,
                                    color = TextWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(PurpleSecondary.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(chat.tower, color = TextGray, fontSize = 8.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                chat.messageText,
                                color = TextGray,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .background(CardDarkCharcoal, RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp, topEnd = 8.dp))
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }

            Divider(color = SurfaceBorder, modifier = Modifier.padding(bottom = 8.dp))

            // Message send box
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Send broadcast message...", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    maxLines = 2,
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = PitchBlack,
                        unfocusedContainerColor = PitchBlack
                    ),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = {
                        if (messageText.isNotBlank()) {
                            viewModel.sendChatMessage("You (Resident)", "Tower B • 1204", messageText)
                            messageText = ""
                        }
                    })
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            viewModel.sendChatMessage("You (Resident)", "Tower B • 1204", messageText)
                            messageText = ""
                        }
                    },
                    modifier = Modifier
                        .background(PurplePrimary, RoundedCornerShape(10.dp))
                        .size(42.dp)
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = PitchBlack, modifier = Modifier.size(18.dp))
                }
            }
        }

        // COLLAPSIBLE OR STATIONARY AI CHAT SUMMARY SIDE PANEL
        if (isTablet) {
            Column(
                modifier = Modifier
                    .weight(0.9f)
                    .fillMaxHeight()
                    .background(SurfaceDarkCharcoal, RoundedCornerShape(14.dp))
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI Filter", tint = PurplePrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Real-Time AI Filter Sidebar", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Summarizes chat and highlights critical infrastructure incidents.", color = TextMuted, fontSize = 10.sp)

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = SurfaceBorder)
                Spacer(modifier = Modifier.height(12.dp))

                // Categorized list of current highlighted complaints
                Text("🚨 CRITICAL INFRASTRUCTURE", color = PurplePrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                SummaryBulletCard(
                    text = "Tower B Lift #2 screen flicker reported.",
                    onAction = { onGenerateComplaint("Common lift in Tower B has a screen flicker issue and keeps rebooting.") }
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("🔧 AMENITIES & MAINTENANCE", color = OrangeTertiary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                SummaryBulletCard(
                    text = "Ceiling seepage in Tower A 1205 from 1204 leaking pipe.",
                    onAction = { onGenerateComplaint("Plumber needed for leaking pipe in 1204 - water is seeping into 1205 ceiling.") }
                )

                Spacer(modifier = Modifier.height(12.dp))
                Text("🐾 SECURITY & ALERTS", color = ErrorRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                SummaryBulletCard(
                    text = "Unleashed stray dog roaming children's park.",
                    onAction = { onGenerateComplaint("Unleashed stray dog roaming near children's park. Security action requested.") }
                )

                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        ToastDefaults.showToast(context, "Scanning completed. Society status up to date.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PurpleSecondary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Scan", tint = TextWhite, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Re-scan Chat Logs", fontSize = 11.sp, color = TextWhite)
                }
            }
        }
    }
}

// Side summary bullet
@Composable
fun SummaryBulletCard(
    text: String,
    onAction: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardDarkCharcoal),
        border = BorderStroke(0.5.dp, SurfaceBorder),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text, color = TextGray, fontSize = 11.sp, lineHeight = 14.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onAction,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(12.dp),
                        tint = PurplePrimary
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("Raise Ticket", fontSize = 10.sp, color = PurplePrimary)
                }
            }
        }
    }
}

// ==========================================
// 3. BYLAWS chatbot SCREEN (GEMINI INTEGRATION)
// ==========================================

@Composable
fun BylawBotScreen(viewModel: SevaSetuViewModel) {
    val history by viewModel.bylawChatHistory.collectAsState()
    val isLoading by viewModel.bylawBotLoading.collectAsState()
    var inputQuery by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick suggestions chips column on the left (if wide screen)
        if (isTablet) {
            Column(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Quick Topics",
                    color = TextWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                BylawTopicChip(
                    title = "Renovations",
                    subtitle = "NOC timings & noise limit",
                    icon = Icons.Default.Construction,
                    onClick = { viewModel.askBylawQuestion("What are the drilling and renovation timings for flat remodeling?") }
                )
                BylawTopicChip(
                    title = "Visitor Parking",
                    subtitle = "Slot limits & overstay fees",
                    icon = Icons.Default.LocalParking,
                    onClick = { viewModel.askBylawQuestion("What is the visitor parking policy and penalties?") }
                )
                BylawTopicChip(
                    title = "Pet Policy",
                    subtitle = "Leash rules & scoop penalty",
                    icon = Icons.Default.Pets,
                    onClick = { viewModel.askBylawQuestion("What are the rules and fines for pets and scoop laws?") }
                )
                BylawTopicChip(
                    title = "Maintenance Late Fees",
                    subtitle = "Payment dues & interest",
                    icon = Icons.Default.Payment,
                    onClick = { viewModel.askBylawQuestion("What interest or fine is applied for late maintenance payment?") }
                )
            }
        }

        // Chat Interface
        Column(
            modifier = Modifier
                .weight(1.4f)
                .fillMaxHeight()
                .background(SurfaceDarkCharcoal, RoundedCornerShape(14.dp))
                .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Gavel, contentDescription = "Bylaws", tint = PurplePrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Interactive Bylaws Smart Bot", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Panchsheel Hynish Constitution Rules", color = TextMuted, fontSize = 10.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = SurfaceBorder)

            // Dynamic suggestions row (visible only on phones)
            if (!isTablet) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BylawTopicChipCompact("🔨 Renovations") { viewModel.askBylawQuestion("What are the drilling and renovation timings for flat remodeling?") }
                    BylawTopicChipCompact("🚗 Parking") { viewModel.askBylawQuestion("What is the visitor parking policy?") }
                    BylawTopicChipCompact("🐕 Pets") { viewModel.askBylawQuestion("What are the leash and poop scoop policies?") }
                    BylawTopicChipCompact("💳 Late Dues") { viewModel.askBylawQuestion("What are the penalties for late maintenance?") }
                }
            }

            // Chat content area
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(history) { message ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
                    ) {
                        Surface(
                            color = if (message.isUser) PurpleSecondary else CardDarkCharcoal,
                            shape = RoundedCornerShape(
                                topStart = 12.dp,
                                topEnd = 12.dp,
                                bottomStart = if (message.isUser) 12.dp else 2.dp,
                                bottomEnd = if (message.isUser) 2.dp else 12.dp
                            ),
                            border = if (message.isUser) null else BorderStroke(0.5.dp, SurfaceBorder)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = message.text,
                                    color = if (message.isUser) TextWhite else TextGray,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }
                }

                // Display glowing loading status
                if (isLoading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = PurplePrimary,
                                strokeWidth = 2.dp
                            )
                            Text("Bylaw Bot is scanning constitution guidelines...", color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }

            Divider(color = SurfaceBorder, modifier = Modifier.padding(bottom = 8.dp))

            // Query Input bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputQuery,
                    onValueChange = { inputQuery = it },
                    placeholder = { Text("Ask about parking, pets, repairs, fines...", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bylaw_query_input"),
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = PitchBlack,
                        unfocusedContainerColor = PitchBlack
                    ),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        if (inputQuery.isNotBlank()) {
                            viewModel.askBylawQuestion(inputQuery)
                            inputQuery = ""
                        }
                    })
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (inputQuery.isNotBlank()) {
                            viewModel.askBylawQuestion(inputQuery)
                            inputQuery = ""
                        }
                    },
                    modifier = Modifier
                        .background(PurplePrimary, RoundedCornerShape(10.dp))
                        .size(42.dp)
                ) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = "Query", tint = PitchBlack, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

// Side suggested item chip card
@Composable
fun BylawTopicChip(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
        border = BorderStroke(1.dp, SurfaceBorder),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(PurplePrimary.copy(alpha = 0.12f), CircleShape)
                    .padding(8.dp)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = PurplePrimary, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, color = TextMuted, fontSize = 10.sp)
            }
        }
    }
}

// Compact chips for phones
@Composable
fun BylawTopicChipCompact(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(CardDarkCharcoal, RoundedCornerShape(20.dp))
            .border(1.dp, SurfaceBorder, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ==========================================
// 4. ACCOUNTS & TRANSPARENCY LEDGER SCREEN
// ==========================================

@Composable
fun AccountsScreen(viewModel: SevaSetuViewModel) {
    val ledgers by viewModel.ledgersState.collectAsState()
    val repairs by viewModel.repairsState.collectAsState()

    var showAddLedgerEntryDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High level transparency financial headers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
                    border = BorderStroke(1.dp, SurfaceBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.TrendingUp, contentDescription = "Trend", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Total Society Fund", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹4.20 Cr", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("+₹12.4L inflow (Oct)", color = SuccessGreen, fontSize = 10.sp)
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
                    border = BorderStroke(1.dp, SurfaceBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Collection", tint = PurplePrimary, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Monthly Collection", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("92.4% Collected", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = 0.92f,
                            color = PurplePrimary,
                            trackColor = SurfaceBorder,
                            strokeCap = StrokeCap.Round,
                            modifier = Modifier.fillMaxWidth().height(4.dp)
                        )
                    }
                }
            }
        }

        // CUSTOM DRAWN EXPENSE CATEGORY DISTRIBUTION CHART (GLASSMORPHIC BOX)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
                border = BorderStroke(1.dp, SurfaceBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Where is your money going? (Oct Distribution)",
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Drawing custom modern minimalist Donut Chart
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(100.dp)) {
                                val strokeWidth = 14.dp.toPx()
                                // Security (65% / 234deg)
                                drawArc(
                                    color = PurplePrimary,
                                    startAngle = -90f,
                                    sweepAngle = 234f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                // Utilities (25% / 90deg)
                                drawArc(
                                    color = OrangeTertiary,
                                    startAngle = 144f,
                                    sweepAngle = 90f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                // Garden & Upkeep (10% / 36deg)
                                drawArc(
                                    color = InfoBlue,
                                    startAngle = 234f,
                                    sweepAngle = 36f,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("₹2.45L", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Black)
                                Text("Expensed", color = TextMuted, fontSize = 9.sp)
                            }
                        }

                        // Expense Legend
                        Column(
                            modifier = Modifier
                                .weight(1.2f)
                                .padding(start = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ExpenseLegendRow(color = PurplePrimary, label = "Security Guard", value = "₹1,45,000")
                            ExpenseLegendRow(color = OrangeTertiary, label = "Grid Electricity", value = "₹88,200")
                            ExpenseLegendRow(color = InfoBlue, label = "Landscape & Upkeep", value = "₹12,400")
                        }
                    }
                }
            }
        }

        // Live Society Active Repairs Tracker
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Live Repairs tracker",
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .background(SuccessGreen.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("3 Active Projects", color = SuccessGreen, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(repairs) { repair ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDarkCharcoal),
                border = BorderStroke(0.5.dp, SurfaceBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(repair.assetName, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = repair.status,
                            color = if (repair.status.lowercase().contains("complete")) SuccessGreen else OrangeTertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Location: ${repair.location}", color = TextMuted, fontSize = 10.sp)
                        Text("Est: ₹${repair.cost.toInt()}", color = PurplePrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // RECENT TRANSACTION LEDGER
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Recent Ledger transparency Entries",
                    color = TextWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { showAddLedgerEntryDialog = true },
                    modifier = Modifier
                        .background(PurplePrimary, RoundedCornerShape(8.dp))
                        .size(32.dp)
                        .testTag("add_ledger_button")
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Entry", tint = PitchBlack, modifier = Modifier.size(16.dp))
                }
            }
        }

        items(ledgers) { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardDarkCharcoal, RoundedCornerShape(10.dp))
                    .border(0.5.dp, SurfaceBorder, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(entry.title, color = TextWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(entry.category, color = PurplePrimary, fontSize = 10.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(entry.date, color = TextMuted, fontSize = 10.sp)
                    }
                }
                Text(
                    text = "${if (entry.isExpense) "-" else "+"}₹${entry.amount.toInt()}",
                    color = if (entry.isExpense) ErrorRed else SuccessGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Modal ledger entry dialog
    if (showAddLedgerEntryDialog) {
        AddLedgerEntryDialog(
            onDismiss = { showAddLedgerEntryDialog = false },
            onSubmit = { title, category, amount, isExpense ->
                viewModel.submitLedgerEntry(title, category, amount, isExpense)
                showAddLedgerEntryDialog = false
                ToastDefaults.showToast(context, "Ledger entry added successfully!")
            }
        )
    }
}

@Composable
fun ExpenseLegendRow(color: Color, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(color, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = TextGray, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(value, color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ==========================================
// 5. DIALOGS (FORMS) MODAL IMPLEMENTATION
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RaiseComplaintDialog(
    preFilledDescription: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String) -> Unit
) {
    var category by remember { mutableStateOf("Plumbing") }
    var description by remember { mutableStateOf(preFilledDescription) }
    var priority by remember { mutableStateOf("High") }

    val categories = listOf("Plumbing", "Electrical", "Carpentry", "Security", "Others")
    val priorities = listOf("High", "Medium", "Low")

    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
            border = BorderStroke(1.dp, SurfaceBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Raise Official Maintenance Complaint",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Divider(color = SurfaceBorder)

                // Category dropdown picker
                Text("Service Category", color = TextMuted, fontSize = 11.sp)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { categoryDropdownExpanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, SurfaceBorder),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite)
                    ) {
                        Text(category, fontSize = 13.sp)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                    }

                    DropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false },
                        modifier = Modifier.background(CardDarkCharcoal)
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat, color = TextWhite) },
                                onClick = {
                                    category = cat
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                // Description Field
                Text("Issue Description", color = TextMuted, fontSize = 11.sp)
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text("E.g. Seepage from toilet area, lift flickering...", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("complaint_description_input"),
                    minLines = 3,
                    maxLines = 4,
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = PitchBlack,
                        unfocusedContainerColor = PitchBlack
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                // Priority picker
                Text("Priority Level", color = TextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    priorities.forEach { prio ->
                        val isSelected = priority == prio
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (isSelected) PurplePrimary else CardDarkCharcoal,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) PurplePrimary else SurfaceBorder,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { priority = prio }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                prio,
                                color = if (isSelected) PitchBlack else TextGray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SurfaceBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            if (description.isNotBlank()) {
                                onSubmit(category, description, priority)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("submit_complaint_form"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleContainer)
                    ) {
                        Text("Submit Ticket", color = TextWhite)
                    }
                }
            }
        }
    }
}

// Dialog to add ledger transaction
@Composable
fun AddLedgerEntryDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, Double, Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Utilities") }
    var amountStr by remember { mutableStateOf("") }
    var isExpense by remember { mutableStateOf(true) }

    val categories = listOf("Utilities", "Security", "Maintenance", "Upkeep", "Inflow")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceDarkCharcoal),
            border = BorderStroke(1.dp, SurfaceBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Add Transparency Ledger Entry",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Divider(color = SurfaceBorder)

                // Type Tab switcher (Inflow vs Outflow)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isExpense) ErrorContainer else CardDarkCharcoal,
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                isExpense = true
                                category = "Utilities"
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Expense / Outflow", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (!isExpense) SuccessGreen.copy(alpha = 0.2f) else CardDarkCharcoal,
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                isExpense = false
                                category = "Inflow"
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Inflow / Maintenance", color = SuccessGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Title field
                Text("Particulars / Particular Title", color = TextMuted, fontSize = 11.sp)
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("E.g. Lift control panel, Guard wages, Maintenance fee...", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("ledger_title_input"),
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = PitchBlack,
                        unfocusedContainerColor = PitchBlack
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                // Category field if expense
                if (isExpense) {
                    Text("Expense Category", color = TextMuted, fontSize = 11.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        categories.filter { it != "Inflow" }.forEach { cat ->
                            val isSelected = category == cat
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isSelected) PurplePrimary else CardDarkCharcoal,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
                                    .clickable { category = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    cat,
                                    color = if (isSelected) PitchBlack else TextGray,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Amount field
                Text("Transaction Amount (₹)", color = TextMuted, fontSize = 11.sp)
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    placeholder = { Text("E.g. 12000, 3500, 45000", color = TextMuted, fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth().testTag("ledger_amount_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = androidx.compose.ui.text.TextStyle(color = TextWhite, fontSize = 13.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PurplePrimary,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = PitchBlack,
                        unfocusedContainerColor = PitchBlack
                    ),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, SurfaceBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextWhite)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val amt = amountStr.toDoubleOrNull()
                            if (title.isNotBlank() && amt != null) {
                                onSubmit(title, category, amt, isExpense)
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("submit_ledger_entry"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleContainer)
                    ) {
                        Text("Save Entry", color = TextWhite)
                    }
                }
            }
        }
    }
}
