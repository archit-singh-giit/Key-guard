package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.GeneratorMode
import com.example.ui.GeneratorConfig
import com.example.ui.KeyGuardUiState
import com.example.ui.SessionCandidate
import com.example.ui.components.InstrumentCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StrengthProgressBar
import com.example.ui.components.TierPill
import com.example.ui.components.strengthColorForTier
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKeyGuardColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuggestScreen(
    state: KeyGuardUiState,
    onModeSelected: (GeneratorMode) -> Unit,
    onCustomBaseChanged: (String) -> Unit,
    onConfigChange: ((GeneratorConfig) -> GeneratorConfig) -> Unit,
    onRegenerate: () -> Unit,
    onCopy: (String) -> Unit,
    onInspect: (String) -> Unit,
    onSendToCompare: (String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalKeyGuardColors.current
    val config = state.generatorConfig
    val genAnalysis = state.generatedAnalysis
    val tierColor = strengthColorForTier(genAnalysis.tier)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Mode Switcher
            item(key = "mode_selector") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceElevated,
                    border = BorderStroke(1.dp, colors.borderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        GeneratorMode.entries.forEach { mode ->
                            val isSelected = config.mode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent
                                    )
                                    .clickable { onModeSelected(mode) }
                                    .testTag("gen_mode_${mode.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Generated Password Output Hero
            item(key = "generated_hero") {
                InstrumentCard(
                    borderColor = tierColor.copy(alpha = 0.45f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(tierColor.copy(alpha = 0.08f), Color.Transparent)
                                )
                            )
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoFixHigh,
                                    contentDescription = null,
                                    tint = tierColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Suggested password",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TierPill(tier = genAnalysis.tier)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.borderSubtle)
                        ) {
                            Text(
                                text = state.generatedPassword,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 19.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                                    .testTag("generated_password_text")
                            )
                        }

                        StrengthProgressBar(score = genAnalysis.score, tier = genAnalysis.tier)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = tierColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${genAnalysis.score}/100 · ${genAnalysis.effectiveEntropyBits.roundToInt()} bits · ${genAnalysis.crackTimeFor(state.selectedScenario).formatted}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Action Buttons Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onCopy(state.generatedPassword) },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .testTag("copy_generated_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Copy")
                            }
                            OutlinedButton(
                                onClick = onRegenerate,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("regenerate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("New")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onInspect(state.generatedPassword) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("inspect_generated_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Security,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.label_use_in_checker))
                            }
                            OutlinedButton(
                                onClick = { onSendToCompare(state.generatedPassword) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("compare_generated_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CompareArrows,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.label_send_to_compare))
                            }
                        }
                    }
                }
            }

            // Mode Controls Card
            item(key = "generator_controls") {
                InstrumentCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (config.mode) {
                            GeneratorMode.STRENGTHEN -> {
                                Text(
                                    text = "Upgrade your base password",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Type a word or weak password you want to remember — we'll rebuild it with stronger casing, symbols, and fresh entropy.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = state.customBaseInput,
                                    onValueChange = onCustomBaseChanged,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("strengthen_base_input"),
                                    singleLine = true,
                                    placeholder = {
                                        Text("e.g., coffee, falcon, summer2024")
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = colors.borderSubtle,
                                        focusedContainerColor = colors.surfaceElevated,
                                        unfocusedContainerColor = colors.surfaceElevated
                                    )
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("coffee", "sunset", "galaxy", "dragon").forEach { preset ->
                                        FilterChip(
                                            selected = state.customBaseInput == preset,
                                            onClick = { onCustomBaseChanged(preset) },
                                            label = { Text(preset) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        )
                                    }
                                }
                            }

                            GeneratorMode.RANDOM -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Length",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "${config.randomLength} chars",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = config.randomLength.toFloat(),
                                    onValueChange = { v ->
                                        onConfigChange { it.copy(randomLength = v.roundToInt()) }
                                    },
                                    valueRange = 8f..36f,
                                    steps = 27,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("random_length_slider")
                                )

                                ToggleRow("Uppercase (A–Z)", config.useUpper) { checked ->
                                    onConfigChange { it.copy(useUpper = checked) }
                                }
                                ToggleRow("Lowercase (a–z)", config.useLower) { checked ->
                                    onConfigChange { it.copy(useLower = checked) }
                                }
                                ToggleRow("Digits (0–9)", config.useDigits) { checked ->
                                    onConfigChange { it.copy(useDigits = checked) }
                                }
                                ToggleRow("Symbols (!@#\$%)", config.useSymbols) { checked ->
                                    onConfigChange { it.copy(useSymbols = checked) }
                                }
                                ToggleRow("Avoid ambiguous (0 O 1 l I)", config.excludeAmbiguous) { checked ->
                                    onConfigChange { it.copy(excludeAmbiguous = checked) }
                                }
                            }

                            GeneratorMode.PASSPHRASE -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Word count",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "${config.wordCount} words",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Slider(
                                    value = config.wordCount.toFloat(),
                                    onValueChange = { v ->
                                        onConfigChange { it.copy(wordCount = v.roundToInt()) }
                                    },
                                    valueRange = 3f..7f,
                                    steps = 3,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag("passphrase_word_slider")
                                )

                                Text(
                                    text = "Separator",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("-" to "Hyphen", "." to "Dot", "_" to "Under", "~" to "Tilde").forEach { (sep, label) ->
                                        FilterChip(
                                            selected = config.separator == sep,
                                            onClick = { onConfigChange { it.copy(separator = sep) } },
                                            label = { Text("$label $sep") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        )
                                    }
                                }

                                ToggleRow("Capitalize words", config.capitalizeWords) { checked ->
                                    onConfigChange { it.copy(capitalizeWords = checked) }
                                }
                                ToggleRow("Add 2-digit number", config.passphraseIncludeNumber) { checked ->
                                    onConfigChange { it.copy(passphraseIncludeNumber = checked) }
                                }
                                ToggleRow("Append symbol", config.passphraseIncludeSymbol) { checked ->
                                    onConfigChange { it.copy(passphraseIncludeSymbol = checked) }
                                }
                            }
                        }
                    }
                }
            }

            // Ephemeral Session History
            if (state.sessionHistory.isNotEmpty()) {
                item(key = "history_header") {
                    SectionHeader(
                        title = "Recent in this session",
                        trailing = {
                            TextButton(
                                onClick = onClearHistory,
                                modifier = Modifier.testTag("clear_history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear")
                            }
                        }
                    )
                }
                items(state.sessionHistory, key = { "hist_${it.password}" }) { item ->
                    SessionHistoryRow(
                        item = item,
                        onCopy = { onCopy(item.password) },
                        onInspect = { onInspect(item.password) }
                    )
                }
            }

            item(key = "ephemeral_note") {
                Text(
                    text = "Generated using SecureRandom on your device. Nothing is stored or logged.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textMuted,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}

@Composable
private fun SessionHistoryRow(
    item: SessionCandidate,
    onCopy: () -> Unit,
    onInspect: () -> Unit
) {
    val colors = LocalKeyGuardColors.current
    InstrumentCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onInspect)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.password,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.modeLabel} · ${item.score}/100",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.label_copy_password),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
