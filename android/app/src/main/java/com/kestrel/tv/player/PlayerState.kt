package com.kestrel.tv.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.kestrel.tv.data.Repository

enum class PlayState { LOADING, PLAYING, PAUSED, ERROR }

data class Quality(val label: String, val height: Int, val groupIndex: Int, val trackIndex: Int)

/** Wraps one ExoPlayer and exposes what the player screen needs as Compose state. */
@OptIn(UnstableApi::class)
class PlayerState(context: Context, muted: Boolean) {
    val player: ExoPlayer

    var state by mutableStateOf(PlayState.LOADING)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var qualities by mutableStateOf<List<Quality>>(emptyList())
        private set
    /** Height of the chosen quality, or null for automatic. */
    var chosenHeight by mutableStateOf<Int?>(null)
        private set
    var muted by mutableStateOf(muted)
        private set

    private var currentUrl: String? = null

    init {
        val http = DefaultHttpDataSource.Factory()
            .setUserAgent(Repository.USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(20_000)
        val sources = DefaultMediaSourceFactory(DefaultDataSource.Factory(context, http))
        player = ExoPlayer.Builder(context).setMediaSourceFactory(sources).build().apply {
            repeatMode = Player.REPEAT_MODE_ONE // loops the short demo channels; live streams are unaffected
            volume = if (muted) 0f else 1f
            playWhenReady = true
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) = refresh()
                override fun onIsPlayingChanged(isPlaying: Boolean) = refresh()
                override fun onPlayerError(e: PlaybackException) {
                    error = describe(e)
                    state = PlayState.ERROR
                }
                override fun onTracksChanged(tracks: Tracks) {
                    qualities = videoQualities(tracks)
                }
            })
        }
    }

    private fun refresh() {
        if (state == PlayState.ERROR && player.playerError != null) return
        state = when {
            player.isPlaying -> PlayState.PLAYING
            player.playbackState == Player.STATE_BUFFERING || player.playbackState == Player.STATE_IDLE -> PlayState.LOADING
            else -> PlayState.PAUSED
        }
    }

    fun play(url: String) {
        if (url == currentUrl && state != PlayState.ERROR) return
        currentUrl = url
        error = null
        state = PlayState.LOADING
        chosenHeight = null
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearOverridesOfType(C.TRACK_TYPE_VIDEO).build()
        val item = MediaItem.Builder().setUri(url).apply {
            // Many IPTV addresses hide the extension; only force HLS when it is clearly HLS.
            if (url.contains(".m3u8", ignoreCase = true)) setMimeType(MimeTypes.APPLICATION_M3U8)
        }.build()
        player.setMediaItem(item)
        player.prepare()
        player.play()
    }

    fun retry() {
        val url = currentUrl ?: return
        currentUrl = null
        play(url)
    }

    fun togglePause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun changeMuted(value: Boolean) {
        muted = value
        player.volume = if (value) 0f else 1f
    }

    fun chooseQuality(q: Quality?) {
        val params = player.trackSelectionParameters.buildUpon().clearOverridesOfType(C.TRACK_TYPE_VIDEO)
        if (q != null) {
            val group = player.currentTracks.groups.getOrNull(q.groupIndex)?.mediaTrackGroup
            if (group != null) params.setOverrideForType(TrackSelectionOverride(group, q.trackIndex))
        }
        player.trackSelectionParameters = params.build()
        chosenHeight = q?.height
    }

    fun release() = player.release()

    private fun videoQualities(tracks: Tracks): List<Quality> {
        val out = mutableListOf<Quality>()
        tracks.groups.forEachIndexed { gi, g ->
            if (g.type != C.TRACK_TYPE_VIDEO) return@forEachIndexed
            for (ti in 0 until g.length) {
                if (!g.isTrackSupported(ti)) continue
                val f = g.getTrackFormat(ti)
                val label = when {
                    f.height > 0 -> "${f.height}p"
                    f.bitrate > 0 -> "${f.bitrate / 1000} kbps"
                    else -> continue
                }
                out += Quality(label, f.height, gi, ti)
            }
        }
        return out.distinctBy { it.label }.sortedByDescending { it.height }
    }

    private fun describe(e: PlaybackException): String {
        val cause = e.cause
        return when {
            cause is HttpDataSource.InvalidResponseCodeException -> "The stream server answered ${cause.responseCode}."
            e.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                e.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                "The stream could not be reached. Check your connection, or the stream may be offline."
            e.errorCode in PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED..PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED ->
                "This stream's format isn't supported."
            e.errorCode == PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED ->
                "This device can't decode this stream."
            else -> "This stream could not be played."
        }
    }
}
