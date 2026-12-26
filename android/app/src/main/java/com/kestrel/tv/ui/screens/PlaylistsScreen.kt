package com.kestrel.tv.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kestrel.tv.data.Source
import com.kestrel.tv.data.SourceKind
import com.kestrel.tv.ui.app
import com.kestrel.tv.ui.components.ScreenHeader
import com.kestrel.tv.ui.components.SectionTitle
import com.kestrel.tv.ui.theme.K
import kotlinx.coroutines.launch
import java.io.IOException

private enum class Mode(val label: String) { ADDRESS("Address"), FILE("File"), PASTE("Paste") }

@Composable
fun PlaylistsScreen() {
    val repo = app().repository
    val saved by repo.saved.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var mode by rememberSaveable { mutableStateOf(Mode.ADDRESS) }
    var name by rememberSaveable { mutableStateOf("") }
    var url by rememberSaveable { mutableStateOf("") }
    var text by rememberSaveable { mutableStateOf("") }
    var busy by rememberSaveable { mutableStateOf(false) }
    var message by rememberSaveable { mutableStateOf<String?>(null) }
    var ok by rememberSaveable { mutableStateOf(true) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }

    fun run(block: suspend () -> Int, done: (Int) -> String) {
        busy = true
        message = null
        scope.launch {
            try {
                message = done(block()); ok = true
                name = ""; url = ""; text = ""
            } catch (e: IOException) {
                message = e.message ?: "Could not reach that address."; ok = false
            } catch (e: Exception) {
                message = e.message ?: "Something went wrong."; ok = false
            } finally {
                busy = false
            }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) run({ repo.addFromFile(name.trim(), uri) }) { "Added $it channels." }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(focusedBorderColor = K.Signal, unfocusedBorderColor = K.Line)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(ScreenPadding)) {
        ScreenHeader(
            "Playlists", "Where your channels come from",
            "Add M3U playlists for streams you own or have the right to watch. Everything is kept on this device.",
        )

        HorizontalDivider(color = K.Line)
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kestrel demo channels", fontWeight = FontWeight.SemiBold)
                Text("6 test signals, built in", color = K.Muted, fontSize = 13.sp)
            }
            Switch(
                checked = saved.showDemo, onCheckedChange = repo::setShowDemo,
                colors = SwitchDefaults.colors(checkedTrackColor = K.Signal, checkedThumbColor = K.Ink),
            )
        }
        HorizontalDivider(color = K.Line)
        saved.sources.forEach { s -> SourceRow(s, busy, onRefresh = { run({ repo.refresh(s.id) }) { "Refreshed: $it channels." } }, onRemove = { removing = s.id }) }

        Spacer(Modifier.height(28.dp))
        SectionTitle("Add a playlist")
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(K.Ink2).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SingleChoiceSegmentedButtonRow {
                Mode.entries.forEachIndexed { i, m ->
                    SegmentedButton(selected = mode == m, onClick = { mode = m }, shape = SegmentedButtonDefaults.itemShape(i, Mode.entries.size)) {
                        Text(m.label)
                    }
                }
            }
            OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Name") }, placeholder = { Text("My channels") }, singleLine = true, colors = fieldColors)
            when (mode) {
                Mode.ADDRESS -> OutlinedTextField(
                    url, { url = it }, Modifier.fillMaxWidth(),
                    label = { Text("Playlist address") }, placeholder = { Text("https://example.com/playlist.m3u") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri), colors = fieldColors,
                )
                Mode.PASTE -> OutlinedTextField(
                    text, { text = it }, Modifier.fillMaxWidth().heightIn(min = 140.dp),
                    label = { Text("Playlist text") },
                    placeholder = { Text("#EXTM3U\n#EXTINF:-1 group-title=\"News\",My Channel\nhttps://example.com/live.m3u8") },
                    colors = fieldColors,
                )
                Mode.FILE -> Text("Choose a .m3u or .m3u8 file from this device.", color = K.Muted)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(
                    enabled = !busy,
                    onClick = {
                        when (mode) {
                            Mode.ADDRESS -> if (url.isNotBlank()) run({ repo.addFromUrl(name.trim(), url.trim()) }) { "Added $it channels." }
                            Mode.PASTE -> if (text.isNotBlank()) run({ repo.addFromText(name.trim().ifEmpty { "Pasted playlist" }, text, SourceKind.FILE) }) { "Added $it channels." }
                            Mode.FILE -> picker.launch(arrayOf("*/*"))
                        }
                    },
                ) { Text(if (busy) "Adding…" else if (mode == Mode.FILE) "Choose file" else "Add playlist") }
                Spacer(Modifier.width(14.dp))
                message?.let { Text(it, color = if (ok) K.Live else K.Bad, fontSize = 14.sp) }
            }
        }
    }

    removing?.let { id ->
        val s = saved.sources.firstOrNull { it.id == id }
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text("Remove “${s?.name ?: "playlist"}”?") },
            text = { Text("Its channels and their favourites will go from this device.") },
            confirmButton = { TextButton(onClick = { repo.removeSource(id); removing = null }) { Text("Remove", color = K.Bad) } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Keep") } },
            containerColor = K.Ink2,
        )
    }
}

@Composable
private fun SourceRow(s: Source, busy: Boolean, onRefresh: () -> Unit, onRemove: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(s.name, fontWeight = FontWeight.SemiBold)
            Text(
                "${s.channels.size} channels · ${if (s.kind == SourceKind.URL) "from address" else "from file"}",
                color = K.Muted, fontSize = 13.sp,
            )
        }
        if (s.url != null) OutlinedButton(onClick = onRefresh, enabled = !busy) { Text("Refresh") }
        Spacer(Modifier.width(8.dp))
        OutlinedButton(onClick = onRemove) { Text("Remove") }
    }
    HorizontalDivider(color = K.Line)
}
