package com.example.ui

import androidx.lifecycle.ViewModel
import com.example.domain.AttackScenario
import com.example.domain.ComparisonResult
import com.example.domain.GeneratorMode
import com.example.domain.PasswordAnalysis
import com.example.domain.PasswordAnalyzer
import com.example.domain.PasswordGenerator
import com.example.domain.PasswordSuggestion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab(val label: String) {
    CHECK("Check"),
    COMPARE("Compare"),
    SUGGEST("Suggest")
}

data class GeneratorConfig(
    val mode: GeneratorMode = GeneratorMode.STRENGTHEN,
    val randomLength: Int = 18,
    val useUpper: Boolean = true,
    val useLower: Boolean = true,
    val useDigits: Boolean = true,
    val useSymbols: Boolean = true,
    val excludeAmbiguous: Boolean = true,
    val wordCount: Int = 4,
    val separator: String = "-",
    val capitalizeWords: Boolean = true,
    val passphraseIncludeNumber: Boolean = true,
    val passphraseIncludeSymbol: Boolean = true
)

data class SessionCandidate(
    val password: String,
    val score: Int,
    val modeLabel: String
)

data class KeyGuardUiState(
    val activeTab: AppTab = AppTab.CHECK,
    val isDarkTheme: Boolean = true,
    val selectedScenario: AttackScenario = AttackScenario.FAST_GPU,
    // Checker tab
    val inputPassword: String = "",
    val isInputVisible: Boolean = false,
    val analysis: PasswordAnalysis = PasswordAnalyzer.analyze(""),
    val inlineSuggestions: List<PasswordSuggestion> = emptyList(),
    // Compare tab
    val compareA: String = "",
    val compareB: String = "",
    val isCompareAVisible: Boolean = false,
    val isCompareBVisible: Boolean = false,
    val comparison: ComparisonResult = PasswordAnalyzer.compare("", "", AttackScenario.FAST_GPU),
    // Suggest / Generator tab
    val generatorConfig: GeneratorConfig = GeneratorConfig(),
    val customBaseInput: String = "",
    val generatedPassword: String = "",
    val generatedAnalysis: PasswordAnalysis = PasswordAnalyzer.analyze(""),
    val sessionHistory: List<SessionCandidate> = emptyList()
)

class KeyGuardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<KeyGuardUiState> = _uiState.asStateFlow()

    private fun createInitialState(): KeyGuardUiState {
        val initialRandom = PasswordGenerator.generateRandom(
            length = 18,
            useUpper = true,
            useLower = true,
            useDigits = true,
            useSymbols = true,
            excludeAmbiguous = true
        )
        val genAnalysis = PasswordAnalyzer.analyze(initialRandom)
        return KeyGuardUiState(
            generatedPassword = initialRandom,
            generatedAnalysis = genAnalysis,
            inlineSuggestions = PasswordGenerator.suggestUpgrades("")
        )
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun selectScenario(scenario: AttackScenario) {
        _uiState.update { state ->
            state.copy(
                selectedScenario = scenario,
                comparison = PasswordAnalyzer.compare(state.compareA, state.compareB, scenario)
            )
        }
    }

    fun onInputPasswordChanged(value: String) {
        val clamped = value.take(128)
        val analysis = PasswordAnalyzer.analyze(clamped)
        val suggestions = if (clamped.isNotEmpty()) {
            PasswordGenerator.suggestUpgrades(clamped)
        } else {
            emptyList()
        }
        _uiState.update {
            it.copy(
                inputPassword = clamped,
                analysis = analysis,
                inlineSuggestions = suggestions,
                customBaseInput = if (it.customBaseInput.isEmpty() && clamped.isNotEmpty()) clamped else it.customBaseInput
            )
        }
    }

    fun toggleInputVisibility() {
        _uiState.update { it.copy(isInputVisible = !it.isInputVisible) }
    }

    fun refreshInlineSuggestions() {
        _uiState.update { state ->
            state.copy(
                inlineSuggestions = PasswordGenerator.suggestUpgrades(state.inputPassword)
            )
        }
    }

    fun applySuggestionToChecker(password: String) {
        onInputPasswordChanged(password)
        _uiState.update { it.copy(activeTab = AppTab.CHECK, isInputVisible = true) }
    }

    fun sendToCompareSlot(slot: Int, password: String) {
        _uiState.update { state ->
            val newA = if (slot == 0) password else state.compareA
            val newB = if (slot == 1) password else state.compareB
            state.copy(
                compareA = newA,
                compareB = newB,
                isCompareAVisible = if (slot == 0) true else state.isCompareAVisible,
                isCompareBVisible = if (slot == 1) true else state.isCompareBVisible,
                comparison = PasswordAnalyzer.compare(newA, newB, state.selectedScenario),
                activeTab = AppTab.COMPARE
            )
        }
    }

    fun onCompareAChanged(value: String) {
        val clamped = value.take(128)
        _uiState.update { state ->
            state.copy(
                compareA = clamped,
                comparison = PasswordAnalyzer.compare(clamped, state.compareB, state.selectedScenario)
            )
        }
    }

    fun onCompareBChanged(value: String) {
        val clamped = value.take(128)
        _uiState.update { state ->
            state.copy(
                compareB = clamped,
                comparison = PasswordAnalyzer.compare(state.compareA, clamped, state.selectedScenario)
            )
        }
    }

    fun toggleCompareAVisibility() {
        _uiState.update { it.copy(isCompareAVisible = !it.isCompareAVisible) }
    }

    fun toggleCompareBVisibility() {
        _uiState.update { it.copy(isCompareBVisible = !it.isCompareBVisible) }
    }

    fun swapComparePasswords() {
        _uiState.update { state ->
            state.copy(
                compareA = state.compareB,
                compareB = state.compareA,
                isCompareAVisible = state.isCompareBVisible,
                isCompareBVisible = state.isCompareAVisible,
                comparison = PasswordAnalyzer.compare(state.compareB, state.compareA, state.selectedScenario)
            )
        }
    }

    fun upgradeWeakerInCompare() {
        val state = _uiState.value
        val comp = state.comparison
        if (comp.winner == com.example.domain.ComparisonWinner.NONE) return
        val weakerSlot = if (comp.winner == com.example.domain.ComparisonWinner.A) 1 else 0
        val weakerText = if (weakerSlot == 0) state.compareA else state.compareB
        val upgraded = PasswordGenerator.strengthenExisting(weakerText)
        if (weakerSlot == 0) {
            onCompareAChanged(upgraded)
            _uiState.update { it.copy(isCompareAVisible = true) }
        } else {
            onCompareBChanged(upgraded)
            _uiState.update { it.copy(isCompareBVisible = true) }
        }
    }

    fun updateGeneratorMode(mode: GeneratorMode) {
        _uiState.update { state ->
            val updatedConfig = state.generatorConfig.copy(mode = mode)
            val base = if (mode == GeneratorMode.STRENGTHEN && state.customBaseInput.isEmpty()) {
                state.inputPassword
            } else {
                state.customBaseInput
            }
            val next = generateFromConfig(updatedConfig, base)
            val analysis = PasswordAnalyzer.analyze(next)
            state.copy(
                generatorConfig = updatedConfig,
                customBaseInput = base,
                generatedPassword = next,
                generatedAnalysis = analysis
            )
        }
    }

    fun onCustomBaseChanged(value: String) {
        val clamped = value.take(64)
        _uiState.update { state ->
            val next = generateFromConfig(state.generatorConfig, clamped)
            state.copy(
                customBaseInput = clamped,
                generatedPassword = next,
                generatedAnalysis = PasswordAnalyzer.analyze(next)
            )
        }
    }

    fun updateGeneratorConfig(transform: (GeneratorConfig) -> GeneratorConfig) {
        _uiState.update { state ->
            val nextConfig = transform(state.generatorConfig)
            val guarded = if (!nextConfig.useLower && !nextConfig.useUpper && !nextConfig.useDigits && !nextConfig.useSymbols) {
                nextConfig.copy(useLower = true)
            } else {
                nextConfig
            }
            val next = generateFromConfig(guarded, state.customBaseInput)
            state.copy(
                generatorConfig = guarded,
                generatedPassword = next,
                generatedAnalysis = PasswordAnalyzer.analyze(next)
            )
        }
    }

    fun regeneratePassword() {
        _uiState.update { state ->
            val next = generateFromConfig(state.generatorConfig, state.customBaseInput)
            val analysis = PasswordAnalyzer.analyze(next)
            val entry = SessionCandidate(
                password = state.generatedPassword,
                score = state.generatedAnalysis.score,
                modeLabel = state.generatorConfig.mode.label
            )
            val history = if (state.generatedPassword.isNotEmpty() &&
                state.sessionHistory.firstOrNull()?.password != state.generatedPassword
            ) {
                (listOf(entry) + state.sessionHistory).take(6)
            } else {
                state.sessionHistory
            }
            state.copy(
                generatedPassword = next,
                generatedAnalysis = analysis,
                sessionHistory = history
            )
        }
    }

    fun clearSessionHistory() {
        _uiState.update { it.copy(sessionHistory = emptyList()) }
    }

    private fun generateFromConfig(config: GeneratorConfig, baseInput: String): String {
        return when (config.mode) {
            GeneratorMode.STRENGTHEN -> PasswordGenerator.strengthenExisting(baseInput)
            GeneratorMode.RANDOM -> PasswordGenerator.generateRandom(
                length = config.randomLength,
                useUpper = config.useUpper,
                useLower = config.useLower,
                useDigits = config.useDigits,
                useSymbols = config.useSymbols,
                excludeAmbiguous = config.excludeAmbiguous
            )
            GeneratorMode.PASSPHRASE -> PasswordGenerator.generatePassphrase(
                wordCount = config.wordCount,
                separator = config.separator,
                capitalize = config.capitalizeWords,
                includeNumber = config.passphraseIncludeNumber,
                includeSymbol = config.passphraseIncludeSymbol
            )
        }
    }
}
