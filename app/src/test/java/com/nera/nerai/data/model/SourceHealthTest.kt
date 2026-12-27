package com.nera.nerai.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset

class SourceHealthTest {
    @Test
    fun highCredibilityRecentScientificSourceScoresStrong() {
        val source = ResearchSource(
            uuid = "source-1",
            title = "Test source",
            publisher = "Test publisher",
            sourceType = SourceType.SCIENTIFIC_PAPER,
            url = "https://example.com",
            publicationDate = "2026-12-01",
            doi = "10.1234/test",
            credibilityLevel = CredibilityLevel.HIGH
        )
        val today = java.time.LocalDate.parse("2026-12-11")
            .atStartOfDay()
            .toInstant(ZoneOffset.UTC)
            .toEpochMilli()

        val health = source.calculateHealth(today)

        assertEquals("Strong", health.level)
        assertTrue(health.score >= 85)
        assertTrue(health.reasons.contains("DOI available"))
    }

    @Test
    fun oldUnverifiedSourceScoresLow() {
        val source = ResearchSource(
            uuid = "source-2",
            title = "Old source",
            sourceType = SourceType.OTHER,
            url = "https://example.com",
            publicationDate = "2010-01-01",
            credibilityLevel = CredibilityLevel.UNVERIFIED
        )

        val health = source.calculateHealth()

        assertTrue(health.score < 40)
        assertTrue(health.reasons.contains("Published more than 3 years ago"))
    }
}
