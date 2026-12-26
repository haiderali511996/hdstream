package com.kestrel.tv.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.kestrel.tv.KestrelApp

object Routes {
    const val HOME = "home"
    const val COUNTRIES = "countries"
    const val GUIDE = "guide?group={group}&country={country}"
    const val SEARCH = "search"
    const val FAVORITES = "favorites"
    const val PLAYLISTS = "playlists"
    const val NOTICES = "notices"
    const val WATCH = "watch/{id}"

    fun guide(group: String? = null, country: String? = null): String {
        val q = buildList {
            group?.let { add("group=${Uri.encode(it)}") }
            country?.let { add("country=${Uri.encode(it)}") }
        }
        return if (q.isEmpty()) "guide" else "guide?" + q.joinToString("&")
    }

    fun watch(id: String) = "watch/${Uri.encode(id)}"
}

/** Lets screens open a channel without knowing about the nav graph. */
fun NavController.watch(id: String) = navigate(Routes.watch(id)) { launchSingleTop = true }

val LocalNav = staticCompositionLocalOf<NavController> { error("No NavController") }

@Composable
fun app(): KestrelApp = LocalContext.current.applicationContext as KestrelApp
