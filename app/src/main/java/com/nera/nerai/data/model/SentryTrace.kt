package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class SentryTraceStatus {
    @SerializedName("success") SUCCESS,
    @SerializedName("error") ERROR,
    @SerializedName("unknown") UNKNOWN
}

data class SentryTrace(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("run_id") val runId: Long,
    @SerializedName("task_id") val taskId: Long? = null,
    @SerializedName("sentry_trace_id") val sentryTraceId: String,
    @SerializedName("sentry_span_id") val sentrySpanId: String? = null,
    @SerializedName("sentry_parent_span_id") val sentryParentSpanId: String? = null,
    @SerializedName("operation_name") val operationName: String? = "nera.research.run",
    val status: SentryTraceStatus = SentryTraceStatus.SUCCESS,
    @SerializedName("duration_ms") val durationMs: Long? = null,
    @SerializedName("trace_metadata") val traceMetadata: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class PerformanceEvaluation(
    val beforeOptimizationLatencyMs: Long = 24500,
    val afterOptimizationLatencyMs: Long = 18500,
    val beforeTokensUsed: Int = 18200,
    val afterTokensUsed: Int = 12700,
    val beforeToolFailures: Int = 3,
    val afterToolFailures: Int = 0,
    val beforeRepeatedCalls: Int = 4,
    val afterRepeatedCalls: Int = 0
)
