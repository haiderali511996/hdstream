package com.kestrel.tv.ui.screens

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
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
import com.kestrel.tv.ui.components.ChannelTile
import com.kestrel.tv.ui.components.CountChip
import com.kestrel.tv.ui.components.SectionTitle
import com.kestrel.tv.ui.components.focusRing
import com.kestrel.tv.ui.theme.K
import com.kestrel.tv.ui.theme.initials
import com.kestrel.tv.ui.watch

val ScreenPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 32.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen() {
    val repo = app().repository
    val nav = LocalNav.current
    val channels by repo.channels.collectAsStateWithLifecycle()
    val saved by repo.saved.collectAsStateWithLifecycle()
    val byId = remember(channels) { channels.associateBy { it.id } }
    val recents = saved.recents.mapNotNull { byId[it] }
    val favs = saved.favorites.mapNotNull { byId[it] }
    val groups = remember(channels) { channels.groups() }
    val countries = remember(channels) { channels.countries() }

    if (channels.isEmpty()) {
        Column(Modifier.fillMaxSize().padding(ScreenPadding)) {
            Text("NOTHING TO WATCH YET", style = K.Eyebrow)
            Text("Add a playlist to start watching.", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = 12.dp))
            Button(onClick = { nav.navigate(Routes.PLAYLISTS) }) { Text("Add a playlist") }
        }
        return
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 5
            maxWidth >= 600.dp -> 4
            else -> 2
        }
        LazyColumn(contentPadding = ScreenPadding, verticalArrangement = Arrangement.spacedBy(28.dp)) {
            if (recents.isNotEmpty()) item { Rail("Continue watching", recents) { nav.watch(it.id) } }

            item {
                Column {
                    SectionTitle("Categories")
                    val cards = listOf(CategoryCardData("All channels", channels.size, null)) +
                        groups.map { CategoryCardData(it.name, it.count, it.name) }
                    cards.chunked(columns).forEach { row ->
                        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            row.forEach { c ->
                                CategoryCard(c, Modifier.weight(1f)) { nav.navigate(Routes.guide(group = c.group)) }
                            }
                            repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }

            if (favs.isNotEmpty()) item { Rail("Favourites", favs) { nav.watch(it.id) } }
            item { Rail("All channels", channels.take(24)) { nav.watch(it.id) } }

            if (countries.isNotEmpty()) item {
                Column {
                    SectionTitle("Countries", action = "See all") { nav.navigate(Routes.COUNTRIES) }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        countries.take(12).forEach { c ->
                            val label = listOf(Regions.flag(c.name), Regions.name(c.name)).filter { it.isNotBlank() }.joinToString(" ")
                            CountChip(label, c.count) { nav.navigate(Routes.guide(country = c.name)) }
                        }
                    }
                }
            }
        }
    }
}

data class CategoryCardData(val name: String, val count: Int, val group: String?)

@Composable
private fun CategoryCard(data: CategoryCardData, modifier: Modifier, onClick: () -> Unit) {
    val tone = if (data.group == null) K.Signal else K.toneFor(data.name)
    val shape = RoundedCornerShape(14.dp)
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier
            .heightIn(min = 118.dp)
            .clip(shape)
            .background(lerp(K.Ink2, tone, 0.16f))
            .focusRing(interaction, shape, lerp(K.Line, tone, 0.3f))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(14.dp),
    ) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(tone), contentAlignment = Alignment.Center) {
            Text(if (data.group == null) "★" else initials(data.name), color = K.Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(Modifier.height(14.dp))
        Text(data.name, style = MaterialTheme.typography.titleMedium, color = Color(0xFFF1EADB))
        Text("${data.count}", fontFamily = K.Mono, fontSize = 12.sp, color = K.Muted)
    }
}

@Composable
fun Rail(title: String, channels: List<Channel>, onOpen: (Channel) -> Unit) {
    Column {
        SectionTitle(title)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(channels, key = { it.id }) { c -> ChannelTile(c, Modifier.width(150.dp)) { onOpen(c) } }
        }
    }
}
