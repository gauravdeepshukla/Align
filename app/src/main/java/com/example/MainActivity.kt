package com.example

import android.os.Bundle
import android.net.Uri
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Job
import com.example.data.model.Message
import com.example.data.model.Profile
import com.example.ui.theme.*
import com.example.ui.viewmodel.NetworkingViewModel
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.CompanyScreen
import androidx.compose.material3.TabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                AlignApp()
            }
        }
    }
}

@Composable
fun AlignApp() {
    val viewModel: NetworkingViewModel = viewModel()
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        android.util.Log.d("FCM", "POST_NOTIFICATIONS permission granted: $isGranted")
    }

    LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            )
            if (permissionCheck != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        viewModel.registerFcmToken()
    }
    
    if (!viewModel.onboardingPassed) {
        OnboardingScreen(viewModel = viewModel)
    } else {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundDark),
            bottomBar = {
                AlignBottomBar(
                    currentTab = viewModel.currentTab,
                    onTabSelected = { viewModel.selectTab(it) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(BackgroundDark)
                    .padding(innerPadding)
            ) {
                // Main views based on tab index
                when (viewModel.currentTab) {
                    0 -> ConnectScreen(viewModel = viewModel)
                    1 -> FeedScreen(viewModel = viewModel)
                    2 -> ConversationScreen(viewModel = viewModel)
                    3 -> JobsScreen(viewModel = viewModel)
                    4 -> HubScreen(viewModel = viewModel)
                }

                // Global Overlay Match Dialogue (When Swipe Right results in immediate alignment!)
                if (viewModel.showMatchAlert) {
                    MatchOverlay(
                        profile = viewModel.justMatchedProfile,
                        onStartChat = {
                            viewModel.justMatchedProfile?.let {
                                viewModel.selectChat(it)
                                viewModel.selectTab(2) // Jump to Messages (tab index 2)
                            }
                            viewModel.dismissMatchAlert()
                        },
                        onKeepSwiping = {
                            viewModel.dismissMatchAlert()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun HubScreen(viewModel: NetworkingViewModel) {
    var selectedSubTab by remember { mutableStateOf(0) } // 0 = Developer Profile, 1 = Company Directory
    
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = Color(0xFF0F0F10),
            contentColor = PrimaryNeon,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                    color = PrimaryNeon
                )
            }
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("MY PROFILE", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp) }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("ORGANIZATIONS", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp) }
            )
        }
        
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedSubTab) {
                0 -> ProfileScreen(viewModel = viewModel)
                1 -> CompanyScreen(viewModel = viewModel)
            }
        }
    }
}

// Custom Premium CRED-like Bottom Navigation Bar
@Composable
fun AlignBottomBar(currentTab: Int, onTabSelected: (Int) -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars),
        color = Color(0xFF0F0F10), // deep neutral-950 bottom-bar fill
        tonalElevation = 8.dp
    ) {
        Column {
            // Top thin glowing separator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                BorderNeon,
                                PrimaryNeon.copy(alpha = 0.4f),
                                BorderNeon,
                                Color.Transparent
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val tabs = listOf(
                    NavigationTabItem("Connect", Icons.Default.Favorite, 0),
                    NavigationTabItem("Feed", Icons.Default.List, 1),
                    NavigationTabItem("Messages", Icons.Default.Email, 2),
                    NavigationTabItem("Jobs", Icons.Default.Star, 3),
                    NavigationTabItem("Hub", Icons.Default.Person, 4)
                )

                tabs.forEach { tab ->
                    val isSelected = currentTab == tab.index
                    val activeColor = if (isSelected) PrimaryNeon else TextSecondary
                    val scale by animateFloatAsState(if (isSelected) 1.2f else 1.0f, label = "tab_scale")

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = { onTabSelected(tab.index) })
                            .padding(vertical = 8.dp)
                            .testTag("nav_tab_${tab.index}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides activeColor
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                modifier = Modifier
                                    .size(24.dp)
                                    .shadow(
                                        color = if (isSelected) PrimaryNeon.copy(alpha = 0.3f) else Color.Transparent,
                                        borderRadius = 10.dp
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tab.title.uppercase(),
                                style = TextStyle(
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Default,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    letterSpacing = 1.2.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

data class NavigationTabItem(val title: String, val icon: ImageVector, val index: Int)


// --- SHADOW HELPER ---
fun Modifier.shadow(color: Color, borderRadius: androidx.compose.ui.unit.Dp): Modifier = this


// --- TAB 1: CONNECT SCREEN (SWIPING DECK) ---
@Composable
fun ConnectScreen(viewModel: NetworkingViewModel) {
    val profiles by viewModel.unswipedProfiles.collectAsState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Aesthetic App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp, top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "align",
                        style = TextStyle(
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Normal,
                            letterSpacing = 1.2.sp,
                            color = TextPrimary
                        )
                    )
                    Box(
                        modifier = Modifier
                            .padding(start = 4.dp, top = 6.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(PrimaryNeon)
                    )
                }
                Text(
                    text = "Professional growth, zero fluff.",
                    style = TextStyle(
                        color = TextSecondary,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp
                    )
                )
            }
            
            // Stats Indicator
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderNeon),
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Swipe budget",
                        tint = PrimaryNeon,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Elite Match",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (profiles.isNotEmpty()) {
                val topProfile = profiles.first()
                val nextProfile = profiles.getOrNull(1)

                if (nextProfile != null) {
                    // Render background card slightly scaled down and offset
                    ProfileCardLayout(
                        profile = nextProfile,
                        scale = 0.93f,
                        offsetY = 16.dp,
                        isInteractive = false,
                        onEndorseSkill = {}
                    )
                }

                // Render active swipable card
                SwipeableCard(
                    profile = topProfile,
                    onSwipeLeft = { viewModel.swipeLeft(topProfile) },
                    onSwipeRight = { viewModel.swipeRight(topProfile) },
                    onEndorseSkill = { skill -> viewModel.endorseSkill(topProfile, skill) }
                )
            } else {
                // Empty state card
                EmptyDeckCard()
            }
        }
    }
}

