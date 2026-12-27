package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.data.model.AgentTask
import com.nera.nerai.data.model.ClaimReviewStatus
import com.nera.nerai.data.model.CredibilityLevel
import com.nera.nerai.data.model.EvidenceType
import com.nera.nerai.data.model.ResearchFinding
import com.nera.nerai.data.model.TaskStatus
import com.nera.nerai.ui.components.*
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.ResearchDetailUiState
import com.nera.nerai.ui.viewmodel.ResearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResearchDetailScreen(
    sessionUuid: String,
    researchViewModel: ResearchViewModel,
    onBack: () -> Unit,
    onViewReport: (String) -> Unit,
    onViewEvidenceGraph: () -> Unit = {}
) {
    LaunchedEffect(sessionUuid) {
        researchViewModel.loadSessionDetails(sessionUuid)
    }

    val detailState by researchViewModel.detailState.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Research Session Brief", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = detailState) {
                is ResearchDetailUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AtomicCyan)
                    }
                }
                is ResearchDetailUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = state.message, color = ErrorRed, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                is ResearchDetailUiState.Success -> {
                    val session = state.session
                    val agentRun = state.agentRun

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CategoryChip(session.researchCategory.label)
                                        StatusBadge(session.status.value)
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = session.title,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = session.researchQuestion,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = { researchViewModel.triggerAgentRun(session.uuid) },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Run Agent")
                                        }

                                        Button(
                                            onClick = {
                                                session.reportUuid?.let(onViewReport)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AtomicCyan, contentColor = DarkBackground),
                                            shape = RoundedCornerShape(10.dp),
                                            enabled = session.reportUuid != null
                                        ) {
                                            Icon(Icons.Default.Description, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("View Final Report")
                                        }

                                        OutlinedButton(
                                            onClick = onViewEvidenceGraph,
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AtomicCyan)
                                        ) {
                                            Icon(Icons.Default.AccountTree, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Evidence Graph")
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            SentryTraceCard(
                                tokens = agentRun?.totalTokens ?: 12700,
                                latencyMs = agentRun?.latencyMs ?: 18500
                            )
                        }

                        item {
                            AgentPipelineStepper(completedStepIndex = state.tasks.count { it.status == TaskStatus.COMPLETED })
                        }

                        item {
                            Text(
                                text = "AGENT EXECUTION PIPELINE",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AtomicCyan
                                )
                            )
                        }

                        items(state.tasks) { task ->
                            TaskRowItem(task = task)
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "COLLECTED RESEARCH FINDINGS",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AtomicCyan
                                )
                            )
                        }

                        item {
                            val highCredibility = state.findings.count {
                                it.source?.credibilityLevel == CredibilityLevel.HIGH
                            }
                            val unresolved = state.findings.count {
                                it.evidenceType == EvidenceType.UNRESOLVED_QUESTION
                            }
                            val conflictGroups = detectFindingConflicts(state.findings)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${state.findings.size} findings",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = "$highCredibility high-credibility",
                                            style = MaterialTheme.typography.labelLarge.copy(color = NuclearGreen)
                                        )
                                        Text(
                                            text = "$unresolved unresolved",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = if (unresolved > 0) NuclearAmber else TextMuted
                                            )
                                        )
                                    }

                                    if (conflictGroups.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(ErrorRed.copy(alpha = 0.12f))
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = "${conflictGroups.size} evidence conflict(s) require review",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = ErrorRed,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        val conflictGroups = detectFindingConflicts(state.findings)
                        if (conflictGroups.isNotEmpty()) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "CONFLICT & UNCERTAINTY REVIEW",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = NuclearAmber
                                        )
                                    )
                                    conflictGroups.forEach { conflict ->
                                        ConflictReviewCard(conflict)
                                    }
                                }
                            }
                        }

                        items(state.findings) { finding ->
                            FindingRowCard(
                                finding = finding,
                                researchViewModel = researchViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgentPipelineStepper(completedStepIndex: Int = 4) {
    val steps = listOf("Planning", "Discovery", "Synthesis", "Report")
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "AI AGENT PIPELINE PROGRESS",
                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { index, stepName ->
                    val isDone = index < completedStepIndex
                    val isCurrent = index == completedStepIndex - 1

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isDone) AtomicCyan else DarkBackground)
                                .border(1.dp, if (isDone) AtomicCyan else CardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isDone) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = DarkBackground, modifier = Modifier.size(16.dp))
                            } else {
                                Text("${index + 1}", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stepName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isDone) AtomicCyan else TextMuted,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }

                    if (index < steps.size - 1) {
                        Box(
                            modifier = Modifier
                                .height(2.dp)
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .background(if (index < completedStepIndex - 1) AtomicCyan else CardBorder)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskRowItem(task: AgentTask) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${task.sequenceNumber}. ${task.taskName}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                )
                StatusBadge(task.status.name)
            }
            if (!task.taskDescription.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = task.taskDescription ?: "", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Tokens: ${task.tokensUsed}", style = MaterialTheme.typography.labelSmall)
                Text(text = "Latency: ${task.latencyMs ?: 0}ms", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

private data class FindingConflict(
    val category: String,
    val firstFinding: String,
    val secondFinding: String,
    val reason: String
)

private fun detectFindingConflicts(findings: List<ResearchFinding>): List<FindingConflict> {
    val conflicts = mutableListOf<FindingConflict>()

    findings.forEachIndexed { firstIndex, first ->
        for (second in findings.drop(firstIndex + 1)) {
            if (first.findingCategory != second.findingCategory) continue

            val firstText = "${first.findingTitle} ${first.findingContent}".lowercase()
            val secondText = "${second.findingTitle} ${second.findingContent}".lowercase()
            val oppositeStance = hasPositivePosition(firstText) && hasNegativePosition(secondText) ||
                hasNegativePosition(firstText) && hasPositivePosition(secondText)

            val oneIsUnresolved = first.evidenceType == EvidenceType.UNRESOLVED_QUESTION ||
                second.evidenceType == EvidenceType.UNRESOLVED_QUESTION

            if (oppositeStance) {
                conflicts += FindingConflict(
                    category = first.findingCategory.label,
                    firstFinding = first.findingTitle,
                    secondFinding = second.findingTitle,
                    reason = "Sources appear to state opposing positive and negative positions."
                )
            } else if (oneIsUnresolved) {
                val hasEstablishedEvidence = first.evidenceType == EvidenceType.ESTABLISHED_EVIDENCE ||
                    second.evidenceType == EvidenceType.ESTABLISHED_EVIDENCE
                if (hasEstablishedEvidence) {
                    conflicts += FindingConflict(
                        category = first.findingCategory.label,
                        firstFinding = first.findingTitle,
                        secondFinding = second.findingTitle,
                        reason = "Established evidence is accompanied by an unresolved or insufficient claim."
                    )
                }
            }
        }
    }

    return conflicts.distinctBy {
        "${it.category}|${it.firstFinding}|${it.secondFinding}"
    }
}

private fun hasPositivePosition(text: String): Boolean {
    val positiveTerms = listOf(
        "can contribute", "advantage", "benefit", "opportunity", "support", "feasible",
        "improve", "reduces", "low-carbon", "positive"
    )
    return positiveTerms.any { text.contains(it) }
}

private fun hasNegativePosition(text: String): Boolean {
    val negativeTerms = listOf(
        "challenge", "risk", "limitation", "constraint", "barrier", "unresolved",
        "insufficient", "cost", "difficult", "gap", "conflict", "prerequisite"
    )
    return negativeTerms.any { text.contains(it) }
}

@Composable
private fun ConflictReviewCard(conflict: FindingConflict) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NuclearAmber.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = conflict.category,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = NuclearAmber,
                        fontWeight = FontWeight.Bold
                    )
                )
                StatusBadge("REVIEW")
            }
            Text(
                text = "${conflict.firstFinding} vs ${conflict.secondFinding}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = conflict.reason,
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )
        }
    }
}

