package com.ksheerasagara.app.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ksheerasagara.app.ui.screens.*
import com.ksheerasagara.app.ui.theme.KsTheme
import com.ksheerasagara.app.util.LocalLang
import com.ksheerasagara.app.util.rememberLang
import com.ksheerasagara.app.util.tr
import com.ksheerasagara.app.viewmodel.KsVm
import kotlinx.coroutines.delay
import com.ksheerasagara.app.ui.screens.LoginScreen
@Composable
fun KsRoot() {
    val ctx = LocalContext.current
    val lang = rememberLang(ctx)
    val sp = ctx.getSharedPreferences("ks", android.content.Context.MODE_PRIVATE)
    var dark by rememberSaveable { mutableStateOf(sp.getBoolean("dark", false)) }
    LaunchedEffect(dark) { sp.edit().putBoolean("dark", dark).apply() }

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) { delay(2800); showSplash = false }

    var loggedIn by rememberSaveable {
        mutableStateOf(false)
    }
    CompositionLocalProvider(LocalLang provides lang.value) {
        KsTheme(dark = dark) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Crossfade(
                    targetState = showSplash,
                    animationSpec = tween(700),
                    label = "splash"
                ) { s ->
                    if (s) {

                        PremiumSplashScreen()

                    } else {

                        if (!loggedIn) {

                            LoginScreen(
                                onContinue = {
                                    loggedIn = true
                                }
                            )

                        } else {

                            MainScaffold(
                                lang = lang,
                                dark = dark,
                                onToggleDark = { dark = !dark }
                            )
                        }
                    }
                }
            }
        }
    }
}

/* ─────────────  Premium Splash  ───────────── */
@Composable
private fun PremiumSplashScreen() {
    // Scale animation for cow
    val cowScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cowScale"
    )

    // Breathing ring animation
    val infinite = rememberInfiniteTransition(label = "splashRing")
    val ring1 by infinite.animateFloat(
        initialValue = 0.8f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "ring1"
    )
    val ring2 by infinite.animateFloat(
        initialValue = 0.9f, targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "ring2"
    )
    val ring1Alpha by infinite.animateFloat(
        initialValue = 0.25f, targetValue = 0.05f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "ring1a"
    )

    // Fade-in for text
    var textVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(400); textVisible = true }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1A6B3C),
                        Color(0xFF2E7D32),
                        Color(0xFF145228)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Decorative circles
        Box(
            Modifier
                .size((180 * ring2).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.04f))
        )
        Box(
            Modifier
                .size((150 * ring1).dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = ring1Alpha))
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Logo container
            Box(
                Modifier
                    .size(130.dp)
                    .scale(cowScale)
                    .shadow(20.dp, RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(Color.White, Color(0xFFF0F7EE))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("🐄", fontSize = 64.sp)
            }

            Spacer(Modifier.height(28.dp))

            // App name
            AnimatedVisibility(
                visible = textVisible,
                enter = fadeIn(tween(600)) + slideInVertically(
                    initialOffsetY = { 30 },
                    animationSpec = tween(600)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        tr("app"),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        tr("splash_tag"),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(Modifier.height(48.dp))

            // Loading dots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { i ->
                    val dotAlpha by infinite.animateFloat(
                        initialValue = 0.3f, targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            tween(600, delayMillis = i * 200),
                            RepeatMode.Reverse
                        ),
                        label = "dot$i"
                    )
                    Box(
                        Modifier
                            .size(8.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

/* ─────────────  Main Scaffold with Floating Nav  ───────────── */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(
    lang: MutableState<String>,
    dark: Boolean,
    onToggleDark: () -> Unit
) {
    val nav = rememberNavController()
    val vm: KsVm = viewModel()
    val state by vm.state.collectAsState()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route ?: "home"

    val navItems = listOf(
        NavItem("home", tr("nav_home"), Icons.Filled.Home, Icons.Outlined.Home),
        NavItem("add", tr("nav_add"), Icons.Filled.AddCircle, Icons.Outlined.AddCircle),
        NavItem("cows", tr("nav_cows"), Icons.Filled.Pets, Icons.Outlined.Pets),
        NavItem("reports", tr("nav_reports"), Icons.Filled.Description, Icons.Outlined.Description),
        NavItem("chat", tr("nav_chat"), Icons.Filled.Chat, Icons.Outlined.Chat),
        NavItem("settings", tr("nav_settings"), Icons.Filled.Settings, Icons.Outlined.Settings),
    )

    Box(Modifier.fillMaxSize()) {
        // Content area
        Column(Modifier.fillMaxSize()) {
            // Premium Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            tr("app"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            tr("tagline"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Theme toggle with smooth icon
                    FilledTonalIconButton(
                        onClick = onToggleDark,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            if (dark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    // Language toggle chip
                    AssistChip(
                        onClick = { lang.value = if (lang.value == "kn") "en" else "kn" },
                        label = {
                            Text(
                                if (lang.value == "kn") "EN" else "ಕ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Language, null, modifier = Modifier.size(16.dp))
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // NavHost with animated transitions
            NavHost(
                navController = nav,
                startDestination = "home",
                modifier = Modifier
                    .weight(1f)
                    .padding(bottom = 80.dp), // space for floating nav
                enterTransition = {
                    fadeIn(tween(300)) + slideInVertically(
                        initialOffsetY = { 40 },
                        animationSpec = tween(300)
                    )
                },
                exitTransition = { fadeOut(tween(200)) },
                popEnterTransition = { fadeIn(tween(300)) },
                popExitTransition = { fadeOut(tween(200)) }
            ) {
                composable("home") { DashboardScreen(state) }
                composable("add") { AddEntryScreen(state, vm) }
                composable("cows") { CowsScreen(state, vm) }
                composable("reports") { ReportsScreen(state, vm) }
                composable("chat") { ChatScreen(state) }
                composable("settings") {
                    SettingsScreen(
                        lang = lang.value,
                        onLang = { lang.value = it },
                        dark = dark,
                        onToggleDark = onToggleDark,
                        onReset = { vm.resetAll() }
                    )
                }
            }
        }

        // Floating Bottom Navigation
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .navigationBarsPadding()
                .shadow(16.dp, RoundedCornerShape(28.dp))
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val selected = current == item.route
                    val iconColor by animateColorAsState(
                        if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        label = "navColor"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected)
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                else Color.Transparent
                            )
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        IconButton(
                            onClick = {
                                if (current != item.route) nav.navigate(item.route) {
                                    launchSingleTop = true; popUpTo("home")
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                if (selected) item.selectedIcon else item.icon,
                                null,
                                tint = iconColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            item.label,
                            fontSize = 9.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = iconColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private data class NavItem(
    val route: String,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
