package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nera.nerai.data.model.ReportReference
import com.nera.nerai.data.model.ResearchReport
import com.nera.nerai.data.model.UserFeedback
import com.nera.nerai.data.repository.ReportRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ReportUiState {
    data object Loading : ReportUiState()
    data class Success(
        val report: ResearchReport,
        val references: List<ReportReference>,
        val feedbackSubmitted: Boolean = false,
        val isCached: Boolean = false,
        val cachedAtEpochMs: Long? = null,
        val syncStatus: String = "synchronized",
        val syncDetail: String? = null
    ) : ReportUiState()
    data class Error(val message: String) : ReportUiState()
}

class ReportViewModel @JvmOverloads constructor(
    private val reportRepository: ReportRepository = ReportRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ReportUiState>(ReportUiState.Loading)
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun loadReport(reportUuid: String) {
        viewModelScope.launch {
            _uiState.value = ReportUiState.Loading
            val reportRes = reportRepository.getReport(reportUuid)
            reportRes.onSuccess { report ->
                val refsRes = reportRepository.getReportReferences(reportUuid)
                val references = refsRes.getOrDefault(report.references ?: emptyList())
                _uiState.value = ReportUiState.Success(
                    report = report,
                    references = references,
                    syncStatus = "synchronized"
                )
            }.onFailure { err ->
                _uiState.value = ReportUiState.Error(err.message ?: "Failed to load report")
            }
        }
    }

    fun saveOffline(reportUuid: String) {
        // Local in-memory offline persistence handler
    }

    fun submitFeedback(reportUuid: String, rating: Int, text: String, category: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is ReportUiState.Success) {
                val res = reportRepository.submitFeedback(reportUuid, rating, text, category)
                res.onSuccess {
                    _uiState.value = currentState.copy(feedbackSubmitted = true)
                }
            }
        }
    }
}
