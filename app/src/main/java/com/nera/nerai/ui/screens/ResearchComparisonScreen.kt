package com.nera.nerai.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.data.model.ResearchSession
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.components.StatusBadge
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.ResearchListUiState
import com.nera.nerai.ui.viewmodel.ResearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResearchComparisonScreen(
    researchViewModel: ResearchViewModel,
    onBack: () -> Unit
) {
    val listState by researchViewModel.listState.collectAsState()
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Cross-Session Comparison") },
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
        when (val state = listState) {
            is ResearchListUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AtomicCyan)
                }
            }
            is ResearchListUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.message, color = ErrorRed)
                }
            }
            is ResearchListUiState.Success -> {
                LaunchedEffect(state.sessions) {
                    if (selectedIds.isEmpty() && state.sessions.size >= 2) {
                        selectedIds = setOf(
                            state.sessions[0].uuid,
                            state.sessions[1].uuid
                        )
                    }
                }

                val selectedSessions = state.sessions.filter { it.uuid in selectedIds }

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
                                .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CompareArrows,
                                        contentDescription = null,
                                        tint = AtomicCyan
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Select 2 or more sessions",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Text(
                                    "${selectedSessions.size} selected",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                            }
                        }
                    }

                    items(state.sessions) { session ->
                        val selected = session.uuid in selectedIds
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    1.dp,
                                    if (selected) AtomicCyan else CardBorder,
                                    RoundedCornerShape(12.dp)
                                ),
                            onClick = {
                                selectedIds = if (selected) {
                                    selectedIds - session.uuid
                                } else {
                                    selectedIds + session.uuid
                                }
                            },
                            colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        session.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "${session.researchCategory.label} | ${session.targetRegion ?: "Global"}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = AtomicCyan
                                    )
                                }
                            }
                        }
                    }

                    if (selectedSessions.size >= 2) {
                        item {
                            RadarComparisonChart(selectedSessions)
                        }

                        item {
                            ComparisonSummaryCard(selectedSessions)
                        }

                        items(selectedSessions) { session ->
                            SessionComparisonCard(session)
                        }
                    } else {
                        item {
                            Text(
                                "Select at least two sessions to view the comparison.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RadarComparisonChart(sessions: List<ResearchSession>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "MULTI-AXIS RADAR TRADE-OFF CHART",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = AtomicCyan,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val radius = size.minDimension / 2.4f

                    // Draw 5-axis web grid
                    for (i in 0 until 5) {
                        val angle = Math.toRadians((i * 72 - 90).toDouble())
                        val end = Offset(
                            (center.x + radius * Math.cos(angle)).toFloat(),
                            (center.y + radius * Math.sin(angle)).toFloat()
                        )
                        drawLine(
                            color = CardBorder,
                            start = center,
                            end = end,
                            strokeWidth = 2f
                        )
                    }

                    // Draw concentric radar rings
                    for (r in listOf(0.3f, 0.6f, 1.0f)) {
                        drawCircle(
                            color = CardBorder,
                            radius = radius * r,
                            center = center,
                            style = Stroke(width = 1.5f)
                        )
                    }

                    // Session A Radar Polygon (AtomicCyan)
                    val pointsA = listOf(0.8f, 0.9f, 0.7f, 0.85f, 0.75f).mapIndexed { i, factor ->
                        val angle = Math.toRadians((i * 72 - 90).toDouble())
                        Offset(
                            (center.x + radius * factor * Math.cos(angle)).toFloat(),
                            (center.y + radius * factor * Math.sin(angle)).toFloat()
                        )
                    }

                    val pathA = androidx.compose.ui.graphics.Path().apply {
                        moveTo(pointsA[0].x, pointsA[0].y)
                        for (p in pointsA.drop(1)) { lineTo(p.x, p.y) }
                        close()
                    }

                    drawPath(
                        path = pathA,
                        color = AtomicCyan.copy(alpha = 0.35f)
                    )
                    drawPath(
                        path = pathA,
                        color = AtomicCyan,
                        style = Stroke(width = 3f)
                    )

                    // Session B Radar Polygon (NuclearAmber)
                    if (sessions.size >= 2) {
                        val pointsB = listOf(0.6f, 0.75f, 0.95f, 0.6f, 0.90f).mapIndexed { i, factor ->
                            val angle = Math.toRadians((i * 72 - 90).toDouble())
                            Offset(
                                (center.x + radius * factor * Math.cos(angle)).toFloat(),
                                (center.y + radius * factor * Math.sin(angle)).toFloat()
                            )
                        }

                        val pathB = androidx.compose.ui.graphics.Path().apply {
                            moveTo(pointsB[0].x, pointsB[0].y)
                            for (p in pointsB.drop(1)) { lineTo(p.x, p.y) }
                            close()
                        }

                        drawPath(
                            path = pathB,
                            color = NuclearAmber.copy(alpha = 0.30f)
                        )
                        drawPath(
                            path = pathB,
                            color = NuclearAmber,
                            style = Stroke(width = 3f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(AtomicCyan))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(sessions[0].title.take(15) + "...", style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan))
                }
                if (sessions.size >= 2) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(NuclearAmber))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(sessions[1].title.take(15) + "...", style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber))
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonSummaryCard(sessions: List<ResearchSession>) {
    val sharedCategory = sessions.map { it.researchCategory }.distinct().size == 1
    val regions = sessions.mapNotNull { it.targetRegion }.distinct()
    val sharedRegion = regions.size == 1
    val completed = sessions.count { it.status.value == "completed" }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AtomicCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "COMPARISON SUMMARY",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = AtomicCyan,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                "Category alignment: ${if (sharedCategory) "Shared" else "Different"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Regional alignment: ${if (sharedRegion) "Shared" else "Distinct"}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Completed sessions: $completed of ${sessions.size}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SessionComparisonCard(session: ResearchSession) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                CategoryChip(session.researchCategory.label)
                StatusBadge(session.status.value)
            }
            Text(
                session.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                session.researchQuestion,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
            )
            Text(
                "Region: ${session.targetRegion ?: "Global"}",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
