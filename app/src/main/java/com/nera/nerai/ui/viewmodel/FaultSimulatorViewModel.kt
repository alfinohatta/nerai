package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FaultScenario(
    val id: String,
    val title: String,
    val projectMdCode: String, // Problem A, B, C, D in PROJECT.md Section 6.2
    val faultType: String,
    val simulatedError: String,
    val sentryRecoveryMechanism: String,
    val traceStatus: String
)

class FaultSimulatorViewModel : ViewModel() {

    private val _scenarios = MutableStateFlow(
        listOf(
            FaultScenario(
                id = "f_1",
                title = "Problem A: Repeated Research Query Loop",
                projectMdCode = "PROJECT.md Problem A",
                faultType = "Redundant Tool Calling",
                simulatedError = "Agent invoked 'iaea_smr_search' 4 times with identical parameters.",
                sentryRecoveryMechanism = "Sentry span detected loop index > 2 -> Pruned query history & redirected agent to synthesis step.",
                traceStatus = "Resolved via Auto-Pruning"
            ),
            FaultScenario(
                id = "f_2",
                title = "Problem B: Failed Source Retrieval Timeout",
                projectMdCode = "PROJECT.md Problem B",
                faultType = "404 HTTP / Gateway Timeout",
                simulatedError = "HTTP 504 Gateway Timeout while querying remote BAPETEN regulatory portal.",
                sentryRecoveryMechanism = "Sentry exception captured -> Invoked fallback local institutional cache repository.",
                traceStatus = "Resolved via Fallback Cache"
            ),
            FaultScenario(
                id = "f_3",
                title = "Problem C: Excessive Token Context Window Spike",
                projectMdCode = "PROJECT.md Problem C",
                faultType = "Token Cost Explosion",
                simulatedError = "Retrieved 15,000 raw document tokens exceeding optimal context window.",
                sentryRecoveryMechanism = "Sentry token monitor triggered -> Auto-summarized raw text down to 2,500 core tokens.",
                traceStatus = "Resolved via Auto-Summarization"
            ),
            FaultScenario(
                id = "f_4",
                title = "Problem D: Contradictory Source Evidence",
                projectMdCode = "PROJECT.md Problem D",
                faultType = "Data Inconsistency",
                simulatedError = "Source 1 claims 2028 SMR commercial operation vs Source 2 claims 2032.",
                sentryRecoveryMechanism = "Sentry verification span flagged discrepancy -> Added uncertainty disclosure and confidence range.",
                traceStatus = "Resolved via Uncertainty Discloser"
            )
        )
    )
    val scenarios: StateFlow<List<FaultScenario>> = _scenarios.asStateFlow()
}
