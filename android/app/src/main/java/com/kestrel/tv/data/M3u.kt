package com.kestrel.tv.data

import java.net.URI

object M3u {
    private val attr = Regex("""([\w-]+)="([^"]*)"""")

    fun slug(s: String): String =
        s.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "x" }

    private fun attrs(line: String): Map<String, String> =
        attr.findAll(line).associate { it.groupValues[1].lowercase() to it.groupValues[2] }

    /** Title is everything after the first comma outside quotes, so titles may contain commas. */
    private fun title(line: String): String {
        var inQuote = false
        line.forEachIndexed { i, c ->
            if (c == '"') inQuote = !inQuote else if (c == ',' && !inQuote) return line.substring(i + 1).trim()
        }
        return ""
    }

    private fun resolve(base: String?, ref: String): String {
        if (base == null) return ref
        return try { URI(base).resolve(ref.replace(" ", "%20")).toString() } catch (_: Exception) { ref }
    }

    /**
     * Parses an extended M3U playlist. Relative stream addresses are resolved
     * against [baseUrl] when one is given.
     */
    fun parse(text: String, sourceId: String, baseUrl: String? = null, startNumber: Int = 1): List<Channel> {
        val out = mutableListOf<Channel>()
        val seen = mutableMapOf<String, Int>()
        var pendingAttrs: Map<String, String>? = null
        var pendingName = ""
        var groupOverride = ""

        for (raw in text.removePrefix("\uFEFF").lineSequence()) {
            val line = raw.trim()
            when {
                line.isEmpty() -> continue
                line.startsWith("#EXTINF") -> {
                    pendingAttrs = attrs(line)
                    pendingName = title(line)
                }
                line.startsWith("#EXTGRP:") -> groupOverride = line.removePrefix("#EXTGRP:").trim()
                line.startsWith("#") -> continue
                else -> {
                    val a = pendingAttrs ?: emptyMap()
                    val url = resolve(baseUrl, line)
                    val name = pendingName.ifBlank { a["tvg-name"] ?: url.substringAfterLast('/').ifBlank { "Untitled" } }
                    val key = slug(a["tvg-id"]?.takeIf { it.isNotBlank() } ?: name)
                    val dup = seen.getOrDefault(key, 0)
                    seen[key] = dup + 1
                    val chno = a["tvg-chno"]?.toIntOrNull()?.takeIf { it > 0 }
                    out += Channel(
                        id = "$sourceId:$key" + if (dup > 0) "-${dup + 1}" else "",
                        number = chno ?: (startNumber + out.size),
                        name = name,
                        group = groupOverride.ifBlank { a["group-title"]?.takeIf { it.isNotBlank() } ?: "Uncategorised" },
                        country = a["tvg-country"].orEmpty(),
                        url = url,
                        logo = a["tvg-logo"]?.takeIf { it.isNotBlank() },
                        sourceId = sourceId,
                    )
                    pendingAttrs = null
                    pendingName = ""
                    groupOverride = ""
                }
            }
        }
        return out
    }
}
