package com.widget.lab.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.components.ObsidianNavigationItem
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

enum class LabTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    STUDIO("الاستوديو", Icons.Filled.Widgets, Icons.Outlined.Widgets, "tab_library"),
    IMPORT("استيراد", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline, "tab_import"),
    PROMPT("المصمم", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_prompt"),
}

enum class SecondaryRoute {
    NONE,
    DIAGNOSTICS,
    SETTINGS,
}

@Composable
fun ObsidianBottomBar(
    activeTab: LabTab,
    onSelectTab: (LabTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianColors.PrimarySurface),
        color = ObsidianColors.PrimarySurface,
        border = BorderStroke(0.dp, ObsidianColors.PrimarySurface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            HorizontalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.xs),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LabTab.entries.forEach { tab ->
                    ObsidianNavigationItem(
                        label = tab.label,
                        selectedIcon = tab.selectedIcon,
                        unselectedIcon = tab.unselectedIcon,
                        selected = tab == activeTab,
                        onClick = { onSelectTab(tab) },
                        vertical = true,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = ObsidianSpacing.xxs)
                            .testTag(tab.testTag),
                    )
                }
            }
        }
    }
}

@Composable
fun ObsidianSideRail(
    activeTab: LabTab,
    onSelectTab: (LabTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxHeight()) {
        Column(
            modifier = Modifier
                .width(116.dp)
                .fillMaxHeight()
                .background(ObsidianColors.PrimarySurface)
                .padding(horizontal = ObsidianSpacing.xs, vertical = ObsidianSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "WL",
                style = ObsidianTypography.brandWordmark,
                color = ObsidianColors.Accent,
            )
            Spacer(Modifier.height(ObsidianSpacing.sm))
            LabTab.entries.forEach { tab ->
                ObsidianNavigationItem(
                    label = tab.label,
                    selectedIcon = tab.selectedIcon,
                    unselectedIcon = tab.unselectedIcon,
                    selected = tab == activeTab,
                    onClick = { onSelectTab(tab) },
                    vertical = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(tab.testTag),
                )
            }
        }
        VerticalDivider(color = ObsidianColors.Divider, thickness = 1.dp)
    }
}
