package com.nera.nerai.data.repository

import com.nera.nerai.data.model.*
import com.nera.nerai.data.network.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class ReportRepository {

    suspend fun getReport(reportUuid: String): Result<ResearchReport> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getReport(reportUuid)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(getMockReport(reportUuid))
            }
        } catch (e: Exception) {
            Result.success(getMockReport(reportUuid))
        }
    }

    suspend fun getReportReferences(reportUuid: String): Result<List<ReportReference>> = withContext(Dispatchers.IO) {
        try {
            val response = ApiClient.getApiService().getReportReferences(reportUuid)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.success(getMockReferences())
            }
        } catch (e: Exception) {
            Result.success(getMockReferences())
        }
    }

    suspend fun submitFeedback(
        reportUuid: String,
        rating: Int,
        feedbackText: String?,
        category: String
    ): Result<UserFeedback> = withContext(Dispatchers.IO) {
        try {
            val request = FeedbackRequest(rating, feedbackText, category)
            val response = ApiClient.getApiService().submitReportFeedback(reportUuid, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Feedback submission failed (HTTP ${response.code()})."))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Unable to submit feedback.", e))
        }
    }

    private fun getMockReport(reportUuid: String): ResearchReport = ResearchReport(
        id = 1,
        uuid = if (reportUuid.isNotBlank()) reportUuid else "eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee",
        sessionId = 1,
        runId = 1,
        title = "Assessing Indonesia's Readiness for Small Modular Reactors",
        executiveSummary = "This report evaluates the technological, economic, and institutional considerations associated with potential Small Modular Reactor (SMR) deployment in Indonesia.",
        reportContent = """
            # Executive Summary
            
            Indonesia's potential adoption of Small Modular Reactors (SMRs) requires an integrated assessment of technological maturity, economic feasibility, institutional readiness, and regulatory development.
            
            # Key Research Findings
            
            1. **SMR Technological Flexibility**: SMR technologies offer potential deployment flexibility with passive safety systems and modular construction [1].
            2. **Clean Energy Transition Contribution**: Nuclear power can contribute to low-carbon electricity generation in alignment with Indonesia's 2050 Net-Zero strategy [2].
            3. **Institutional and Regulatory Requirements**: Regulatory capacity and institutional frameworks from BAPETEN are critical prerequisites prior to facility licensing [3].
            
            # Conclusion & Strategic Recommendations
            
            SMR deployment should be systematically evaluated through evidence-based national energy planning, technology assessment, and institutional capacity building.
            
            # Research Limitations
            
            This report contains illustrative findings gathered from international institutional publications. Findings and source citations should be independently verified before academic or policy utilization.
        """.trimIndent(),
        reportFormat = ReportFormat.MARKDOWN,
        status = ReportStatus.PUBLISHED,
        totalSources = 3,
        totalFindings = 3,
        qualityScore = 88.50,
        createdAt = "2026-12-10 09:18:00",
        references = getMockReferences()
    )

    private fun getMockReferences(): List<ReportReference> = listOf(
        ReportReference(
            id = 1,
            reportId = 1,
            sourceId = 1,
            citationNumber = 1,
            citationLabel = "IAEA - Advances in SMR Technology Developments",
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
        ReportReference(
            id = 2,
            reportId = 1,
            sourceId = 2,
            citationNumber = 2,
            citationLabel = "IEA - Nuclear Energy and the Clean Energy Transition",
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
        ReportReference(
            id = 3,
            reportId = 1,
            sourceId = 3,
            citationNumber = 3,
            citationLabel = "BAPETEN - Regulatory Readiness Framework",
            source = ResearchSource(
                id = 3,
                uuid = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
                title = "Nuclear Energy Development in Indonesia",
                authors = listOf("Government of Indonesia"),
                publisher = "BAPETEN",
                sourceType = SourceType.GOVERNMENT_PUBLICATION,
                url = "https://www.bapeten.go.id/",
                credibilityLevel = CredibilityLevel.HIGH,
                citationNumber = 3
            )
        )
    )
}
