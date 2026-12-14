package com.yomu.xvideos.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.yomu.xvideos.data.Video
import com.yomu.xvideos.ui.components.AppBackground
import com.yomu.xvideos.ui.components.MenuDrawerContent
import com.yomu.xvideos.ui.components.glass
import com.yomu.xvideos.ui.screens.FavoritesScreen
import com.yomu.xvideos.ui.screens.HistoryScreen
import com.yomu.xvideos.ui.screens.HomeScreen
import com.yomu.xvideos.ui.screens.LoginScreen
import com.yomu.xvideos.ui.screens.PlayerScreen
import com.yomu.xvideos.ui.screens.SplashScreen
import com.yomu.xvideos.ui.theme.Accent
import com.yomu.xvideos.ui.theme.TextMuted
import kotlinx.coroutines.launch

private data class TabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val tabs = listOf(
    TabItem("home", "Inicio", Icons.Filled.Home),
    TabItem("favorites", "Favoritos", Icons.Filled.Favorite),
    TabItem("history", "Historial", Icons.Filled.History),
)

@Composable
fun AppNavigation() {
    var showSplash by rememberSaveable { mutableStateOf(true) }
    if (showSplash) {
        SplashScreen(onFinished = { showSplash = false })
        return
    }

    val navController = rememberNavController()
    val viewModel: XvideosViewModel = viewModel()

    if (!viewModel.isLoggedIn) {
        LoginScreen(
            loading = viewModel.authLoading,
            error = viewModel.authError,
            onLogin = viewModel::login,
            onRegister = viewModel::register,
            onClearError = viewModel::clearAuthError,
        )
        return
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"
    val showBar = currentRoute != "player"

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val onPlay: (Video) -> Unit = { video ->
        viewModel.play(video)
        navController.navigate("player")
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            MenuDrawerContent(
                username = viewModel.currentUser.orEmpty(),
                onLogout = {
                    scope.launch { drawerState.close() }
                    viewModel.logout()
                },
                isOpen = drawerState.isOpen,
                selectedSource = viewModel.selectedSource,
                onSelectSource = { source ->
                    viewModel.selectSource(source)
                    scope.launch { drawerState.close() }
                    if (navController.currentDestination?.route != "home") {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                onSelect = { categoryQuery ->
                    viewModel.selectQuery(categoryQuery)
                    scope.launch { drawerState.close() }
                    if (navController.currentDestination?.route != "home") {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                onClose = { scope.launch { drawerState.close() } },
                wifiOnly = viewModel.wifiOnly,
                onWifiOnlyChange = viewModel::updateWifiOnly,
            )
        },
    ) {
        AppBackground {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    if (showBar) {
                        GlassBottomBar(
                            currentRoute = currentRoute,
                            onSelect = { route ->
                                if (currentRoute != route) {
                                    navController.navigate(route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            onDoubleTap = { route ->
                                when (route) {
                                    "home" -> {
                                        viewModel.resetFeed()
                                        navController.navigate("home") {
                                            popUpTo("home") { inclusive = false }
                                            launchSingleTop = true
                                        }
                                        viewModel.requestScrollTop()
                                    }

                                    "favorites" -> {
                                        navController.navigate("favorites") {
                                            popUpTo("home") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                        viewModel.toggleFavoritesHidden()
                                    }

                                    else -> Unit
                                }
                            },
                        )
                    }
                },
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = "home",
                ) {
                    composable("home") {
                        HomeScreen(
                            viewModel = viewModel,
                            onPlay = onPlay,
                            onOpenMenu = { scope.launch { drawerState.open() } },
                            contentPadding = padding,
                        )
                    }
                    composable("favorites") {
                        FavoritesScreen(viewModel = viewModel, onPlay = onPlay, contentPadding = padding)
                    }
                    composable("history") {
                        HistoryScreen(viewModel = viewModel, onPlay = onPlay, contentPadding = padding)
                    }
                    composable("player") {
                        PlayerScreen(
                            viewModel = viewModel,
                            onBack = {
                                viewModel.closePlayer()
                                navController.popBackStack()
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlassBottomBar(
    currentRoute: String,
    onSelect: (String) -> Unit,
    onDoubleTap: (String) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(30.dp), topAlpha = 0.14f, bottomAlpha = 0.06f, elevation = 20)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .then(
                            if (selected) Modifier.background(Accent.copy(alpha = 0.18f)) else Modifier
                        )
                        .combinedClickable(
                            onClick = { onSelect(tab.route) },
                            onDoubleClick = { onDoubleTap(tab.route) },
                        )
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) Accent else TextMuted,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) Accent else TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}
