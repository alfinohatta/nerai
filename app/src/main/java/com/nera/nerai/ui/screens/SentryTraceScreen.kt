package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.components.*
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.SentryTraceUiState
import com.nera.nerai.ui.viewmodel.SentryTraceViewModel

@Composable
fun SentryTraceScreen(
    sentryTraceViewModel: SentryTraceViewModel
) {
    val uiState by sentryTraceViewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 20.dp)
    ) {
        NeraHeader(
            title = "Sentry Agent Tracing",
            subtitle = "Autonomous AI Execution & Observability",
            actions = {
                IconButton(onClick = { sentryTraceViewModel.loadTraces() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh Traces", tint = AtomicCyan)
                }
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (val state = uiState) {
            is SentryTraceUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AtomicCyan)
                }
            }
            is SentryTraceUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = state.message, color = ErrorRed)
                }
            }
            is SentryTraceUiState.Success -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    item {
                        BeforeAfterEvaluationCard(evaluation = state.evaluation)
                    }

                    item {
                        AgentEfficiencyCard(traces = state.traces)
                    }

                    item {
                        AgentTokenFlamegraphCard()
                    }

                    item {
                        Text(
                            text = "ACTIVE AGENT SPAN TIMELINE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = AtomicCyan
                            )
                        )
                    }

                    items(state.traces) { trace ->
                        SentrySpanTimelineItem(trace = trace)
                    }
                }
            }
        }
    }
}