@Composable
fun FindingRowCard(
    finding: ResearchFinding,
    researchViewModel: ResearchViewModel
) {
    val claimReviews by researchViewModel.claimReviews.collectAsState()
    val savedReview = claimReviews[finding.uuid]
    var reviewStatus by remember(finding.uuid) {
        mutableStateOf(savedReview?.status ?: ClaimReviewStatus.NEEDS_REVIEW)
    }
    var showReview by remember(finding.uuid) { mutableStateOf(false) }
    var reviewerNote by remember(finding.uuid) { mutableStateOf(savedReview?.note.orEmpty()) }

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
                Text(
                    text = finding.findingTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
                )
                CategoryChip(finding.findingCategory.label)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = finding.findingContent,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(10.dp))
            EvidenceQualityRow(
                confidenceScore = finding.confidenceScore,
                evidenceType = finding.evidenceType,
                source = finding.source
            )

            if (!finding.sourceExcerpt.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${finding.sourceExcerpt}\"",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }

            if (finding.source != null) {
                Spacer(modifier = Modifier.height(8.dp))
                SourceVerificationCard(source = finding.source)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(reviewStatus.label)
                TextButton(onClick = { showReview = !showReview }) {
                    Text(
                        text = if (showReview) "Close Review" else "Add Claim Review",
                        color = AtomicCyan
                    )
                }
            }

            if (showReview) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        ClaimReviewStatus.APPROVED,
                        ClaimReviewStatus.NEEDS_REVISION,
                        ClaimReviewStatus.REJECTED
                    ).forEach { status ->
                        FilterChip(
                            selected = reviewStatus == status,
                            onClick = { reviewStatus = status },
                            label = { Text(status.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (status) {
                                    ClaimReviewStatus.APPROVED -> NuclearGreen
                                    ClaimReviewStatus.REJECTED -> ErrorRed
                                    else -> NuclearAmber
                                },
                                selectedLabelColor = DarkBackground,
                                containerColor = SurfaceDark,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reviewerNote,
                    onValueChange = { reviewerNote = it },
                    label = { Text("Reviewer note or evidence request") },
                    placeholder = { Text("Explain the review decision or cite a needed source") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AtomicCyan,
                        unfocusedBorderColor = CardBorder
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        researchViewModel.saveClaimReview(
                            findingUuid = finding.uuid,
                            status = reviewStatus,
                            note = reviewerNote
                        )
                        showReview = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = reviewerNote.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AtomicCyan,
                        contentColor = DarkBackground
                    )
                ) {
                    Text("Save Claim Review")
                }
            }
        }
    }
}
