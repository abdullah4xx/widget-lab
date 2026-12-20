package com.widget.lab.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.widget.lab.data.ThemeMode
import com.widget.lab.ui.design.colors.ObsidianDarkColorScheme
import com.widget.lab.ui.design.shapes.ObsidianMaterialShapes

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
