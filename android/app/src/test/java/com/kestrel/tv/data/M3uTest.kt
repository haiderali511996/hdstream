package com.kestrel.tv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class M3uTest {
    private val sample = """
        #EXTM3U
        #EXTINF:-1 tvg-id="one" tvg-chno="7" tvg-country="PK" tvg-logo="https://x/logo.png" group-title="News",Channel, One
        https://example.com/one.m3u8
        #EXTINF:-1 group-title="Sport",Two
        live/two.m3u8
        #EXTINF:-1,Two
        live/two-b.m3u8
        #EXTGRP:Music
        #EXTINF:-1,Three
        https://example.com/three.m3u8
    """.trimIndent()

    @Test fun readsAttributesAndTitle() {
        val list = M3u.parse(sample, "src", "https://example.com/lists/main.m3u", startNumber = 100)
        assertEquals(4, list.size)
        val one = list[0]
        assertEquals("src:one", one.id)
        assertEquals(7, one.number)
        assertEquals("Channel, One", one.name)
        assertEquals("News", one.group)
        assertEquals("PK", one.country)
        assertEquals("https://x/logo.png", one.logo)
    }

    @Test fun resolvesRelativeAddressesAndNumbersTheRest() {
        val list = M3u.parse(sample, "src", "https://example.com/lists/main.m3u", startNumber = 100)
        assertEquals("https://example.com/lists/live/two.m3u8", list[1].url)
        assertEquals(101, list[1].number)
        assertNull(list[1].logo)
    }

    @Test fun keepsDuplicateNamesApart() {
        val list = M3u.parse(sample, "src")
        assertEquals("src:two", list[1].id)
        assertEquals("src:two-2", list[2].id)
        assertEquals("Uncategorised", list[2].group)
    }

    @Test fun readsExtgrp() {
        assertEquals("Music", M3u.parse(sample, "src")[3].group)
    }
}
