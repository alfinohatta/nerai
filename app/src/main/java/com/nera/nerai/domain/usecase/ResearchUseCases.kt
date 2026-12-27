package com.nera.nerai.domain.usecase

import com.nera.nerai.data.model.*
import com.nera.nerai.data.repository.ResearchRepository

class GetResearchSessionsUseCase(private val repository: ResearchRepository = ResearchRepository()) {
    suspend operator fun invoke(): Result<List<ResearchSession>> = repository.getResearchSessions()
}

class CreateResearchSessionUseCase(private val repository: ResearchRepository = ResearchRepository()) {
    suspend operator fun invoke(
        title: String,
        question: String,
        category: String,
        region: String
    ): Result<ResearchSession> {
        if (title.isBlank() || question.isBlank()) {
            return Result.failure(IllegalArgumentException("Title and Research Question must not be blank"))
        }
        return repository.createResearchSession(title, question, category, region)
    }
}

class GetSessionDetailsUseCase(private val repository: ResearchRepository = ResearchRepository()) {
    suspend operator fun invoke(uuid: String): Result<ResearchSession> = repository.getResearchSessionDetails(uuid)
}

class StartAgentRunUseCase(private val repository: ResearchRepository = ResearchRepository()) {
    suspend operator fun invoke(sessionUuid: String): Result<AgentRun> = repository.startAgentRun(sessionUuid)
}

class GetAgentTasksUseCase(private val repository: ResearchRepository = ResearchRepository()) {
    suspend operator fun invoke(runUuid: String): Result<List<AgentTask>> = repository.getAgentTasks(runUuid)
}

class GetResearchFindingsUseCase(private val repository: ResearchRepository = ResearchRepository()) {
    suspend operator fun invoke(sessionUuid: String): Result<List<ResearchFinding>> = repository.getResearchFindings(sessionUuid)
}
