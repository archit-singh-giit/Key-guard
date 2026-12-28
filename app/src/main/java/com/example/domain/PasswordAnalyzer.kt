package com.example.domain

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.log2
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

object PasswordAnalyzer {

    private val yearRegex = Regex("(19\\d{2}|20[0-3]\\d)")
    private val dateRegex = Regex("(0?[1-9]|1[0-2])(0?[1-9]|[12]\\d|3[01])")

    fun analyze(password: String): PasswordAnalysis {
        if (password.isEmpty()) {
            return PasswordAnalysis(
                password = "",
                score = 0,
                tier = StrengthTier.EMPTY,
                rawEntropyBits = 0.0,
                effectiveEntropyBits = 0.0,
                poolSize = 0,
                stats = CharacterStats(0, 0, 0, 0, 0, 0, 0),
                findings = emptyList(),
                tips = emptyList(),
                crackTimes = AttackScenario.entries.associateWith {
                    CrackTimeEstimate("—", 0.0, 0L)
                },
                isCommonPassword = false
            )
        }

        val stats = computeStats(password)
        val poolSize = computePoolSize(stats)
        val rawEntropy = if (poolSize > 0) password.length * log2(poolSize.toDouble()) else 0.0

        val normalized = normalizeLeetspeak(password)
        val lower = password.lowercase()

        val findings = mutableListOf<WeaknessFinding>()
        var penaltyBits = 0.0

        // 1. Common breached password check (exact or normalized)
        val isExactCommon = lower in PasswordDictionaries.COMMON_PASSWORDS ||
            normalized in PasswordDictionaries.COMMON_PASSWORDS
        if (isExactCommon) {
            val penalty = max(rawEntropy - 12.0, 26.0)
            penaltyBits += penalty
            findings += WeaknessFinding(
                title = "Widely breached password",
                detail = "Matches a top leaked password or simple substitution attackers try first.",
                severity = FindingSeverity.HIGH,
                penaltyBits = penalty
            )
        }

        // 2. Repeating characters / patterns
        val repeatedPenalty = detectRepeats(password)
        if (repeatedPenalty > 0.0) {
            penaltyBits += repeatedPenalty
            findings += WeaknessFinding(
                title = "Repeated characters or blocks",
                detail = "Repeating runs like \"aaa\" or \"abab\" drastically shrink the guess space.",
                severity = FindingSeverity.MEDIUM,
                penaltyBits = repeatedPenalty
            )
        }

        // 3. Keyboard walk detection
        val keyboardMatch = detectKeyboardWalk(lower)
        if (keyboardMatch != null) {
            val penalty = min(22.0, keyboardMatch.length * 3.8)
            penaltyBits += penalty
            findings += WeaknessFinding(
                title = "Keyboard pattern \"$keyboardMatch\"",
                detail = "Adjacent keys are tested immediately by modern cracking dictionaries.",
                severity = FindingSeverity.HIGH,
                penaltyBits = penalty
            )
        }

        // 4. Sequential alphabet / digit runs
        val sequenceMatch = detectSequence(lower)
        if (sequenceMatch != null) {
            val penalty = min(18.0, sequenceMatch.length * 3.2)
            penaltyBits += penalty
            findings += WeaknessFinding(
                title = "Sequential pattern \"$sequenceMatch\"",
                detail = "Ordered characters or numbers add almost no real unpredictability.",
                severity = FindingSeverity.MEDIUM,
                penaltyBits = penalty
            )
        }

        // 5. Dictionary root check (only if not already flagged as exact common)
        if (!isExactCommon) {
            val matchedWord = findEmbeddedCommonWord(normalized)
            if (matchedWord != null) {
                val ratio = matchedWord.length.toDouble() / password.length.toDouble()
                val penalty = if (ratio > 0.65) {
                    min(28.0, matchedWord.length * 3.6)
                } else {
                    min(16.0, matchedWord.length * 2.2)
                }
                penaltyBits += penalty
                findings += WeaknessFinding(
                    title = "Contains common word \"$matchedWord\"",
                    detail = if (normalized != lower) {
                        "Simple symbol swaps (like @ for a or 0 for o) are decoded automatically."
                    } else {
                        "Single dictionary words are easy to guess with rule-based attacks."
                    },
                    severity = if (ratio > 0.65) FindingSeverity.HIGH else FindingSeverity.MEDIUM,
                    penaltyBits = penalty
                )
            }
        }

        // 6. Year / date pattern
        val yearMatch = yearRegex.find(password)?.value
        if (yearMatch != null) {
            val penalty = 8.5
            penaltyBits += penalty
            findings += WeaknessFinding(
                title = "Contains year \"$yearMatch\"",
                detail = "Appending a birth year or recent year is one of the most common habits.",
                severity = FindingSeverity.LOW,
                penaltyBits = penalty
            )
        } else if (password.length <= 10 && stats.digitCount == 4 && dateRegex.containsMatchIn(password)) {
            val penalty = 6.0
            penaltyBits += penalty
            findings += WeaknessFinding(
                title = "Possible date pattern",
                detail = "Four-digit date fragments reduce the effectiveness of added numbers.",
                severity = FindingSeverity.LOW,
                penaltyBits = penalty
            )
        }

        // 7. Trailing digits or single symbol habit
        if (password.length >= 6 && password.first().isUpperCase() && password.last() in "!@#$%^&*1234567890") {
            val middleLower = password.substring(1, password.length - 1).all { it.isLowerCase() }
            if (middleLower) {
                val penalty = 10.0
                penaltyBits += penalty
                findings += WeaknessFinding(
                    title = "Predictable structure",
                    detail = "Capital first letter + lowercase word + trailing digit/symbol is heavily targeted.",
                    severity = FindingSeverity.MEDIUM,
                    penaltyBits = penalty
                )
            }
        }

        // 8. Low character diversity for length
        if (stats.uniqueChars.toDouble() / password.length.toDouble() < 0.55 && password.length >= 6) {
            val penalty = 8.0
            penaltyBits += penalty
            findings += WeaknessFinding(
                title = "Low unique character ratio",
                detail = "Only ${stats.uniqueChars} unique characters out of ${password.length}.",
                severity = FindingSeverity.LOW,
                penaltyBits = penalty
            )
        }

        val effectiveEntropy = max(
            if (password.length <= 3) rawEntropy * 0.5 else 6.0,
            rawEntropy - penaltyBits
        ).let { value ->
            if (isExactCommon) min(value, 18.0) else value
        }

        val score = computeScore(effectiveEntropy, stats, isExactCommon)
        val tier = when {
            score < 20 -> StrengthTier.CRITICAL
            score < 40 -> StrengthTier.WEAK
            score < 62 -> StrengthTier.FAIR
            score < 82 -> StrengthTier.STRONG
            else -> StrengthTier.FORTIFIED
        }

        val crackTimes = AttackScenario.entries.associateWith { scenario ->
            estimateCrackTime(effectiveEntropy, scenario.guessesPerSecond)
        }

        val tips = buildTips(stats, findings, effectiveEntropy, isExactCommon, score)

        return PasswordAnalysis(
            password = password,
            score = score,
            tier = tier,
            rawEntropyBits = rawEntropy,
            effectiveEntropyBits = effectiveEntropy,
            poolSize = poolSize,
            stats = stats,
            findings = findings.sortedByDescending { it.severity.ordinal.let { o -> 2 - o } },
            tips = tips,
            crackTimes = crackTimes,
            isCommonPassword = isExactCommon
        )
    }

