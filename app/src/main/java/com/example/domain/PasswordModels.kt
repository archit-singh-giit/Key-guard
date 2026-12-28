package com.example.domain

enum class StrengthTier(val label: String, val shortLabel: String) {
    EMPTY("Enter Password", "Empty"),
    CRITICAL("Critical", "Critical"),
    WEAK("Weak", "Weak"),
    FAIR("Fair", "Fair"),
    STRONG("Strong", "Strong"),
    FORTIFIED("Fortified", "Fortified")
}

enum class AttackScenario(
    val label: String,
    val subtitle: String,
    val guessesPerSecond: Double
) {
    ONLINE(
        label = "Online",
        subtitle = "100 / sec · Rate-limited login",
        guessesPerSecond = 100.0
    ),
    FAST_GPU(
        label = "Fast GPU",
        subtitle = "10B / sec · Offline hash rig",
        guessesPerSecond = 1e10
    ),
    CLUSTER(
        label = "Cluster",
        subtitle = "1T / sec · Massive GPU array",
        guessesPerSecond = 1e12
    )
}

data class CharacterStats(
    val length: Int,
    val uniqueChars: Int,
    val lowercaseCount: Int,
    val uppercaseCount: Int,
    val digitCount: Int,
    val symbolCount: Int,
    val otherCount: Int
) {
    val hasLower: Boolean get() = lowercaseCount > 0
    val hasUpper: Boolean get() = uppercaseCount > 0
    val hasDigit: Boolean get() = digitCount > 0
    val hasSymbol: Boolean get() = symbolCount > 0
    val varietyCount: Int
        get() = listOf(hasLower, hasUpper, hasDigit, hasSymbol).count { it }
}

enum class FindingSeverity {
    HIGH,
    MEDIUM,
    LOW
}

data class WeaknessFinding(
    val title: String,
    val detail: String,
    val severity: FindingSeverity,
    val penaltyBits: Double
)

data class SecurityTip(
    val title: String,
    val description: String,
    val impactLabel: String,
    val priority: Int
)

data class PasswordAnalysis(
    val password: String,
    val score: Int,
    val tier: StrengthTier,
    val rawEntropyBits: Double,
    val effectiveEntropyBits: Double,
    val poolSize: Int,
    val stats: CharacterStats,
    val findings: List<WeaknessFinding>,
    val tips: List<SecurityTip>,
    val crackTimes: Map<AttackScenario, CrackTimeEstimate>,
    val isCommonPassword: Boolean
) {
    val isEmpty: Boolean get() = password.isEmpty()

    fun crackTimeFor(scenario: AttackScenario): CrackTimeEstimate {
        return crackTimes[scenario] ?: CrackTimeEstimate("—", 0.0, 0)
    }
}

data class CrackTimeEstimate(
    val formatted: String,
    val log10Seconds: Double,
    val secondsApprox: Long
)

enum class SuggestionStyle(val label: String, val badge: String) {
    ENHANCED("Smart Upgrade", "Memorable"),
    PASSPHRASE("Passphrase", "Easy to type"),
    MAXIMUM("Fortress Random", "Max security")
}

data class PasswordSuggestion(
    val password: String,
    val style: SuggestionStyle,
    val note: String,
    val analysis: PasswordAnalysis
)

enum class ComparisonWinner {
    A,
    B,
    TIE,
    NONE
}

data class ComparisonResult(
    val analysisA: PasswordAnalysis,
    val analysisB: PasswordAnalysis,
    val winner: ComparisonWinner,
    val scoreDelta: Int,
    val entropyDelta: Double,
    val ratioLabel: String,
    val summary: String,
    val actionTip: String
)

enum class GeneratorMode(val label: String) {
    STRENGTHEN("Strengthen"),
    RANDOM("Random"),
    PASSPHRASE("Passphrase")
}
