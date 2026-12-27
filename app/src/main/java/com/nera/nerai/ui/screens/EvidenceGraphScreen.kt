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
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.data.model.CredibilityLevel
import com.nera.nerai.data.model.ResearchFinding
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.ResearchDetailUiState
import com.nera.nerai.ui.viewmodel.ResearchViewModel

private data class EvidenceNode(
    val label: String,
    val type: String,
    val detail: String,
    val isUnresolved: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvidenceGraphScreen(
    researchViewModel: ResearchViewModel,
    onBack: () -> Unit
) {
    val detailState by researchViewModel.detailState.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Evidence Graph") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        when (val state = detailState) {
            is ResearchDetailUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AtomicCyan)
                }
            }
            is ResearchDetailUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.message, color = ErrorRed)
                }
            }
            is ResearchDetailUiState.Success -> {
                val nodes = remember(state) { buildEvidenceNodes(state.findings) }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, AtomicCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccountTree, contentDescription = null, tint = AtomicCyan)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "SESSION EVIDENCE NETWORK",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = AtomicCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Text(
                                    "${nodes.size} linked nodes for ${state.session.title}",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                                Text(
                                    "Region: ${state.session.targetRegion ?: "Global"}",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    item {
                        EvidenceRelationship(
                            first = state.session.researchCategory.label,
                            relation = "INVESTIGATES",
                            second = state.session.targetRegion ?: "Global"
                        )
                    }

                    items(nodes) { node ->
                        EvidenceNodeCard(node)
                    }
                }
            }
        }
    }
}

private fun buildEvidenceNodes(findings: List<ResearchFinding>): List<EvidenceNode> =
    findings.flatMap { finding ->
        val findingNode = EvidenceNode(
            label = finding.findingTitle,
            type = "FINDING",
            detail = "${finding.findingCategory.label} | ${finding.evidenceType.label}",
            isUnresolved = finding.evidenceType.label.contains("Unresolved", ignoreCase = true)
        )
        val source = finding.source
        val sourceNode = source?.let {
            EvidenceNode(
                label = it.title,
                type = "SOURCE",
                detail = "${it.publisher ?: "Unknown publisher"} | ${it.credibilityLevel.label}",
                isUnresolved = it.credibilityLevel == CredibilityLevel.UNVERIFIED ||
                    it.credibilityLevel == CredibilityLevel.LOW
            )
        }
        listOf(findingNode) + listOfNotNull(sourceNode)
    }.distinctBy { "${it.type}|${it.label}" }

@Composable
private fun EvidenceRelationship(first: String, relation: String, second: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(first, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
            Text(relation, style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber))
            Text(second, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun EvidenceNodeCard(node: EvidenceNode) {
    val accent = if (node.isUnresolved) NuclearAmber else
        if (node.type == "SOURCE") AtomicCyan else NuclearGreen

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = node.type.first().toString(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = DarkBackground,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = node.label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = node.detail,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }
    }
}
