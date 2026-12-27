package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class FindingCategory(val label: String) {
    @SerializedName("technology") TECHNOLOGY("Technology"),
    @SerializedName("economics") ECONOMICS("Economics"),
    @SerializedName("environment") ENVIRONMENT("Environment"),
    @SerializedName("policy") POLICY("Policy & Regulation"),
    @SerializedName("safety") SAFETY("Safety & Licensing"),
    @SerializedName("infrastructure") INFRASTRUCTURE("Infrastructure"),
    @SerializedName("other") OTHER("General")
}

enum class EvidenceType(val label: String) {
    @SerializedName("established_evidence") ESTABLISHED_EVIDENCE("Established Evidence"),
    @SerializedName("institutional_projection") INSTITUTIONAL_PROJECTION("Institutional Projection"),
    @SerializedName("expert_opinion") EXPERT_OPINION("Expert Opinion"),
    @SerializedName("unresolved_question") UNRESOLVED_QUESTION("Unresolved Question")
}

data class ResearchFinding(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("session_id") val sessionId: Long? = null,
    @SerializedName("run_id") val runId: Long? = null,
    @SerializedName("source_id") val sourceId: Long? = null,
    @SerializedName("finding_title") val findingTitle: String,
    @SerializedName("finding_content") val findingContent: String,
    @SerializedName("finding_category") val findingCategory: FindingCategory = FindingCategory.OTHER,
    @SerializedName("evidence_type") val evidenceType: EvidenceType = EvidenceType.ESTABLISHED_EVIDENCE,
    @SerializedName("confidence_score") val confidenceScore: Double? = 0.90,
    @SerializedName("source_excerpt") val sourceExcerpt: String? = null,
    val source: ResearchSource? = null
)

enum class ClaimReviewStatus(val label: String) {
    NEEDS_REVIEW("Needs Review"),
    APPROVED("Approved"),
    NEEDS_REVISION("Needs Revision"),
    REJECTED("Rejected")
}

data class ClaimReview(
    val findingUuid: String,
    val status: ClaimReviewStatus = ClaimReviewStatus.NEEDS_REVIEW,
    val note: String = ""
)
