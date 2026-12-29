package com.kestrel.tv.data

import kotlinx.serialization.Serializable

@Serializable
data class Channel(
    /** Source id plus a key from the playlist, so favourites survive re-imports. */
    val id: String,
    val number: Int,
    val name: String,
    val group: String,
    val country: String,
    val url: String,
    val logo: String? = null,
    val sourceId: String,
)

@Serializable
enum class SourceKind { BUILTIN, URL, FILE }

@Serializable
data class Source(
    val id: String,
    val name: String,
    val kind: SourceKind,
    /** Where a URL source was fetched from, so it can be refreshed. */
    val url: String? = null,
    val channels: List<Channel>,
    val addedAt: Long,
)

/** Everything the app keeps between launches. */
@Serializable
data class Saved(
    val sources: List<Source> = emptyList(),
    val favorites: List<String> = emptyList(),
    val recents: List<String> = emptyList(),
    val showDemo: Boolean = true,
    val muted: Boolean = false,
    val guideAsGrid: Boolean = true,
    val readNotices: Set<String> = emptySet(),
)

data class Count(val name: String, val count: Int)

fun List<Channel>.groups(): List<Count> =
    groupingBy { it.group }.eachCount().map { Count(it.key, it.value) }.sortedBy { it.name.lowercase() }

fun List<Channel>.countries(): List<Count> =
    filter { it.country.isNotBlank() }.groupingBy { it.country }.eachCount()
        .map { Count(it.key, it.value) }.sortedBy { it.name.lowercase() }
