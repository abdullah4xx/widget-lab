package com.widget.lab.ui.design.shapes

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Functional shape hierarchy — distinct radii per component role.
 */
@Immutable
object ObsidianShapes {
    val chip = RoundedCornerShape(10.dp)
    val button = RoundedCornerShape(12.dp)
    val buttonPill = RoundedCornerShape(999.dp)
    val input = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(16.dp)
    val previewContainer = RoundedCornerShape(20.dp)
    val dialog = RoundedCornerShape(20.dp)
    val bottomSheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val floatingControl = RoundedCornerShape(18.dp)
    val segmentedTrack = RoundedCornerShape(12.dp)
    val segmentedThumb = RoundedCornerShape(9.dp)
    val skeleton = RoundedCornerShape(10.dp)
}

/**
 * Elevation hierarchy represented via surface luminance steps + subtle 1dp architectural borders
 * rather than heavy drop shadows.
 */
@Immutable
enum class ObsidianElevation(val tonalLevelDp: Dp) {
    BASE(0.dp),
    SURFACE(1.dp),
    RAISED(2.dp),
    FLOATING(4.dp),
    OVERLAY(8.dp),
}

val ObsidianMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = ObsidianShapes.chip,
    medium = ObsidianShapes.input,
    large = ObsidianShapes.card,
    extraLarge = ObsidianShapes.previewContainer,
)