    fun compare(a: String, b: String, scenario: AttackScenario): ComparisonResult {
        val analysisA = analyze(a)
        val analysisB = analyze(b)

        if (a.isEmpty() || b.isEmpty()) {
            return ComparisonResult(
                analysisA = analysisA,
                analysisB = analysisB,
                winner = ComparisonWinner.NONE,
                scoreDelta = 0,
                entropyDelta = 0.0,
                ratioLabel = "—",
                summary = "Enter both passwords above to compare their strength side by side.",
                actionTip = "Try comparing your current password against a suggested upgrade."
            )
        }

        val entropyDelta = abs(analysisA.effectiveEntropyBits - analysisB.effectiveEntropyBits)
        val scoreDelta = abs(analysisA.score - analysisB.score)

        val winner = when {
            abs(analysisA.effectiveEntropyBits - analysisB.effectiveEntropyBits) < 1.5 &&
                scoreDelta <= 2 -> ComparisonWinner.TIE
            analysisA.effectiveEntropyBits > analysisB.effectiveEntropyBits -> ComparisonWinner.A
            analysisB.effectiveEntropyBits > analysisA.effectiveEntropyBits -> ComparisonWinner.B
            analysisA.score > analysisB.score -> ComparisonWinner.A
            analysisB.score > analysisA.score -> ComparisonWinner.B
            else -> ComparisonWinner.TIE
        }

        val log10Ratio = entropyDelta * log10(2.0)
        val ratioLabel = formatStrengthMultiplier(log10Ratio)

        val summary = when (winner) {
            ComparisonWinner.A -> "Password A wins by +$scoreDelta pts (${formatBits(entropyDelta)} more entropy) — roughly $ratioLabel harder to crack."
            ComparisonWinner.B -> "Password B wins by +$scoreDelta pts (${formatBits(entropyDelta)} more entropy) — roughly $ratioLabel harder to crack."
            ComparisonWinner.TIE -> "Dead heat! Both passwords offer virtually identical resistance against ${scenario.label.lowercase()} attacks."
            ComparisonWinner.NONE -> ""
        }

        val weaker = if (winner == ComparisonWinner.A) analysisB else analysisA
        val weakerName = if (winner == ComparisonWinner.A) "Password B" else "Password A"
        val actionTip = when {
            winner == ComparisonWinner.TIE && analysisA.score >= 80 ->
                "Both are strong! Make sure each is unique and never reused across accounts."
            winner == ComparisonWinner.TIE ->
                "Both have similar weaknesses. Aim for 14+ characters or a 4-word passphrase."
            weaker.tips.isNotEmpty() ->
                "To boost $weakerName: ${weaker.tips.first().title.lowercase()} (${weaker.tips.first().impactLabel})."
            else ->
                "Add a few more random characters to $weakerName to close the gap."
        }

        return ComparisonResult(
            analysisA = analysisA,
            analysisB = analysisB,
            winner = winner,
            scoreDelta = scoreDelta,
            entropyDelta = entropyDelta,
            ratioLabel = ratioLabel,
            summary = summary,
            actionTip = actionTip
        )
    }

