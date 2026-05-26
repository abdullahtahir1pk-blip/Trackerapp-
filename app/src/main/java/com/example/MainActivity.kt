package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.TaskStreakTheme
import com.example.ui.theme.BackgroundDark
import com.example.ui.theme.BackgroundLight
import com.example.ui.viewmodel.HabitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HabitViewModel = viewModel()
            val session by viewModel.userSession.collectAsState()

            // Resolve color customization overrides
            val isDarkTheme = when (session.themeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            TaskStreakTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (!session.isLoggedIn) {
                        AuthScreen(viewModel = viewModel)
                    } else {
                        MainNavigationContainer(viewModel = viewModel, isDarkTheme = isDarkTheme)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainNavigationContainer(
    viewModel: HabitViewModel,
    isDarkTheme: Boolean
) {
    var selectedTab by remember { mutableStateOf(0) }
    var isCreatingTask by remember { mutableStateOf(false) }

    val tabs = listOf(
        NavigationItem("Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard_button"),
        NavigationItem("Journal", Icons.Filled.Book, Icons.Outlined.Book, "nav_journal_button"),
        NavigationItem("Calendar", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar_button"),
        NavigationItem("Analytics", Icons.Filled.ShowChart, Icons.Outlined.ShowChart, "nav_analytics_button"),
        NavigationItem("Settings", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile_button")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDarkTheme) {
                        listOf(Color(0xFF0D0D0D), Color(0xFF16151A))
                    } else {
                        listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0))
                    }
                )
            )
    ) {
        if (isCreatingTask) {
            // Animate task creation screen
            CreateTaskScreen(
                viewModel = viewModel,
                onNavigateBack = { isCreatingTask = false }
            )
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
                        tonalElevation = 4.dp,
                        modifier = Modifier.testTag("app_navigation_bar")
                    ) {
                        tabs.forEachIndexed { index, item ->
                            val isSelected = selectedTab == index
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = index },
                                label = { Text(item.title, style = MaterialTheme.typography.bodySmall) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.title
                                    )
                                },
                                modifier = Modifier.testTag(item.tag)
                            )
                        }
                    }
                },
                containerColor = Color.Transparent
            ) { paddingValues ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn() with fadeOut()
                        },
                        label = "MainContentTransition"
                    ) { tab ->
                        when (tab) {
                            0 -> DashboardScreen(
                                viewModel = viewModel,
                                onNavigateToCreate = { isCreatingTask = true }
                            )
                            1 -> JournalScreen(viewModel = viewModel)
                            2 -> CalendarScreen(viewModel = viewModel)
                            3 -> StatisticsScreen(viewModel = viewModel)
                            4 -> ProfileScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

data class NavigationItem(
    val title: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val tag: String
)
