package com.kestrel.tv.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.kestrel.tv.data.Channel
import com.kestrel.tv.ui.theme.K
import com.kestrel.tv.ui.theme.initials
import com.kestrel.tv.ui.theme.pad

/** Logo, or a coloured monogram when there is none or it fails to load. */
@Composable
fun ChannelMark(channel: Channel, size: Dp = 44.dp) {
    val shape = RoundedCornerShape(size * 0.2f)
    val mono: @Composable () -> Unit = {
        Box(
            Modifier.size(size).clip(shape).background(K.toneFor(channel.name)),
            contentAlignment = Alignment.Center,
        ) {
            Text(initials(channel.name), color = K.Ink, fontWeight = FontWeight.Bold, fontSize = (size.value * 0.36f).sp)
        }
    }
    if (channel.logo == null) mono() else SubcomposeAsyncImage(
        model = channel.logo,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier.size(size).clip(shape).background(K.Paper),
        loading = { mono() },
        error = { mono() },
    )
}

/** Focus-aware outline so the app can be driven with a TV remote. */
@Composable
fun Modifier.focusRing(interaction: MutableInteractionSource, shape: RoundedCornerShape, rest: Color = K.Line): Modifier {
    val focused by interaction.collectIsFocusedAsState()
    return this.border(BorderStroke(if (focused) 2.dp else 1.dp, if (focused) K.Signal else rest), shape)
}

@Composable
fun ChannelTile(channel: Channel, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier
            .clip(shape)
            .background(K.Ink2)
            .focusRing(interaction, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(pad(channel.number), style = K.Number, color = K.Signal, fontSize = 12.sp)
        ChannelMark(channel, 52.dp)
        Text(channel.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(channel.group, color = K.Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun ChannelRow(channel: Channel, favourite: Boolean, onToggleFavourite: () -> Unit, onClick: () -> Unit, current: Boolean = false) {
    val shape = RoundedCornerShape(8.dp)
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(if (current) Color(0x24FF5A1F) else if (focused) K.Ink3 else Color.Transparent)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                pad(channel.number), style = K.Number, fontSize = 14.sp,
                color = if (current || focused) K.Signal else K.Muted, modifier = Modifier.width(44.dp),
            )
            ChannelMark(channel, 36.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(channel.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val meta = listOf(channel.group, channel.country).filter { it.isNotBlank() }.joinToString(" · ")
                Text(meta, color = K.Muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggleFavourite) {
                Icon(
                    if (favourite) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (favourite) "Remove from favourites" else "Add to favourites",
                    tint = if (favourite) K.Signal else K.Muted,
                )
            }
        }
        HorizontalDivider(color = K.Line)
    }
}

/** A rounded filter or link chip with a count. */
@Composable
fun CountChip(label: String, count: Int, selected: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .clip(shape)
            .background(if (selected) K.Paper else Color.Transparent)
            .focusRing(interaction, shape, if (selected) K.Paper else K.Line)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = if (selected) K.Ink else K.Paper, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.clip(CircleShape).background(if (selected) K.Ink else K.Ink3)
                .widthIn(min = 24.dp).padding(horizontal = 7.dp, vertical = 1.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("$count", fontFamily = K.Mono, fontSize = 11.sp, color = if (selected) K.Paper else K.Muted)
        }
    }
}

/** "CATEGORIES ─────── See all" */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier, action: String? = null, onAction: () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text.uppercase(), style = K.Eyebrow, color = K.Muted)
        Spacer(Modifier.width(12.dp))
        Box(Modifier.weight(1f).height(1.dp).background(K.Line))
        if (action != null) {
            Spacer(Modifier.width(12.dp))
            Text(action.uppercase(), style = K.Eyebrow, modifier = Modifier.clickable(onClick = onAction).padding(4.dp))
        }
    }
}

@Composable
fun ScreenHeader(eyebrow: String, title: String, sub: String? = null) {
    Column(Modifier.padding(bottom = 20.dp)) {
        Text(eyebrow.uppercase(), style = K.Eyebrow)
        Spacer(Modifier.height(4.dp))
        Text(title, style = MaterialTheme.typography.headlineLarge)
        if (sub != null) Text(sub, color = K.Muted, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun EmptyNote(text: String) {
    Text(text, color = K.Muted, fontSize = 16.sp, modifier = Modifier.padding(vertical = 40.dp))
}

@Composable
fun LiveTag(modifier: Modifier = Modifier) {
    Row(
        modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xBF12110F)).padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(K.Live))
        Spacer(Modifier.width(6.dp))
        Text("LIVE", fontFamily = K.Mono, fontSize = 11.sp, color = K.Live, letterSpacing = 1.5.sp)
    }
}
