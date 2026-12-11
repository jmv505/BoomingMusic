package com.mardous.booming.ui.theme

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.google.android.material.color.MaterialColors

/**
 * Builds the Compose color scheme from the colors the current activity theme already
 * resolved, so Compose screens always match the classic screens exactly.
 * Any color that can't be found falls back to the matching color in [base].
 */
fun accentColorScheme(context: Context, base: ColorScheme): ColorScheme {
    fun c(name: String, fallback: Color) = themedColor(context, name, fallback)
    return base.copy(
        primary = c("colorPrimary", base.primary),
        onPrimary = c("colorOnPrimary", base.onPrimary),
        primaryContainer = c("colorPrimaryContainer", base.primaryContainer),
        onPrimaryContainer = c("colorOnPrimaryContainer", base.onPrimaryContainer),
        secondary = c("colorSecondary", base.secondary),
        onSecondary = c("colorOnSecondary", base.onSecondary),
        secondaryContainer = c("colorSecondaryContainer", base.secondaryContainer),
        onSecondaryContainer = c("colorOnSecondaryContainer", base.onSecondaryContainer),
        tertiary = c("colorTertiary", base.tertiary),
        onTertiary = c("colorOnTertiary", base.onTertiary),
        tertiaryContainer = c("colorTertiaryContainer", base.tertiaryContainer),
        onTertiaryContainer = c("colorOnTertiaryContainer", base.onTertiaryContainer),
        error = c("colorError", base.error),
        onError = c("colorOnError", base.onError),
        errorContainer = c("colorErrorContainer", base.errorContainer),
        onErrorContainer = c("colorOnErrorContainer", base.onErrorContainer),
        background = Color(
            MaterialColors.getColor(context, android.R.attr.colorBackground, base.background.toArgb())
        ),
        onBackground = c("colorOnBackground", base.onBackground),
        surface = c("colorSurface", base.surface),
        onSurface = c("colorOnSurface", base.onSurface),
        surfaceVariant = c("colorSurfaceVariant", base.surfaceVariant),
        onSurfaceVariant = c("colorOnSurfaceVariant", base.onSurfaceVariant),
        outline = c("colorOutline", base.outline),
        outlineVariant = c("colorOutlineVariant", base.outlineVariant),
        inverseSurface = c("colorSurfaceInverse", base.inverseSurface),
        inverseOnSurface = c("colorOnSurfaceInverse", base.inverseOnSurface),
        inversePrimary = c("colorPrimaryInverse", base.inversePrimary),
        surfaceDim = c("colorSurfaceDim", base.surfaceDim),
        surfaceBright = c("colorSurfaceBright", base.surfaceBright),
        surfaceContainerLowest = c("colorSurfaceContainerLowest", base.surfaceContainerLowest),
        surfaceContainerLow = c("colorSurfaceContainerLow", base.surfaceContainerLow),
        surfaceContainer = c("colorSurfaceContainer", base.surfaceContainer),
        surfaceContainerHigh = c("colorSurfaceContainerHigh", base.surfaceContainerHigh),
        surfaceContainerHighest = c("colorSurfaceContainerHighest", base.surfaceContainerHighest)
    )
}

@SuppressLint("DiscouragedApi")
private fun themedColor(context: Context, attrName: String, fallback: Color): Color {
    val attrId = context.resources.getIdentifier(attrName, "attr", context.packageName)
    if (attrId == 0) return fallback
    return Color(MaterialColors.getColor(context, attrId, fallback.toArgb()))
}