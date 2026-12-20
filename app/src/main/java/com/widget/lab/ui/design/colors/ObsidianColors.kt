package com.widget.lab.ui.design.colors

import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Obsidian Creative Studio exact dark-first color tokens.
 */
@Immutable
object ObsidianColors {
    val MainBackground = Color(0xFF0B0C0D)
    val PrimarySurface = Color(0xFF141617)
    val SecondarySurface = Color(0xFF1B1E1F)
    val ElevatedSurface = Color(0xFF222627)
    val InteractiveSurface = Color(0xFF292E2F)

    val PrimaryText = Color(0xFFF2F4F3)
    val SecondaryText = Color(0xFFA1AAA6)
    val MutedText = Color(0xFF69716D)

    val Divider = Color(0xFF292E2D)

    val Accent = Color(0xFFC5F36A)
    val AccentPressed = Color(0xFFA8D94F)
    val OnAccent = Color(0xFF0B0C0D)
    val AccentSubtle = Color(0x24C5F36A)
    val AccentBorder = Color(0x55C5F36A)

    val Error = Color(0xFFFF7777)
    val ErrorSubtle = Color(0x24FF7777)
    val ErrorBorder = Color(0x55FF7777)
    val OnError = Color(0xFF240606)

    val Success = Color(0xFFA8D98A)
    val SuccessSubtle = Color(0x22A8D98A)
    val SuccessBorder = Color(0x4DA8D98A)

    val Warning = Color(0xFFE7C76F)
    val WarningSubtle = Color(0x22E7C76F)
    val WarningBorder = Color(0x4DE7C76F)
}

val ObsidianDarkColorScheme = darkColorScheme(
    primary = ObsidianColors.Accent,
    onPrimary = ObsidianColors.OnAccent,
    primaryContainer = ObsidianColors.ElevatedSurface,
    onPrimaryContainer = ObsidianColors.Accent,
    secondary = ObsidianColors.SecondaryText,
    onSecondary = ObsidianColors.MainBackground,
    secondaryContainer = ObsidianColors.SecondarySurface,
    onSecondaryContainer = ObsidianColors.PrimaryText,
    tertiary = ObsidianColors.Success,
    onTertiary = ObsidianColors.MainBackground,
    tertiaryContainer = ObsidianColors.ElevatedSurface,
    onTertiaryContainer = ObsidianColors.Success,
    error = ObsidianColors.Error,
    onError = ObsidianColors.OnError,
    errorContainer = ObsidianColors.ErrorSubtle,
    onErrorContainer = ObsidianColors.Error,
    background = ObsidianColors.MainBackground,
    onBackground = ObsidianColors.PrimaryText,
    surface = ObsidianColors.PrimarySurface,
    onSurface = ObsidianColors.PrimaryText,
    surfaceVariant = ObsidianColors.SecondarySurface,
    onSurfaceVariant = ObsidianColors.SecondaryText,
    surfaceContainerLowest = ObsidianColors.MainBackground,
    surfaceContainerLow = ObsidianColors.PrimarySurface,
    surfaceContainer = ObsidianColors.SecondarySurface,
    surfaceContainerHigh = ObsidianColors.ElevatedSurface,
    surfaceContainerHighest = ObsidianColors.InteractiveSurface,
    outline = ObsidianColors.MutedText,
    outlineVariant = ObsidianColors.Divider,
)