    private fun computeStats(password: String): CharacterStats {
        var lower = 0
        var upper = 0
        var digit = 0
        var symbol = 0
        var other = 0
        for (ch in password) {
            when {
                ch.isLowerCase() -> lower++
                ch.isUpperCase() -> upper++
                ch.isDigit() -> digit++
                ch.code in 32..126 -> symbol++
                else -> other++
            }
        }
        return CharacterStats(
            length = password.length,
            uniqueChars = password.toSet().size,
            lowercaseCount = lower,
            uppercaseCount = upper,
            digitCount = digit,
            symbolCount = symbol,
            otherCount = other
        )
    }

    private fun computePoolSize(stats: CharacterStats): Int {
        var pool = 0
        if (stats.hasLower) pool += 26
        if (stats.hasUpper) pool += 26
        if (stats.hasDigit) pool += 10
        if (stats.hasSymbol) pool += 33
        if (stats.otherCount > 0) pool += 64
        return pool
    }

    private fun computeScore(
        effectiveEntropy: Double,
        stats: CharacterStats,
        isCommon: Boolean
    ): Int {
        if (isCommon) return min(14, (effectiveEntropy * 0.9).roundToInt()).coerceIn(2, 14)

        // Map 0..105 bits smoothly onto 0..100
        var base = ((effectiveEntropy / 96.0) * 100.0)
        // Modest reward for length >= 12 and diversity >= 3
        if (stats.length >= 16) base += 6.0
        else if (stats.length >= 12) base += 3.0
        if (stats.length < 8) base -= 8.0
        if (stats.varietyCount == 1 && stats.length < 14) base -= 6.0

        return base.roundToInt().coerceIn(3, 100)
    }

    private fun estimateCrackTime(entropyBits: Double, guessesPerSecond: Double): CrackTimeEstimate {
        // Average expected time = 0.5 * 2^entropy / guessesPerSecond
        val log10Seconds = (entropyBits - 1.0) * log10(2.0) - log10(guessesPerSecond)
        val formatted = formatLog10Duration(log10Seconds)
        val approxSeconds = if (log10Seconds > 18.0) {
            Long.MAX_VALUE
        } else if (log10Seconds < 0.0) {
            0L
        } else {
            10.0.pow(log10Seconds).toLong()
        }
        return CrackTimeEstimate(formatted, log10Seconds, approxSeconds)
    }

