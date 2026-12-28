package com.example

import com.example.domain.AttackScenario
import com.example.domain.ComparisonWinner
import com.example.domain.PasswordAnalyzer
import com.example.domain.PasswordGenerator
import com.example.domain.StrengthTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordAnalyzerTest {

    @Test
    fun emptyPasswordReturnsEmptyTier() {
        val result = PasswordAnalyzer.analyze("")
        assertTrue(result.isEmpty)
        assertEquals(StrengthTier.EMPTY, result.tier)
        assertEquals(0, result.score)
    }

    @Test
    fun commonPasswordAndLeetspeakScoredCritical() {
        val exact = PasswordAnalyzer.analyze("password")
        val leet = PasswordAnalyzer.analyze("P@ssw0rd")
        assertTrue(exact.isCommonPassword)
        assertEquals(StrengthTier.CRITICAL, exact.tier)
        assertTrue(leet.isCommonPassword)
        assertTrue(leet.score < 20)
    }

    @Test
    fun keyboardWalkDetected() {
        val result = PasswordAnalyzer.analyze("qwerty99")
        assertTrue(result.findings.any { it.title.contains("Keyboard pattern") })
    }

    @Test
    fun strongRandomPasswordScoresHigh() {
        val strong = PasswordGenerator.generateRandom(
            length = 20,
            useUpper = true,
            useLower = true,
            useDigits = true,
            useSymbols = true,
            excludeAmbiguous = true
        )
        val result = PasswordAnalyzer.analyze(strong)
        assertEquals(StrengthTier.FORTIFIED, result.tier)
        assertTrue(result.score >= 85)
    }

    @Test
    fun onlineScenarioLongerThanClusterScenario() {
        val result = PasswordAnalyzer.analyze("Maple!River42#")
        val online = result.crackTimeFor(AttackScenario.ONLINE)
        val cluster = result.crackTimeFor(AttackScenario.CLUSTER)
        assertTrue(online.log10Seconds > cluster.log10Seconds)
    }

    @Test
    fun compareIdentifiesStrongerPassword() {
        val comparison = PasswordAnalyzer.compare("Summer2024!", "Cedar-Orbit~84#Plume", AttackScenario.FAST_GPU)
        assertEquals(ComparisonWinner.B, comparison.winner)
        assertTrue(comparison.scoreDelta > 20)
    }

    @Test
    fun strengthenExistingAlwaysProducesStrongerResult() {
        val weak = "password123"
        val weakAnalysis = PasswordAnalyzer.analyze(weak)
        val upgraded = PasswordGenerator.strengthenExisting(weak)
        val upgradedAnalysis = PasswordAnalyzer.analyze(upgraded)
        assertTrue(upgradedAnalysis.score > weakAnalysis.score + 50)
    }
}
