package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AttackScenario
import com.example.domain.CharacterStats
import com.example.domain.FindingSeverity
import com.example.domain.PasswordAnalysis
import com.example.domain.PasswordSuggestion
import com.example.domain.SecurityTip
import com.example.domain.StrengthTier
import com.example.domain.WeaknessFinding
import com.example.ui.KeyGuardUiState
import com.example.ui.components.AttackScenarioSelector
import com.example.ui.components.InstrumentCard
import com.example.ui.components.PasswordInputField
import com.example.ui.components.SectionHeader
import com.example.ui.components.StrengthGauge
import com.example.ui.components.StrengthProgressBar
import com.example.ui.components.TierPill
import com.example.ui.components.strengthColorForTier
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKeyGuardColors
import kotlin.math.roundToInt

@Composable
fun CheckScreen(
    state: KeyGuardUiState,
    onPasswordChange: (String) -> Unit,
    onToggleVisibility: () -> Unit,
    onPaste: () -> Unit,
    onSelectScenario: (AttackScenario) -> Unit,
    onRefreshSuggestions: () -> Unit,
    onCopyPassword: (String) -> Unit,
    onApplySuggestion: (String) -> Unit,
    onSendToCompare: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalKeyGuardColors.current
    val analysis = state.analysis
    val tierColor = strengthColorForTier(analysis.tier)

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
            // Password Input Card
            item(key = "input") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PasswordInputField(
                        value = state.inputPassword,
                        onValueChange = onPasswordChange,
                        visible = state.isInputVisible,
                        onToggleVisibility = onToggleVisibility,
                        onPaste = onPaste,
                        onClear = { onPasswordChange("") },
                        placeholder = stringResource(R.string.hint_enter_password),
                        accentColor = tierColor,
                        testTag = "check_password_input"
                    )
                    if (analysis.isEmpty) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Try:",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textMuted
                            )
                            SampleChip("P@ssword1") { onPasswordChange("P@ssword1") }
                            SampleChip("BlueRiver24") { onPasswordChange("BlueRiver24") }
                            SampleChip("Cedar~Orbit-84#") { onPasswordChange("Cedar~Orbit-84#") }
                        }
                    }
                }
            }

            // Hero Strength Gauge + Crack Time Instrument
            item(key = "hero_gauge") {
                InstrumentCard(
                    borderColor = if (analysis.isEmpty) colors.borderSubtle else tierColor.copy(alpha = 0.4f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        if (analysis.isEmpty) Color.Transparent else tierColor.copy(alpha = 0.08f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StrengthGauge(
                                score = analysis.score,
                                tier = analysis.tier,
                                entropyBits = analysis.effectiveEntropyBits
                            )

                            AttackScenarioSelector(
                                selected = state.selectedScenario,
                                onSelect = onSelectScenario
                            )

                            // Main Crack Time Readout
                            val selectedEstimate = analysis.crackTimeFor(state.selectedScenario)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surfaceElevated,
                                border = BorderStroke(1.dp, colors.borderSubtle)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Schedule,
                                            contentDescription = null,
                                            tint = if (analysis.isEmpty) colors.textMuted else tierColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Estimated crack time",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = if (analysis.isEmpty) "Enter a password" else selectedEstimate.formatted,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = if (analysis.isEmpty) 22.sp else 30.sp
                                        ),
                                        color = if (analysis.isEmpty) colors.textMuted else tierColor,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("crack_time_readout")
                                    )
                                    Text(
                                        text = state.selectedScenario.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.textMuted
                                    )
                                }
                            }

                            // Mini scenario comparison strip
                            if (!analysis.isEmpty) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    AttackScenario.entries.forEach { scenario ->
                                        val isCurrent = scenario == state.selectedScenario
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectScenario(scenario) },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                            else Color.Transparent,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                                else colors.borderSubtle
                                            )
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = scenario.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = analysis.crackTimeFor(scenario).formatted,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp
                                                    ),
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                // Compare shortcut button
                                TextButton(
                                    onClick = { onSendToCompare(state.inputPassword) },
                                    modifier = Modifier.testTag("send_to_compare_from_check")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CompareArrows,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Compare against another password")
                                }
                            }
                        }
                    }
                }
            }

            if (analysis.isEmpty) {
                item(key = "empty_info") {
                    InstrumentCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "100% private & offline",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = stringResource(R.string.privacy_note),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                // Character Breakdown Checklist
                item(key = "breakdown") {
                    CharacterBreakdownCard(analysis = analysis)
                }

                // Detected Weaknesses
                if (analysis.findings.isNotEmpty()) {
                    item(key = "findings_header") {
                        SectionHeader(
                            title = "Detected weaknesses (${analysis.findings.size})",
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(analysis.findings, key = { "finding_${it.title}" }) { finding ->
                        FindingRowCard(finding = finding)
                    }
                }

                // Security Tips
                if (analysis.tips.isNotEmpty()) {
                    item(key = "tips_header") {
                        SectionHeader(
                            title = "How to make it stronger",
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(analysis.tips, key = { "tip_${it.title}" }) { tip ->
                        SecurityTipCard(tip = tip)
                    }
                }

                // Inline Stronger Password Suggestions
                if (state.inlineSuggestions.isNotEmpty()) {
                    item(key = "suggestions_header") {
                        SectionHeader(
                            title = "Suggested stronger passwords",
                            trailing = {
                                TextButton(
                                    onClick = onRefreshSuggestions,
                                    modifier = Modifier.testTag("refresh_suggestions_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Refresh,
                                        contentDescription = stringResource(R.string.label_regenerate),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Refresh")
                                }
                            },
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(state.inlineSuggestions, key = { "sug_${it.style.name}_${it.password}" }) { suggestion ->
                        InlineSuggestionCard(
                            suggestion = suggestion,
                            scenario = state.selectedScenario,
                            onCopy = { onCopyPassword(suggestion.password) },
                            onApply = { onApplySuggestion(suggestion.password) }
                        )
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SampleChip(
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalKeyGuardColors.current
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CharacterBreakdownCard(analysis: PasswordAnalysis) {
    val stats = analysis.stats
    val colors = LocalKeyGuardColors.current
    InstrumentCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Character breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${stats.length} chars · pool ${analysis.poolSize}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompositionPill("a–z", stats.lowercaseCount, stats.hasLower, Modifier.weight(1f))
                CompositionPill("A–Z", stats.uppercaseCount, stats.hasUpper, Modifier.weight(1f))
                CompositionPill("0–9", stats.digitCount, stats.hasDigit, Modifier.weight(1f))
                CompositionPill("#$%", stats.symbolCount, stats.hasSymbol, Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricMiniLabel("Unique", "${stats.uniqueChars}/${stats.length}")
                MetricMiniLabel("Raw entropy", "${analysis.rawEntropyBits.roundToInt()} bits")
                MetricMiniLabel(
                    "Effective",
                    "${analysis.effectiveEntropyBits.roundToInt()} bits",
                    valueColor = strengthColorForTier(analysis.tier)
                )
            }
        }
    }
}

@Composable
private fun CompositionPill(
    label: String,
    count: Int,
    present: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalKeyGuardColors.current
    val tint = if (present) colors.strong else colors.textMuted
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (present) colors.strong.copy(alpha = 0.12f) else colors.surfaceElevated,
        border = BorderStroke(
            1.dp,
            if (present) colors.strong.copy(alpha = 0.45f) else colors.borderSubtle
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = if (present) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (present) "$label included" else "$label missing",
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (present) MaterialTheme.colorScheme.onBackground else colors.textMuted
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}

@Composable
private fun MetricMiniLabel(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onBackground
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalKeyGuardColors.current.textMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@Composable
private fun FindingRowCard(finding: WeaknessFinding) {
    val colors = LocalKeyGuardColors.current
    val accent = when (finding.severity) {
        FindingSeverity.HIGH -> colors.critical
        FindingSeverity.MEDIUM -> colors.weak
        FindingSeverity.LOW -> colors.fair
    }
    val icon = when (finding.severity) {
        FindingSeverity.HIGH -> Icons.Outlined.ErrorOutline
        FindingSeverity.MEDIUM -> Icons.Outlined.WarningAmber
        FindingSeverity.LOW -> Icons.Outlined.Lock
    }
    InstrumentCard(
        borderColor = accent.copy(alpha = 0.35f),
        containerColor = accent.copy(alpha = 0.06f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = finding.severity.name,
                tint = accent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = finding.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "-${finding.penaltyBits.roundToInt()} bits",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
                Text(
                    text = finding.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SecurityTipCard(tip: SecurityTip) {
    val colors = LocalKeyGuardColors.current
    InstrumentCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tip.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.strong.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = tip.impactLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.strong,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = tip.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun InlineSuggestionCard(
    suggestion: PasswordSuggestion,
    scenario: AttackScenario,
    onCopy: () -> Unit,
    onApply: () -> Unit
) {
    val colors = LocalKeyGuardColors.current
    val tierColor = strengthColorForTier(suggestion.analysis.tier)
    InstrumentCard(borderColor = tierColor.copy(alpha = 0.35f)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = suggestion.style.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.surfaceElevated
                    ) {
                        Text(
                            text = suggestion.style.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                TierPill(tier = suggestion.analysis.tier)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = colors.surfaceElevated,
                border = BorderStroke(1.dp, colors.borderSubtle)
            ) {
                Text(
                    text = suggestion.password,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }

            StrengthProgressBar(
                score = suggestion.analysis.score,
                tier = suggestion.analysis.tier
            )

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
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${suggestion.analysis.score}/100 · ${suggestion.analysis.crackTimeFor(scenario).formatted}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onCopy,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("copy_suggestion_${suggestion.style.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.label_copy_password),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Copy", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = onApply,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("use_suggestion_${suggestion.style.name.lowercase()}")
                    ) {
                        Text("Use", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
