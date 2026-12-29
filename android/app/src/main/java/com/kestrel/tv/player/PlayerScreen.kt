package com.kestrel.tv.player

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.KeyEvent as AndroidKey
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.nativeKeyCode
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.kestrel.tv.MainActivity
import com.kestrel.tv.data.Channel
import com.kestrel.tv.ui.LocalNav
import com.kestrel.tv.ui.app
import com.kestrel.tv.ui.components.ChannelRow
import com.kestrel.tv.ui.components.EmptyNote
import com.kestrel.tv.ui.components.LiveTag
import com.kestrel.tv.ui.theme.K
import com.kestrel.tv.ui.theme.pad
import kotlinx.coroutines.delay

private const val IDLE_MS = 4000L

@Composable
fun PlayerScreen(startId: String) {
    val repo = app().repository
    val nav = LocalNav.current
    val activity = LocalContext.current as MainActivity
    val channels by repo.channels.collectAsStateWithLifecycle()
    val saved by repo.saved.collectAsStateWithLifecycle()

    // Channel changes happen here, so the back stack keeps one player screen.
    var currentId by rememberSaveable { mutableStateOf(startId) }
    val index = channels.indexOfFirst { it.id == currentId }
    val channel = channels.getOrNull(index)

    val context = LocalContext.current
    val ps = remember { PlayerState(context, saved.muted) }
    DisposableEffect(Unit) { onDispose { ps.release() } }

    LaunchedEffect(channel?.url) {
        channel ?: return@LaunchedEffect
        ps.play(channel.url)
        repo.markWatched(channel.id)
    }

    // Keep the screen awake and let the activity go into picture-in-picture.
    val view = LocalView.current
    DisposableEffect(Unit) {
        view.keepScreenOn = true
        activity.pipAllowed = true
        onDispose {
            view.keepScreenOn = false
            activity.pipAllowed = false
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    if (channel == null) {
        Column(Modifier.fillMaxSize().background(K.Ink).statusBarsPadding().padding(16.dp)) {
            IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            EmptyNote("That channel isn’t in your playlists any more.")
        }
        return
    }

    fun step(d: Int) {
        if (channels.isEmpty()) return
        val next = channels[((index + d) % channels.size + channels.size) % channels.size]
        currentId = next.id
    }

    var chrome by remember { mutableStateOf(true) }
    var wakeTick by remember { mutableIntStateOf(0) }
    fun wake() { chrome = true; wakeTick++ }
    LaunchedEffect(wakeTick, ps.state) {
        if (ps.state == PlayState.ERROR || ps.state == PlayState.PAUSED) return@LaunchedEffect
        delay(IDLE_MS)
        chrome = false
    }

    var drawer by remember { mutableStateOf(false) }
    var entry by remember { mutableStateOf("") }
    LaunchedEffect(entry) {
        if (entry.isEmpty()) return@LaunchedEffect
        delay(1200)
        channels.firstOrNull { it.number == entry.toIntOrNull() }?.let { currentId = it.id }
        entry = ""
    }

    val toggleMute = {
        ps.changeMuted(!ps.muted)
        repo.setMuted(ps.muted)
    }

    val config = LocalConfiguration.current
    val tv = activity.isTv
    val fullscreen = tv || config.orientation == Configuration.ORIENTATION_LANDSCAPE
    val forcedLandscape = activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

    // Hide the system bars while the picture fills the screen.
    DisposableEffect(fullscreen) {
        val ctl = WindowCompat.getInsetsController(activity.window, view)
        if (fullscreen) {
            ctl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctl.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            ctl.show(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { ctl.show(WindowInsetsCompat.Type.systemBars()) }
    }

    BackHandler(enabled = drawer || forcedLandscape) {
        when {
            drawer -> drawer = false
            forcedLandscape -> activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    val focus = remember { FocusRequester() }
    LaunchedEffect(fullscreen) { runCatching { focus.requestFocus() } }

    val keys = Modifier
        .focusRequester(focus)
        .focusable()
        .onPreviewKeyEvent { e ->
            if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val code = e.key.nativeKeyCode
            val digit = when (code) {
                in AndroidKey.KEYCODE_0..AndroidKey.KEYCODE_9 -> code - AndroidKey.KEYCODE_0
                in AndroidKey.KEYCODE_NUMPAD_0..AndroidKey.KEYCODE_NUMPAD_9 -> code - AndroidKey.KEYCODE_NUMPAD_0
                else -> -1
            }
            when {
                digit >= 0 -> { entry = (entry + digit).takeLast(4); true }
                code == AndroidKey.KEYCODE_CHANNEL_UP || code == AndroidKey.KEYCODE_PAGE_UP -> { step(-1); true }
                code == AndroidKey.KEYCODE_CHANNEL_DOWN || code == AndroidKey.KEYCODE_PAGE_DOWN -> { step(1); true }
                code == AndroidKey.KEYCODE_MEDIA_PLAY_PAUSE || code == AndroidKey.KEYCODE_SPACE -> { ps.togglePause(); wake(); true }
                code == AndroidKey.KEYCODE_M || code == AndroidKey.KEYCODE_VOLUME_MUTE -> { toggleMute(); true }
                // With the controls hidden, up/down change channel like a TV remote.
                !chrome && !drawer && code == AndroidKey.KEYCODE_DPAD_UP -> { step(-1); true }
                !chrome && !drawer && code == AndroidKey.KEYCODE_DPAD_DOWN -> { step(1); true }
                !chrome && !drawer && code == AndroidKey.KEYCODE_DPAD_RIGHT -> { drawer = true; true }
                !chrome && (code == AndroidKey.KEYCODE_DPAD_CENTER || code == AndroidKey.KEYCODE_ENTER) -> { wake(); true }
                else -> { wake(); false }
            }
        }

    if (activity.inPip) {
        Box(Modifier.fillMaxSize().background(Color.Black)) { Video(ps) }
        return
    }

    val fav = channel.id in saved.favorites
    val controls = Controls(
        ps = ps,
        fav = fav,
        onFav = { repo.toggleFavorite(channel.id) },
        onMute = toggleMute,
        onPip = { activity.enterPip() },
        onPrev = { step(-1) },
        onNext = { step(1) },
        onList = { drawer = !drawer },
        listOpen = drawer,
        onFullscreen = {
            activity.requestedOrientation =
                if (fullscreen && !tv) ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        },
        fullscreen = fullscreen,
        showFullscreen = !tv,
        canPip = activity.canPip,
    )

    if (fullscreen) {
        Box(keys.fillMaxSize().background(Color.Black).clickable(remember { MutableInteractionSource() }, null) { if (chrome) chrome = false else wake() }) {
            Video(ps)
            Overlays(ps, entry, compact = false, onRetry = ps::retry, onNext = { step(1) })
            AnimatedVisibility(chrome, enter = fadeIn(), exit = fadeOut()) {
                Box(Modifier.fillMaxSize()) {
                    TopOsd(channel, ps.state == PlayState.PLAYING, onBack = {
                        if (forcedLandscape) activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED else nav.popBackStack()
                    }, modifier = Modifier.align(Alignment.TopStart).padding(end = if (drawer) 340.dp else 0.dp))
                    BottomOsd(controls, Modifier.align(Alignment.BottomStart).padding(end = if (drawer) 340.dp else 0.dp))
                }
            }
            AnimatedVisibility(
                drawer, modifier = Modifier.align(Alignment.CenterEnd),
                enter = slideInHorizontally { it }, exit = slideOutHorizontally { it },
            ) {
                Box(Modifier.width(340.dp).fillMaxHeight().background(Color(0xF012110F))) {
                    ChannelList(channels, channel.id, saved.favorites, repo::toggleFavorite, header = null) { currentId = it.id; drawer = false }
                }
            }
        }
    } else {
        Column(keys.fillMaxSize().background(K.Ink).statusBarsPadding()) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(Color.Black)
                    .clickable(remember { MutableInteractionSource() }, null) { if (chrome) chrome = false else wake() },
            ) {
                Video(ps)
                Overlays(ps, entry, compact = true, onRetry = ps::retry, onNext = { step(1) })
                Fade(chrome) {
                    Box(Modifier.fillMaxSize()) {
                        OsdButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", Modifier.align(Alignment.TopStart).padding(10.dp)) { nav.popBackStack() }
                        if (ps.state == PlayState.PLAYING) LiveTag(Modifier.align(Alignment.TopEnd).padding(14.dp))
                        Row(Modifier.align(Alignment.BottomEnd).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            controls.Compact()
                        }
                    }
                }
            }
            ChannelList(channels, channel.id, saved.favorites, repo::toggleFavorite, header = {
                Row(Modifier.padding(start = 8.dp, end = 0.dp, top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(pad(channel.number), style = K.Number, fontSize = 30.sp, color = K.Signal)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(channel.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(listOf(channel.group, channel.country).filter { it.isNotBlank() }.joinToString(" · "), color = K.Muted, fontSize = 14.sp)
                    }
                    IconButton(onClick = { repo.toggleFavorite(channel.id) }) {
                        Icon(if (fav) Icons.Filled.Star else Icons.Outlined.StarOutline, "Favourite", tint = if (fav) K.Signal else K.Muted)
                    }
                }
            }) { currentId = it.id }
        }
    }
}

/** Fade in and out, outside any Row or Column scope. */
@Composable
private fun Fade(visible: Boolean, content: @Composable () -> Unit) {
    AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) { content() }
}

@OptIn(UnstableApi::class)
@Composable
private fun Video(ps: PlayerState) {
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                setKeepContentOnPlayerReset(true)
                player = ps.player
            }
        },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun BoxScope.Overlays(ps: PlayerState, entry: String, compact: Boolean, onRetry: () -> Unit, onNext: () -> Unit) {
    if (ps.state == PlayState.LOADING) {
        Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(Modifier.size(20.dp), color = K.Signal, strokeWidth = 2.dp, trackColor = K.Line)
            Spacer(Modifier.width(12.dp))
            Text("TUNING", fontFamily = K.Mono, fontSize = 13.sp, color = K.Muted, letterSpacing = 3.sp)
        }
    }
    if (ps.state == PlayState.ERROR) {
        Column(
            Modifier.align(Alignment.Center).widthIn(max = 460.dp).padding(16.dp)
                .clip(RoundedCornerShape(14.dp)).background(K.Ink2).padding(if (compact) 14.dp else 24.dp),
        ) {
            Text("NO SIGNAL", style = K.Eyebrow)
            Text(ps.error.orEmpty(), modifier = Modifier.padding(vertical = if (compact) 6.dp else 12.dp), fontSize = if (compact) 14.sp else 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onRetry) { Text("Try again") }
                OutlinedButton(onClick = onNext) { Text("Next channel") }
            }
        }
    }
    if (entry.isNotEmpty()) {
        Text(
            entry.padStart(3, '-'),
            modifier = Modifier.align(Alignment.TopEnd).padding(top = if (compact) 12.dp else 90.dp, end = 16.dp)
                .clip(RoundedCornerShape(8.dp)).background(Color(0xD912110F)).padding(horizontal = 14.dp, vertical = 4.dp),
            style = K.Number, fontSize = if (compact) 30.sp else 52.sp, color = K.Signal,
        )
    }
}

@Composable
private fun TopOsd(channel: Channel, live: Boolean, onBack: () -> Unit, modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xC0000000), Color.Transparent)))
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OsdButton(Icons.AutoMirrored.Filled.ArrowBack, "Back", onClick = onBack)
        Spacer(Modifier.width(16.dp))
        Text(pad(channel.number), style = K.Number, fontSize = 38.sp, color = K.Signal)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(channel.name, fontWeight = FontWeight.Bold, fontSize = 22.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(listOf(channel.group, channel.country).filter { it.isNotBlank() }.joinToString(" · "), color = Color(0xB3F1EADB), fontSize = 14.sp)
        }
        if (live) LiveTag()
    }
}

