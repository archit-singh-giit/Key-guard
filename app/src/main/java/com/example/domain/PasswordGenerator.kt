package com.example.domain

import java.security.SecureRandom

object PasswordGenerator {

    private val random = SecureRandom()

    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()-_=+[]{}~?"

    private const val AMBIGUOUS = "0O1lI"
    private val CLEAN_SYMBOLS = listOf("#", "~", "+", "=", "%", "&", "*", "?", "_", "-")

    /**
     * Generates 3 distinct, stronger suggestions derived from or upgrading the user's current password.
     */
    fun suggestUpgrades(basePassword: String): List<PasswordSuggestion> {
        val enhanced = strengthenExisting(basePassword)
        val passphrase = generatePassphrase(
            wordCount = 4,
            separator = "-",
            capitalize = true,
            includeNumber = true,
            includeSymbol = true
        )
        val fortress = generateRandom(
            length = 18,
            useUpper = true,
            useLower = true,
            useDigits = true,
            useSymbols = true,
            excludeAmbiguous = true
        )

        return listOf(
            PasswordSuggestion(
                password = enhanced,
                style = SuggestionStyle.ENHANCED,
                note = if (basePassword.isBlank()) {
                    "Balanced blend with memorable syllable rhythm and strong entropy."
                } else {
                    "Upgrades your base input with mid-word casing, fresh entropy, and safer structure."
                },
                analysis = PasswordAnalyzer.analyze(enhanced)
            ),
            PasswordSuggestion(
                password = passphrase,
                style = SuggestionStyle.PASSPHRASE,
                note = "Four unrelated words joined with a symbol and digits — easy to remember and type.",
                analysis = PasswordAnalyzer.analyze(passphrase)
            ),
            PasswordSuggestion(
                password = fortress,
                style = SuggestionStyle.MAXIMUM,
                note = "Cryptographically random 18-character vault password with ambiguous glyphs removed.",
                analysis = PasswordAnalyzer.analyze(fortress)
            )
        )
    }

    /**
     * Transforms a weak/existing password into a substantially stronger password
     * while preserving a recognizable cue so the user can remember the pattern.
     */
    fun strengthenExisting(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) {
            return generatePassphrase(4, "-", capitalize = true, includeNumber = true, includeSymbol = true)
        }

        // Extract up to 5 clean alpha chars as a subtle anchor, strip trailing digits/years
        val lettersOnly = trimmed.filter { it.isLetter() }
        val baseSeed = if (lettersOnly.length >= 3) {
            lettersOnly.take(4).lowercase()
        } else {
            PasswordDictionaries.PASSPHRASE_WORDS[random.nextInt(PasswordDictionaries.PASSPHRASE_WORDS.size)].take(4)
        }

        // Capitalize a non-first letter to defeat predictable first-letter capitalization
        val capIndex = if (baseSeed.length > 1) 1 + random.nextInt(baseSeed.length - 1) else 0
        val seedMutated = buildString {
            baseSeed.forEachIndexed { idx, ch ->
                append(if (idx == capIndex) ch.uppercaseChar() else ch)
            }
        }

        val bonusWord = PasswordDictionaries.PASSPHRASE_WORDS[
            random.nextInt(PasswordDictionaries.PASSPHRASE_WORDS.size)
        ].replaceFirstChar { it.uppercaseChar() }

        val sep1 = CLEAN_SYMBOLS[random.nextInt(CLEAN_SYMBOLS.size)]
        val sep2 = CLEAN_SYMBOLS[random.nextInt(CLEAN_SYMBOLS.size)]
        val tailChars = buildString {
            append(randomChar("ABCDEFGHJKLMNPQRSTUVWXYZ"))
            append(randomChar("23456789"))
            append(randomChar("abcdefghijkmnopqrstuvwxyz"))
            append(randomChar("23456789"))
        }

        val candidate = "$seedMutated$sep1$bonusWord$sep2$tailChars"
        return if (PasswordAnalyzer.analyze(candidate).score < 84) {
            "$candidate${randomChar(CLEAN_SYMBOLS.joinToString(""))}${randomChar("23456789")}"
        } else {
            candidate
        }
    }

    fun generateRandom(
        length: Int,
        useUpper: Boolean,
        useLower: Boolean,
        useDigits: Boolean,
        useSymbols: Boolean,
        excludeAmbiguous: Boolean
    ): String {
        val safeLength = length.coerceIn(6, 40)
        val pools = mutableListOf<String>()
        if (useLower) pools += filterAmbiguous(LOWER, excludeAmbiguous)
        if (useUpper) pools += filterAmbiguous(UPPER, excludeAmbiguous)
        if (useDigits) pools += filterAmbiguous(DIGITS, excludeAmbiguous)
        if (useSymbols) pools += filterAmbiguous(SYMBOLS, excludeAmbiguous)

        if (pools.isEmpty()) {
            pools += filterAmbiguous(LOWER, excludeAmbiguous)
        }

        val allChars = pools.joinToString("")
        val chars = mutableListOf<Char>()

        // Guarantee at least one character from each enabled class
        pools.take(safeLength).forEach { pool ->
            chars += randomChar(pool)
        }

        while (chars.size < safeLength) {
            chars += randomChar(allChars)
        }

        // Fisher-Yates shuffle via SecureRandom
        for (i in chars.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }

        return chars.joinToString("")
    }

    fun generatePassphrase(
        wordCount: Int,
        separator: String,
        capitalize: Boolean,
        includeNumber: Boolean,
        includeSymbol: Boolean
    ): String {
        val count = wordCount.coerceIn(3, 7)
        val words = mutableListOf<String>()
        val dict = PasswordDictionaries.PASSPHRASE_WORDS

        while (words.size < count) {
            val pick = dict[random.nextInt(dict.size)]
            if (pick !in words) {
                words += if (capitalize) pick.replaceFirstChar { it.uppercaseChar() } else pick
            }
        }

        val joined = words.joinToString(separator)
        val suffix = buildString {
            if (includeNumber) {
                append(separator)
                append(10 + random.nextInt(90))
            }
            if (includeSymbol) {
                append(CLEAN_SYMBOLS[random.nextInt(CLEAN_SYMBOLS.size)])
            }
        }
        return joined + suffix
    }

    private fun filterAmbiguous(pool: String, exclude: Boolean): String {
        if (!exclude) return pool
        return pool.filterNot { it in AMBIGUOUS }.ifEmpty { pool }
    }

    private fun randomChar(pool: String): Char = pool[random.nextInt(pool.length)]
}
