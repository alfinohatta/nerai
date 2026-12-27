package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class RunStatus {
    @SerializedName("pending") PENDING,
    @SerializedName("running") RUNNING,
    @SerializedName("completed") COMPLETED,
    @SerializedName("failed") FAILED,
    @SerializedName("cancelled") CANCELLED
}

data class AgentRun(
    val id: Long? = null,
    val uuid: String,
    @SerializedName("session_id") val sessionId: Long? = null,
    @SerializedName("agent_name") val agentName: String = "NERA Research Agent",
    @SerializedName("model_provider") val modelProvider: String? = "OpenAI",
    @SerializedName("model_name") val modelName: String? = "gpt-6",
    val status: RunStatus = RunStatus.PENDING,
    @SerializedName("input_tokens") val inputTokens: Int = 0,
    @SerializedName("output_tokens") val outputTokens: Int = 0,
    @SerializedName("total_tokens") val totalTokens: Int = 0,
    @SerializedName("estimated_cost_usd") val estimatedCostUsd: Double = 0.0,
    @SerializedName("latency_ms") val latencyMs: Long? = null,
    @SerializedName("error_message") val errorMessage: String? = null,
    @SerializedName("started_at") val startedAt: String? = null,
    @SerializedName("completed_at") val completedAt: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)
