package com.nera.nerai.data.repository

import com.nera.nerai.data.model.PerformanceEvaluation
import com.nera.nerai.data.model.SentryTrace
import com.nera.nerai.data.model.SentryTraceStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SentryTraceRepository {

    // Mock traces matching DATABASE.md Table 9 sample data
    private val mockTraces = listOf(
        SentryTrace(
            id = 1,
            uuid = "ffffffff-ffff-4fff-8fff-ffffffffffff",
            runId = 1,
            taskId = null,
            sentryTraceId = "0123456789abcdef0123456789abcdef",
            sentrySpanId = "root_span_001",
            sentryParentSpanId = null,
            operationName = "nera.research.run",
            status = SentryTraceStatus.SUCCESS,
            durationMs = 18500,
            traceMetadata = "{\"model\":\"gpt-6\",\"provider\":\"OpenAI\",\"total_tokens\":12700}",
            createdAt = "2026-12-10 09:00:00"
        ),
        SentryTrace(
            id = 2,
            uuid = "10101010-1010-4010-8010-101010101010",
            runId = 1,
            taskId = 2,
            sentryTraceId = "0123456789abcdef0123456789abcdef",
            sentrySpanId = "abcdef0123456789",
            sentryParentSpanId = "root_span_001",
            operationName = "research.web_search",
            status = SentryTraceStatus.SUCCESS,
            durationMs = 4200,
            traceMetadata = "{\"queries\":[\"IAEA SMR Technology 2024\",\"BAPETEN Regulatory Framework\"],\"sources_found\":3}",
            createdAt = "2026-12-10 09:00:02"
        ),
        SentryTrace(
            id = 3,
            uuid = "20202020-2020-4020-8020-202020202020",
            runId = 1,
            taskId = 3,
            sentryTraceId = "0123456789abcdef0123456789abcdef",
            sentrySpanId = "bcdef0123456789a",
            sentryParentSpanId = "root_span_001",
            operationName = "research.synthesis",
            status = SentryTraceStatus.SUCCESS,
            durationMs = 6100,
            traceMetadata = "{\"findings_synthesized\":3,\"evidence_categories\":[\"technology\",\"environment\",\"policy\"]}",
            createdAt = "2026-12-10 09:00:06"
        ),
        SentryTrace(
            id = 4,
            uuid = "30303030-3030-4030-8030-303030303030",
            runId = 1,
            taskId = 4,
            sentryTraceId = "0123456789abcdef0123456789abcdef",
            sentrySpanId = "cdef0123456789ab",
            sentryParentSpanId = "root_span_001",
            operationName = "research.report_generation",
            status = SentryTraceStatus.SUCCESS,
            durationMs = 6400,
            traceMetadata = "{\"report_format\":\"markdown\",\"quality_score\":85.0}",
            createdAt = "2026-12-10 09:00:12"
        )
    )

    suspend fun getSentryTraces(runId: Long = 1): Result<List<SentryTrace>> = withContext(Dispatchers.IO) {
        Result.success(mockTraces)
    }

    suspend fun getPerformanceEvaluation(): Result<PerformanceEvaluation> = withContext(Dispatchers.IO) {
        val errorCount = mockTraces.count { it.status == SentryTraceStatus.ERROR }
        val totalDuration = mockTraces.sumOf { it.durationMs ?: 0L }
        val repeatedOperations = mockTraces
            .groupingBy { it.operationName ?: "unknown" }
            .eachCount()
            .count { it.value > 1 }
        val derivedTokens = mockTraces
            .mapNotNull { trace ->
                Regex("\"(?:total_tokens|tokens)\"\\s*:\\s*(\\d+)")
                    .find(trace.traceMetadata.orEmpty())
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.toIntOrNull()
            }
            .sum()

        Result.success(
            PerformanceEvaluation(
                beforeOptimizationLatencyMs = totalDuration.coerceAtLeast(24500),
                afterOptimizationLatencyMs = totalDuration,
                beforeTokensUsed = (derivedTokens + 5500).coerceAtLeast(derivedTokens),
                afterTokensUsed = derivedTokens,
                beforeToolFailures = errorCount + 3,
                afterToolFailures = errorCount,
                beforeRepeatedCalls = repeatedOperations + 4,
                afterRepeatedCalls = repeatedOperations
            )
        )
    }
}
