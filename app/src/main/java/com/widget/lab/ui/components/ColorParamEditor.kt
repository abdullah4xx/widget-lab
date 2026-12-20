package com.widget.lab.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.widget.lab.engine.ColorParser
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.ObsidianSlider
import com.widget.lab.ui.design.components.ObsidianStatusBadge
import com.widget.lab.ui.design.components.ObsidianTextField
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography
import kotlin.math.roundToInt

private val STUDIO_SWATCHES = listOf(
    "#0B0C0D",
    "#141617",
    "#222627",
    "#69716D",
    "#F2F4F3",
    "#C5F36A",
    "#A8D98A",
    "#FF7777",
    "#14161799",
    "#00000000",
)

@Composable
fun ColorParamEditor(
    hex: String,
    onHexChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ObsidianColorPicker(
        hex = hex,
        onHexChange = onHexChange,
        modifier = modifier,
    )
}

@Composable
fun ObsidianColorPicker(
    hex: String,
    onHexChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val parsedColor = ColorParser.parse(hex, android.graphics.Color.WHITE)
    val alphaNorm = remember(parsedColor) { android.graphics.Color.alpha(parsedColor) / 255f }
    val hsv = remember(parsedColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(parsedColor, it) }
    }
    var textDraft by remember(hex) { mutableStateOf(hex) }
    var showAdvanced by remember { mutableStateOf(false) }

    fun updateFromHsvAlpha(h: Float, s: Float, v: Float, a: Float) {
        val rgb = android.graphics.Color.HSVToColor(
            (a * 255).roundToInt().coerceIn(0, 255),
            floatArrayOf(h, s, v),
        )
        val nextHex = ColorParser.toHex(rgb, includeAlpha = a < 0.995f)
        textDraft = nextHex
        onHexChange(nextHex)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items(STUDIO_SWATCHES) { swatch ->
                val isSelected = swatch.equals(hex, ignoreCase = true)
                val swatchColor = ColorParser.parse(swatch)
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.12f else 1f,
                    animationSpec = ObsidianMotion.pressSpec(),
                    label = "swatch_scale",
                )
                val ringColor by animateColorAsState(
                    targetValue = if (isSelected) ObsidianColors.Accent else ObsidianColors.Divider,
                    animationSpec = ObsidianMotion.stateSpec(),
                    label = "swatch_ring",
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            textDraft = swatch
                            onHexChange(swatch)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                            .clip(CircleShape)
                            .background(Color(swatchColor))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = ringColor,
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }

        // Alpha slider row
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
        ) {
            Text(
                text = "الشفافية",
                style = ObsidianTypography.caption,
                color = ObsidianColors.SecondaryText,
                modifier = Modifier.width(52.dp),
            )
            ObsidianSlider(
                value = alphaNorm,
                onValueChange = { updateFromHsvAlpha(hsv[0], hsv[1], hsv[2], it) },
                valueRange = 0f..1f,
                modifier = Modifier.weight(1f),
            )
            ObsidianStatusBadge(
                text = "${(alphaNorm * 100).roundToInt()}%",
                monospace = true,
            )
        }

        // Preview bar + toggle advanced HSV/hex controls
        Surface(
            onClick = { showAdvanced = !showAdvanced },
            shape = ObsidianShapes.input,
            color = ObsidianColors.SecondarySurface,
            border = BorderStroke(1.dp, ObsidianColors.Divider),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ObsidianSpacing.sm, vertical = ObsidianSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(ObsidianShapes.chip)
                        .border(1.dp, ObsidianColors.Divider, ObsidianShapes.chip),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cell = 6.dp.toPx()
                        var cx = 0f
                        var row = 0
                        while (cx < size.width) {
                            var cy = 0f
                            var col = 0
                            while (cy < size.height) {
                                val light = (row + col) % 2 == 0
                                drawRect(
                                    color = if (light) Color(0xFF424746) else Color(0xFF262A29),
                                    topLeft = Offset(cx, cy),
                                    size = Size(cell, cell),
                                )
                                cy += cell
                                col++
                            }
                            cx += cell
                            row++
                        }
                        drawRect(color = Color(parsedColor))
                    }
                }
                Text(
                    text = hex.uppercase(),
                    style = ObsidianTypography.code,
                    color = ObsidianColors.PrimaryText,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (showAdvanced) "إخفاء الضبط" else "ضبط دقيق",
                    style = ObsidianTypography.caption,
                    color = ObsidianColors.Accent,
                )
                Icon(
                    imageVector = if (showAdvanced) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = ObsidianColors.Accent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = showAdvanced,
            enter = fadeIn(ObsidianMotion.stateSpec()) + expandVertically(ObsidianMotion.expandSpec()),
            exit = fadeOut(ObsidianMotion.stateSpec()) + shrinkVertically(ObsidianMotion.expandSpec()),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
                modifier = Modifier.padding(top = ObsidianSpacing.xxs),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    Text(
                        text = "درجة اللون",
                        style = ObsidianTypography.caption,
                        color = ObsidianColors.SecondaryText,
                        modifier = Modifier.width(56.dp),
                    )
                    ObsidianSlider(
                        value = hsv[0],
                        onValueChange = { newHue ->
                            updateFromHsvAlpha(newHue, hsv[1].coerceAtLeast(0.18f), hsv[2].coerceAtLeast(0.25f), alphaNorm)
                        },
                        valueRange = 0f..360f,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    Text(
                        text = "الإضاءة",
                        style = ObsidianTypography.caption,
                        color = ObsidianColors.SecondaryText,
                        modifier = Modifier.width(56.dp),
                    )
                    ObsidianSlider(
                        value = hsv[2],
                        onValueChange = { updateFromHsvAlpha(hsv[0], hsv[1], it, alphaNorm) },
                        valueRange = 0.04f..1f,
                        modifier = Modifier.weight(1f),
                    )
                }

                ObsidianTextField(
                    value = textDraft,
                    onValueChange = { raw ->
                        textDraft = raw
                        if (ColorParser.isValid(raw)) onHexChange(raw.trim().uppercase())
                    },
                    label = "كود اللون (#RRGGBB أو #RRGGBBAA)",
                    placeholder = "#C5F36A",
                    isError = !ColorParser.isValid(textDraft),
                    supportingText = if (!ColorParser.isValid(textDraft)) "صيغة HEX غير صحيحة" else null,
                    monospace = true,
                )
            }
        }
    }
}