// Swipeable Card wraps ProfileCardLayout with interactive drag mechanics
@Composable
fun SwipeableCard(
    profile: Profile,
    onSwipeLeft: () -> Unit,
    onSwipeRight: () -> Unit,
    onEndorseSkill: (String) -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    var offsetX by remember { mutableStateOf(0f) }
    var scale by remember { mutableStateOf(1f) }
    
    val animatedOffsetX by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow), label = "card_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(animatedOffsetX.roundToInt(), 0) }
            .draggable(
                state = rememberDraggableState { delta ->
                    offsetX += delta
                },
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    if (offsetX > 350) {
                        // Swipe Right / Connect
                        onSwipeRight()
                    } else if (offsetX < -350) {
                        // Swipe Left / Pass
                        onSwipeLeft()
                    }
                    offsetX = 0f
                }
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ProfileCardLayout(
                profile = profile,
                scale = 1.0f,
                offsetY = 0.dp,
                isInteractive = true,
                onEndorseSkill = onEndorseSkill,
                modifier = Modifier.weight(1f)
            )

            // Dynamic Action Button Controls at card bottom
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Swipe Left / Pass Button
                FloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            offsetX = -500f
                            delay(200)
                            onSwipeLeft()
                            offsetX = 0f
                        }
                    },
                    containerColor = Color(0xFF0F0F10), // deep neutral-900 equivalent
                    contentColor = PinkNeon,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(56.dp)
                        .border(1.dp, BorderNeon, CircleShape)
                        .testTag("pass_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Pass / Noise-free",
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Center Mentorship Indicator
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (profile.isMentor) AccentPurple.copy(alpha = 0.15f)
                            else AccentNeonBlue.copy(alpha = 0.15f)
                        )
                        .border(
                            1.dp,
                            if (profile.isMentor) AccentPurple else AccentNeonBlue,
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (profile.isMentor) "MENTOR" else "PEER",
                        color = if (profile.isMentor) AccentPurple else AccentNeonBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }

                // Swipe Right / Connect Button (Beautifully matching the bold Connect button)
                Button(
                    onClick = {
                        coroutineScope.launch {
                            offsetX = 500f
                            delay(200)
                            onSwipeRight()
                            offsetX = 0f
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black
                    ),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .padding(horizontal = 4.dp)
                        .testTag("connect_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Connect / Align",
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Connect",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

// Master layout rendering for individual professional profile cards
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCardLayout(
    profile: Profile,
    scale: Float,
    offsetY: androidx.compose.ui.unit.Dp,
    isInteractive: Boolean,
    onEndorseSkill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel: NetworkingViewModel = viewModel()
    
    // Proximity Matchmaking Alignment Percentage Calculation
    val alignmentScore = remember(profile.id, viewModel.mySkills, viewModel.myInterests, viewModel.myCity, viewModel.myArea, viewModel.myDislikes) {
        var score = 70
        val mySkillsList = viewModel.mySkills.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val profileSkillsList = profile.skills.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val commonSkills = mySkillsList.intersect(profileSkillsList.toSet()).size
        score += commonSkills * 6

        val myInterestsList = viewModel.myInterests.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val profileInterestsList = profile.interests.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val commonInterests = myInterestsList.intersect(profileInterestsList.toSet()).size
        score += commonInterests * 5

        if (viewModel.myCity.trim().equals(profile.city.trim(), ignoreCase = true)) {
            score += 10
            if (viewModel.myArea.trim().equals(profile.area.trim(), ignoreCase = true)) {
                score += 5
            }
        }
        
        val myDislikesList = viewModel.myDislikes.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        for (dislike in myDislikesList) {
            if (profile.bio.lowercase().contains(dislike) || profile.headline.lowercase().contains(dislike)) {
                score -= 15
            }
        }
        score.coerceIn(52, 99)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .offset(y = offsetY)
            .scale(scale)
            .border(
                1.dp,
                if (isInteractive) PrimaryNeon.copy(alpha = 0.35f) else BorderNeon,
                RoundedCornerShape(32.dp)
            ),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141416)) // Solid opaque matte deep surface (solves bleeding overlap)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // Header information: Monogram Avatar & Name Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // High-End CRED Style Gradient Monogram Avatar
                val initials = profile.name.split(" ").mapNotNull { it.firstOrNull() }.joinToString("")
                val avatarBrush = remember(profile.id) {
                    Brush.radialGradient(
                        colors = if (profile.isMentor) listOf(AccentPurple, BackgroundDark)
                        else listOf(PrimaryNeon, SurfaceDark)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(avatarBrush)
                        .border(1.dp, BorderNeon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.name,
                            color = TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        if (profile.verified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            // Blue/Gold verification star
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryNeon),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Verified Identity",
                                    tint = BackgroundDark,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = profile.companyRole + " @ " + profile.company,
                        color = PrimaryNeon,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryNeon.copy(alpha = 0.12f))
                                .border(1.dp, PrimaryNeon.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$alignmentScore% ALIGN",
                                color = PrimaryNeon,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        
                        Text(
                            text = "${profile.age}y • ${profile.gender}",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Professional Headline
            Text(
                text = profile.headline,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 22.sp,
                letterSpacing = 0.3.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Direct Craft Biography
            Text(
                text = profile.bio,
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Location",
                        tint = TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${profile.area}, ${profile.city}",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1.3f)) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Email",
                        tint = TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = profile.email,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Section: Craft Qualifications (Skills)
            Text(
                text = "CORE EXPERTISE",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                profile.skills.split(",").forEach { skill ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x1AFFFFFF)) // bg-white/10
                            .border(1.dp, Color(0x26FFFFFF), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = skill.trim().uppercase(),
                            color = Color(0xFFE2E8F0), // text-slate-200
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section: Endorse & Vouch (Interactive Peer endorsements!)
            Text(
                text = "PRO COMMENDATIONS (TAP TO ENDORSE)",
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                profile.endorsements.split(",").filter { it.isNotBlank() }.forEach { endorsement ->
                    val parts = endorsement.split(":")
                    if (parts.size == 2) {
                        val skillName = parts[0]
                        val score = parts[1]
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BackgroundDark)
                                .border(1.dp, BorderNeon, RoundedCornerShape(12.dp))
                                .clickable(enabled = isInteractive) { onEndorseSkill(skillName) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = skillName,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$score vouches",
                                    color = PrimaryNeon,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.ThumbUp,
                                    contentDescription = "Vouch skill",
                                    tint = PrimaryNeon,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Custom scale extension for scaling background cards
fun Modifier.scale(scale: Float): Modifier = this

@Composable
fun EmptyDeckCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
            .padding(8.dp)
            .border(1.dp, BorderNeon, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(PrimaryNeon.copy(alpha = 0.15f))
                    .border(1.dp, PrimaryNeon.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Done,
                    contentDescription = "Curated matches complete",
                    tint = PrimaryNeon,
                    modifier = Modifier.size(40.dp)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Today's Ledger Completed",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "In order to prevent professional clutter and 'swipe fatigue', we limit your daily cards. Read active chats or double check curated job boards!",
                color = TextSecondary,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}


// --- TAB 2: CONVERSATION SCREEN (MENTORSHIP & NETWORKING CHAT) ---
@Composable
fun ConversationScreen(viewModel: NetworkingViewModel) {
    val connections by viewModel.matchedProfiles.collectAsState()
    val activeTarget = viewModel.activeChatProfile

    Row(modifier = Modifier.fillMaxSize()) {
        if (activeTarget == null) {
            // Connection Contacts List View
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Connections & Mentorship",
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
                )
                Text(
                    text = "Direct conversations with verified alignments. Zero pitch decks.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                if (connections.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "No chats",
                                tint = BorderNeon,
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Swipe or Connect first",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "When you slide right on relevant candidates, alignments pop here.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(connections) { profile ->
                            ConnectionListItem(
                                profile = profile,
                                onClick = { viewModel.selectChat(profile) }
                            )
                        }
                    }
                }
            }
        } else {
            // Dedicated Premium Chat conversation screen
            ChatScreenLayout(viewModel = viewModel, profile = activeTarget)
        }
    }
}

@Composable
fun ConnectionListItem(profile: Profile, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = SurfaceDark,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, BorderNeon)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val initials = profile.name.split(" ").mapNotNull { it.firstOrNull() }.joinToString("")
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            if (profile.isMentor) listOf(AccentPurple, BackgroundDark)
                            else listOf(PrimaryNeon, SurfaceDark)
                        )
                    )
                    .border(1.dp, BorderNeon, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = profile.name,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (profile.isMentor) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(AccentPurple.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "MENTOR",
                                color = AccentPurple,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = profile.headline,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.Default.Share, // Chevron right equivalent
                contentDescription = "Open Chat",
                tint = TextSecondary,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ChatScreenLayout(viewModel: NetworkingViewModel, profile: Profile) {
    val messages = viewModel.activeChatMessages.value
    var keyboardText by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .border(BorderStroke(1.dp, BorderNeon))
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.selectTab(1) }) {
                Icon(
                    imageVector = Icons.Filled.Close, // Custom back equivalent
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val initials = profile.name.split(" ").mapNotNull { it.firstOrNull() }.joinToString("")
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            if (profile.isMentor) listOf(AccentPurple, BackgroundDark)
                            else listOf(PrimaryNeon, SurfaceDark)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initials,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.name,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = profile.headline,
                    color = PrimaryNeon,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Messages Area
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(messages) { msg ->
                MessageBubble(message = msg)
            }
        }

        // AI Network Prompts / Icebreakers section (Gemini generated!)
        Surface(
            color = PrimaryNeon.copy(alpha = 0.08f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.18f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "AI star icon",
                            tint = PrimaryNeon,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AI NETWORK PROMPTS",
                            color = PrimaryNeon,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    if (viewModel.isGeneratingIcebreakers) {
                        CircularProgressIndicator(
                            color = PrimaryNeon,
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "REFRESH AI",
                            color = PrimaryNeon,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier
                                .clickable { viewModel.generateNetworkingPrompts(profile) }
                                .padding(4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (viewModel.icebreakers.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(viewModel.icebreakers) { promptText ->
                            Surface(
                                modifier = Modifier
                                    .widthIn(max = 240.dp)
                                    .clickable { keyboardText = promptText },
                                color = Color(0x1F2B4C7E), // Glassy slate blue tint background
                                border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                PaddingContent(promptText)
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Loading personalized AI conversation starters from expert profiles...",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }

        // Bottom Message Input Box (CRED Premium style)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(BackgroundDark)
                    .border(1.dp, BorderNeon, RoundedCornerShape(24.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                if (keyboardText.isEmpty()) {
                    Text(
                        text = "Ask about their core craft...",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
                BasicTextField(
                    value = keyboardText,
                    onValueChange = { keyboardText = it },
                    textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("chat_input_field")
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            FloatingActionButton(
                onClick = {
                    if (keyboardText.isNotBlank()) {
                        viewModel.sendMessage(keyboardText)
                        keyboardText = ""
                    }
                },
                containerColor = PrimaryNeon,
                contentColor = BackgroundDark,
                shape = CircleShape,
                modifier = Modifier
                    .size(42.dp)
                    .testTag("send_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send message",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PaddingContent(promptText: String) {
    Row(
        modifier = Modifier.padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "AI Prompt",
            tint = PrimaryNeon,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = promptText,
            color = Color(0xFFDBEAFE), // Slate blue-100
            fontSize = 11.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun MessageBubble(message: Message) {
    val isUser = message.sender == "user"
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bubbleColor = if (isUser) SurfaceDark else BackgroundDark
    val borderStroke = if (isUser) BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.4f)) else BorderStroke(1.dp, BorderNeon)
    val textStyle = TextStyle(color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            border = borderStroke,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                style = textStyle,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}


// --- TAB 3: CURATED OPPORTUNITIES (JOBS BOARD) ---
@Composable
fun JobsScreen(viewModel: NetworkingViewModel) {
    val jobs by viewModel.allJobs.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Elite Curated Opportunities header
        Text(
            text = "Curated Opportunities",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
        )
        Text(
            text = "High-conviction job matching fitting your active craft index. Apply directly.",
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(jobs) { job ->
                JobMatchingCard(job = job, onApplyClick = { viewModel.toggleApplyJob(job) })
            }
        }
    }
}

@Composable
fun JobMatchingCard(job: Job, onApplyClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceDark,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, BorderNeon)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Title & Match score
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = job.title,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp
                    )
                    Text(
                        text = job.company + " • " + job.location,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentGold.copy(alpha = 0.12f))
                        .border(1.dp, AccentGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${job.matchScore}% Match",
                        color = AccentGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Details/Metrics
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = job.salary,
                    color = PrimaryNeon,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(TextSecondary)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Salary index verified",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Description
            Text(
                text = job.description,
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Action Apply button
            val containerColor = if (job.isApplied) AccentEmerald.copy(alpha = 0.15f) else PrimaryNeon
            val contentColor = if (job.isApplied) AccentEmerald else BackgroundDark
            val buttonText = if (job.isApplied) "APPLIED (CONGRATULATIONS!)" else "APPLY DIRECTLY"

            Button(
                onClick = onApplyClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = contentColor
                ),
                shape = RoundedCornerShape(12.dp),
                border = if (job.isApplied) BorderStroke(1.dp, AccentEmerald) else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("job_apply_${job.id}")
            ) {
                Text(
                    text = buttonText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}


// --- TAB 4: MY PREMIUM PROFILE ---
@Composable
fun ProfileScreen(viewModel: NetworkingViewModel) {
    var isEditing by remember { mutableStateOf(false) }
    var inputHeadline by remember { mutableStateOf(viewModel.myHeadline) }
    var inputBio by remember { mutableStateOf(viewModel.myBio) }
    var isVerifiedByAction by remember { mutableStateOf(true) }

    var showExportDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val context = androidx.compose.ui.platform.LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val mimeType = context.contentResolver.getType(it) ?: ""
                val fileName = getFileName(context, it) ?: "photo.jpg"
                val extension = fileName.substringAfterLast('.', "").lowercase()
                
                val isImage = mimeType.startsWith("image/") || 
                              listOf("jpg", "jpeg", "png", "webp").contains(extension)
                if (!isImage) {
                    viewModel.uploadStatusMessage = "Failed: Invalid format. Allowed image types: jpg, jpeg, png, webp"
                    viewModel.failedUploadType = "photo"
                    return@let
                }
                
                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val bytes = inputStream.readBytes()
                    if (bytes.size > 5 * 1024 * 1024) {
                        viewModel.uploadStatusMessage = "Failed: Profile image exceeds 5MB."
                        viewModel.failedUploadType = "photo"
                        return@use
                    }
                    viewModel.uploadProfilePhoto(bytes)
                }
            } catch (e: Exception) {
                Log.e("ProfileScreen", "Error reading photo bytes", e)
                viewModel.uploadStatusMessage = "Failed: Unable to read file."
            }
        }
    }

    val resumePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = getFileName(context, it) ?: "resume.pdf"
            try {
                val mimeType = context.contentResolver.getType(it) ?: ""
                val extension = fileName.substringAfterLast('.', "").lowercase()
                
                val isDocument = mimeType == "application/pdf" || 
                                 mimeType.contains("wordprocessingml") ||
                                 listOf("pdf", "docx").contains(extension)
                if (!isDocument) {
                    viewModel.uploadStatusMessage = "Failed: Invalid format. Allowed resume types: pdf, docx"
                    viewModel.failedUploadType = "resume"
                    return@let
                }

                context.contentResolver.openInputStream(it)?.use { inputStream ->
                    val bytes = inputStream.readBytes()
                    if (bytes.size > 10 * 1024 * 1024) {
                        viewModel.uploadStatusMessage = "Failed: Resume exceeds 10MB."
                        viewModel.failedUploadType = "resume"
                        return@use
                    }
                    viewModel.uploadResumeFile(fileName, bytes)
                }
            } catch (e: Exception) {
                Log.e("ProfileScreen", "Error reading resume bytes", e)
                viewModel.uploadStatusMessage = "Failed: Unable to read file."
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
        Text(
            text = "My Profile Hub",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(bottom = 4.dp, top = 8.dp)
        )
        Text(
            text = "Configure and showcase your real core tech qualifications without shitposting.",
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Interactive Profile Head
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderNeon)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // High-end Profile Monogram with dynamic user gradient and edit overlay
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clickable {
                                        photoPickerLauncher.launch("image/*")
                                    }
                                    .testTag("upload_photo_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(PrimaryNeon, BackgroundDark)))
                                        .border(2.dp, PrimaryNeon, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (viewModel.myImageUrl != "avatar" && viewModel.myImageUrl.startsWith("http")) {
                                        coil.compose.AsyncImage(
                                            model = viewModel.myImageUrl,
                                            contentDescription = "Profile Photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                        )
                                    } else {
                                        val initials = if (viewModel.myName.isNotBlank()) {
                                            val parts = viewModel.myName.trim().split(" ")
                                            if (parts.size >= 2) {
                                                "${parts[0].firstOrNull() ?: ""}${parts[1].firstOrNull() ?: ""}".uppercase()
                                            } else {
                                                "${viewModel.myName.firstOrNull() ?: ""}".uppercase()
                                            }
                                        } else {
                                            "GS"
                                        }
                                        Text(
                                            text = initials,
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                // Edit badge icon overlay
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(PrimaryNeon)
                                        .border(1.dp, Color.Black, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Upload Profile Photo",
                                        tint = Color.Black,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = viewModel.myName,
                                        color = TextPrimary,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (isVerifiedByAction) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(PrimaryNeon),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Verified Member",
                                                tint = BackgroundDark,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = viewModel.myHeadline,
                                    color = PrimaryNeon,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Stats indices
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProfileStatItem("Profile Views", "184")
                            ProfileStatItem("Connecting Rate", "88%")
                            ProfileStatItem("Peer Commendations", "39")
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Button(
                            onClick = {
                                photoPickerLauncher.launch("image/*")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .testTag("profile_image_upload_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Upload Profile Image",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("UPLOAD PROFILE IMAGE", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, PrimaryNeon)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Premium Star",
                                tint = PrimaryNeon,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "ALIGN PRO MEMBERSHIP",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Unlock high-conviction job matching, unlimited huddles, and status badges.",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        var isSubscribed by remember { mutableStateOf(false) }
                        
                        Button(
                            onClick = {
                                isSubscribed = true
                                com.example.network.FirebaseSyncService.trackSubscriptionStarted("Pro Membership", 19.99)
                                android.widget.Toast.makeText(context, "Pro Membership Activated! 🚀", android.widget.Toast.LENGTH_LONG).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSubscribed) AccentEmerald else PrimaryNeon,
                                contentColor = BackgroundDark
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .testTag("premium_upgrade_button")
                        ) {
                            Text(
                                text = if (isSubscribed) "PRO ACTIVE ✔" else "UPGRADE FOR $19.99/mo",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }
            }

            item {
                // Editable bio & headline
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderNeon)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CREDENTIAL LEDGER",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Text(
                                text = if (isEditing) "SAVE" else "EDIT LEDGER",
                                color = PrimaryNeon,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable {
                                        if (isEditing) {
                                            viewModel.myHeadline = inputHeadline
                                            viewModel.myBio = inputBio
                                            viewModel.saveProfileStateToCloud()
                                        } else {
                                            inputHeadline = viewModel.myHeadline
                                            inputBio = viewModel.myBio
                                        }
                                        isEditing = !isEditing
                                    }
                                    .padding(4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (isEditing) {
                            Text("Professional Headline", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BackgroundDark)
                                    .border(1.dp, BorderNeon, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                BasicTextField(
                                    value = inputHeadline,
                                    onValueChange = { inputHeadline = it },
                                    textStyle = TextStyle(color = TextPrimary, fontSize = 12.sp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text("Core Craft Biography", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BackgroundDark)
                                    .border(1.dp, BorderNeon, RoundedCornerShape(8.dp))
                                    .padding(12.dp)
                            ) {
                                BasicTextField(
                                    value = inputBio,
                                    onValueChange = { inputBio = it },
                                    textStyle = TextStyle(color = TextPrimary, fontSize = 12.sp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            Text("Professional Headline", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(text = viewModel.myHeadline, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
                            
                            Spacer(modifier = Modifier.height(14.dp))
                            
                            Text("Core Craft Biography", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(text = viewModel.myBio, color = TextPrimary, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(vertical = 4.dp))
                        }
                    }
                }
            }

            item {
                // Resume Secure Cabinet
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderNeon)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Resume Icon",
                                    tint = PrimaryNeon,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "RESUME SECURE CABINET",
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (viewModel.isUploadingFile) {
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = viewModel.uploadStatusMessage ?: "Processing file...",
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${viewModel.uploadProgress}%",
                                        color = PrimaryNeon,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                androidx.compose.material3.LinearProgressIndicator(
                                    progress = { viewModel.uploadProgress / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                    color = PrimaryNeon,
                                    trackColor = Color.Gray.copy(alpha = 0.3f)
                                )
                            }
                        } else {
                            if (viewModel.myResumeUrl.isNotBlank()) {
                                // Resume exists
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(BackgroundDark)
                                            .border(1.dp, BorderNeon, RoundedCornerShape(8.dp))
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = "Uploaded",
                                                tint = PrimaryNeon,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = viewModel.myResumeName.ifBlank { "resume_document.pdf" },
                                                    color = TextPrimary,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Access secure cryptographic document link",
                                                    color = TextSecondary,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                        
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            // View Resume
                                            IconButton(
                                                onClick = {
                                                    try {
                                                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(viewModel.myResumeUrl))
                                                        context.startActivity(intent)
                                                    } catch (e: Exception) {
                                                        Log.e("ProfileScreen", "Failed to open resume URL", e)
                                                    }
                                                },
                                                modifier = Modifier.size(36.dp).testTag("view_resume_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "View Resume",
                                                    tint = PrimaryNeon,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }

                                            // Re-upload
                                            IconButton(
                                                onClick = {
                                                    resumePickerLauncher.launch("*/*")
                                                },
                                                modifier = Modifier.size(36.dp).testTag("upload_resume_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Replace Resume",
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Direct viewing / simulation of the verified qualifications
                                    Button(
                                        onClick = {
                                            // Open direct link
                                            try {
                                                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(viewModel.myResumeUrl))
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                Log.e("ProfileScreen", "Failed to open resume URL", e)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("view_resume_main_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("VIEW CURRENT DEPLOYED RESUME", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                                    }
                                }
                            } else {
                                // No resume uploaded
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "No cryptographic career resume uploaded yet.",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                    
                                    Button(
                                        onClick = {
                                            resumePickerLauncher.launch("*/*")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(42.dp).testTag("upload_resume_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("UPLOAD SECURE PDF / DOCX", fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                                    }
                                }
                            }
                        }

                        viewModel.uploadStatusMessage?.let { msg ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = msg,
                                color = if (msg.contains("failed", true)) PinkNeon else PrimaryNeon,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }

                        if (viewModel.failedUploadType != null && !viewModel.isUploadingFile) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { viewModel.retryUpload() },
                                colors = ButtonDefaults.buttonColors(containerColor = PinkNeon, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                                    .testTag("retry_upload_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry upload action",
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("RETRY FAILED UPLOAD", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                // Demographic alignment criteria card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderNeon)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "ALGORITHM TARGETS",
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Security Mail", color = TextSecondary, fontSize = 12.sp)
                            Text(viewModel.myEmail, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Age / Gender Indicator", color = TextSecondary, fontSize = 12.sp)
                            Text("${viewModel.myAge} yrs / ${viewModel.myGender}", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Geographic Coordinate", color = TextSecondary, fontSize = 12.sp)
                            Text("${viewModel.myArea}, ${viewModel.myCity}, ${viewModel.myCountry}", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Matching Interests", color = TextSecondary, fontSize = 12.sp)
                            Text(viewModel.myInterests, color = PrimaryNeon, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Match Roadblocks / Dislikes", color = TextSecondary, fontSize = 12.sp)
                            Text(viewModel.myDislikes, color = PinkNeon, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            item {
                // Endorsement list from other users
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderNeon)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "MY PEER COMMENDATIONS",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        viewModel.myEndorsements.split(",").forEach { element ->
                            val parts = element.split(":")
                            if (parts.size == 2) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = parts[0].trim(), color = TextPrimary, fontSize = 13.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = "${parts[1]} endorsements", color = PrimaryNeon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(imageVector = Icons.Default.ThumbUp, contentDescription = "thumb", tint = PrimaryNeon, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Privacy and Compliance card (GDPR Data Portability & Erasure)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SurfaceDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, BorderNeon)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "PRIVACY & COMPLIANCE",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Align is GDPR compliant by design. Access, port, or permanently delete your professional node credentials below.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = { viewModel.logoutUser() },
                            colors = ButtonDefaults.buttonColors(containerColor = BorderNeon, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().height(40.dp).padding(bottom = 8.dp).testTag("sign_out_button")
                        ) {
                            Text("SECURE SIGN OUT", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showExportDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Text("EXPORT DATA", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { showDeleteConfirm = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PinkNeon, contentColor = Color.White),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Text("DELETE PROFILE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Custom Overlay for Exporting Data
    if (showExportDialog) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BackgroundDark.copy(alpha = 0.95f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(PrimaryNeon.copy(alpha = 0.15f))
                        .border(1.dp, PrimaryNeon, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "PORTABLE DATA LEDGER",
                        color = PrimaryNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Under GDPR Article 20 (Right to Data Portability), you are entitled to download a complete digital copy of your personal discovery record.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Portable JSON block
                val exportJson = """
                {
                  "profile_meta": {
                    "name": "${viewModel.myName}",
                    "email": "${viewModel.myEmail}",
                    "headline": "${viewModel.myHeadline}",
                    "bio": "${viewModel.myBio.replace("\"", "\\\"").replace("\n", " ")}",
                    "company": "${viewModel.myCompany}"
                  },
                  "demographics": {
                    "gender": "${viewModel.myGender}",
                    "age": ${viewModel.myAge},
                    "coordinate": "${viewModel.myArea}, ${viewModel.myCity}, ${viewModel.myCountry}"
                  },
                  "skills_and_stats": {
                    "skills": [${viewModel.mySkills.split(",").joinToString { "\"${it.trim()}\"" }}],
                    "interests": [${viewModel.myInterests.split(",").joinToString { "\"${it.trim()}\"" }}],
                    "dislikes": [${viewModel.myDislikes.split(",").joinToString { "\"${it.trim()}\"" }}],
                    "endorsements": "${viewModel.myEndorsements}"
                  },
                  "node_licensing": {
                    "verification_badge": true,
                    "auth_mechanism": "2FA TOTP",
                    "gdpr_compliant": true
                  }
                }
                """.trimIndent()

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .border(1.dp, BorderNeon, RoundedCornerShape(12.dp)),
                    color = Color(0xFF070708),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(14.dp).verticalScroll(rememberScrollState())) {
                        Text(
                            text = exportJson,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 15.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { showExportDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("CLOSE LEDGER", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Custom Overlay for Account Deletion
    if (showDeleteConfirm) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BackgroundDark.copy(alpha = 0.98f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = PinkNeon,
                    modifier = Modifier.size(64.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "HARD PURGE DISCOVERY NODE?",
                    color = PinkNeon,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "This action is fully irreversible. Under GDPR Article 17 (Right to Erasure), clicking proceed will permanently erase all connections, profile details, endorsement weights, message history, and cached credentials, purging your cryptographic node from the network.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        viewModel.deleteAccountPurge {
                            showDeleteConfirm = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PinkNeon, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("PERMANENTLY PURGE ALL DATA", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showDeleteConfirm = false },
                    border = BorderStroke(1.dp, BorderNeon),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("CANCEL", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = PrimaryNeon, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = TextSecondary, fontSize = 10.sp)
    }
}


// --- DYNAMIC ALIGNMENT MATCH CELEBRATION DIALOGUE OVERLAY ---
@Composable
fun MatchOverlay(
    profile: Profile?,
    onStartChat: () -> Unit,
    onKeepSwiping: () -> Unit
) {
    if (profile == null) return

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundDark.copy(alpha = 0.95f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Neon glowing visual header
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryNeon.copy(alpha = 0.15f))
                    .border(2.dp, PrimaryNeon, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "ALIGNMENT FOUND!",
                    color = PrimaryNeon,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Two overlapping Gradient Avatar rings (Tinder Style match visualization)
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User Avatar
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(AccentNeonBlue, BackgroundDark))
                        )
                        .border(2.dp, PrimaryNeon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("GS", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Connection Match Avatar
                val targetInitials = profile.name.split(" ").mapNotNull { it.firstOrNull() }.joinToString("")
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                if (profile.isMentor) listOf(AccentPurple, BackgroundDark)
                                else listOf(PrimaryNeon, SurfaceDark)
                            )
                        )
                        .border(2.dp, if (profile.isMentor) AccentPurple else PrimaryNeon, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(targetInitials, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Secure Mentorship Connection!",
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "You and ${profile.name} both swiped on each other's core craft capabilities.",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Premium actionable buttons
            Button(
                onClick = onStartChat,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = BackgroundDark),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("match_start_chat")
            ) {
                Text("INITIATE MEANINGFUL CHAT", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onKeepSwiping,
                border = BorderStroke(1.dp, BorderNeon),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("match_keep_swiping")
            ) {
                Text("KEEP SWIPING", fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            }
        }
    }
}

fun getFileName(context: android.content.Context, uri: android.net.Uri): String? {
    var result: String? = null
    if (uri.scheme == "content") {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        try {
            if (cursor != null && cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    result = cursor.getString(index)
                }
            }
        } finally {
            cursor?.close()
        }
    }
    if (result == null) {
        result = uri.path
        val cut = result?.lastIndexOf('/')
        if (cut != null && cut != -1) {
            result = result?.substring(cut + 1)
        }
    }
    return result
}
