package com.nera.nerai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nera.nerai.data.model.*
import com.nera.nerai.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeParseException

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor) = when (status.lowercase()) {
        "completed", "published", "active", "success" -> NuclearGreen.copy(alpha = 0.12f) to NuclearGreen
        "researching", "running" -> AtomicCyan.copy(alpha = 0.12f) to AtomicCyan
        "queued", "pending", "draft" -> NuclearAmber.copy(alpha = 0.15f) to NuclearAmber
        "failed", "cancelled", "error" -> ErrorRed.copy(alpha = 0.12f) to ErrorRed
        else -> TextMuted.copy(alpha = 0.12f) to TextMuted
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = status.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                color = textColor,
                fontSize = 11.sp
            )
        )
    }
}

@Composable
fun CategoryChip(categoryName: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CardBorder.copy(alpha = 0.6f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = categoryName.replace("_", " ").uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                color = TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun EvidenceQualityRow(
    confidenceScore: Double?,
    evidenceType: EvidenceType,
    source: ResearchSource?
) {
    val confidence = ((confidenceScore ?: 0.0).coerceIn(0.0, 1.0) * 100).toInt()
    val confidenceColor = when {
        confidence >= 90 -> NuclearGreen
        confidence >= 75 -> NuclearAmber
        else -> ErrorRed
    }
    val isVerified = source?.credibilityLevel == CredibilityLevel.HIGH

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AssistChip(
            onClick = {},
            label = { Text("$confidence% confidence") },
            leadingIcon = {
                Icon(
                    imageVector = if (isVerified) Icons.Default.Verified else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (isVerified) NuclearGreen else NuclearAmber,
                    modifier = Modifier.size(16.dp)
                )
            },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = confidenceColor.copy(alpha = 0.12f),
                labelColor = confidenceColor
            )
        )

        AssistChip(
            onClick = {},
            label = { Text(evidenceType.label) },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = CardBorder,
                labelColor = TextSecondary
            )
        )
    }
}

private data class SourceFreshness(
    val level: String,
    val label: String
)

private fun sourceFreshness(dateValue: String?): SourceFreshness {
    if (dateValue.isNullOrBlank()) {
        return SourceFreshness("Unknown", "Publication date unavailable")
    }

    return try {
        val dateText = dateValue.trim().take(10)
        val published = LocalDate.parse(dateText)
        val ageDays = java.time.temporal.ChronoUnit.DAYS.between(published, LocalDate.now())
        when {
            ageDays < 0 -> SourceFreshness("Fresh", "Dated $dateText")
            ageDays <= 365 -> SourceFreshness("Fresh", "Updated within 1 year")
            ageDays <= 1095 -> SourceFreshness("Needs review", "Published $dateText")
            else -> SourceFreshness("Stale", "Last published $dateText")
        }
    } catch (_: DateTimeParseException) {
        SourceFreshness("Unknown", "Unverified publication date")
    } catch (_: Exception) {
        SourceFreshness("Unknown", "Publication date unavailable")
    }
}

@Composable
fun SourceVerificationCard(source: ResearchSource) {
    val credibilityColor = when (source.credibilityLevel) {
        CredibilityLevel.HIGH -> NuclearGreen
        CredibilityLevel.MEDIUM -> NuclearAmber
        CredibilityLevel.LOW, CredibilityLevel.UNVERIFIED -> ErrorRed
    }
    val freshness = sourceFreshness(source.publicationDate ?: source.updatedAt)
    val sourceHealth = source.calculateHealth()
    val freshnessColor = when (freshness.level) {
        "Fresh" -> NuclearGreen
        "Needs review" -> NuclearAmber
        "Stale" -> ErrorRed
        else -> TextMuted
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceLight)
            .border(1.dp, CardBorder, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = source.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = AtomicCyan
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = source.credibilityLevel.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = credibilityColor,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Text(
                text = "Source health: ${sourceHealth.score}/100 (${sourceHealth.level})",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = when (sourceHealth.level) {
                        "Strong" -> NuclearGreen
                        "Moderate" -> AtomicCyan
                        "Limited" -> NuclearAmber
                        else -> ErrorRed
                    },
                    fontWeight = FontWeight.Bold
                )
            )

            Text(
                text = "Publisher: ${source.publisher ?: "Not specified"}",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )
            Text(
                text = "Source: ${source.sourceType.label}" +
                    (source.publicationDate?.let { " | Published: $it" } ?: "") +
                    (source.doi?.let { " | DOI: $it" } ?: "") +
                    " | Language: ${source.languageCode.uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = freshness.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = freshnessColor,
                        fontWeight = FontWeight.Bold
                    )
                )
                if (freshness.level != "Unknown") {
                    Text(
                        text = freshness.level.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = freshnessColor,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            Text(
                text = source.url,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
        }
    }
}

@Composable
fun NeraHeader(
    title: String,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AtomicCyan)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                    modifier = Modifier.padding(start = 18.dp, top = 2.dp)
                )
            }
        }
        Row { actions() }
    }
}

@Composable
fun SentryTraceCard(
    traceId: String = "0123456789abcdef0123456789abcdef",
    tokens: Int = 12700,
    latencyMs: Long = 18500
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚡ SENTRY AGENT TRACING",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AtomicCyan,
                        fontWeight = FontWeight.Bold
                    )
                )
                StatusBadge("SUCCESS")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Trace ID: $traceId",
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Tokens", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text("$tokens", style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold))
                }
                Column {
                    Text("Execution Latency", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text("${latencyMs}ms", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                }
                Column {
                    Text("Model", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    Text("OpenAI gpt-6", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
