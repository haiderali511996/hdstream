package com.kestrel.tv.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Holds playlists, favourites and settings, and saves them to a JSON file. */
class Repository(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val file = File(context.filesDir, "kestrel.json")
    private val writeLock = Mutex()

    val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val _saved = MutableStateFlow(load())
    val saved: StateFlow<Saved> = _saved.asStateFlow()

    /** Every channel from every shown source, by channel number. */
    val channels: StateFlow<List<Channel>> = saved
        .map { s -> allSources(s).flatMap { it.channels }.sortedWith(compareBy({ it.number }, { it.name.lowercase() })) }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    fun allSources(s: Saved = saved.value): List<Source> =
        if (s.showDemo) listOf(Demo.source) + s.sources else s.sources

    private fun load(): Saved = try {
        if (file.exists()) json.decodeFromString(Saved.serializer(), file.readText()) else Saved()
    } catch (_: Exception) {
        Saved()
    }

    private fun change(block: (Saved) -> Saved) {
        _saved.update(block)
        val snapshot = _saved.value
        scope.launch {
            writeLock.withLock {
                val tmp = File(file.parentFile, "${file.name}.tmp")
                tmp.writeText(json.encodeToString(Saved.serializer(), snapshot))
                tmp.renameTo(file)
            }
        }
    }

    fun toggleFavorite(id: String) = change { s ->
        s.copy(favorites = if (id in s.favorites) s.favorites - id else listOf(id) + s.favorites)
    }

    fun markWatched(id: String) = change { s ->
        s.copy(recents = (listOf(id) + s.recents.filter { it != id }).take(MAX_RECENTS))
    }

    fun setShowDemo(show: Boolean) = change { it.copy(showDemo = show) }
    fun setMuted(muted: Boolean) = change { it.copy(muted = muted) }
    fun setGuideAsGrid(grid: Boolean) = change { it.copy(guideAsGrid = grid) }
    fun markNoticesRead(ids: Collection<String>) = change { it.copy(readNotices = it.readNotices + ids) }
    fun removeSource(id: String) = change { s -> s.copy(sources = s.sources.filter { it.id != id }) }

    private fun nextNumber(): Int = (channels.value.maxOfOrNull { it.number } ?: 0) + 1

    /** Adds a playlist from text. Returns how many channels it had. */
    fun addFromText(name: String, text: String, kind: SourceKind = SourceKind.FILE, url: String? = null): Int {
        val id = "${M3u.slug(name)}-${System.currentTimeMillis().toString(36)}"
        val list = M3u.parse(text, id, url, nextNumber())
        if (list.isEmpty()) throw IOException("No channels found. Is this an M3U playlist?")
        change { s -> s.copy(sources = s.sources + Source(id, name, kind, url, list, System.currentTimeMillis())) }
        return list.size
    }

    suspend fun addFromUrl(name: String, url: String): Int {
        val (body, finalUrl) = fetch(url)
        val label = name.ifBlank { Uri.parse(url).host ?: "Playlist" }
        return addFromText(label, body, SourceKind.URL, finalUrl)
    }

    suspend fun addFromFile(name: String, uri: Uri): Int {
        val text = withContext(Dispatchers.IO) {
            context.contentResolver.openInputStream(uri)?.use { it.bufferedReader().readText() }
                ?: throw IOException("Could not open that file.")
        }
        val label = name.ifBlank {
            uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "Playlist"
        }
        return addFromText(label, text)
    }

    suspend fun refresh(id: String): Int {
        val src = saved.value.sources.firstOrNull { it.id == id } ?: throw IOException("Playlist not found.")
        val url = src.url ?: throw IOException("This playlist has no address to refresh from.")
        val (body, finalUrl) = fetch(url)
        val list = M3u.parse(body, id, finalUrl, src.channels.firstOrNull()?.number ?: nextNumber())
        if (list.isEmpty()) throw IOException("The playlist came back empty.")
        change { s -> s.copy(sources = s.sources.map { if (it.id == id) it.copy(channels = list, url = finalUrl) else it }) }
        return list.size
    }

    /** Downloads text. Returns the body and the address it finally came from. */
    suspend fun fetch(url: String): Pair<String, String> = withContext(Dispatchers.IO) {
        http.newCall(Request.Builder().url(url).header("User-Agent", USER_AGENT).build()).execute().use { res ->
            if (!res.isSuccessful) throw IOException("The server answered ${res.code}.")
            (res.body?.string() ?: "") to res.request.url.toString()
        }
    }

    companion object {
        const val MAX_RECENTS = 12
        const val USER_AGENT = "KestrelTV/0.1 (Android)"
    }
}
