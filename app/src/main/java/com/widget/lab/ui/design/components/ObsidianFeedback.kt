package com.widget.lab.ui.design.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

enum class BadgeTone {
    NEUTRAL,
    ACCENT,
    SUCCESS,
    WARNING,
    ERROR,
}

@Composable
fun ObsidianStatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: BadgeTone = BadgeTone.NEUTRAL,
    monospace: Boolean = false,
) {
    val (bg, border, fg) = when (tone) {
        BadgeTone.NEUTRAL -> Triple(ObsidianColors.SecondarySurface, ObsidianColors.Divider, ObsidianColors.SecondaryText)
        BadgeTone.ACCENT -> Triple(ObsidianColors.AccentSubtle, ObsidianColors.AccentBorder, ObsidianColors.Accent)
        BadgeTone.SUCCESS -> Triple(ObsidianColors.SuccessSubtle, ObsidianColors.SuccessBorder, ObsidianColors.Success)
        BadgeTone.WARNING -> Triple(ObsidianColors.WarningSubtle, ObsidianColors.WarningBorder, ObsidianColors.Warning)
        BadgeTone.ERROR -> Triple(ObsidianColors.ErrorSubtle, ObsidianColors.ErrorBorder, ObsidianColors.Error)
    }

    Surface(
        modifier = modifier,
        shape = ObsidianShapes.chip,
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Text(
            text = text,
            style = if (monospace) ObsidianTypography.monoMetric else ObsidianTypography.micro,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = ObsidianSpacing.xs, vertical = ObsidianSpacing.xxs),
        )
    }
}

@Composable
fun ObsidianSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badge: String? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
            ) {
                Text(
                    text = title,
                    style = ObsidianTypography.title,
                    color = ObsidianColors.PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!badge.isNullOrBlank()) {
                    ObsidianStatusBadge(text = badge, monospace = true)
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = ObsidianTypography.caption,
                    color = ObsidianColors.SecondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        trailingAction?.invoke()
    }
}

@Composable
fun ObsidianSettingRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    valueText: String? = null,
    onClick: (() -> Unit)? = null,
    showDivider: Boolean = false,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .let { base -> if (onClick != null) base.clickable(onClick = onClick) else base }
                .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
        ) {
            if (leadingIcon != null) {
                Surface(
                    shape = ObsidianShapes.chip,
                    color = ObsidianColors.SecondarySurface,
                    border = BorderStroke(1.dp, ObsidianColors.Divider),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = ObsidianColors.SecondaryText,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = ObsidianTypography.bodyMedium,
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
            if (!valueText.isNullOrBlank()) {
                Text(
                    text = valueText,
                    style = ObsidianTypography.monoMetric,
                    color = ObsidianColors.SecondaryText,
                )
            }
            trailingContent?.invoke()
        }
        if (showDivider) {
            HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
        }
    }
}

@Composable
fun ObsidianProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    circular: Boolean = false,
) {
    if (circular) {
        if (progress != null) {
            CircularProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = ObsidianColors.Accent,
                trackColor = ObsidianColors.InteractiveSurface,
                strokeWidth = 2.5.dp,
                modifier = modifier.size(22.dp),
            )
        } else {
            CircularProgressIndicator(
                color = ObsidianColors.Accent,
                trackColor = ObsidianColors.InteractiveSurface,
                strokeWidth = 2.5.dp,
                modifier = modifier.size(22.dp),
            )
        }
    } else {
        if (progress != null) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = ObsidianColors.Accent,
                trackColor = ObsidianColors.InteractiveSurface,
                modifier = modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
            )
        } else {
            LinearProgressIndicator(
                color = ObsidianColors.Accent,
                trackColor = ObsidianColors.InteractiveSurface,
                modifier = modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
            )
        }
    }
}

@Composable
fun ObsidianEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ObsidianShapes.previewContainer,
        color = ObsidianColors.PrimarySurface,
        border = BorderStroke(1.dp, ObsidianColors.Divider),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ObsidianSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
        ) {
            Surface(
                shape = ObsidianShapes.card,
                color = ObsidianColors.SecondarySurface,
                border = BorderStroke(1.dp, ObsidianColors.Divider),
                modifier = Modifier.size(56.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = ObsidianColors.SecondaryText,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Text(
                text = title,
                style = ObsidianTypography.title,
                color = ObsidianColors.PrimaryText,
                textAlign = TextAlign.Center,
            )
            Text(
                text = description,
                style = ObsidianTypography.body,
                color = ObsidianColors.SecondaryText,
                textAlign = TextAlign.Center,
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(Modifier.height(ObsidianSpacing.xxs))
                ObsidianPrimaryButton(
                    text = actionLabel,
                    onClick = onAction,
                )
            }
        }
    }
}

@Composable
fun ObsidianErrorState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    retryLabel: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ObsidianShapes.card,
        color = ObsidianColors.ErrorSubtle,
        border = BorderStroke(1.dp, ObsidianColors.ErrorBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ObsidianSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ErrorOutline,
                    contentDescription = null,
                    tint = ObsidianColors.Error,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = title,
                    style = ObsidianTypography.titleCompact.copy(fontWeight = FontWeight.SemiBold),
                    color = ObsidianColors.Error,
                )
            }
            Text(
                text = description,
                style = ObsidianTypography.body,
                color = ObsidianColors.PrimaryText,
            )
            if (!retryLabel.isNullOrBlank() && onRetry != null) {
                ObsidianSecondaryButton(
                    text = retryLabel,
                    onClick = onRetry,
                    destructive = true,
                )
            }
        }
    }
}

@Composable
fun ObsidianLoadingSkeleton(
    modifier: Modifier = Modifier,
    cardCount: Int = 2,
) {
    val transition = rememberInfiniteTransition(label = "skeleton_pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "skeleton_alpha",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
    ) {
        repeat(cardCount) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = ObsidianShapes.card,
                color = ObsidianColors.PrimarySurface,
                border = BorderStroke(1.dp, ObsidianColors.Divider),
            ) {
                Column(
                    modifier = Modifier.padding(ObsidianSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(108.dp)
                            .clip(ObsidianShapes.previewContainer)
                            .background(ObsidianColors.ElevatedSurface.copy(alpha = alpha)),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(16.dp)
                                .clip(ObsidianShapes.skeleton)
                                .background(ObsidianColors.ElevatedSurface.copy(alpha = alpha)),
                        )
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(16.dp)
                                .clip(ObsidianShapes.skeleton)
                                .background(ObsidianColors.SecondarySurface.copy(alpha = alpha)),
                        )
                    }
                }
            }
        }
    }
}
