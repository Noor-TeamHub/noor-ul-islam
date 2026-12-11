package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.LocalizedStrings
import com.example.ui.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val initialRoute = intent?.getStringExtra("navigate_route")
        setContent {
            val viewModel: NoorViewModel = viewModel()
            LaunchedEffect(initialRoute) {
                if (!initialRoute.isNullOrBlank()) {
                    viewModel.activeRoute = initialRoute
                    intent?.removeExtra("navigate_route")
                }
            }

            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val strings by viewModel.strings.collectAsStateWithLifecycle()

            if (viewModel.activeRoute != "home") {
                BackHandler { viewModel.activeRoute = "home" }
            }

            val layoutDir = if (strings.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            MyApplicationTheme(darkTheme = settings.isDarkMode) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    IslamicGeometricBackground {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            containerColor = Color.Transparent,
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                NoorBottomNavigation(
                                    activeRoute = viewModel.activeRoute,
                                    strings = strings,
                                    onRouteSelected = { targetRoute ->
                                        viewModel.activeRoute = targetRoute
                                    }
                                )
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding)
                            ) {
                                Crossfade(
                                    targetState = viewModel.activeRoute,
                                    label = "NoorMainRouteCrossfade"
                                ) { route ->
                                    when (route) {
                                        "home" -> HomeScreen(viewModel = viewModel)
                                        "quran" -> QuranScreen(viewModel = viewModel)
                                        "tasbeeh" -> TasbeehScreen(viewModel = viewModel)
                                        "namaz" -> NamazAndQiblaScreen(viewModel = viewModel)
                                        "calendar" -> IslamicCalendarScreen(viewModel = viewModel)
                                        "quiz" -> QuizScreen(viewModel = viewModel)
                                        "knowledge" -> KnowledgeScreen(viewModel = viewModel)
                                        "settings" -> SettingsScreen(viewModel = viewModel)
                                        else -> HomeScreen(viewModel = viewModel)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoorBottomNavigation(
    activeRoute: String,
    strings: LocalizedStrings,
    onRouteSelected: (String) -> Unit
) {
    NavigationBar(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("app_bottom_nav"),
        containerColor = EmeraldSecondaryBg,
        tonalElevation = 8.dp
    ) {
        val navItems = listOf(
            NavigationItem("home", strings.navHome, Icons.Default.Home),
            NavigationItem("quran", strings.navQuran, Icons.Default.MenuBook),
            NavigationItem("namaz", strings.navNamaz, Icons.Default.AccessTime),
            NavigationItem("tasbeeh", strings.navTasbeeh, Icons.Default.Fingerprint),
            NavigationItem("calendar", strings.navCalendar, Icons.Default.CalendarMonth),
            NavigationItem("settings", strings.navSettings, Icons.Default.Settings)
        )

        navItems.forEach { item ->
            val isSelected = activeRoute == item.route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onRouteSelected(item.route) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) LuxuryGold else CreamMuted
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) LuxuryGold else CreamMuted
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = LuxuryGold.copy(alpha = 0.18f)
                ),
                modifier = Modifier.testTag("nav_item_${item.route}")
            )
        }
    }
}

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)
