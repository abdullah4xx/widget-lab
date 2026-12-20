package com.widget.lab.ui.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.widget.lab.ui.design.colors.ObsidianColors
import com.widget.lab.ui.design.motion.ObsidianMotion
import com.widget.lab.ui.design.shapes.ObsidianShapes
import com.widget.lab.ui.design.spacing.ObsidianSpacing
import com.widget.lab.ui.design.typography.ObsidianTypography

/**
 * Matte Obsidian studio text field supporting Default, Focused, Error, and Disabled states.
 */
@Composable
fun ObsidianTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    monospace: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> ObsidianColors.Divider.copy(alpha = 0.5f)
            isError -> ObsidianColors.Error
            focused -> ObsidianColors.Accent
            else -> ObsidianColors.Divider
        },
        animationSpec = ObsidianMotion.stateSpec(),
        label = "field_border",
    )
    val bgColor = if (enabled) ObsidianColors.PrimarySurface else ObsidianColors.MainBackground
    val textStyle: TextStyle = (if (monospace) ObsidianTypography.code else ObsidianTypography.body)
        .copy(color = if (enabled) ObsidianColors.PrimaryText else ObsidianColors.MutedText)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = ObsidianTypography.caption,
                color = when {
                    isError -> ObsidianColors.Error
                    focused -> ObsidianColors.Accent
                    else -> ObsidianColors.SecondaryText
                },
            )
        }
        Surface(
            shape = ObsidianShapes.input,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ObsidianSpacing.sm, vertical = ObsidianSpacing.sm),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xs),
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (focused) ObsidianColors.Accent else ObsidianColors.MutedText,
                        modifier = Modifier
                            .padding(top = if (singleLine) 0.dp else 2.dp)
                            .size(18.dp),
                    )
                }
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            style = textStyle.copy(color = ObsidianColors.MutedText),
                            maxLines = if (singleLine) 1 else maxLines,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        singleLine = singleLine,
                        minLines = minLines,
                        maxLines = maxLines,
                        textStyle = textStyle,
                        cursorBrush = SolidColor(ObsidianColors.Accent),
                        interactionSource = interaction,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = fieldModifier.fillMaxWidth(),
                    )
                }
                trailingContent?.invoke()
            }
        }
        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = ObsidianTypography.micro,
                color = if (isError) ObsidianColors.Error else ObsidianColors.MutedText,
            )
        }
    }
}

/**
 * Integrated studio search bar with 48.dp clear button and crisp focus state.
 */
@Composable
fun ObsidianSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier,
) {
    ObsidianTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = placeholder,
        leadingIcon = Icons.Filled.Search,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier,
        fieldModifier = fieldModifier,
        trailingContent = if (query.isNotEmpty()) {
            {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "مسح البحث",
                        tint = ObsidianColors.SecondaryText,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        } else null,
    )
}

/**
 * Matte dropdown selector following ObsidianShapes.input + ElevatedSurface menu.
 */
@Composable
fun <T> ObsidianDropdown(
    label: String?,
    selectedLabel: String,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs),
    ) {
        if (!label.isNullOrBlank()) {
            Text(
                text = label,
                style = ObsidianTypography.caption,
                color = ObsidianColors.SecondaryText,
            )
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { if (enabled) expanded = true },
                enabled = enabled,
                shape = ObsidianShapes.input,
                color = ObsidianColors.SecondarySurface,
                border = BorderStroke(1.dp, if (expanded) ObsidianColors.Accent else ObsidianColors.Divider),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ObsidianSpacing.md, vertical = ObsidianSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = selectedLabel,
                        style = ObsidianTypography.bodyMedium,
                        color = if (enabled) ObsidianColors.PrimaryText else ObsidianColors.MutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = ObsidianColors.SecondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(ObsidianColors.ElevatedSurface),
            ) {
                options.forEach { (value, text) ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = text,
                                style = ObsidianTypography.body,
                                color = ObsidianColors.PrimaryText,
                            )
                        },
                        onClick = {
                            expanded = false
                            onSelect(value)
                        },
                    )
                }
            }
        }
    }
}

/**
 * Compact numeric stepper for exact numeric adjustments with 48.dp touch targets.
 */
@Composable
fun ObsidianNumericStepper(
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = ObsidianShapes.input,
        color = ObsidianColors.SecondarySurface,
        border = BorderStroke(1.dp, ObsidianColors.Divider),
        modifier = modifier,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ObsidianSpacing.xxs),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canDecrement, onClick = onDecrement),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Remove,
                    contentDescription = "تقليل القيمة",
                    tint = if (canDecrement) ObsidianColors.PrimaryText else ObsidianColors.MutedText,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = valueText,
                style = ObsidianTypography.monoMetric,
                color = ObsidianColors.PrimaryText,
                modifier = Modifier.padding(horizontal = ObsidianSpacing.xs),
            )
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = canIncrement, onClick = onIncrement),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "زيادة القيمة",
                    tint = if (canIncrement) ObsidianColors.Accent else ObsidianColors.MutedText,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