    private fun formatLog10Duration(log10Sec: Double): String {
        if (log10Sec < -0.3) return "Instant"
        if (log10Sec < 0.0) return "< 1 sec"
        if (log10Sec < 1.778) { // < 60s
            val s = 10.0.pow(log10Sec).roundToInt().coerceAtLeast(1)
            return "$s sec"
        }
        val logMin = log10Sec - log10(60.0)
        if (logMin < 1.778) { // < 60 min
            val m = 10.0.pow(logMin).roundToInt().coerceAtLeast(1)
            return "$m min"
        }
        val logHr = log10Sec - log10(3600.0)
        if (logHr < 1.38) { // < 24 hr
            val h = 10.0.pow(logHr).roundToInt().coerceAtLeast(1)
            return if (h == 1) "1 hour" else "$h hours"
        }
        val logDay = log10Sec - log10(86400.0)
        if (logDay < 1.48) { // < 30 days
            val d = 10.0.pow(logDay).roundToInt().coerceAtLeast(1)
            return if (d == 1) "1 day" else "$d days"
        }
        val logMonth = log10Sec - log10(2_592_000.0)
        if (logMonth < 1.079) { // < 12 months
            val mo = 10.0.pow(logMonth).roundToInt().coerceAtLeast(1)
            return if (mo == 1) "1 month" else "$mo months"
        }
        val logYear = log10Sec - log10(31_557_600.0)
        return when {
            logYear < 3.0 -> {
                val y = 10.0.pow(logYear)
                if (y < 10) "%.1f years".format(y) else "${y.roundToInt()} years"
            }
            logYear < 6.0 -> "${(10.0.pow(logYear - 3.0)).roundToInt()}K years"
            logYear < 9.0 -> "${"%.1f".format(10.0.pow(logYear - 6.0))}M years"
            logYear < 12.0 -> "${"%.1f".format(10.0.pow(logYear - 9.0))}B years"
            logYear < 15.0 -> "${(10.0.pow(logYear - 12.0)).roundToInt()}T years"
            else -> "Centuries+"
        }
    }

    private fun formatStrengthMultiplier(log10Ratio: Double): String {
        return when {
            log10Ratio < 0.2 -> "1×"
            log10Ratio < 1.0 -> "${10.0.pow(log10Ratio).roundToInt()}×"
            log10Ratio < 3.0 -> "${10.0.pow(log10Ratio).roundToInt()}×"
            log10Ratio < 6.0 -> "${(10.0.pow(log10Ratio - 3.0)).roundToInt()}K×"
            log10Ratio < 9.0 -> "${(10.0.pow(log10Ratio - 6.0)).roundToInt()}M×"
            log10Ratio < 12.0 -> "${(10.0.pow(log10Ratio - 9.0)).roundToInt()}B×"
            else -> "10^${log10Ratio.roundToInt()}×"
        }
    }

    private fun formatBits(bits: Double): String = "${bits.roundToInt()} bits"

