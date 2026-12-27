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
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.components.StatusBadge
import com.nera.nerai.ui.theme.*

data class SmrReactorTech(
    val name: String,
    val vendor: String,
    val powerOutput: String,
    val reactorType: String,
    val coolant: String,
    val licensingStatus: String,
    val description: String
)

data class LifecycleStage(
    val stageNumber: Int,
    val title: String,
    val duration: String,
    val leadAgency: String
)

data class GanttPhase(
    val phaseName: String,
    val startMonth: Int,
    val durationMonths: Int,
    val color: Color
)

private val LIFECYCLE_STAGES = listOf(
    LifecycleStage(1, "Feasibility Study & AMDAL Site Selection", "18-24 Months", "Ministry of Energy & BAPETEN"),
    LifecycleStage(2, "Regulatory Licensing & Construction Permit", "24-36 Months", "Nuclear Regulatory Authority (BAPETEN / NRC)"),
    LifecycleStage(3, "Factory Module Fabrication & Heavy Transport", "18-24 Months", "Certified SMR Vendor Factory"),
    LifecycleStage(4, "Site Assembly & Functional Systems Testing", "12-18 Months", "EPC Contractor & Utility Owner"),
    LifecycleStage(5, "Commercial Operation & Load-Following Grid Service", "60 Years", "Grid System Operator & Utility"),
    LifecycleStage(6, "Decommissioning & Deep Geological Storage (DGR)", "10-15 Years", "National Waste Management Agency")
)

private val GANTT_PHASES = listOf(
    GanttPhase("Site Prep & AMDAL", 0, 12, AtomicCyan),
    GanttPhase("Factory Module Fab", 12, 12, NuclearAmber),
    GanttPhase("Module Transport", 24, 6, NuclearGreen),
    GanttPhase("Site Assembly", 30, 8, AtomicCyan),
    GanttPhase("Cold/Hot Testing", 38, 6, NuclearAmber),
    GanttPhase("COD Grid Synchronize", 44, 4, NuclearGreen)
)

private val SMR_CATALOG = listOf(
    SmrReactorTech(
        name = "NuScale VOYGR-6",
        vendor = "NuScale Power (USA)",
        powerOutput = "77 MWe per module (462 MWe total)",
        reactorType = "Pressurized Water Reactor (PWR)",
        coolant = "Light Water (Natural Circulation)",
        licensingStatus = "NRC Certified (USA)",
        description = "Standardized small modular reactor utilizing natural convection for passive cooling without electrical power requirements."
    ),
    SmrReactorTech(
        name = "Westinghouse AP300",
        vendor = "Westinghouse Electric (USA)",
        powerOutput = "300 MWe (900 MWth)",
        reactorType = "Single-loop Advanced PWR",
        coolant = "Light Water",
        licensingStatus = "Licensing Underway",
        description = "Scaled-down single-loop derivative of the proven AP1000, leveraging identical passive safety systems and fuel design."
    ),
    SmrReactorTech(
        name = "GE Hitachi BWRX-300",
        vendor = "GE Hitachi Nuclear Energy",
        powerOutput = "300 MWe",
        reactorType = "Boiling Water Reactor (BWR)",
        coolant = "Light Water (Natural Circulation)",
        licensingStatus = "Selected for OPG Darlington",
        description = "Tenth-generation boiling water reactor design engineered for lower capital cost per megawatt and passive safety."
    ),
    SmrReactorTech(
        name = "Rolls-Royce SMR",
        vendor = "Rolls-Royce SMR (UK)",
        powerOutput = "470 MWe",
        reactorType = "Modular PWR",
        coolant = "Light Water",
        licensingStatus = "UK GDA Step 2",
        description = "Turnkey modular nuclear power plant design engineered with factory-built modules to minimize site construction time."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmrExplorerScreen(
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("SMR Technology Explorer", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                SmrGanttTimelineCard()
            }

            item {
                SmrLifecycleRoadmapCard()
            }

            item {
                Text(
                    text = "FEATURED SMR REACTOR DESIGNS",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
                )
            }

            items(SMR_CATALOG) { reactor ->
                SmrReactorCard(reactor = reactor)
            }
        }
    }
}

@Composable
fun SmrGanttTimelineCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, NuclearAmber.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "48-MONTH MODULAR CONSTRUCTION GANTT TIMELINE",
                style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GANTT_PHASES.forEach { phase ->
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(phase.phaseName, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = TextPrimary))
                            Text("M${phase.startMonth} - M${phase.startMonth + phase.durationMonths}", style = MaterialTheme.typography.labelSmall.copy(color = phase.color))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(DarkBackground)
                        ) {
                            Spacer(modifier = Modifier.fillMaxWidth(phase.startMonth / 48f))
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((phase.durationMonths / (48f - phase.startMonth)).coerceIn(0.05f, 1f))
                                    .background(phase.color)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmrLifecycleRoadmapCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Timeline, contentDescription = null, tint = AtomicCyan)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SMR PLANT DEPLOYMENT LIFECYCLE ROADMAP",
                    style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LIFECYCLE_STAGES.forEach { stage ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(AtomicCyan.copy(alpha = 0.15f))
                            .border(1.dp, AtomicCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${stage.stageNumber}", style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = stage.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = TextPrimary))
                        Text(text = "${stage.duration} | ${stage.leadAgency}", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    }
                }
            }
        }
    }
}

@Composable
fun SmrReactorCard(reactor: SmrReactorTech) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = reactor.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
                )
                StatusBadge(reactor.licensingStatus)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = "Vendor: ${reactor.vendor}", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryChip(reactor.powerOutput)
                CategoryChip(reactor.reactorType)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = reactor.description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
