package com.nera.nerai.model

import jakarta.persistence.*
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "users")
class UserEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    @Column(nullable = false)
    var fullName: String = "",
    @Column(nullable = false, unique = true)
    var email: String = "",
    @Column(nullable = false)
    var passwordHash: String = "",
    var profileImageUrl: String? = null,
    var accountStatus: String = "active",
    var emailVerified: Boolean = true,
    var createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "research_sessions")
class ResearchSessionEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var userId: Long? = 1L,
    @Column(nullable = false)
    var title: String = "",
    @Column(columnDefinition = "TEXT", nullable = false)
    var researchQuestion: String = "",
    var researchCategory: String = "small_modular_reactors",
    var targetRegion: String? = "Global",
    var status: String = "draft",
    @Column(columnDefinition = "JSON")
    var researchConfig: String? = null,
    var startedAt: LocalDateTime? = null,
    var completedAt: LocalDateTime? = null,
    var createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "agent_runs")
class AgentRunEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var sessionId: Long? = null,
    var agentName: String = "NERA Research Agent",
    var modelProvider: String = "OpenAI",
    var modelName: String = "gpt-6",
    var status: String = "pending",
    var inputTokens: Int = 0,
    var outputTokens: Int = 0,
    var totalTokens: Int = 0,
    var estimatedCostUsd: Double = 0.0,
    var latencyMs: Long? = null,
    var errorMessage: String? = null,
    @Column(columnDefinition = "JSON")
    var executionMetadata: String? = null,
    var startedAt: LocalDateTime? = null,
    var completedAt: LocalDateTime? = null,
    var createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "agent_tasks")
class AgentTaskEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var runId: Long? = null,
    var taskName: String = "",
    @Column(columnDefinition = "TEXT")
    var taskDescription: String? = null,
    var taskType: String = "planning",
    var status: String = "pending",
    var sequenceNumber: Int = 1,
    @Column(columnDefinition = "JSON")
    var inputData: String? = null,
    @Column(columnDefinition = "JSON")
    var outputData: String? = null,
    var tokensUsed: Int = 0,
    var latencyMs: Long? = null,
    @Column(columnDefinition = "TEXT")
    var errorMessage: String? = null,
    var startedAt: LocalDateTime? = null,
    var completedAt: LocalDateTime? = null
)

@Entity
@Table(name = "research_sources")
class ResearchSourceEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var title: String = "",
    @Column(columnDefinition = "JSON")
    var authors: String? = null,
    var publisher: String? = null,
    var sourceType: String = "institutional_report",
    var url: String = "",
    var doi: String? = null,
    var publicationDate: java.time.LocalDate? = null,
    @Column(columnDefinition = "TEXT")
    var abstract: String? = null,
    var languageCode: String = "en",
    var credibilityLevel: String = "high",
    @Column(columnDefinition = "JSON")
    var metadata: String? = null,
    var createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "research_findings")
class ResearchFindingEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var sessionId: Long? = null,
    var runId: Long? = null,
    var sourceId: Long? = null,
    var findingTitle: String = "",
    @Column(columnDefinition = "TEXT", nullable = false)
    var findingContent: String = "",
    var findingCategory: String = "technology",
    var evidenceType: String = "established_evidence",
    var confidenceScore: Double? = 0.95,
    @Column(columnDefinition = "TEXT")
    var sourceExcerpt: String? = null,
    @Column(columnDefinition = "JSON")
    var metadata: String? = null,
    var createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "research_reports")
class ResearchReportEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var sessionId: Long? = null,
    var runId: Long? = null,
    var title: String = "",
    @Column(columnDefinition = "TEXT")
    var executiveSummary: String? = null,
    @Column(columnDefinition = "LONGTEXT", nullable = false)
    var reportContent: String = "",
    var reportFormat: String = "markdown",
    var status: String = "published",
    var totalSources: Int = 3,
    var totalFindings: Int = 3,
    var qualityScore: Double? = 85.00,
    var fileUrl: String? = null,
    @Column(columnDefinition = "JSON")
    var metadata: String? = null,
    var createdAt: LocalDateTime = LocalDateTime.now(),
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "report_references")
class ReportReferenceEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    var reportId: Long? = null,
    var sourceId: Long? = null,
    var citationNumber: Int = 1,
    var citationLabel: String? = null,
    var pageReference: String? = null,
    var createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "user_feedback")
class UserFeedbackEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var userId: Long? = 1L,
    var reportId: Long? = null,
    var rating: Int = 5,
    @Column(columnDefinition = "TEXT")
    var feedbackText: String? = null,
    var feedbackCategory: String = "readability",
    var createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "sentry_traces")
class SentryTraceEntity(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,
    @Column(nullable = false, unique = true)
    var uuid: String = UUID.randomUUID().toString(),
    var runId: Long? = null,
    var taskId: Long? = null,
    var sentryTraceId: String = "",
    var sentrySpanId: String? = null,
    var sentryParentSpanId: String? = null,
    var operationName: String? = null,
    var status: String = "unknown",
    var durationMs: Long? = null,
    @Column(columnDefinition = "JSON")
    var traceMetadata: String? = null,
    var createdAt: LocalDateTime = LocalDateTime.now()
)
