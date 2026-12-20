package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.example.data.ThemeMode
import com.example.ui.design.colors.ObsidianDarkColorScheme
import com.example.ui.design.shapes.ObsidianMaterialShapes

/**
 * Obsidian Creative Studio theme — Dark-first and always Dark Mode.
 */
@Suppress("UNUSED_PARAMETER")
fun isThemeDark(themeMode: ThemeMode = ThemeMode.DARK): Boolean = true

@Composable
@Suppress("UNUSED_PARAMETER")
fun WidgetLabTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ObsidianDarkColorScheme,
        typography = WidgetLabTypography,
        shapes = ObsidianMaterialShapes,
        content = content,
    )
}