    private fun normalizeLeetspeak(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input.lowercase()) {
            val mapped = when (ch) {
                '@' -> 'a'
                '4' -> 'a'
                '3' -> 'e'
                '1' -> 'i'
                '!' -> 'i'
                '0' -> 'o'
                '$' -> 's'
                '5' -> 's'
                '7' -> 't'
                '8' -> 'b'
                else -> ch
            }
            sb.append(mapped)
        }
        return sb.toString()
    }

    private fun detectRepeats(password: String): Double {
        var penalty = 0.0
        var run = 1
        for (i in 1 until password.length) {
            if (password[i] == password[i - 1]) {
                run++
            } else {
                if (run >= 3) penalty += (run - 1) * 3.5
                run = 1
            }
        }
        if (run >= 3) penalty += (run - 1) * 3.5

        // Detect repeated short chunk e.g. "abcabc" or "121212"
        val maxChunk = min(5, password.length / 2)
        for (size in 2..maxChunk) {
            if (password.length % size == 0) {
                val chunk = password.substring(0, size)
                val repeats = password.length / size
                if (repeats >= 2 && chunk.repeat(repeats) == password) {
                    penalty = max(penalty, (password.length - size) * 4.2)
                    break
                }
            }
        }
        return min(penalty, 26.0)
    }

    private fun detectKeyboardWalk(lower: String): String? {
        if (lower.length < 4) return null
        for (len in min(8, lower.length) downTo 4) {
            for (start in 0..lower.length - len) {
                val sub = lower.substring(start, start + len)
                val rev = sub.reversed()
                if (PasswordDictionaries.KEYBOARD_ROWS.any { row ->
                        row.contains(sub) || row.contains(rev)
                    }
                ) {
                    return sub
                }
            }
        }
        return null
    }

    private fun detectSequence(lower: String): String? {
        if (lower.length < 4) return null
        var best = ""
        var i = 0
        while (i < lower.length - 1) {
            val diff = lower[i + 1].code - lower[i].code
            if ((diff == 1 || diff == -1) &&
                ((lower[i].isLetter() && lower[i + 1].isLetter()) ||
                    (lower[i].isDigit() && lower[i + 1].isDigit()))
            ) {
                var end = i + 1
                while (end < lower.length - 1 &&
                    (lower[end + 1].code - lower[end].code) == diff &&
                    ((lower[end].isLetter() && lower[end + 1].isLetter()) ||
                        (lower[end].isDigit() && lower[end + 1].isDigit()))
                ) {
                    end++
                }
                val candidate = lower.substring(i, end + 1)
                if (candidate.length >= 4 && candidate.length > best.length) {
                    best = candidate
                }
                i = end
            } else {
                i++
            }
        }
        return best.takeIf { it.isNotEmpty() }
    }

    private fun findEmbeddedCommonWord(normalized: String): String? {
        if (normalized.length < 4) return null
        return PasswordDictionaries.COMMON_WORDS
            .filter { it.length >= 4 && normalized.contains(it) }
            .maxByOrNull { it.length }
    }

    private fun buildTips(
        stats: CharacterStats,
        findings: List<WeaknessFinding>,
        effectiveEntropy: Double,
        isCommon: Boolean,
        score: Int
    ): List<SecurityTip> {
        val tips = mutableListOf<SecurityTip>()

        if (isCommon) {
            tips += SecurityTip(
                title = "Replace this password completely",
                description = "This password appears in breach lists. Pick a brand-new passphrase or random password below.",
                impactLabel = "+65 pts",
                priority = 1
            )
        }

        if (stats.length < 14) {
            val needed = 14 - stats.length
            val estGain = (needed * 4).coerceIn(8, 34)
            tips += SecurityTip(
                title = "Extend length to at least 14 characters",
                description = "Adding $needed more character${if (needed == 1) "" else "s"} multiplies the search space exponentially.",
                impactLabel = "+$estGain pts",
                priority = 2
            )
        }

        if (!stats.hasUpper) {
            tips += SecurityTip(
                title = "Mix in uppercase letters",
                description = "Place capital letters mid-word rather than only at the very start.",
                impactLabel = "+10 pts",
                priority = 3
            )
        }

        if (!stats.hasSymbol) {
            tips += SecurityTip(
                title = "Insert unexpected symbols",
                description = "Use symbols like #, %, +, _ or ~ between syllables instead of just a trailing '!'.",
                impactLabel = "+12 pts",
                priority = 3
            )
        }

        if (!stats.hasDigit) {
            tips += SecurityTip(
                title = "Add non-sequential digits",
                description = "Avoid birth years or \"123\" — scatter 2+ random digits across the password.",
                impactLabel = "+8 pts",
                priority = 4
            )
        }

        if (!stats.hasLower && stats.length > 0) {
            tips += SecurityTip(
                title = "Include lowercase letters",
                description = "Combining both cases increases the character pool from 26 to 52 letters.",
                impactLabel = "+9 pts",
                priority = 4
            )
        }

        if (findings.any { it.title.startsWith("Keyboard") || it.title.startsWith("Sequential") }) {
            tips += SecurityTip(
                title = "Break keyboard & sequential runs",
                description = "Replace walks like \"qwerty\" or \"1234\" with unrelated words or random characters.",
                impactLabel = "+18 pts",
                priority = 2
            )
        }

        if (findings.any { it.title.startsWith("Contains common word") }) {
            tips += SecurityTip(
                title = "Avoid single dictionary words",
                description = "Chain 4 unrelated words together (e.g., \"Cedar-Orbit-79-Plume\") instead of tweaking one word.",
                impactLabel = "+24 pts",
                priority = 2
            )
        }

        if (score >= 82 && effectiveEntropy >= 75.0 && tips.isEmpty()) {
            tips += SecurityTip(
                title = "Keep it unique per account",
                description = "Store this in a trusted password manager and turn on 2FA / passkeys where supported.",
                impactLabel = "Best practice",
                priority = 5
            )
        }

        return tips.sortedBy { it.priority }.take(5)
    }
}
