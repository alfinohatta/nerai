package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReplaySyncEvent(
    val timestampOffset: String,
    val userAction: String,
    val correspondingSentrySpan: String,
    val tokenCompressionRatio: String,
    val status: String
)

data class SessionReplayMetrics(
    val sessionId: String = "rep_809d73f30284435b",
    val linkedTraceId: String = "0123456789abcdef0123456789abcdef",
    val compressionRatioPercentage: Float = 83.3f,
    val totalRawTokens: Int = 15000,
    val compressedPromptTokens: Int = 2500,
    val events: List<ReplaySyncEvent> = listOf(
        ReplaySyncEvent("00:01.2", "User tapped 'Launch Research'", "nera.research.run (Transaction)", "100%", "SUCCESS"),
        ReplaySyncEvent("00:03.0", "Agent initialized planning", "ai.agent.task.planning", "1,200 tokens", "SUCCESS"),
        ReplaySyncEvent("00:04.8", "Tool invoked web search", "ai.tool.web_search", "1,800 tokens", "SUCCESS"),
        ReplaySyncEvent("00:09.1", "Context compressed (83% reduction)", "ai.tool.synthesis", "3,500 tokens", "SUCCESS"),
        ReplaySyncEvent("00:15.2", "Report delivered & rendered", "ai.agent.task.report_generation", "6,200 tokens", "SUCCESS")
    )
)

class ReplayAnalyticsViewModel : ViewModel() {

    private val _metrics = MutableStateFlow(SessionReplayMetrics())
    val metrics: StateFlow<SessionReplayMetrics> = _metrics.asStateFlow()
}
