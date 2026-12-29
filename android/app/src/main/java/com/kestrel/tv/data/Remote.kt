package com.kestrel.tv.data

import android.content.Context
import com.kestrel.tv.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Notice(val id: String, val date: String, val title: String, val body: String)

@Serializable
data class UpdateInfo(val versionCode: Int, val versionName: String = "", val url: String = "", val notes: String = "")

/** Announcements and the update check. Both are optional and off by default. */
class Remote(private val context: Context, private val repo: Repository) {
    private val json = Json { ignoreUnknownKeys = true }

    /** Notices bundled in assets/notices.json, plus any from NOTICES_URL. */
    suspend fun notices(): List<Notice> = withContext(Dispatchers.IO) {
        val bundled = runCatching {
            context.assets.open("notices.json").use { json.decodeFromString<List<Notice>>(it.bufferedReader().readText()) }
        }.getOrDefault(emptyList())
        val remote = if (BuildConfig.NOTICES_URL.isBlank()) emptyList() else runCatching {
            json.decodeFromString<List<Notice>>(repo.fetch(BuildConfig.NOTICES_URL).first)
        }.getOrDefault(emptyList())
        (remote + bundled).distinctBy { it.id }.sortedByDescending { it.date }
    }

    /** A newer build than this one, if UPDATE_URL is set and lists one. */
    suspend fun update(): UpdateInfo? {
        if (BuildConfig.UPDATE_URL.isBlank()) return null
        return runCatching {
            json.decodeFromString<UpdateInfo>(repo.fetch(BuildConfig.UPDATE_URL).first)
        }.getOrNull()?.takeIf { it.versionCode > BuildConfig.VERSION_CODE }
    }
}
