package com.example

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.model.AppLanguage
import com.example.ui.components.FloatingStatusBanner
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalizationProvider
import com.example.ui.screens.AccessScreen
import com.example.ui.screens.AuditAiScreen
import com.example.ui.screens.CecomScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OperationsScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.FrioCarnesUiState
import com.example.ui.viewmodel.FrioCarnesViewModel
import kotlinx.serialization.Serializable

@Serializable object RouteDashboard
@Serializable object RouteOperations
@Serializable object RouteCecom
@Serializable object RouteAudit

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                TacticalCoreApp()
            }
        }
    }
}

@Composable
fun TacticalCoreApp(
    viewModel: FrioCarnesViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { LocalizationProvider.get(state.language) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        if (!state.isAuthenticated) {
            AccessScreen(state = state, strings = strings, viewModel = viewModel)
        } else {
            AuthenticatedShell(state = state, strings = strings, viewModel = viewModel)
        }

        FloatingStatusBanner(
            banner = state.banner,
            onDismiss = { viewModel.dismissBanner() },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 10.dp)
        )
    }
}

@Composable
private fun AuthenticatedShell(
    state: FrioCarnesUiState,
    strings: com.example.ui.i18n.AppStrings,
    viewModel: FrioCarnesViewModel
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val navItems = listOf(
        Triple(RouteDashboard, strings.navCommand, Icons.Default.Security),
        Triple(RouteOperations, strings.navOperations, Icons.Default.Assignment),
        Triple(RouteCecom, strings.navCecom, Icons.Default.Videocam),
        Triple(RouteAudit, strings.navAudit, Icons.Default.FactCheck)
    )

    fun navigateTo(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            containerColor = ObsidianBg,
            topBar = {
                Surface(
                    color = SurfacePanel,
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = state.selectedPersonnel?.fullName ?: "Juana Rabanales",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                StatusPill(
                                    text = state.activeRole.shortBadge,
                                    color = if (state.activeRole.isSecurityCommand) LinceGold else CryoCyan
                                )
                            }
                            Text(
                                text = "FRÍO CARNES J-30788196-8 • ${state.activeGate.labelEs}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    val next = if (state.language == AppLanguage.ES_LA) AppLanguage.EN else AppLanguage.ES_LA
                                    viewModel.selectLanguage(next)
                                },
                                modifier = Modifier.testTag("shell_language_button")
                            ) {
                                Icon(Icons.Default.Language, contentDescription = "Cambiar idioma", tint = CryoCyan)
                            }
                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier.testTag("logout_button")
                            ) {
                                Icon(Icons.Default.PowerSettingsNew, contentDescription = strings.logoutBtn, tint = CrimsonAlert)
                            }
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = SurfacePanel,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        navItems.forEach { (route, label, icon) ->
                            val selected = currentDest?.hasRoute(route::class) == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(route) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CryoCyan,
                                    selectedTextColor = CryoCyan,
                                    indicatorColor = CryoCyan.copy(alpha = 0.16f),
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_${label.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = SurfacePanel) {
                        navItems.forEach { (route, label, icon) ->
                            val selected = currentDest?.hasRoute(route::class) == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(route) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.fillMaxSize().widthIn(max = 860.dp)) {
                        NavHost(
                            navController = navController,
                            startDestination = RouteDashboard
                        ) {
                            composable<RouteDashboard> { DashboardScreen(state, strings, viewModel) }
                            composable<RouteOperations> { OperationsScreen(state, strings, viewModel) }
                            composable<RouteCecom> { CecomScreen(state, strings, viewModel) }
                            composable<RouteAudit> { AuditAiScreen(state, strings, viewModel) }
                        }
                    }
                }
            }
        }
    }
}
