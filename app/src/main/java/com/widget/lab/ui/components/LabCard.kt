package com.widget.lab.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.shapes.ObsidianShapes

/**
 * Matte Obsidian studio panel container.
 */
@Composable
fun LabCard(
    modifier: Modifier = Modifier,
    shape: Shape = ObsidianShapes.card,
    containerColor: Color = ObsidianColors.PrimarySurface,
    borderColor: Color = ObsidianColors.Divider,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        content = content,
    )
}
