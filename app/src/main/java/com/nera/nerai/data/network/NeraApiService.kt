package com.nera.nerai.data.network

import com.nera.nerai.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface NeraApiService {

    @GET("api/v1/research/change-feed")
    suspend fun getResearchChangeFeed(): Response<List<Map<String, Any?>>>

    // 1. Auth: Register
    @POST("api/v1/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<AuthResponse>

    // 2. Auth: Login
    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<AuthResponse>

    // 3. Research Sessions: List
    @GET("api/v1/research/sessions")
    suspend fun getResearchSessions(): Response<List<ResearchSession>>

    // 4. Research Sessions: Create
    @POST("api/v1/research/sessions")
    suspend fun createResearchSession(
        @Body request: CreateSessionRequest
    ): Response<ResearchSession>

    // 5. Research Sessions: Details
    @GET("api/v1/research/sessions/{uuid}")
    suspend fun getResearchSessionDetails(
        @Path("uuid") uuid: String
    ): Response<ResearchSession>

    // 6. Agent Run: Start
    @POST("api/v1/research/sessions/{uuid}/run")
    suspend fun startAgentRun(
        @Path("uuid") sessionUuid: String
    ): Response<AgentRun>

    // 7. Agent Run: Execution status
    @GET("api/v1/research/runs/{uuid}")
    suspend fun getAgentRunStatus(
        @Path("uuid") runUuid: String
    ): Response<AgentRun>

    // 8. Agent Tasks: Retrieve tasks
    @GET("api/v1/research/runs/{uuid}/tasks")
    suspend fun getAgentTasks(
        @Path("uuid") runUuid: String
    ): Response<List<AgentTask>>

    // 9. Research Findings: Get session findings
    @GET("api/v1/research/sessions/{uuid}/findings")
    suspend fun getResearchFindings(
        @Path("uuid") sessionUuid: String
    ): Response<List<ResearchFinding>>

    // 10. Reports: Retrieve report
    @GET("api/v1/reports/{uuid}")
    suspend fun getReport(
        @Path("uuid") reportUuid: String
    ): Response<ResearchReport>

    // 11. Reports: Retrieve citations / references
    @GET("api/v1/reports/{uuid}/references")
    suspend fun getReportReferences(
        @Path("uuid") reportUuid: String
    ): Response<List<ReportReference>>

    // 12. Reports: Submit feedback
    @POST("api/v1/reports/{uuid}/feedback")
    suspend fun submitReportFeedback(
        @Path("uuid") reportUuid: String,
        @Body feedback: FeedbackRequest
    ): Response<UserFeedback>
}
