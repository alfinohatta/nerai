package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class ResearchCategory(val value: String, val label: String) {
    @SerializedName("nuclear_energy") NUCLEAR_ENERGY("nuclear_energy", "Nuclear Energy"),
    @SerializedName("small_modular_reactors") SMALL_MODULAR_REACTORS("small_modular_reactors", "Small Modular Reactors (SMR)"),
    @SerializedName("nuclear_policy") NUCLEAR_POLICY("nuclear_policy", "Nuclear Policy"),
    @SerializedName("energy_transition") ENERGY_TRANSITION("energy_transition", "Energy Transition"),
    @SerializedName("nuclear_safety") NUCLEAR_SAFETY("nuclear_safety", "Nuclear Safety"),
    @SerializedName("nuclear_fuel") NUCLEAR_FUEL("nuclear_fuel", "Nuclear Fuel Cycle"),
    @SerializedName("other") OTHER("other", "Other")
}

enum class SessionStatus(val value: String) {
    @SerializedName("draft") DRAFT("draft"),
    @SerializedName("queued") QUEUED("queued"),
    @SerializedName("researching") RESEARCHING("researching"),
    @SerializedName("completed") COMPLETED("completed"),
    @SerializedName("failed") FAILED("failed"),
    @SerializedName("cancelled") CANCELLED("cancelled")
}

data class ResearchConfig(
    val language: String = "en",
    @SerializedName("max_sources") val maxSources: Int = 10,
    @SerializedName("include_institutional_sources") val includeInstitutionalSources: Boolean = true,
    @SerializedName("include_scientific_papers") val includeScientificPapers: Boolean = true
)

data class CreateSessionRequest(
    val title: String,
    @SerializedName("research_question") val researchQuestion: String,
    @SerializedName("research_category") val researchCategory: String = "small_modular_reactors",
    @SerializedName("target_region") val targetRegion: String? = "Global",
    @SerializedName("research_config") val researchConfig: ResearchConfig = ResearchConfig()
)

data class ResearchSession(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("user_id") val userId: Long? = null,
    val title: String,
    @SerializedName("research_question") val researchQuestion: String,
    @SerializedName("research_category") val researchCategory: ResearchCategory = ResearchCategory.OTHER,
    @SerializedName("target_region") val targetRegion: String? = null,
    val status: SessionStatus = SessionStatus.DRAFT,
    @SerializedName("research_config") val researchConfig: ResearchConfig? = null,
    @SerializedName("started_at") val startedAt: String? = null,
    @SerializedName("completed_at") val completedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("report_uuid") val reportUuid: String? = null
)

enum class ChangeFeedKind(val label: String) {
    STATUS("Status update"),
    EVIDENCE("Evidence review"),
    SOURCE("Source update")
}

data class ResearchChangeFeedItem(
    val sessionUuid: String,
    val sessionTitle: String,
    val kind: ChangeFeedKind,
    val title: String,
    val detail: String,
    val timestamp: String? = null
)
