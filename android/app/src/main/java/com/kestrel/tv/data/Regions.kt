package com.kestrel.tv.data

import java.util.Locale

object Regions {
    private fun isCode(s: String) = s.length == 2 && s.all { it.isLetter() }

    /** Flag emoji for a two-letter country code, or "" for anything else. */
    fun flag(country: String): String {
        if (!isCode(country)) return ""
        return country.uppercase().map { String(Character.toChars(0x1F1E6 + (it - 'A'))) }.joinToString("")
    }

    /** "US" → "United States"; other names are left as they are. */
    fun name(country: String): String {
        if (!isCode(country)) return country
        val n = Locale("", country.uppercase()).getDisplayCountry(Locale.ENGLISH)
        return n.ifBlank { country }
    }
}
