package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TokenHeatmapEntry(
    val toolName: String,
    val promptTokens: Int,
    val completionTokens: Int,
    val totalTokens: Int,
    val estimatedCostUsd: Double,
    val heatIntensity: String // Low, Moderate, High, Peak
)

class TokenHeatmapViewModel : ViewModel() {

    private val _entries = MutableStateFlow(
        listOf(
            TokenHeatmapEntry(
                toolName = "Research Planning (ai.agent.task.planning)",
                promptTokens = 800,
                completionTokens = 400,
                totalTokens = 1200,
                estimatedCostUsd = 0.0024,
                heatIntensity = "Low"
            ),
            TokenHeatmapEntry(
                toolName = "Institutional Web Search (ai.tool.web_search)",
                promptTokens = 1200,
                completionTokens = 600,
                totalTokens = 1800,
                estimatedCostUsd = 0.0036,
                heatIntensity = "Low"
            ),
            TokenHeatmapEntry(
                toolName = "Document Retrieval & Parse (ai.tool.document_retrieval)",
                promptTokens = 2500,
                completionTokens = 800,
                totalTokens = 3300,
                estimatedCostUsd = 0.0066,
                heatIntensity = "Moderate"
            ),
            TokenHeatmapEntry(
                toolName = "Evidence Synthesis (ai.tool.synthesis)",
                promptTokens = 3200,
                completionTokens = 1500,
                totalTokens = 4700,
                estimatedCostUsd = 0.0094,
                heatIntensity = "High"
            ),
            TokenHeatmapEntry(
                toolName = "Final Markdown Report (ai.agent.task.report_generation)",
                promptTokens = 5100,
                completionTokens = 2800,
                totalTokens = 7900,
                estimatedCostUsd = 0.0158,
                heatIntensity = "Peak"
            )
        )
    )
    val entries: StateFlow<List<TokenHeatmapEntry>> = _entries.asStateFlow()
}
