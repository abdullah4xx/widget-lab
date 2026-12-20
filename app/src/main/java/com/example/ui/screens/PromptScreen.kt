package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.DesignServices
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.BuiltInExamples
import com.example.engine.PromptBuilder
import com.example.ui.MainUiState
import com.example.ui.theme.JetBrainsMonoFamily
import kotlinx.coroutines.delay

private val QUICK_IDEAS = listOf(
    "ودجت ستريك GitHub شفاف مع ثعبان أحمر",
    "رادار مطور يجمع GitHub والساعة وشعاع متحرك",
    "ساعة مدارية مسطحة مع نسبة البطارية",
    "بطاقة أمواج SVG بألوان هادئة مع الوقت واليوم",
)

@Composable
fun PromptScreen(
    state: MainUiState,
    onLoadExample: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    var userRequest by remember { mutableStateOf("") }
    var includeGithub by remember { mutableStateOf(true) }
    var includeTime by remember { mutableStateOf(true) }
    var includeBattery by remember { mutableStateOf(true) }
    var showPreview by remember { mutableStateOf(false) }
    var justCopied by remember { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800)
            justCopied = false
        }
    }

    val enabledSources = remember(includeGithub, includeTime, includeBattery) {
        buildSet {
            if (includeGithub) add("github")
            if (includeTime) add("time")
            if (includeBattery) add("battery")
        }
    }

    val assembledPrompt = remember(userRequest, state.settings.maxFrames, state.settings.maxFps, enabledSources) {
        PromptBuilder.buildModelPrompt(
            userRequest = userRequest,
            maxFrames = state.settings.maxFrames,
            maxFps = state.settings.maxFps,
            enabledSources = enabledSources,
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 700.dp)
            .testTag("prompt_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "المصمم الذكي (Prompt)",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "اكتب فكرة الودجت بالعربي وانسخ البرومبت الجاهز لأي نموذج ذكاء اصطناعي، ثم الصق النتيجة في الاستيراد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Quick idea suggestion chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QUICK_IDEAS) { idea ->
                    SuggestionChip(
                        onClick = { userRequest = idea },
                        shape = CircleShape,
                        label = { Text(idea, style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
        }

        // User Request Box
        item {
            OutlinedTextField(
                value = userRequest,
                onValueChange = { userRequest = it },
                label = { Text("اوصف شكل الودجت المطلوب") },
                placeholder = { Text("مثال: ودجت عريض شفاف يعرض ستريك GitHub مع ثعبان أحمر...") },
                minLines = 3,
                maxLines = 5,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prompt_request_input"),
            )
        }

        // Enabled Data Sources M3 Tonal Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("البيانات المتاحة للودجت", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = includeGithub, onClick = { includeGithub = !includeGithub }, label = { Text("GitHub") })
                        FilterChip(selected = includeTime, onClick = { includeTime = !includeTime }, label = { Text("الوقت") })
                        FilterChip(selected = includeBattery, onClick = { includeBattery = !includeBattery }, label = { Text("البطارية") })
                    }
                    Text(
                        text = "حدود جهازك المدمجة تلقائياً: ${state.settings.maxFrames} إطار · ${state.settings.maxFps} fps",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Primary Copy CTA with animated confirmation state
        item {
            val btnContainer by animateColorAsState(
                targetValue = if (justCopied) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                animationSpec = spring(stiffness = Spring.StiffnessMedium),
                label = "copy_btn_bg",
            )
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(assembledPrompt))
                    justCopied = true
                    onShowMessage("تم نسخ البرومبت الكامل إلى الحافظة!")
                },
                colors = ButtonDefaults.buttonColors(containerColor = btnContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("copy_model_prompt_button"),
                shape = CircleShape,
            ) {
                Icon(
                    imageVector = if (justCopied) Icons.Filled.Check else Icons.Filled.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(if (justCopied) "تم النسخ بنجاح!" else "نسخ البرومبت الجاهز للموديل")
            }
        }

        // Collapsible raw prompt inspector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { showPreview = !showPreview }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.DesignServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text("معاينة نص البرومبت المجمّع", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        }
                        Icon(if (showPreview) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                    }
                    AnimatedVisibility(visible = showPreview) {
                        Text(
                            text = assembledPrompt,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }

        // Prompt-tested Showcase Templates
        item {
            Text(
                text = "ودجات مصممة ومجرّبة بالبرومبت",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }

        items(BuiltInExamples.ALL, key = { it.id }) { ex ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.size(40.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Code, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text(ex.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = { onLoadExample(ex.json) }, shape = CircleShape) {
                        Text("تجربة")
                    }
                }
            }
        }
    }
}
