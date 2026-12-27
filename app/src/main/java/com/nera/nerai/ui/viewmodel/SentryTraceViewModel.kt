package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nera.nerai.data.model.PerformanceEvaluation
import com.nera.nerai.data.model.SentryTrace
import com.nera.nerai.domain.usecase.EvaluateAgentPerformanceUseCase
import com.nera.nerai.domain.usecase.GetSentryTracesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SentryTraceUiState {
    data object Loading : SentryTraceUiState()
    data class Success(
        val traces: List<SentryTrace>,
        val evaluation: PerformanceEvaluation
    ) : SentryTraceUiState()
    data class Error(val message: String) : SentryTraceUiState()
}

class SentryTraceViewModel(
    private val getSentryTracesUseCase: GetSentryTracesUseCase = GetSentryTracesUseCase(),
    private val evaluateAgentPerformanceUseCase: EvaluateAgentPerformanceUseCase = EvaluateAgentPerformanceUseCase()
) : ViewModel() {

    private val _uiState = MutableStateFlow<SentryTraceUiState>(SentryTraceUiState.Loading)
    val uiState: StateFlow<SentryTraceUiState> = _uiState.asStateFlow()

    init {
        loadTraces()
    }

    fun loadTraces() {
        viewModelScope.launch {
            _uiState.value = SentryTraceUiState.Loading
            val tracesRes = getSentryTracesUseCase()
            val evalRes = evaluateAgentPerformanceUseCase()

            if (tracesRes.isSuccess && evalRes.isSuccess) {
                _uiState.value = SentryTraceUiState.Success(
                    traces = tracesRes.getOrDefault(emptyList()),
                    evaluation = evalRes.getOrDefault(PerformanceEvaluation())
                )
            } else {
                _uiState.value = SentryTraceUiState.Error("Failed to load Sentry agent traces")
            }
        }
    }
}

data class SchemaEntity(
    val tableName: String,
    val primaryKey: String,
    val foreignKeys: List<String>,
    val relationships: String,
    val liveRecordCount: Int
)

class EntityExplorerViewModel : ViewModel() {

    private val _entities = MutableStateFlow(
        listOf(
            SchemaEntity("USERS", "id / uuid", listOf("None"), "creates RESEARCH_SESSIONS, submits USER_FEEDBACK", 1),
            SchemaEntity("RESEARCH_SESSIONS", "id / uuid", listOf("user_id -> USERS(id)"), "executes AGENT_RUNS, produces RESEARCH_FINDINGS, generates RESEARCH_REPORTS", 3),
            SchemaEntity("AGENT_RUNS", "id / uuid", listOf("session_id -> RESEARCH_SESSIONS(id)"), "contains AGENT_TASKS, extracts RESEARCH_FINDINGS, generates SENTRY_TRACES", 3),
            SchemaEntity("AGENT_TASKS", "id / uuid", listOf("run_id -> AGENT_RUNS(id)"), "records SENTRY_TRACES", 4),
            SchemaEntity("SENTRY_TRACES", "id / uuid", listOf("run_id -> AGENT_RUNS(id)", "task_id -> AGENT_TASKS(id)"), "Observability telemetry for runs & tasks", 3),
            SchemaEntity("RESEARCH_SOURCES", "id / uuid", listOf("None"), "supports RESEARCH_FINDINGS, cited_in REPORT_REFERENCES", 3),
            SchemaEntity("RESEARCH_FINDINGS", "id / uuid", listOf("session_id -> RESEARCH_SESSIONS(id)", "source_id -> RESEARCH_SOURCES(id)"), "Extracted evidence items", 3),
            SchemaEntity("RESEARCH_REPORTS", "id / uuid", listOf("session_id -> RESEARCH_SESSIONS(id)", "run_id -> AGENT_RUNS(id)"), "contains REPORT_REFERENCES, receives USER_FEEDBACK", 1),
            SchemaEntity("REPORT_REFERENCES", "id", listOf("report_id -> RESEARCH_REPORTS(id)", "source_id -> RESEARCH_SOURCES(id)"), "Many-to-Many citation references", 3),
            SchemaEntity("USER_FEEDBACK", "id / uuid", listOf("user_id -> USERS(id)", "report_id -> RESEARCH_REPORTS(id)"), "Rating & text feedback for reports", 1)
        )
    )
    val entities: StateFlow<List<SchemaEntity>> = _entities.asStateFlow()
}
