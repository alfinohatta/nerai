package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nera.nerai.data.model.*
import com.nera.nerai.data.repository.ResearchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ResearchListUiState {
    data object Loading : ResearchListUiState()
    data class Success(val sessions: List<ResearchSession>) : ResearchListUiState()
    data class Error(val message: String) : ResearchListUiState()
}

sealed class ResearchDetailUiState {
    data object Loading : ResearchDetailUiState()
    data class Success(
        val session: ResearchSession,
        val agentRun: AgentRun?,
        val tasks: List<AgentTask>,
        val findings: List<ResearchFinding>
    ) : ResearchDetailUiState()
    data class Error(val message: String) : ResearchDetailUiState()
}

class ResearchViewModel @JvmOverloads constructor(
    private val researchRepository: ResearchRepository = ResearchRepository()
) : ViewModel() {

    private val _listState = MutableStateFlow<ResearchListUiState>(ResearchListUiState.Loading)
    val listState: StateFlow<ResearchListUiState> = _listState.asStateFlow()

    private val _detailState = MutableStateFlow<ResearchDetailUiState>(ResearchDetailUiState.Loading)
    val detailState: StateFlow<ResearchDetailUiState> = _detailState.asStateFlow()

    private val _isCreating = MutableStateFlow(false)
    val isCreating: StateFlow<Boolean> = _isCreating.asStateFlow()

    private val _changeFeed = MutableStateFlow<List<ResearchChangeFeedItem>>(emptyList())
    val changeFeed: StateFlow<List<ResearchChangeFeedItem>> = _changeFeed.asStateFlow()

    private val _claimReviews = MutableStateFlow<Map<String, ClaimReview>>(emptyMap())
    val claimReviews: StateFlow<Map<String, ClaimReview>> = _claimReviews.asStateFlow()

    init {
        loadSessions()
    }

    fun loadSessions() {
        viewModelScope.launch {
            _listState.value = ResearchListUiState.Loading
            val result = researchRepository.getResearchSessions()
            result.onSuccess { sessions ->
                _listState.value = ResearchListUiState.Success(sessions)
                val backendFeed = researchRepository.getResearchChangeFeed().getOrNull().orEmpty()
                _changeFeed.value = if (backendFeed.isNotEmpty()) {
                    backendFeed
                } else {
                    sessions.mapNotNull { session ->
                        when (session.status) {
                            SessionStatus.RESEARCHING -> ResearchChangeFeedItem(
                                sessionUuid = session.uuid,
                                sessionTitle = session.title,
                                kind = ChangeFeedKind.STATUS,
                                title = "Research is in progress",
                                detail = "Agent activity for ${session.targetRegion ?: "the target region"} may produce new findings.",
                                timestamp = session.updatedAt ?: session.createdAt
                            )
                            SessionStatus.FAILED -> ResearchChangeFeedItem(
                                sessionUuid = session.uuid,
                                sessionTitle = session.title,
                                kind = ChangeFeedKind.STATUS,
                                title = "Research run needs attention",
                                detail = "Review the session and retry the agent when the issue is resolved.",
                                timestamp = session.updatedAt ?: session.createdAt
                            )
                            SessionStatus.COMPLETED -> ResearchChangeFeedItem(
                                sessionUuid = session.uuid,
                                sessionTitle = session.title,
                                kind = ChangeFeedKind.EVIDENCE,
                                title = "Evidence review available",
                                detail = "Check findings, source credibility, freshness, and unresolved claims.",
                                timestamp = session.updatedAt ?: session.completedAt ?: session.createdAt
                            )
                            else -> null
                        }
                    }
                }
            }.onFailure { err ->
                _listState.value = ResearchListUiState.Error(err.message ?: "Failed to load sessions")
            }
        }
    }

    fun createSession(
        title: String,
        question: String,
        category: String,
        targetRegion: String,
        researchConfig: ResearchConfig = ResearchConfig(),
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _isCreating.value = true
            val result = researchRepository.createResearchSession(
                title,
                question,
                category,
                targetRegion,
                researchConfig
            )
            _isCreating.value = false
            result.onSuccess { session ->
                loadSessions()
                onSuccess(session.uuid)
            }
        }
    }

    fun loadSessionDetails(uuid: String) {
        viewModelScope.launch {
            _detailState.value = ResearchDetailUiState.Loading
            val sessionRes = researchRepository.getResearchSessionDetails(uuid)
            sessionRes.onSuccess { session ->
                val findingsRes = researchRepository.getResearchFindings(session.uuid)
                val findings = findingsRes.getOrDefault(emptyList())

                _detailState.value = ResearchDetailUiState.Success(
                    session = session,
                    agentRun = null,
                    tasks = emptyList(),
                    findings = findings
                )
            }.onFailure { err ->
                _detailState.value = ResearchDetailUiState.Error(err.message ?: "Failed to load session details")
            }
        }
    }

    fun triggerAgentRun(sessionUuid: String) {
        viewModelScope.launch {
            val sessionRes = researchRepository.getResearchSessionDetails(sessionUuid)
            val runRes = researchRepository.startAgentRun(sessionUuid)
            val agentRun = runRes.getOrNull()
            val tasksRes = researchRepository.getAgentTasks(agentRun?.uuid ?: "")
            val findingsRes = researchRepository.getResearchFindings(sessionUuid)

            val session = sessionRes.getOrNull()
            if (session != null) {
                _detailState.value = ResearchDetailUiState.Success(
                    session = session,
                    agentRun = agentRun,
                    tasks = tasksRes.getOrDefault(emptyList()),
                    findings = findingsRes.getOrDefault(emptyList())
                )
            }
        }
    }

    fun saveClaimReview(findingUuid: String, status: ClaimReviewStatus, note: String) {
        val updated = _claimReviews.value.toMutableMap()
        val review = ClaimReview(
            findingUuid = findingUuid,
            status = status,
            note = note.trim()
        )
        updated[findingUuid] = review
        _claimReviews.value = updated
    }
}
