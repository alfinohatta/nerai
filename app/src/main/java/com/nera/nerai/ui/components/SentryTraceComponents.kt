package com.nera.nerai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nera.nerai.data.model.PerformanceEvaluation
import com.nera.nerai.data.model.SentryTrace
import com.nera.nerai.ui.theme.*

data class FlamegraphSpan(
    val taskName: String,
    val promptTokens: Int,
    val completionTokens: Int,
    val relativePercentage: Float
)

@Composable
fun AgentTokenFlamegraphCard() {
    val spans = listOf(
        FlamegraphSpan("1. Planning", 800, 400, 0.10f),
        FlamegraphSpan("2. Web Search", 1200, 600, 0.15f),
        FlamegraphSpan("3. Synthesis", 2200, 1300, 0.28f),
        FlamegraphSpan("4. Report Gen", 3800, 2400, 0.47f)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AtomicCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Analytics, contentDescription = null, tint = AtomicCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AGENT SPAN FLAMEGRAPH & TOKEN DISTRIBUTION",
                        style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            spans.forEach { span ->
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = span.taskName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        Text(
                            text = "${span.promptTokens + span.completionTokens} tokens (${span.promptTokens} in / ${span.completionTokens} out)",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkBackground)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(span.relativePercentage)
                                .background(AtomicCyan)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SentrySpanTimelineItem(trace: SentryTrace) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (trace.sentryParentSpanId == null) AtomicCyan else NuclearAmber)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = trace.operationName ?: "nera.span",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                }
                StatusBadge(trace.status.name)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Span ID: ${trace.sentrySpanId ?: "root"}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                )
                Text(
                    text = "${trace.durationMs ?: 0}ms",
                    style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                )
            }

            if (!trace.traceMetadata.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkBackground)
                        .padding(10.dp)
                ) {
                    Text(
                        text = trace.traceMetadata,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun AgentEfficiencyCard(traces: List<SentryTrace>) {
    val successful = traces.count { it.status == com.nera.nerai.data.model.SentryTraceStatus.SUCCESS }
    val failed = traces.count { it.status == com.nera.nerai.data.model.SentryTraceStatus.ERROR }
    val averageLatency = if (traces.isEmpty()) 0L
    else traces.map { it.durationMs ?: 0L }.average().toLong()
    val slowest = traces.maxByOrNull { it.durationMs ?: 0L }
    val successRate = if (traces.isEmpty()) 0 else (successful * 100) / traces.size

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AtomicCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "LIVE AGENT EFFICIENCY",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = AtomicCyan,
                    fontWeight = FontWeight.Bold
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                EfficiencyMetric("Success", "$successRate%", NuclearGreen)
                EfficiencyMetric("Avg latency", "${averageLatency}ms", AtomicCyan)
                EfficiencyMetric("Failures", "$failed", if (failed > 0) ErrorRed else NuclearGreen)
            }
            if (slowest != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(ErrorRed.copy(alpha = 0.10f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Slowest span: ${slowest.operationName ?: "unknown"} (${slowest.durationMs ?: 0}ms)",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                    )
                }
            }
        }
    }
}

@Composable
private fun EfficiencyMetric(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                color = color,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

@Composable
fun BeforeAfterEvaluationCard(evaluation: PerformanceEvaluation) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AtomicCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Analytics, contentDescription = null, tint = AtomicCyan)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BEFORE & AFTER AGENT OPTIMIZATION",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NuclearGreen)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Comparison Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricComparisonItem(
                    label = "Execution Latency",
                    before = "${evaluation.beforeOptimizationLatencyMs}ms",
                    after = "${evaluation.afterOptimizationLatencyMs}ms",
                    improved = true
                )
                MetricComparisonItem(
                    label = "Token Usage",
                    before = "${evaluation.beforeTokensUsed}",
                    after = "${evaluation.afterTokensUsed}",
                    improved = true
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricComparisonItem(
                    label = "Tool Failures",
                    before = "${evaluation.beforeToolFailures}",
                    after = "${evaluation.afterToolFailures}",
                    improved = true
                )
                MetricComparisonItem(
                    label = "Repeated Calls",
                    before = "${evaluation.beforeRepeatedCalls}",
                    after = "${evaluation.afterRepeatedCalls}",
                    improved = true
                )
            }
        }
    }
}

@Composable
fun MetricComparisonItem(
    label: String,
    before: String,
    after: String,
    improved: Boolean
) {
    Column(modifier = Modifier.width(150.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = before,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = ErrorRed,
                    textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NuclearGreen, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = after,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = NuclearGreen
                )
            )
        }
    }
}
