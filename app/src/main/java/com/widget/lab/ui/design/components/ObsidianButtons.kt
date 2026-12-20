package com.widget.lab.ui.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

/**
 * Primary studio CTA button using Obsidian lime green accent exclusively for major actions.
 * Supports Default, Pressed, Disabled, and Loading states with 48.dp touch height.
 */
@Composable
fun ObsidianPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    shape: Shape = ObsidianShapes.button,
    containerColor: Color = ObsidianColors.Accent,
    pressedContainerColor: Color = ObsidianColors.AccentPressed,
    contentColor: Color = ObsidianColors.OnAccent,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) ObsidianMotion.PRESSED_SCALE else 1f,
        animationSpec = ObsidianMotion.pressSpec(),
        label = "primary_btn_scale",
    )
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianColors.ElevatedSurface
            pressed -> pressedContainerColor
            else -> containerColor
        },
        animationSpec = ObsidianMotion.pressSpec(),
        label = "primary_btn_bg",
    )
    val fg = if (enabled) contentColor else ObsidianColors.MutedText

    Button(
        onClick = { if (!loading) onClick() },
        enabled = enabled,
        interactionSource = interaction,
        shape = shape,
        contentPadding = PaddingValues(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = ObsidianColors.ElevatedSurface,
            disabledContentColor = ObsidianColors.MutedText,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = fg,
            )
            Spacer(Modifier.width(ObsidianSpacing.xs))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(ObsidianSpacing.xs))
        }
        Text(
            text = text,
            style = ObsidianTypography.label.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Secondary / utility / destructive action button rendered on matte surface layers.
 */
@Composable
fun ObsidianSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    destructive: Boolean = false,
    selected: Boolean = false,
    shape: Shape = ObsidianShapes.button,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) ObsidianMotion.PRESSED_SCALE else 1f,
        animationSpec = ObsidianMotion.pressSpec(),
        label = "sec_btn_scale",
    )
    val bg by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianColors.PrimarySurface
            destructive && pressed -> ObsidianColors.ErrorSubtle
            destructive -> ObsidianColors.ErrorSubtle.copy(alpha = 0.7f)
            selected -> ObsidianColors.InteractiveSurface
            pressed -> ObsidianColors.InteractiveSurface
            else -> ObsidianColors.SecondarySurface
        },
        animationSpec = ObsidianMotion.pressSpec(),
        label = "sec_btn_bg",
    )
    val fg = when {
        !enabled -> ObsidianColors.MutedText
        destructive -> ObsidianColors.Error
        selected -> ObsidianColors.Accent
        else -> ObsidianColors.PrimaryText
    }
    val border = when {
        !enabled -> ObsidianColors.Divider.copy(alpha = 0.6f)
        destructive -> ObsidianColors.ErrorBorder
        selected -> ObsidianColors.AccentBorder
        else -> ObsidianColors.Divider
    }

    Surface(
        onClick = { if (enabled && !loading) onClick() },
        enabled = enabled,
        interactionSource = interaction,
        shape = shape,
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = fg,
                )
                Spacer(Modifier.width(ObsidianSpacing.xs))
            } else if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(ObsidianSpacing.xs))
            }
            Text(
                text = text,
                style = ObsidianTypography.label,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Tactile 48.dp minimum-target icon button with optional matte container styling.
 */
@Composable
fun ObsidianIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    destructive: Boolean = false,
    contained: Boolean = false,
    tint: Color? = null,
) {
    val resolvedTint = tint ?: when {
        !enabled -> ObsidianColors.MutedText
        destructive -> ObsidianColors.Error
        selected -> ObsidianColors.Accent
        else -> ObsidianColors.SecondaryText
    }
    val container = when {
        selected -> ObsidianColors.AccentSubtle
        contained -> ObsidianColors.SecondarySurface
        else -> Color.Transparent
    }

    IconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = container,
            contentColor = resolvedTint,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = ObsidianColors.MutedText,
        ),
        modifier = modifier.size(48.dp),
    ) {
        if (contained || selected) {
            Surface(
                shape = CircleShape,
                color = container,
                border = BorderStroke(1.dp, if (selected) ObsidianColors.AccentBorder else ObsidianColors.Divider),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = resolvedTint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedTint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun ObsidianActionText(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    ProvideTextStyle(ObsidianTypography.label) {
        Row(
            modifier = modifier.height(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content,
        )
    }
}
