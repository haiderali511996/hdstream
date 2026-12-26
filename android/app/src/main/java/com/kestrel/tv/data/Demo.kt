package com.kestrel.tv.data

/** Test channels shipped in assets/demo, so the app plays without any outside stream. */
object Demo {
    const val SOURCE_ID = "demo"

    private val list = listOf(
        listOf("bars", "Colour Bars", "Test Signals", "Studio"),
        listOf("pattern", "Pattern Two", "Test Signals", "Studio"),
        listOf("fractal", "Fractal Drift", "Generative", "Lab"),
        listOf("life", "Life Feed", "Generative", "Lab"),
        listOf("gradient", "Slow Gradient", "Ambient", "Lounge"),
        listOf("cells", "Rule 110", "Generative", "Lab"),
    )

    val source = Source(
        id = SOURCE_ID,
        name = "Kestrel demo channels",
        kind = SourceKind.BUILTIN,
        addedAt = 0,
        channels = list.mapIndexed { i, (key, name, group, country) ->
            Channel(
                id = "$SOURCE_ID:$key",
                number = i + 1,
                name = name,
                group = group,
                country = country,
                url = "asset:///demo/$key/index.m3u8",
                sourceId = SOURCE_ID,
            )
        },
    )
}
