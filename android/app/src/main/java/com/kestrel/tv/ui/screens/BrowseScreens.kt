package com.kestrel.tv.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kestrel.tv.data.Channel
import com.kestrel.tv.data.Regions
import com.kestrel.tv.data.countries
import com.kestrel.tv.data.groups
import com.kestrel.tv.ui.LocalNav
import com.kestrel.tv.ui.Routes
import com.kestrel.tv.ui.app
import com.kestrel.tv.ui.components.ChannelRow
import com.kestrel.tv.ui.components.ChannelTile
import com.kestrel.tv.ui.components.CountChip
import com.kestrel.tv.ui.components.EmptyNote
import com.kestrel.tv.ui.components.ScreenHeader
import com.kestrel.tv.ui.theme.K
import com.kestrel.tv.ui.watch

/** Channels as a grid or list, with header content above them. */
@Composable
private fun ChannelBrowser(
    channels: List<Channel>,
    asGrid: Boolean,
    empty: String,
    header: @Composable () -> Unit,
) {
    val repo = app().repository
    val nav = LocalNav.current
    val saved by repo.saved.collectAsStateWithLifecycle()
    if (asGrid) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(150.dp),
            contentPadding = ScreenPadding,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { header() }
            if (channels.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) { EmptyNote(empty) }
            items(channels, key = { it.id }) { c -> ChannelTile(c) { nav.watch(c.id) } }
        }
    } else {
        LazyColumn(contentPadding = ScreenPadding) {
            item { header() }
            if (channels.isEmpty()) item { EmptyNote(empty) }
            items(channels, key = { it.id }) { c ->
                ChannelRow(c, c.id in saved.favorites, { repo.toggleFavorite(c.id) }, { nav.watch(c.id) })
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GuideScreen(group: String?, country: String?) {
    val repo = app().repository
    val nav = LocalNav.current
    val channels by repo.channels.collectAsStateWithLifecycle()
    val saved by repo.saved.collectAsStateWithLifecycle()
    val inCountry = if (country == null) channels else channels.filter { it.country == country }
    val shown = if (group == null) inCountry else inCountry.filter { it.group == group }
    val countries = remember(channels) { channels.countries() }
    val groups = remember(inCountry) { inCountry.groups() }
    val title = listOfNotNull(group, country?.let { Regions.name(it) }).joinToString(" · ").ifEmpty { "All channels" }

    // Changing a filter replaces this screen rather than stacking another one.
    fun open(g: String?, c: String?) = nav.navigate(Routes.guide(g, c)) {
        popUpTo(Routes.GUIDE) { inclusive = true }
        launchSingleTop = true
    }

    ChannelBrowser(shown, saved.guideAsGrid, "No channels here.") {
        Column(Modifier.padding(bottom = 8.dp)) {
            ScreenHeader("Guide", title)
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${shown.size} channel${if (shown.size == 1) "" else "s"}", color = K.Muted, modifier = Modifier.weight(1f))
                SingleChoiceSegmentedButtonRow {
                    listOf("Grid" to true, "List" to false).forEachIndexed { i, (label, grid) ->
                        SegmentedButton(
                            selected = saved.guideAsGrid == grid,
                            onClick = { repo.setGuideAsGrid(grid) },
                            shape = SegmentedButtonDefaults.itemShape(i, 2),
                        ) { Text(label) }
                    }
                }
            }
            if (countries.size > 1) {
                Text("COUNTRY", style = K.Eyebrow, color = K.Muted, modifier = Modifier.padding(bottom = 8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountChip("All", channels.size, country == null) { open(group, null) }
                    countries.forEach { c ->
                        val label = listOf(Regions.flag(c.name), Regions.name(c.name)).filter { it.isNotBlank() }.joinToString(" ")
                        CountChip(label, c.count, c.name == country) { open(null, c.name) }
                    }
                }
                Spacer(Modifier.size(16.dp))
            }
            Text("CATEGORY", style = K.Eyebrow, color = K.Muted, modifier = Modifier.padding(bottom = 8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CountChip("All", inCountry.size, group == null) { open(null, country) }
                groups.forEach { g -> CountChip(g.name, g.count, g.name == group) { open(g.name, country) } }
            }
            Spacer(Modifier.size(16.dp))
        }
    }
}

@Composable
fun FavoritesScreen() {
    val repo = app().repository
    val channels by repo.channels.collectAsStateWithLifecycle()
    val saved by repo.saved.collectAsStateWithLifecycle()
    val byId = remember(channels) { channels.associateBy { it.id } }
    val list = saved.favorites.mapNotNull { byId[it] }
    ChannelBrowser(list, true, "Tap ☆ in the player, or in the guide’s list view, to keep a channel here.") {
        ScreenHeader("Favourites", "Your channels")
    }
}

@Composable
fun SearchScreen() {
    val repo = app().repository
    val channels by repo.channels.collectAsStateWithLifecycle()
    var q by rememberSaveable { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    val needle = q.trim().lowercase()
    val asNumber = needle.toIntOrNull()
    val results = if (needle.isEmpty()) emptyList() else channels.filter {
        it.number == asNumber || it.name.lowercase().contains(needle) ||
            it.group.lowercase().contains(needle) || it.country.lowercase().contains(needle) ||
            Regions.name(it.country).lowercase().contains(needle)
    }
    ChannelBrowser(results, false, if (needle.isEmpty()) "Type to search ${channels.size} channels." else "Nothing matches “$q”.") {
        Column(Modifier.padding(bottom = 12.dp)) {
            Text("SEARCH", style = K.Eyebrow)
            OutlinedTextField(
                value = q,
                onValueChange = { q = it },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).focusRequester(focus),
                placeholder = { Text("Channel, category, country or number") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = K.Signal, unfocusedBorderColor = K.Line),
            )
        }
    }
}

@Composable
fun CountriesScreen() {
    val repo = app().repository
    val nav = LocalNav.current
    val channels by repo.channels.collectAsStateWithLifecycle()
    val countries = remember(channels) { channels.countries() }
    val unplaced = channels.count { it.country.isBlank() }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = ScreenPadding) {
        item { ScreenHeader("Countries", "Browse by country") }
        if (countries.isEmpty()) item { EmptyNote("None of your channels has a country set.") }
        items(countries, key = { it.name }) { c ->
            Column {
                Row(
                    Modifier.fillMaxWidth().clickable { nav.navigate(Routes.guide(country = c.name)) }.padding(vertical = 14.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(width = 40.dp, height = 30.dp).clip(RoundedCornerShape(6.dp)).background(K.Ink3),
                        contentAlignment = Alignment.Center,
                    ) {
                        val f = Regions.flag(c.name)
                        Text(f.ifEmpty { c.name.take(2).uppercase() }, fontFamily = if (f.isEmpty()) K.Mono else null, fontSize = if (f.isEmpty()) 13.sp else 20.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(Regions.name(c.name), fontWeight = FontWeight.SemiBold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                    Text("${c.count}", fontFamily = K.Mono, fontSize = 12.sp, color = K.Muted)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = K.Muted)
                }
                HorizontalDivider(color = K.Line)
            }
        }
        if (unplaced > 0 && countries.isNotEmpty()) item {
            Text(
                "$unplaced channel${if (unplaced == 1) " has" else "s have"} no country in its playlist.",
                color = K.Muted, fontSize = 13.sp, modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
