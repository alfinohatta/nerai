package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class TaskType(val label: String) {
    @SerializedName("planning") PLANNING("Research Planning"),
    @SerializedName("web_search") WEB_SEARCH("Web Search & Discovery"),
    @SerializedName("document_retrieval") DOCUMENT_RETRIEVAL("Document Retrieval"),
    @SerializedName("source_analysis") SOURCE_ANALYSIS("Source Analysis"),
    @SerializedName("fact_checking") FACT_CHECKING("Fact Checking"),
    @SerializedName("synthesis") SYNTHESIS("Research Synthesis"),
    @SerializedName("report_generation") REPORT_GENERATION("Report Generation"),
    @SerializedName("other") OTHER("Other Task")
}

enum class TaskStatus {
    @SerializedName("pending") PENDING,
    @SerializedName("running") RUNNING,
    @SerializedName("completed") COMPLETED,
    @SerializedName("failed") FAILED,
    @SerializedName("skipped") SKIPPED
}

data class AgentTask(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("run_id") val runId: Long? = null,
    @SerializedName("task_name") val taskName: String,
    @SerializedName("task_description") val taskDescription: String? = null,
    @SerializedName("task_type") val taskType: TaskType = TaskType.OTHER,
    val status: TaskStatus = TaskStatus.PENDING,
    @SerializedName("sequence_number") val sequenceNumber: Int = 1,
    @SerializedName("tokens_used") val tokensUsed: Int = 0,
    @SerializedName("latency_ms") val latencyMs: Long? = null,
    @SerializedName("error_message") val errorMessage: String? = null,
    @SerializedName("started_at") val startedAt: String? = null,
    @SerializedName("completed_at") val completedAt: String? = null
)
