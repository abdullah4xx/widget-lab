package com.widget.lab.ui.design.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

/**
 * Matte Obsidian segmented selector with crisp active elevation and restrained accent text.
 */
@Composable
fun <T> ObsidianSegmentedControl(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = ObsidianShapes.segmentedTrack,
        color = ObsidianColors.PrimarySurface,
        border = BorderStroke(1.dp, ObsidianColors.Divider),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ObsidianSpacing.xxs),
            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs),
        ) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                val bg by animateColorAsState(
                    targetValue = if (isSelected) ObsidianColors.ElevatedSurface else Color.Transparent,
                    animationSpec = ObsidianMotion.stateSpec(),
                    label = "seg_bg",
                )
                val fg by animateColorAsState(
                    targetValue = if (isSelected) ObsidianColors.Accent else ObsidianColors.SecondaryText,
                    animationSpec = ObsidianMotion.stateSpec(),
                    label = "seg_fg",
                )
                Surface(
                    onClick = { onSelect(value) },
                    shape = ObsidianShapes.segmentedThumb,
                    color = bg,
                    border = if (isSelected) BorderStroke(1.dp, ObsidianColors.AccentBorder) else null,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 40.dp),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = ObsidianSpacing.xs, vertical = ObsidianSpacing.xs),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = ObsidianTypography.label.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Filter / selection chip with 48.dp touch target and Default/Selected/Disabled states.
 */
@Composable
fun ObsidianFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianColors.PrimarySurface
            selected -> ObsidianColors.AccentSubtle
            else -> ObsidianColors.SecondarySurface
        },
        animationSpec = ObsidianMotion.stateSpec(),
        label = "chip_bg",
    )
    val border by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianColors.Divider.copy(alpha = 0.5f)
            selected -> ObsidianColors.AccentBorder
            else -> ObsidianColors.Divider
        },
        animationSpec = ObsidianMotion.stateSpec(),
        label = "chip_border",
    )
    val fg = when {
        !enabled -> ObsidianColors.MutedText
        selected -> ObsidianColors.Accent
        else -> ObsidianColors.SecondaryText
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(ObsidianShapes.chip)
            .clickable(enabled = enabled, role = Role.Checkbox, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = ObsidianShapes.chip,
            color = bg,
            border = BorderStroke(1.dp, border),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = ObsidianSpacing.sm, vertical = ObsidianSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(15.dp),
                    )
                }
                Text(
                    text = label,
                    style = ObsidianTypography.caption.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Custom Obsidian studio toggle switch with 48.dp interactive hit target.
 */
@Composable
fun ObsidianToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val trackBg by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianColors.PrimarySurface
            checked -> ObsidianColors.Accent
            else -> ObsidianColors.InteractiveSurface
        },
        animationSpec = ObsidianMotion.stateSpec(),
        label = "toggle_track",
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianColors.MutedText
            checked -> ObsidianColors.OnAccent
            else -> ObsidianColors.PrimaryText
        },
        animationSpec = ObsidianMotion.stateSpec(),
        label = "toggle_thumb",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 2.dp,
        animationSpec = ObsidianMotion.stateSpec(),
        label = "toggle_offset",
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 48.dp, height = 48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(26.dp)
                .clip(CircleShape)
                .background(trackBg),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(thumbColor),
            )
        }
    }
}

/**
 * Matte precision slider with monospace metric badge.
 */
@Composable
fun ObsidianSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    steps: Int = 0,
    accentColor: Color = ObsidianColors.Accent,
) {
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        enabled = enabled,
        steps = steps,
        colors = SliderDefaults.colors(
            thumbColor = accentColor,
            activeTrackColor = accentColor,
            inactiveTrackColor = ObsidianColors.InteractiveSurface,
            disabledThumbColor = ObsidianColors.MutedText,
            disabledActiveTrackColor = ObsidianColors.Divider,
            disabledInactiveTrackColor = ObsidianColors.PrimarySurface,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

/**
 * Collapsible property/inspector section for Editor, Prompt, and Diagnostics.
 */
@Composable
fun ObsidianCollapsibleSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    leadingIcon: ImageVector? = null,
    headerTestTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ObsidianShapes.card,
        color = ObsidianColors.PrimarySurface,
        border = BorderStroke(1.dp, ObsidianColors.Divider),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (expanded) ObsidianColors.Accent else ObsidianColors.SecondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = ObsidianTypography.titleCompact,
                        color = ObsidianColors.PrimaryText,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = ObsidianTypography.caption,
                            color = ObsidianColors.MutedText,
                        )
                    }
                }
                if (!badgeText.isNullOrBlank()) {
                    ObsidianStatusBadge(text = badgeText)
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "طي القسم" else "توسيع القسم",
                    tint = ObsidianColors.SecondaryText,
                    modifier = Modifier.size(20.dp),
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn(ObsidianMotion.stateSpec()) + expandVertically(ObsidianMotion.expandSpec()),
                exit = fadeOut(ObsidianMotion.stateSpec()) + shrinkVertically(ObsidianMotion.expandSpec()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = ObsidianSpacing.md,
                            end = ObsidianSpacing.md,
                            bottom = ObsidianSpacing.md,
                        ),
                    verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                    content = content,
                )
            }
        }
    }
}
