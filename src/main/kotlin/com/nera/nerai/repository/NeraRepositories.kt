package com.nera.nerai.repository

import com.nera.nerai.model.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface UserRepository : JpaRepository<UserEntity, Long> {
    fun findByEmail(email: String): UserEntity?
    fun findByUuid(uuid: String): UserEntity?
}

@Repository
interface ResearchSessionRepository : JpaRepository<ResearchSessionEntity, Long> {
    fun findAllByOrderByCreatedAtDesc(): List<ResearchSessionEntity>
    fun findByUuid(uuid: String): ResearchSessionEntity?
}

@Repository
interface AgentRunRepository : JpaRepository<AgentRunEntity, Long> {
    fun findByUuid(uuid: String): AgentRunEntity?
    fun findAllBySessionIdOrderByCreatedAtDesc(sessionId: Long): List<AgentRunEntity>
}

@Repository
interface AgentTaskRepository : JpaRepository<AgentTaskEntity, Long> {
    fun findAllByRunIdOrderBySequenceNumberAsc(runId: Long): List<AgentTaskEntity>
}

@Repository
interface ResearchSourceRepository : JpaRepository<ResearchSourceEntity, Long> {
    fun findByUuid(uuid: String): ResearchSourceEntity?
}

@Repository
interface ResearchFindingRepository : JpaRepository<ResearchFindingEntity, Long> {
    fun findAllBySessionIdOrderByCreatedAtAsc(sessionId: Long): List<ResearchFindingEntity>
}

@Repository
interface ResearchReportRepository : JpaRepository<ResearchReportEntity, Long> {
    fun findByUuid(uuid: String): ResearchReportEntity?
    fun findBySessionId(sessionId: Long): ResearchReportEntity?
}

@Repository
interface ReportReferenceRepository : JpaRepository<ReportReferenceEntity, Long> {
    fun findAllByReportIdOrderByCitationNumberAsc(reportId: Long): List<ReportReferenceEntity>
}

@Repository
interface SentryTraceRepository : JpaRepository<SentryTraceEntity, Long> {
    fun findAllByRunIdOrderByCreatedAtAsc(runId: Long): List<SentryTraceEntity>
}

@Repository
interface UserFeedbackRepository : JpaRepository<UserFeedbackEntity, Long>
