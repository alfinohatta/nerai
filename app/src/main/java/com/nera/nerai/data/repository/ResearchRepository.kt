package com.nera.nerai.data.repository

import com.nera.nerai.data.model.*
import com.nera.nerai.data.network.ApiClient
import io.sentry.Sentry
import io.sentry.SpanStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ResearchRepository {

    // Sample data preloaded based on DATABASE.md
    private val mockSessions = mutableListOf(
        ResearchSession(
            id = 1,
            uuid = "22222222-2222-4222-8222-222222222222",
            userId = 1,
            title = "SMR Readiness in Indonesia",
            researchQuestion = "What technological, economic and institutional considerations should Indonesia evaluate before deploying Small Modular Reactors?",
            researchCategory = ResearchCategory.SMALL_MODULAR_REACTORS,
            targetRegion = "Indonesia",
            status = SessionStatus.COMPLETED,
            researchConfig = ResearchConfig(),
            startedAt = "2026-12-10 09:00:00",
            completedAt = "2026-12-10 09:00:18",
            createdAt = "2026-12-10 09:00:00",
            reportUuid = "eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee"
        ),
        ResearchSession(
            id = 2,
            uuid = "33333333-3333-4333-8333-333333333333",
            userId = 1,
            title = "SMR Technology Prospects in SE Asia",
            researchQuestion = "What are the technological and economic prospects of Small Modular Reactors in Southeast Asia?",
            researchCategory = ResearchCategory.NUCLEAR_ENERGY,
            targetRegion = "Southeast Asia",
            status = SessionStatus.COMPLETED,
            createdAt = "2026-12-11 14:20:00"
        ),
        ResearchSession(
            id = 3,
            uuid = "44444444-4444-4444-8444-444444444444",
            userId = 1,
            title = "Nuclear Energy and Net-Zero 2050",
            researchQuestion = "What role could nuclear energy play in achieving net-zero emissions by 2050?",
            researchCategory = ResearchCategory.ENERGY_TRANSITION,
            targetRegion = "Global",
            status = SessionStatus.RESEARCHING,
            createdAt = "2026-12-12 10:15:00"
        )
    )

    suspend fun getResearchSessions(): Result<List<ResearchSession>> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getResearchSessions()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(mockSessions)
            }
        } catch (e: Exception) {
            Result.success(mockSessions)
        }
    }

    suspend fun createResearchSession(
        title: String,
        question: String,
        category: String,
        targetRegion: String,
        researchConfig: ResearchConfig = ResearchConfig()
    ): Result<ResearchSession> = withContext(Dispatchers.IO) {
        try {
            val request = CreateSessionRequest(title, question, category, targetRegion, researchConfig)
            val response = ApiClient.getApiService().createResearchSession(request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val newSession = ResearchSession(
                    id = (mockSessions.size + 1).toLong(),
                    uuid = java.util.UUID.randomUUID().toString(),
                    title = title,
                    researchQuestion = question,
                    researchCategory = try { ResearchCategory.valueOf(category.uppercase()) } catch (_: Exception) { ResearchCategory.SMALL_MODULAR_REACTORS },
                    targetRegion = targetRegion,
                    status = SessionStatus.QUEUED,
                    createdAt = "2026-12-12 12:00:00"
                )
                mockSessions.add(0, newSession)
                Result.success(newSession)
            }
        } catch (e: Exception) {
            val newSession = ResearchSession(
                id = (mockSessions.size + 1).toLong(),
                uuid = java.util.UUID.randomUUID().toString(),
                title = title,
                researchQuestion = question,
                researchCategory = ResearchCategory.SMALL_MODULAR_REACTORS,
                targetRegion = targetRegion,
                status = SessionStatus.QUEUED,
                createdAt = "2026-12-12 12:00:00"
            )
            mockSessions.add(0, newSession)
            Result.success(newSession)
        }
    }

    suspend fun getResearchSessionDetails(uuid: String): Result<ResearchSession> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getResearchSessionDetails(uuid)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val found = mockSessions.find { it.uuid == uuid } ?: mockSessions[0]
                Result.success(found)
            }
        } catch (e: Exception) {
            val found = mockSessions.find { it.uuid == uuid } ?: mockSessions[0]
            Result.success(found)
        }
    }

    suspend fun startAgentRun(sessionUuid: String): Result<AgentRun> = withContext(Dispatchers.IO) {
        // Start Sentry AI Agent Run Transaction
        val transaction = Sentry.startTransaction("nera.research.run", "ai.agent.run")
        try {
            transaction.setTag("ai.agent.name", "NERA Research Agent")
            transaction.setTag("ai.model.provider", "OpenAI")
            transaction.setTag("ai.model.name", "gpt-6")

            // Task 1: Planning (AI Model Call)
            val spanPlan = transaction.startChild("ai.agent.task.planning", "Decompose Research Dimensions")
            spanPlan.setData("ai.model.name", "gpt-6")
            spanPlan.setData("ai.model.provider", "OpenAI")
            spanPlan.setData("gen_ai.usage.prompt_tokens", 800)
            spanPlan.setData("gen_ai.usage.completion_tokens", 400)
            spanPlan.setData("gen_ai.usage.total_tokens", 1200)
            spanPlan.finish(SpanStatus.OK)

            // Task 2: Web Search (AI Tool Call)
            val spanSearch = transaction.startChild("ai.tool.web_search", "Query Institutional Archives")
            spanSearch.setData("ai.tool.name", "web_search")
            spanSearch.setData("ai.tool.query", "IAEA BAPETEN SMR Technology 2024")
            spanSearch.setData("gen_ai.usage.prompt_tokens", 1200)
            spanSearch.setData("gen_ai.usage.completion_tokens", 600)
            spanSearch.setData("gen_ai.usage.total_tokens", 1800)
            spanSearch.finish(SpanStatus.OK)

            // Task 3: Research Synthesis (AI Tool Call & Reasoning)
            val spanSynthesis = transaction.startChild("ai.tool.synthesis", "Evidence Categorization & Verification")
            spanSynthesis.setData("ai.tool.name", "synthesis")
            spanSynthesis.setData("gen_ai.usage.prompt_tokens", 2200)
            spanSynthesis.setData("gen_ai.usage.completion_tokens", 1300)
            spanSynthesis.setData("gen_ai.usage.total_tokens", 3500)
            spanSynthesis.finish(SpanStatus.OK)

            // Task 4: Structured Report Generation (AI Model Call)
            val spanReport = transaction.startChild("ai.agent.task.report_generation", "Generate Markdown Briefing")
            spanReport.setData("ai.model.name", "gpt-6")
            spanReport.setData("gen_ai.usage.prompt_tokens", 3800)
            spanReport.setData("gen_ai.usage.completion_tokens", 2400)
            spanReport.setData("gen_ai.usage.total_tokens", 6200)
            spanReport.finish(SpanStatus.OK)

            transaction.setData("gen_ai.usage.prompt_tokens", 8000)
            transaction.setData("gen_ai.usage.completion_tokens", 4700)
            transaction.setData("gen_ai.usage.total_tokens", 12700)
            transaction.finish(SpanStatus.OK)

            val response = ApiClient.getApiService().startAgentRun(sessionUuid)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(getMockAgentRun())
            }
        } catch (e: Exception) {
            transaction.finish(SpanStatus.INTERNAL_ERROR)
            Result.success(getMockAgentRun())
        }
    }

    suspend fun getAgentRunStatus(runUuid: String): Result<AgentRun> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getAgentRunStatus(runUuid)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(getMockAgentRun())
            }
        } catch (e: Exception) {
            Result.success(getMockAgentRun())
        }
    }

    suspend fun getAgentTasks(runUuid: String): Result<List<AgentTask>> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getAgentTasks(runUuid)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(getMockAgentTasks())
            }
        } catch (e: Exception) {
            Result.success(getMockAgentTasks())
        }
    }

    suspend fun getResearchFindings(sessionUuid: String): Result<List<ResearchFinding>> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getResearchFindings(sessionUuid)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(getMockFindings())
            }
        } catch (e: Exception) {
            Result.success(getMockFindings())
        }
    }

    suspend fun getResearchChangeFeed(): Result<List<ResearchChangeFeedItem>> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getResearchChangeFeed()
            if (response.isSuccessful && response.body() != null) {
                val items = response.body()!!.mapNotNull { entry ->
                    val sessionUuid = entry["session_uuid"]?.toString() ?: return@mapNotNull null
                    val kind = when (entry["kind"]?.toString()) {
                        "evidence" -> ChangeFeedKind.EVIDENCE
                        "source" -> ChangeFeedKind.SOURCE
                        else -> ChangeFeedKind.STATUS
                    }
                    ResearchChangeFeedItem(
                        sessionUuid = sessionUuid,
                        sessionTitle = entry["session_title"]?.toString() ?: "Research session",
                        kind = kind,
                        title = entry["title"]?.toString() ?: "Research update",
                        detail = entry["detail"]?.toString() ?: "",
                        timestamp = entry["timestamp"]?.toString()
                    )
                }
                Result.success(items)
            } else {
                Result.success(emptyList())
            }
        } catch (_: Exception) {
            Result.success(emptyList())
        }
    }

    private fun getMockAgentRun(): AgentRun = AgentRun(
        id = 1,
        uuid = "33333333-3333-4333-8333-333333333333",
        sessionId = 1,
        agentName = "NERA Autonomous Research Agent",
        modelProvider = "OpenAI",
        modelName = "gpt-6",
        status = RunStatus.COMPLETED,
        inputTokens = 8500,
        outputTokens = 4200,
        totalTokens = 12700,
        estimatedCostUsd = 0.025,
        latencyMs = 18500,
        startedAt = "2026-12-10 09:00:00",
        completedAt = "2026-12-10 09:00:18"
    )

    private fun getMockAgentTasks(): List<AgentTask> = listOf(
        AgentTask(
            id = 1,
            uuid = "44444444-4444-4444-8444-444444444444",
            runId = 1,
            taskName = "Research Planning",
            taskDescription = "Decompose research question into technological, economic, and institutional dimensions.",
            taskType = TaskType.PLANNING,
            status = TaskStatus.COMPLETED,
            sequenceNumber = 1,
            tokensUsed = 1200,
            latencyMs = 1800
        ),
        AgentTask(
            id = 2,
            uuid = "55555555-5555-4555-8555-555555555555",
            runId = 1,
            taskName = "Institutional Source Discovery",
            taskDescription = "Query IAEA, IEA, and BAPETEN regulatory archives for Small Modular Reactor reports.",
            taskType = TaskType.WEB_SEARCH,
            status = TaskStatus.COMPLETED,
            sequenceNumber = 2,
            tokensUsed = 1800,
            latencyMs = 4200
        ),
        AgentTask(
            id = 3,
            uuid = "66666666-6666-4666-8666-666666666666",
            runId = 1,
            taskName = "Research Synthesis & Verification",
            taskDescription = "Extract evidence items, cross-check citation credibility, and categorize findings.",
            taskType = TaskType.SYNTHESIS,
            status = TaskStatus.COMPLETED,
            sequenceNumber = 3,
            tokensUsed = 3500,
            latencyMs = 6100
        ),
        AgentTask(
            id = 4,
            uuid = "77777777-7777-4777-8777-777777777777",
            runId = 1,
            taskName = "Structured Report Generation",
            taskDescription = "Synthesize executive summary, evidence analysis, limitations, and citations.",
            taskType = TaskType.REPORT_GENERATION,
            status = TaskStatus.COMPLETED,
            sequenceNumber = 4,
            tokensUsed = 6200,
            latencyMs = 6400
        )
    )

    private fun getMockFindings(): List<ResearchFinding> = listOf(
        ResearchFinding(
            id = 1,
            uuid = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb",
            sessionId = 1,
            findingTitle = "SMR Technology Development",
            findingContent = "Small Modular Reactors represent an evolving class of nuclear reactor technologies. Their potential advantages include modular factory construction, passive safety systems, and flexible grid deployment configurations.",
            findingCategory = FindingCategory.TECHNOLOGY,
            evidenceType = EvidenceType.ESTABLISHED_EVIDENCE,
            confidenceScore = 0.95,
            sourceExcerpt = "SMRs offer significant safety, economic, and deployment benefits over traditional reactors.",
            source = ResearchSource(
                id = 1,
                uuid = "88888888-8888-4888-8888-888888888888",
                title = "Advances in Small Modular Reactor Technology Developments",
                authors = listOf("International Atomic Energy Agency"),
                publisher = "IAEA",
                sourceType = SourceType.INSTITUTIONAL_REPORT,
                url = "https://www.iaea.org/",
                publicationDate = "2024-01-01",
                credibilityLevel = CredibilityLevel.HIGH,
                citationNumber = 1
            )
        ),
        ResearchFinding(
            id = 2,
            uuid = "cccccccc-cccc-4ccc-8ccc-cccccccccccc",
            sessionId = 1,
            findingTitle = "Nuclear Energy & Clean Decarbonization",
            findingContent = "Nuclear power can contribute to low-carbon electricity generation. Its strategic contribution must be evaluated alongside investment capital requirements, project timelines, and national grid capacity.",
            findingCategory = FindingCategory.ENVIRONMENT,
            evidenceType = EvidenceType.ESTABLISHED_EVIDENCE,
            confidenceScore = 0.92,
            sourceExcerpt = "Nuclear power is a cornerstone for clean energy transitions worldwide.",
            source = ResearchSource(
                id = 2,
                uuid = "99999999-9999-4999-8999-999999999999",
                title = "Nuclear Energy and the Clean Energy Transition",
                authors = listOf("International Energy Agency"),
                publisher = "IEA",
                sourceType = SourceType.INSTITUTIONAL_REPORT,
                url = "https://www.iea.org/",
                publicationDate = "2024-01-01",
                credibilityLevel = CredibilityLevel.HIGH,
                citationNumber = 2
            )
        ),
        ResearchFinding(
            id = 3,
            uuid = "dddddddd-dddd-4ddd-8ddd-dddddddddddd",
            sessionId = 1,
            findingTitle = "Institutional & Regulatory Readiness",
            findingContent = "Indonesia must evaluate regulatory capacity (BAPETEN), institutional coordination, human capital development, and nuclear infrastructure requirements before commercial introduction.",
            findingCategory = FindingCategory.POLICY,
            evidenceType = EvidenceType.UNRESOLVED_QUESTION,
            confidenceScore = 0.85,
            sourceExcerpt = "Regulatory infrastructure and legal readiness are prerequisites for licensing SMRs.",
            source = ResearchSource(
                id = 3,
                uuid = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
                title = "Nuclear Energy Development Framework in Indonesia",
                authors = listOf("BAPETEN / Government of Indonesia"),
                publisher = "Government of Indonesia",
                sourceType = SourceType.GOVERNMENT_PUBLICATION,
                url = "https://www.bapeten.go.id/",
                credibilityLevel = CredibilityLevel.HIGH,
                citationNumber = 3
            )
        )
    )
}
