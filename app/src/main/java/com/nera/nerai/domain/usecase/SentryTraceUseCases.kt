package com.nera.nerai.domain.usecase

import com.nera.nerai.data.model.PerformanceEvaluation
import com.nera.nerai.data.model.SentryTrace
import com.nera.nerai.data.repository.SentryTraceRepository

class GetSentryTracesUseCase(private val repository: SentryTraceRepository = SentryTraceRepository()) {
    suspend operator fun invoke(runId: Long = 1): Result<List<SentryTrace>> = repository.getSentryTraces(runId)
}

class EvaluateAgentPerformanceUseCase(private val repository: SentryTraceRepository = SentryTraceRepository()) {
    suspend operator fun invoke(): Result<PerformanceEvaluation> = repository.getPerformanceEvaluation()
}
