package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class ReportFormat {
    @SerializedName("markdown") MARKDOWN,
    @SerializedName("html") HTML,
    @SerializedName("json") JSON,
    @SerializedName("plain_text") PLAIN_TEXT
}

enum class ReportStatus {
    @SerializedName("draft") DRAFT,
    @SerializedName("published") PUBLISHED,
    @SerializedName("archived") ARCHIVED
}

data class ReportReference(
    val id: Long? = null,
    @SerializedName("report_id") val reportId: Long? = null,
    @SerializedName("source_id") val sourceId: Long? = null,
    @SerializedName("citation_number") val citationNumber: Int,
    @SerializedName("citation_label") val citationLabel: String? = null,
    @SerializedName("page_reference") val pageReference: String? = null,
    val source: ResearchSource? = null
)

data class ResearchReport(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("session_id") val sessionId: Long? = null,
    @SerializedName("run_id") val runId: Long? = null,
    val title: String,
    @SerializedName("executive_summary") val executiveSummary: String? = null,
    @SerializedName("report_content") val reportContent: String,
    @SerializedName("report_format") val reportFormat: ReportFormat = ReportFormat.MARKDOWN,
    val status: ReportStatus = ReportStatus.PUBLISHED,
    @SerializedName("total_sources") val totalSources: Int = 0,
    @SerializedName("total_findings") val totalFindings: Int = 0,
    @SerializedName("quality_score") val qualityScore: Double? = 85.0,
    @SerializedName("file_url") val fileUrl: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    val references: List<ReportReference>? = null
)
