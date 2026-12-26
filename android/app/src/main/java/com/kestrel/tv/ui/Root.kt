package com.kestrel.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kestrel.tv.MainActivity
import com.kestrel.tv.data.Notice
import com.kestrel.tv.data.UpdateInfo
import com.kestrel.tv.player.PlayerScreen
import com.kestrel.tv.ui.screens.CountriesScreen
import com.kestrel.tv.ui.screens.FavoritesScreen
import com.kestrel.tv.ui.screens.GuideScreen
import com.kestrel.tv.ui.screens.HomeScreen
import com.kestrel.tv.ui.screens.NoticesScreen
import com.kestrel.tv.ui.screens.PlaylistsScreen
import com.kestrel.tv.ui.screens.SearchScreen
import com.kestrel.tv.ui.theme.K

private data class Tab(val route: String, val label: String, val icon: ImageVector, val onPhone: Boolean = true)

private val TABS = listOf(
    Tab(Routes.HOME, "Home", Icons.Filled.Home),
    Tab("guide", "All channels", Icons.Filled.Apps, onPhone = false),
    Tab(Routes.COUNTRIES, "Countries", Icons.Filled.Public),
    Tab(Routes.SEARCH, "Search", Icons.Filled.Search),
    Tab(Routes.FAVORITES, "Favourites", Icons.Filled.Star),
    Tab(Routes.PLAYLISTS, "Playlists", Icons.AutoMirrored.Filled.List),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KestrelRoot() {
    val nav = rememberNavController()
    val app = app()
    val activity = LocalContext.current as MainActivity
    val saved by app.repository.saved.collectAsStateWithLifecycle()
    val notices by produceState(emptyList<Notice>()) { value = app.remote.notices() }
    val unread = notices.count { it.id !in saved.readNotices }

    var update by remember { mutableStateOf<UpdateInfo?>(null) }
    LaunchedEffect(Unit) { update = app.remote.update() }

    val entry by nav.currentBackStackEntryAsState()
    val dest = entry?.destination
    val watching = dest?.route == Routes.WATCH
    val wide = LocalConfiguration.current.screenWidthDp >= 840 || activity.isTv

    fun go(route: String) = nav.navigate(route) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun selected(route: String) = dest?.hierarchy?.any { it.route?.substringBefore('?') == route.substringBefore('?') } == true

    CompositionLocalProvider(LocalNav provides nav) {
        val host: @Composable (Modifier) -> Unit = { m ->
            NavHost(nav, startDestination = Routes.HOME, modifier = m) {
                composable(Routes.HOME) { HomeScreen() }
                composable(Routes.COUNTRIES) { CountriesScreen() }
                composable(
                    Routes.GUIDE,
                    arguments = listOf(
                        navArgument("group") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("country") { type = NavType.StringType; nullable = true; defaultValue = null },
                    ),
                ) { e -> GuideScreen(e.arguments?.getString("group"), e.arguments?.getString("country")) }
                composable(Routes.SEARCH) { SearchScreen() }
                composable(Routes.FAVORITES) { FavoritesScreen() }
                composable(Routes.PLAYLISTS) { PlaylistsScreen() }
                composable(Routes.NOTICES) { NoticesScreen(notices) }
                composable(Routes.WATCH, arguments = listOf(navArgument("id") { type = NavType.StringType })) { e ->
                    PlayerScreen(e.arguments?.getString("id").orEmpty())
                }
            }
        }

        when {
            watching -> host(Modifier.fillMaxSize())
            wide -> Row(Modifier.fillMaxSize()) {
                NavigationRail(containerColor = K.Ink, header = { Wordmark(Modifier.padding(vertical = 18.dp)) }) {
                    TABS.forEach { t ->
                        NavigationRailItem(
                            selected = selected(t.route), onClick = { go(t.route) },
                            icon = { Icon(t.icon, null) }, label = { Text(t.label) },
                            colors = NavigationRailItemDefaults.colors(selectedIconColor = K.Signal, selectedTextColor = K.Paper, indicatorColor = Color(0x24FF5A1F)),
                        )
                    }
                    NavigationRailItem(
                        selected = selected(Routes.NOTICES), onClick = { go(Routes.NOTICES) },
                        icon = { BellIcon(unread) }, label = { Text("Notifications") },
                        colors = NavigationRailItemDefaults.colors(selectedIconColor = K.Signal, selectedTextColor = K.Paper, indicatorColor = Color(0x24FF5A1F)),
                    )
                }
                VerticalDivider(color = K.Line)
                host(Modifier.fillMaxSize())
            }
            else -> Scaffold(
                containerColor = K.Ink,
                topBar = {
                    Column {
                        TopAppBar(
                            title = { Wordmark() },
                            actions = {
                                IconButton(onClick = { go(Routes.SEARCH) }) { Icon(Icons.Filled.Search, "Search") }
                                IconButton(onClick = { go(Routes.NOTICES) }) { BellIcon(unread) }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = K.Ink),
                        )
                        HorizontalDivider(color = K.Line)
                    }
                },
                bottomBar = {
                    Column {
                        HorizontalDivider(color = K.Line)
                        NavigationBar(containerColor = K.Ink) {
                            TABS.filter { it.onPhone }.forEach { t ->
                                NavigationBarItem(
                                    selected = selected(t.route), onClick = { go(t.route) },
                                    icon = { Icon(t.icon, null) }, label = { Text(t.label, fontSize = 11.sp, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = K.Signal, selectedTextColor = K.Signal,
                                        unselectedIconColor = K.Muted, unselectedTextColor = K.Muted, indicatorColor = Color(0x24FF5A1F),
                                    ),
                                )
                            }
                        }
                    }
                },
            ) { pad -> host(Modifier.padding(pad).fillMaxSize()) }
        }
    }

    update?.let { u ->
        AlertDialog(
            onDismissRequest = { update = null },
            title = { Text("Update available") },
            text = { Text("Kestrel TV ${u.versionName} is ready." + if (u.notes.isNotBlank()) "\n\n${u.notes}" else "") },
            confirmButton = {
                TextButton(enabled = u.url.isNotBlank(), onClick = { activity.openLink(u.url); update = null }) { Text("Download") }
            },
            dismissButton = { TextButton(onClick = { update = null }) { Text("Later") } },
            containerColor = K.Ink2,
        )
    }
}

@Composable
private fun BellIcon(unread: Int) {
    BadgedBox(badge = { if (unread > 0) Badge(containerColor = K.Signal, contentColor = K.Ink) { Text("$unread") } }) {
        Icon(Icons.Filled.Notifications, "Notifications")
    }
}

@Composable
private fun Wordmark(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text("kestrel", fontFamily = K.Display, fontWeight = FontWeight.Bold, fontSize = 24.sp, letterSpacing = (-1).sp)
        Spacer(Modifier.width(5.dp))
        Box(Modifier.padding(top = 2.dp)) {
            Text(
                "tv", fontFamily = K.Mono, fontSize = 11.sp, color = K.Ink,
                modifier = Modifier.background(K.Signal, androidx.compose.foundation.shape.RoundedCornerShape(3.dp)).padding(horizontal = 4.dp, vertical = 1.dp),
            )
        }
    }
}
