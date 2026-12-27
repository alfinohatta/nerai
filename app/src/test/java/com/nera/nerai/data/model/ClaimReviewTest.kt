package com.nera.nerai.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ClaimReviewTest {
    @Test
    fun reviewStoresFindingDecisionAndNote() {
        val review = ClaimReview(
            findingUuid = "finding-1",
            status = ClaimReviewStatus.NEEDS_REVISION,
            note = "Add a primary source"
        )

        assertEquals("finding-1", review.findingUuid)
        assertEquals(ClaimReviewStatus.NEEDS_REVISION, review.status)
        assertEquals("Add a primary source", review.note)
    }
}
