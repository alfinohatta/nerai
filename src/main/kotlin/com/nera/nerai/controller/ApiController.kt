package com.nera.nerai.controller

import com.nera.nerai.repository.*
import com.nera.nerai.model.*
import com.nera.nerai.security.AuthTokenStore
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.bind.annotation.*
import java.util.UUID
import tools.jackson.databind.ObjectMapper

@RestController
class ApiController(
    private val authTokenStore: AuthTokenStore,
    private val objectMapper: ObjectMapper,
    @Value("\${nera.demo-auth.enabled:false}") private val demoAuthEnabled: Boolean,
    private val userRepository: UserRepository,
    private val sessionRepository: ResearchSessionRepository,
    private val runRepository: AgentRunRepository,
    private val taskRepository: AgentTaskRepository,
    private val sourceRepository: ResearchSourceRepository,
    private val findingRepository: ResearchFindingRepository,
    private val reportRepository: ResearchReportRepository,
    private val reportReferenceRepository: ReportReferenceRepository,
    private val feedbackRepository: UserFeedbackRepository
) {

    // 1. POST /api/v1/auth/register
    @PostMapping("/api/v1/auth/register")
    fun register(@RequestBody body: Map<String, Any>): ResponseEntity<Any> {
        val fullName = body["full_name"]?.toString()?.trim().orEmpty()
        val email = body["email"]?.toString()?.trim().orEmpty()
        val password = body["password"]?.toString().orEmpty()
        if (fullName.isBlank() || email.isBlank() || password.length < 8) {
            return ResponseEntity.badRequest().body(mapOf("error" to "A valid name, email, and 8-character password are required."))
        }
        if (userRepository.findByEmail(email) != null) {
            return ResponseEntity.status(409).body(mapOf("error" to "An account already exists with this email."))
        }
        val passwordEncoder = BCryptPasswordEncoder()
        val userEntity = userRepository.save(
            UserEntity(
                fullName = fullName,
                email = email,
                passwordHash = passwordEncoder.encode(password) ?: "",
                accountStatus = "active",
                emailVerified = false
            )
        )
        val user = mapOf(
            "id" to (userEntity.id ?: 0),
            "uuid" to userEntity.uuid,
            "full_name" to userEntity.fullName,
            "email" to userEntity.email,
            "account_status" to userEntity.accountStatus,
            "email_verified" to userEntity.emailVerified
        )
        val token = UUID.randomUUID().toString()
        authTokenStore.issue(token, userEntity.email)
        return ResponseEntity.ok(mapOf("token" to token, "tokenType" to "Bearer", "user" to user))
    }

    // 2. POST /api/v1/auth/login
    @PostMapping("/api/v1/auth/login")
    fun login(@RequestBody body: Map<String, Any>): ResponseEntity<Any> {
        val email = body["email"]?.toString()?.trim().orEmpty()
        val password = body["password"]?.toString().orEmpty()
        if (email.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest().body(mapOf("error" to "Email and password are required."))
        }
        val passwordEncoder = BCryptPasswordEncoder()
        val databaseUser = userRepository.findByEmail(email)
        val authenticatedDatabaseUser = databaseUser != null &&
            databaseUser.accountStatus == "active" &&
            databaseUser.passwordHash.startsWith("\$2") &&
            passwordEncoder.matches(password, databaseUser.passwordHash)
        val demoCredential = demoAuthEnabled &&
            email == "researcher@nera.example" &&
            password == "password123"

        if (!authenticatedDatabaseUser && !demoCredential) {
            return ResponseEntity.status(401).body(mapOf("error" to "Email or password is incorrect."))
        }
        val authenticatedUser = databaseUser
        val user = mapOf(
            "id" to (authenticatedUser?.id ?: 1),
            "uuid" to (authenticatedUser?.uuid ?: "11111111-1111-4111-8111-111111111111"),
            "full_name" to (authenticatedUser?.fullName ?: "NERA Demo Researcher"),
            "email" to (authenticatedUser?.email ?: email),
            "account_status" to "active",
            "email_verified" to (authenticatedUser?.emailVerified ?: true)
        )
        val token = UUID.randomUUID().toString()
        authTokenStore.issue(token, authenticatedUser?.email ?: email)
        return ResponseEntity.ok(mapOf("token" to token, "tokenType" to "Bearer", "user" to user))
    }

    // 3. GET /api/v1/research/sessions
    @GetMapping("/api/v1/research/sessions")
    fun getResearchSessions(): ResponseEntity<List<Any>> {
        val sessions = sessionRepository.findAllByOrderByCreatedAtDesc()
            .map(::sessionResponse)
        return ResponseEntity.ok(sessions)
    }

    // 4. POST /api/v1/research/sessions
    @PostMapping("/api/v1/research/sessions")
    fun createResearchSession(@RequestBody body: Map<String, Any>): ResponseEntity<Any> {
        val title = body["title"]?.toString()?.trim().orEmpty()
        val question = body["research_question"]?.toString()?.trim().orEmpty()
        if (title.isBlank() || question.isBlank()) {
            return ResponseEntity.badRequest().body(mapOf("error" to "Title and research question are required."))
        }
        val newSession = sessionRepository.save(
            ResearchSessionEntity(
                userId = 1,
                title = title,
                researchQuestion = question,
                researchCategory = body["research_category"]?.toString()?.trim() ?: "small_modular_reactors",
                targetRegion = body["target_region"]?.toString()?.trim() ?: "Global",
                status = "queued",
                researchConfig = body["research_config"]?.let {
                    runCatching { objectMapper.writeValueAsString(it) }.getOrNull()
                }
            )
        )
        return ResponseEntity.ok(sessionResponse(newSession))
    }

    // 5. GET /api/v1/research/sessions/{uuid}
    @GetMapping("/api/v1/research/sessions/{uuid}")
    fun getResearchSessionDetails(@PathVariable uuid: String): ResponseEntity<Any> {
        val session = sessionRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(sessionResponse(session))
    }

    // 6. POST /api/v1/research/sessions/{uuid}/run
    @PostMapping("/api/v1/research/sessions/{uuid}/run")
    fun startAgentRun(@PathVariable uuid: String): ResponseEntity<Any> {
        val session = sessionRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        val run = runRepository.save(
            AgentRunEntity(
                sessionId = session.id,
                agentName = "NERA Research Agent",
                modelProvider = "OpenAI",
                modelName = "gpt-6",
                status = "pending"
            )
        )
        return ResponseEntity.ok(agentRunResponse(run))
    }

    // 7. GET /api/v1/research/runs/{uuid}
    @GetMapping("/api/v1/research/runs/{uuid}")
    fun getAgentRunStatus(@PathVariable uuid: String): ResponseEntity<Any> {
        val run = runRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(agentRunResponse(run))
    }

    // 8. GET /api/v1/research/runs/{uuid}/tasks
    @GetMapping("/api/v1/research/runs/{uuid}/tasks")
    fun getAgentTasks(@PathVariable uuid: String): ResponseEntity<List<Any>> {
        val run = runRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        val tasks = taskRepository.findAllByRunIdOrderBySequenceNumberAsc(run.id ?: 0)
            .map(::agentTaskResponse)
        return ResponseEntity.ok(tasks)
    }

    // 9. GET /api/v1/research/sessions/{uuid}/findings
    @GetMapping("/api/v1/research/sessions/{uuid}/findings")
    fun getResearchFindings(@PathVariable uuid: String): ResponseEntity<List<Any>> {
        val session = sessionRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        val findings = findingRepository.findAllBySessionIdOrderByCreatedAtAsc(session.id ?: 0)
            .map(::findingResponse)
        return ResponseEntity.ok(findings)
    }

    // 10. GET /api/v1/reports/{uuid}
    @GetMapping("/api/v1/reports/{uuid}")
    fun getReport(@PathVariable uuid: String): ResponseEntity<Any> {
        val report = reportRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(reportResponse(report))
    }

    // 11. GET /api/v1/reports/{uuid}/references
    @GetMapping("/api/v1/reports/{uuid}/references")
    fun getReportReferences(@PathVariable uuid: String): ResponseEntity<List<Any>> {
        val report = reportRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        val references = reportReferenceRepository
            .findAllByReportIdOrderByCitationNumberAsc(report.id ?: 0)
            .map(::referenceResponse)
        return ResponseEntity.ok(references)
    }

    // 12. POST /api/v1/reports/{uuid}/feedback
    @PostMapping("/api/v1/reports/{uuid}/feedback")
    fun submitFeedback(@PathVariable uuid: String, @RequestBody body: Map<String, Any>): ResponseEntity<Any> {
        val report = reportRepository.findByUuid(uuid)
            ?: return ResponseEntity.notFound().build()
        val rating = body["rating"]?.toString()?.toIntOrNull() ?: 0
        if (rating !in 1..5) {
            return ResponseEntity.badRequest().body(mapOf("error" to "Rating must be between 1 and 5."))
        }
        val saved = feedbackRepository.save(
            UserFeedbackEntity(
                userId = 1,
                reportId = report.id,
                rating = rating,
                feedbackText = body["feedback_text"]?.toString(),
                feedbackCategory = body["feedback_category"]?.toString()?.trim() ?: "readability"
            )
        )
        return ResponseEntity.ok(
            mapOf(
                "id" to saved.id,
                "uuid" to saved.uuid,
                "rating" to saved.rating,
                "feedback_text" to saved.feedbackText,
                "feedback_category" to saved.feedbackCategory
            )
        )
    }

    // 13. GET /api/v1/research/change-feed
    @GetMapping("/api/v1/research/change-feed")
    fun getResearchChangeFeed(): ResponseEntity<List<Map<String, Any?>>> {
        val changes = sessionRepository.findAllByOrderByCreatedAtDesc().map { session ->
            val runs = runRepository.findAllBySessionIdOrderByCreatedAtDesc(session.id ?: 0)
            val newestRun = runs.firstOrNull()
            val timestamp = newestRun?.completedAt ?: newestRun?.startedAt ?: session.updatedAt

            mapOf(
                "session_uuid" to session.uuid,
                "session_title" to session.title,
                "kind" to when (session.status) {
                    "failed" -> "status"
                    "researching", "queued" -> "status"
                    "completed" -> "evidence"
                    else -> "status"
                },
                "title" to when (session.status) {
                    "failed" -> "Research run needs attention"
                    "researching" -> "Research is in progress"
                    "queued" -> "Research is queued"
                    "completed" -> "Evidence review available"
                    else -> "Session status updated"
                },
                "detail" to "Current status: ${session.status}",
                "timestamp" to timestamp.toString()
            )
        }
        return ResponseEntity.ok(changes)
    }

    private fun sessionResponse(session: ResearchSessionEntity): Map<String, Any?> = mapOf(
        "id" to session.id,
        "uuid" to session.uuid,
        "user_id" to session.userId,
        "title" to session.title,
        "research_question" to session.researchQuestion,
        "research_category" to session.researchCategory,
        "target_region" to session.targetRegion,
        "status" to session.status,
        "research_config" to session.researchConfig?.let {
            runCatching { objectMapper.readValue(it, Any::class.java) }.getOrNull()
        },
        "started_at" to session.startedAt?.toString(),
        "completed_at" to session.completedAt?.toString(),
        "created_at" to session.createdAt.toString(),
        "updated_at" to session.updatedAt.toString(),
        "report_uuid" to session.id?.let { reportRepository.findBySessionId(it)?.uuid }
    )

    private fun agentRunResponse(run: AgentRunEntity): Map<String, Any?> = mapOf(
        "id" to run.id,
        "uuid" to run.uuid,
        "session_id" to run.sessionId,
        "agent_name" to run.agentName,
        "model_provider" to run.modelProvider,
        "model_name" to run.modelName,
        "status" to run.status,
        "input_tokens" to run.inputTokens,
        "output_tokens" to run.outputTokens,
        "total_tokens" to run.totalTokens,
        "estimated_cost_usd" to run.estimatedCostUsd,
        "latency_ms" to run.latencyMs,
        "error_message" to run.errorMessage,
        "started_at" to run.startedAt?.toString(),
        "completed_at" to run.completedAt?.toString(),
        "created_at" to run.createdAt.toString()
    )

    private fun agentTaskResponse(task: AgentTaskEntity): Map<String, Any?> = mapOf(
        "id" to task.id,
        "uuid" to task.uuid,
        "run_id" to task.runId,
        "task_name" to task.taskName,
        "task_description" to task.taskDescription,
        "task_type" to task.taskType,
        "status" to task.status,
        "sequence_number" to task.sequenceNumber,
        "tokens_used" to task.tokensUsed,
        "latency_ms" to task.latencyMs,
        "error_message" to task.errorMessage,
        "started_at" to task.startedAt?.toString(),
        "completed_at" to task.completedAt?.toString()
    )

    private fun findingResponse(finding: ResearchFindingEntity): Map<String, Any?> {
        val source = finding.sourceId?.let { sourceRepository.findById(it).orElse(null) }
        return mapOf(
            "id" to finding.id,
            "uuid" to finding.uuid,
            "session_id" to finding.sessionId,
            "run_id" to finding.runId,
            "source_id" to finding.sourceId,
            "finding_title" to finding.findingTitle,
            "finding_content" to finding.findingContent,
            "finding_category" to finding.findingCategory,
            "evidence_type" to finding.evidenceType,
            "confidence_score" to finding.confidenceScore,
            "source_excerpt" to finding.sourceExcerpt,
            "source" to source?.let(::sourceResponse)
        )
    }

    private fun reportResponse(report: ResearchReportEntity): Map<String, Any?> = mapOf(
        "id" to report.id,
        "uuid" to report.uuid,
        "session_id" to report.sessionId,
        "run_id" to report.runId,
        "title" to report.title,
        "executive_summary" to report.executiveSummary,
        "report_content" to report.reportContent,
        "report_format" to report.reportFormat,
        "status" to report.status,
        "total_sources" to report.totalSources,
        "total_findings" to report.totalFindings,
        "quality_score" to report.qualityScore,
        "file_url" to report.fileUrl,
        "created_at" to report.createdAt.toString(),
        "updated_at" to report.updatedAt.toString()
    )

    private fun referenceResponse(reference: ReportReferenceEntity): Map<String, Any?> {
        val source = reference.sourceId?.let { sourceRepository.findById(it).orElse(null) }
        return mapOf(
            "id" to reference.id,
            "report_id" to reference.reportId,
            "source_id" to reference.sourceId,
            "citation_number" to reference.citationNumber,
            "citation_label" to reference.citationLabel,
            "page_reference" to reference.pageReference,
            "source" to source?.let(::sourceResponse)
        )
    }

    private fun sourceResponse(source: ResearchSourceEntity): Map<String, Any?> = mapOf(
        "id" to source.id,
        "uuid" to source.uuid,
        "title" to source.title,
        "authors" to parseJsonStringList(source.authors),
        "publisher" to source.publisher,
        "source_type" to source.sourceType,
        "url" to source.url,
        "doi" to source.doi,
        "publication_date" to source.publicationDate?.toString(),
        "abstract" to source.abstract,
        "language_code" to source.languageCode,
        "credibility_level" to source.credibilityLevel,
        "updated_at" to source.updatedAt.toString()
    )

    private fun parseJsonStringList(value: String?): List<String> {
        if (value.isNullOrBlank()) return emptyList()
        val matches = Regex("\"([^\"]+)\"").findAll(value)
            .map { it.groupValues[1] }
            .toList()
        return matches
    }
}
