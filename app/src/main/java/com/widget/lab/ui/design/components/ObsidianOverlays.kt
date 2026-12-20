package com.widget.lab.ui.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

/**
 * Matte Obsidian studio modal dialog replacing stock AlertDialog.
 */
@Composable
fun ObsidianDialog(
    title: String,
    onDismissRequest: () -> Unit,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String = "إلغاء",
    confirmEnabled: Boolean = true,
    destructive: Boolean = false,
    confirmTestTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = ObsidianShapes.dialog,
            color = ObsidianColors.SecondarySurface,
            border = BorderStroke(1.dp, ObsidianColors.Divider),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(ObsidianSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
            ) {
                Text(
                    text = title,
                    style = ObsidianTypography.title,
                    color = ObsidianColors.PrimaryText,
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                    content = content,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
                ) {
                    ObsidianSecondaryButton(
                        text = dismissText,
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f),
                    )
                    if (destructive) {
                        ObsidianSecondaryButton(
                            text = confirmText,
                            onClick = onConfirm,
                            enabled = confirmEnabled,
                            destructive = true,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        ObsidianPrimaryButton(
                            text = confirmText,
                            onClick = onConfirm,
                            enabled = confirmEnabled,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Matte Obsidian Bottom Sheet with custom handle and 24dp top corners.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObsidianBottomSheet(
    onDismissRequest: () -> Unit,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        shape = ObsidianShapes.bottomSheet,
        containerColor = ObsidianColors.SecondarySurface,
        contentColor = ObsidianColors.PrimaryText,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = ObsidianSpacing.sm, bottom = ObsidianSpacing.xs)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(ObsidianColors.Divider),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ObsidianSpacing.lg)
                .padding(bottom = ObsidianSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.md),
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    style = ObsidianTypography.title,
                    color = ObsidianColors.PrimaryText,
                )
            }
            content()
        }
    }
}

/**
 * Styled floating studio snackbar / toast host.
 */
@Composable
fun ObsidianSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier.padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.xs),
    ) { data ->
        Surface(
            shape = ObsidianShapes.floatingControl,
            color = ObsidianColors.ElevatedSurface,
            border = BorderStroke(1.dp, ObsidianColors.Divider),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 22.dp)
                        .clip(CircleShape)
                        .background(ObsidianColors.Accent),
                )
                Text(
                    text = data.visuals.message,
                    style = ObsidianTypography.body,
                    color = ObsidianColors.PrimaryText,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Subtle inline contextual tooltip / helper strip.
 */
@Composable
fun ObsidianTooltipBadge(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Info,
    tone: BadgeTone = BadgeTone.NEUTRAL,
) {
    val border = if (tone == BadgeTone.WARNING) ObsidianColors.WarningBorder else ObsidianColors.Divider
    val bg = if (tone == BadgeTone.WARNING) ObsidianColors.WarningSubtle else ObsidianColors.PrimarySurface
    val tint = if (tone == BadgeTone.WARNING) ObsidianColors.Warning else ObsidianColors.SecondaryText

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = ObsidianShapes.input,
        color = bg,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = ObsidianSpacing.sm, vertical = ObsidianSpacing.sm),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp),
            )
            Text(
                text = text,
                style = ObsidianTypography.caption,
                color = ObsidianColors.SecondaryText,
            )
        }
    }
}

/**
 * Custom navigation item used inside the Obsidian Bottom Dock / Rail.
 */
@Composable
fun ObsidianNavigationItem(
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    vertical: Boolean = true,
) {
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = ObsidianMotion.stateSpec(),
        label = "nav_scale",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) ObsidianColors.ElevatedSurface else Color.Transparent,
        animationSpec = ObsidianMotion.stateSpec(),
        label = "nav_bg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) ObsidianColors.Accent else ObsidianColors.MutedText,
        animationSpec = ObsidianMotion.stateSpec(),
        label = "nav_fg",
    )

    Surface(
        shape = ObsidianShapes.button,
        color = bg,
        border = if (selected) BorderStroke(1.dp, ObsidianColors.AccentBorder) else null,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(ObsidianShapes.button)
            .clickable(onClick = onClick),
    ) {
        if (vertical) {
            Column(
                modifier = Modifier.padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = fg,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        },
                )
                Text(
                    text = label,
                    style = ObsidianTypography.micro.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (selected) ObsidianColors.PrimaryText else ObsidianColors.MutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Row(
                modifier = Modifier.padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
            ) {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = fg,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = label,
                    style = ObsidianTypography.label,
                    color = if (selected) ObsidianColors.PrimaryText else ObsidianColors.MutedText,
                )
            }
        }
    }
}
