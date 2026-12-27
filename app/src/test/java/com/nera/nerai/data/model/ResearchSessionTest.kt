package com.nera.nerai.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResearchSessionTest {
    @Test
    fun sameCategoryAndRegionProduceAlignedComparison() {
        val sessions = listOf(
            ResearchSession(
                uuid = "session-1",
                title = "Indonesia SMR",
                researchQuestion = "Question one",
                researchCategory = ResearchCategory.SMALL_MODULAR_REACTORS,
                targetRegion = "Indonesia",
                status = SessionStatus.COMPLETED
            ),
            ResearchSession(
                uuid = "session-2",
                title = "Indonesia Policy",
                researchQuestion = "Question two",
                researchCategory = ResearchCategory.SMALL_MODULAR_REACTORS,
                targetRegion = "Indonesia",
                status = SessionStatus.COMPLETED
            )
        )

        assertEquals(1, sessions.map { it.researchCategory }.distinct().size)
        assertEquals(1, sessions.mapNotNull { it.targetRegion }.distinct().size)
        assertTrue(sessions.all { it.status == SessionStatus.COMPLETED })
    }

    @Test
    fun researchConfigPreservesSourcePreferences() {
        val config = ResearchConfig(
            language = "en",
            maxSources = 20,
            includeInstitutionalSources = true,
            includeScientificPapers = false
        )

        assertEquals(20, config.maxSources)
        assertTrue(config.includeInstitutionalSources)
        assertEquals(false, config.includeScientificPapers)
    }
}
