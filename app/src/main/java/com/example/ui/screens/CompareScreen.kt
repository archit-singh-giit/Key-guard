package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.domain.ComparisonWinner
import com.example.domain.PasswordAnalysis
import com.example.domain.StrengthTier
import com.example.ui.KeyGuardUiState
import com.example.ui.components.AttackScenarioSelector
import com.example.ui.components.InstrumentCard
import com.example.ui.components.PasswordInputField
import com.example.ui.components.StrengthProgressBar
import com.example.ui.components.TierPill
import com.example.ui.components.strengthColorForTier
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalKeyGuardColors
import kotlin.math.roundToInt

@Composable
fun CompareScreen(
    state: KeyGuardUiState,
    onCompareAChanged: (String) -> Unit,
    onCompareBChanged: (String) -> Unit,
    onToggleAVisibility: () -> Unit,
    onToggleBVisibility: () -> Unit,
    onPasteA: () -> Unit,
    onPasteB: () -> Unit,
    onSwap: () -> Unit,
    onSelectScenario: (AttackScenario) -> Unit,
    onUpgradeWeaker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalKeyGuardColors.current
    val comp = state.comparison
    val colorA = strengthColorForTier(comp.analysisA.tier)
    val colorB = strengthColorForTier(comp.analysisB.tier)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Side-by-side input cards
            item(key = "compare_inputs") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Side-by-side comparison",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = colors.surfaceElevated,
                            border = BorderStroke(1.dp, colors.borderSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(onClick = onSwap)
                                .testTag("swap_compare_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SwapHoriz,
                                    contentDescription = stringResource(R.string.label_swap_passwords),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Swap",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        CompareInputColumn(
                            label = "A",
                            isWinner = comp.winner == ComparisonWinner.A,
                            value = state.compareA,
                            onValueChange = onCompareAChanged,
                            visible = state.isCompareAVisible,
                            onToggleVisibility = onToggleAVisibility,
                            onPaste = onPasteA,
                            accentColor = colorA,
                            testTag = "compare_input_a",
                            modifier = Modifier.weight(1f)
                        )
                        CompareInputColumn(
                            label = "B",
                            isWinner = comp.winner == ComparisonWinner.B,
                            value = state.compareB,
                            onValueChange = onCompareBChanged,
                            visible = state.isCompareBVisible,
                            onToggleVisibility = onToggleBVisibility,
                            onPaste = onPasteB,
                            accentColor = colorB,
                            testTag = "compare_input_b",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (state.compareA.isEmpty() && state.compareB.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    onCompareAChanged("Summer2024!")
                                    onCompareBChanged("Cedar-Orbit~84#Plume")
                                }
                                .testTag("compare_load_example")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CompareArrows,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Try example: Summer2024! vs Cedar-Orbit~84#Plume",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Scenario selector
            item(key = "compare_scenario") {
                AttackScenarioSelector(
                    selected = state.selectedScenario,
                    onSelect = onSelectScenario
                )
            }

            // Winner Summary Banner
            item(key = "winner_banner") {
                val winnerAccent = when (comp.winner) {
                    ComparisonWinner.A -> colorA
                    ComparisonWinner.B -> colorB
                    ComparisonWinner.TIE -> colors.fair
                    ComparisonWinner.NONE -> colors.textMuted
                }
                val winnerTitle = when (comp.winner) {
                    ComparisonWinner.A -> "Password A is stronger"
                    ComparisonWinner.B -> "Password B is stronger"
                    ComparisonWinner.TIE -> "It's a tie"
                    ComparisonWinner.NONE -> "Ready to compare"
                }

                InstrumentCard(
                    borderColor = if (comp.winner == ComparisonWinner.NONE) colors.borderSubtle
                    else winnerAccent.copy(alpha = 0.5f),
                    containerColor = if (comp.winner == ComparisonWinner.NONE) MaterialTheme.colorScheme.surface
                    else winnerAccent.copy(alpha = 0.08f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(winnerAccent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = winnerAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = winnerTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        modifier = Modifier.testTag("compare_winner_title")
                                    )
                                    if (comp.winner != ComparisonWinner.NONE && comp.winner != ComparisonWinner.TIE) {
                                        Text(
                                            text = "${comp.ratioLabel} harder to crack",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = winnerAccent
                                        )
                                    }
                                }
                            }
                            if (comp.winner != ComparisonWinner.NONE && comp.winner != ComparisonWinner.TIE) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = winnerAccent.copy(alpha = 0.18f)
                                ) {
                                    Text(
                                        text = "+${comp.scoreDelta} pts",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = winnerAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = comp.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        if (comp.winner != ComparisonWinner.NONE) {
                            Button(
                                onClick = onUpgradeWeaker,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("upgrade_weaker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoFixHigh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                val target = when (comp.winner) {
                                    ComparisonWinner.A -> "Strengthen Password B"
                                    ComparisonWinner.B -> "Strengthen Password A"
                                    else -> "Strengthen Password A"
                                }
                                Text(target)
                            }
                        }
                    }
                }
            }

            // Score Cards Side by Side
            item(key = "score_bars") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompareScoreCard(
                        title = "Password A",
                        analysis = comp.analysisA,
                        scenario = state.selectedScenario,
                        isWinner = comp.winner == ComparisonWinner.A,
                        modifier = Modifier.weight(1f)
                    )
                    CompareScoreCard(
                        title = "Password B",
                        analysis = comp.analysisB,
                        scenario = state.selectedScenario,
                        isWinner = comp.winner == ComparisonWinner.B,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Head-to-Head Matrix
            item(key = "metric_matrix") {
                val a = comp.analysisA
                val b = comp.analysisB
                val hasBoth = !a.isEmpty && !b.isEmpty

                InstrumentCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Head-to-head breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        MatrixRow(
                            label = "Crack time",
                            valA = if (a.isEmpty) "—" else a.crackTimeFor(state.selectedScenario).formatted,
                            valB = if (b.isEmpty) "—" else b.crackTimeFor(state.selectedScenario).formatted,
                            winA = hasBoth && a.effectiveEntropyBits > b.effectiveEntropyBits + 1.0,
                            winB = hasBoth && b.effectiveEntropyBits > a.effectiveEntropyBits + 1.0
                        )
                        HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.6f))
                        MatrixRow(
                            label = "Entropy",
                            valA = if (a.isEmpty) "—" else "${a.effectiveEntropyBits.roundToInt()} bits",
                            valB = if (b.isEmpty) "—" else "${b.effectiveEntropyBits.roundToInt()} bits",
                            winA = hasBoth && a.effectiveEntropyBits > b.effectiveEntropyBits + 1.0,
                            winB = hasBoth && b.effectiveEntropyBits > a.effectiveEntropyBits + 1.0
                        )
                        HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.6f))
                        MatrixRow(
                            label = "Length",
                            valA = if (a.isEmpty) "—" else "${a.stats.length} chars",
                            valB = if (b.isEmpty) "—" else "${b.stats.length} chars",
                            winA = hasBoth && a.stats.length > b.stats.length,
                            winB = hasBoth && b.stats.length > a.stats.length
                        )
                        HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.6f))
                        MatrixRow(
                            label = "Char classes",
                            valA = if (a.isEmpty) "—" else "${a.stats.varietyCount} / 4",
                            valB = if (b.isEmpty) "—" else "${b.stats.varietyCount} / 4",
                            winA = hasBoth && a.stats.varietyCount > b.stats.varietyCount,
                            winB = hasBoth && b.stats.varietyCount > a.stats.varietyCount
                        )
                        HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.6f))
                        MatrixRow(
                            label = "Pool size",
                            valA = if (a.isEmpty) "—" else "${a.poolSize}",
                            valB = if (b.isEmpty) "—" else "${b.poolSize}",
                            winA = hasBoth && a.poolSize > b.poolSize,
                            winB = hasBoth && b.poolSize > a.poolSize
                        )
                        HorizontalDivider(color = colors.borderSubtle.copy(alpha = 0.6f))
                        MatrixRow(
                            label = "Weaknesses",
                            valA = if (a.isEmpty) "—" else "${a.findings.size} found",
                            valB = if (b.isEmpty) "—" else "${b.findings.size} found",
                            winA = hasBoth && a.findings.size < b.findings.size,
                            winB = hasBoth && b.findings.size < a.findings.size
                        )
                    }
                }
            }

            // Action tip
            if (comp.winner != ComparisonWinner.NONE) {
                item(key = "compare_tip") {
                    InstrumentCard(containerColor = colors.surfaceElevated) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Comparison tip",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = comp.actionTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
private fun CompareInputColumn(
    label: String,
    isWinner: Boolean,
    value: String,
    onValueChange: (String) -> Unit,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    onPaste: () -> Unit,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalKeyGuardColors.current
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isWinner) accentColor.copy(alpha = 0.2f) else colors.surfaceElevated,
                border = BorderStroke(1.dp, if (isWinner) accentColor else colors.borderSubtle)
            ) {
                Text(
                    text = "Slot $label",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isWinner) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            if (isWinner) {
                Text(
                    text = "WIN",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = accentColor
                )
            }
        }
        PasswordInputField(
            value = value,
            onValueChange = onValueChange,
            visible = visible,
            onToggleVisibility = onToggleVisibility,
            onPaste = onPaste,
            onClear = { onValueChange("") },
            placeholder = "Password $label",
            accentColor = accentColor,
            testTag = testTag,
            compact = true
        )
    }
}

@Composable
private fun CompareScoreCard(
    title: String,
    analysis: PasswordAnalysis,
    scenario: AttackScenario,
    isWinner: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalKeyGuardColors.current
    val accent = strengthColorForTier(analysis.tier)
    InstrumentCard(
        modifier = modifier,
        borderColor = if (isWinner) accent.copy(alpha = 0.6f) else colors.borderSubtle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (analysis.isEmpty) "—" else "${analysis.score}",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 32.sp
                    ),
                    color = if (analysis.isEmpty) colors.textMuted else accent
                )
                if (!analysis.isEmpty) {
                    Text(
                        text = "/100",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textMuted,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
            StrengthProgressBar(score = analysis.score, tier = analysis.tier)
            TierPill(tier = analysis.tier)
            Text(
                text = if (analysis.isEmpty) "Crack: —" else analysis.crackTimeFor(scenario).formatted,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MatrixRow(
    label: String,
    valA: String,
    valB: String,
    winA: Boolean,
    winB: Boolean
) {
    val colors = LocalKeyGuardColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = valA,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (winA) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (winA) colors.strong else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Start,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(0.9f)
        )
        Text(
            text = valB,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (winB) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (winB) colors.strong else MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}