@Composable
private fun BottomOsd(c: Controls, modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC000000))))
            .padding(horizontal = 24.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OsdButton(Icons.Filled.KeyboardArrowUp, "Previous channel", onClick = c.onPrev)
        Spacer(Modifier.width(8.dp))
        OsdButton(Icons.Filled.KeyboardArrowDown, "Next channel", onClick = c.onNext)
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OsdButton(if (c.fav) Icons.Filled.Star else Icons.Outlined.StarOutline, "Favourite", on = c.fav, onClick = c.onFav)
            c.Compact()
            OsdButton(Icons.AutoMirrored.Filled.List, "Channel list", on = c.listOpen, onClick = c.onList)
        }
    }
}

/** The buttons shared by both layouts. */
private class Controls(
    val ps: PlayerState,
    val fav: Boolean,
    val onFav: () -> Unit,
    val onMute: () -> Unit,
    val onPip: () -> Unit,
    val onPrev: () -> Unit,
    val onNext: () -> Unit,
    val onList: () -> Unit,
    val listOpen: Boolean,
    val onFullscreen: () -> Unit,
    val fullscreen: Boolean,
    val showFullscreen: Boolean,
    val canPip: Boolean,
) {
    @Composable
    fun Compact() {
        var menu by remember { mutableStateOf(false) }
        if (ps.qualities.size > 1) Box {
            OsdButton(Icons.Filled.HighQuality, "Quality: ${ps.chosenHeight?.let { "${it}p" } ?: "Auto"}") { menu = true }
            DropdownMenu(menu, onDismissRequest = { menu = false }, containerColor = K.Ink2) {
                DropdownMenuItem(text = { Text(if (ps.chosenHeight == null) "● Auto" else "Auto") }, onClick = { ps.chooseQuality(null); menu = false })
                ps.qualities.forEach { q ->
                    DropdownMenuItem(
                        text = { Text(if (ps.chosenHeight == q.height) "● ${q.label}" else q.label) },
                        onClick = { ps.chooseQuality(q); menu = false },
                    )
                }
            }
        }
        OsdButton(if (ps.muted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp, if (ps.muted) "Sound off" else "Sound on", onClick = onMute)
        if (canPip) OsdButton(Icons.Filled.PictureInPictureAlt, "Mini player", onClick = onPip)
        if (showFullscreen) OsdButton(if (fullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen, "Full screen", onClick = onFullscreen)
    }
}

@Composable
private fun OsdButton(icon: ImageVector, label: String, modifier: Modifier = Modifier, on: Boolean = false, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(44.dp).clip(CircleShape),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (on) K.Signal else Color(0x9912110F),
            contentColor = if (on) K.Ink else K.Paper,
        ),
    ) { Icon(icon, contentDescription = label) }
}

@Composable
private fun ChannelList(
    channels: List<Channel>,
    currentId: String,
    favorites: List<String>,
    onToggleFav: (String) -> Unit,
    header: (@Composable () -> Unit)?,
    onPick: (Channel) -> Unit,
) {
    val state = rememberLazyListState()
    val current = channels.indexOfFirst { it.id == currentId }
    LaunchedEffect(currentId) { if (current >= 0) state.animateScrollToItem(current + if (header != null) 2 else 1) }
    LazyColumn(state = state, contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)) {
        if (header != null) item { header() }
        item { Text("CHANNELS", style = K.Eyebrow, modifier = Modifier.padding(start = 8.dp, top = 10.dp, bottom = 6.dp)) }
        itemsIndexed(channels, key = { _, c -> c.id }) { _, c ->
            ChannelRow(c, c.id in favorites, { onToggleFav(c.id) }, { onPick(c) }, current = c.id == currentId)
        }
    }
}
