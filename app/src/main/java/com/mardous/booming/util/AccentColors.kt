package com.mardous.booming.util

const val ACCENT_COLOR_CUSTOM = "accent_color_custom"

/** Returns an ARGB color for "#RRGGBB" or "RRGGBB", or null if the input is invalid. */
fun parseAccentHex(input: String?): Int? {
    val hex = input?.trim()?.removePrefix("#") ?: return null
    if (hex.length != 6) return null
    if (!hex.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) return null
    return (0xFF000000L or hex.toLong(16)).toInt()
}