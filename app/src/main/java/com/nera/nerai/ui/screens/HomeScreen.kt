package com.nera.nerai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nera.nerai.data.model.ChangeFeedKind
import com.nera.nerai.data.model.ResearchCategory
import com.nera.nerai.data.model.ResearchChangeFeedItem
import com.nera.nerai.data.model.ResearchSession
import com.nera.nerai.ui.components.*
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.ResearchListUiState
import com.nera.nerai.ui.viewmodel.ResearchViewModel

private data class ToolShortcut(
    val title: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    researchViewModel: ResearchViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToComparison: () -> Unit = {},
    onSessionClick: (String) -> Unit,
    onNavigateToReadinessCalculator: () -> Unit = {},
    onNavigateToSmrExplorer: () -> Unit = {},
    onNavigateToEnergySim: () -> Unit = {},
    onNavigateToRegulatoryChecklist: () -> Unit = {},
    onNavigateToDiagramInspector: () -> Unit = {},
    onNavigateToLcoeCalculator: () -> Unit = {},
    onNavigateToHaleuTracker: () -> Unit = {},
    onNavigateToPeerReviewMatrix: () -> Unit = {},
    onNavigateToTranslator: () -> Unit = {},
    onNavigateToDecommissioning: () -> Unit = {},
    onNavigateToFaultSimulator: () -> Unit = {},
    onNavigateToSafeguardsAssessment: () -> Unit = {},
    onNavigateToScenarioBrief: () -> Unit = {},
    onNavigateToSourceLibrary: () -> Unit = {},
    onNavigateToCitationGraph: () -> Unit = {},
    onNavigateToPatentSearch: () -> Unit = {},
    onNavigateToCoreKinetics: () -> Unit = {},
    onNavigateToCacheAnalytics: () -> Unit = {},
    onNavigateToGapAnalysis: () -> Unit = {},
    onNavigateToAccidentEstimator: () -> Unit = {},
    onNavigateToRefuelingScheduler: () -> Unit = {},
    onNavigateToFinancingTool: () -> Unit = {},
    onNavigateToPowerPeaking: () -> Unit = {},
    onNavigateToDiscrepancyResolver: () -> Unit = {},
    onNavigateToEncryptedVault: () -> Unit = {},
    onNavigateToReplayAnalytics: () -> Unit = {},
    onNavigateToTokenHeatmap: () -> Unit = {},
    onNavigateToCogeneration: () -> Unit = {},
    onNavigateToLicensingPredictor: () -> Unit = {},
    onNavigateToMicroreactor: () -> Unit = {},
    onNavigateToDecayHeat: () -> Unit = {},
    onNavigateToSupplyChain: () -> Unit = {},
    onNavigateToCyberSecurity: () -> Unit = {},
    onNavigateToLoadFollowing: () -> Unit = {},
    onNavigateToDataCenterTool: () -> Unit = {},
    onNavigateToSarGenerator: () -> Unit = {},
    onNavigateToFnpp: () -> Unit = {},
    onNavigateToSubchannel: () -> Unit = {},
    onNavigateToTransmutation: () -> Unit = {},
    onNavigateToEmbrittlement: () -> Unit = {},
    onNavigateToSessionDiff: () -> Unit = {}
) {
    val listState by researchViewModel.listState.collectAsState()
    val changeFeed by researchViewModel.changeFeed.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf<ResearchCategory?>(null) }
    var showToolRegistryDrawer by remember { mutableStateOf(false) }

    val tools = listOf(
        ToolShortcut("Readiness Index", Icons.Default.Assessment, AtomicCyan, onNavigateToReadinessCalculator),
        ToolShortcut("SMR Catalog", Icons.Default.Science, NuclearAmber, onNavigateToSmrExplorer),
        ToolShortcut("Session Diff", Icons.Default.Compare, AtomicCyan, onNavigateToSessionDiff),
        ToolShortcut("Fast Transmutation", Icons.Default.DeleteSweep, NuclearGreen, onNavigateToTransmutation),
        ToolShortcut("RPV Embrittlement", Icons.Default.Shield, AtomicCyan, onNavigateToEmbrittlement),
        ToolShortcut("Floating SMR", Icons.Default.DirectionsBoat, AtomicCyan, onNavigateToFnpp),
        ToolShortcut("Subchannel Flow", Icons.Default.WaterDrop, NuclearGreen, onNavigateToSubchannel),
        ToolShortcut("AI Data Center", Icons.Default.Memory, AtomicCyan, onNavigateToDataCenterTool),
        ToolShortcut("SAR Brief Draft", Icons.Default.Description, NuclearGreen, onNavigateToSarGenerator),
        ToolShortcut("Cyber Security", Icons.Default.Security, ErrorRed, onNavigateToCyberSecurity),
        ToolShortcut("Load Following", Icons.Default.Bolt, NuclearGreen, onNavigateToLoadFollowing),
        ToolShortcut("Decay Heat Sim", Icons.Default.LocalFireDepartment, AtomicCyan, onNavigateToDecayHeat),
        ToolShortcut("Supply Chain", Icons.Default.PrecisionManufacturing, NuclearAmber, onNavigateToSupplyChain),
        ToolShortcut("Microreactor Sim", Icons.Default.LocalShipping, NuclearGreen, onNavigateToMicroreactor),
        ToolShortcut("Cogeneration", Icons.Default.LocalFireDepartment, NuclearAmber, onNavigateToCogeneration),
        ToolShortcut("Licensing Roadmap", Icons.Default.Gavel, AtomicCyan, onNavigateToLicensingPredictor),
        ToolShortcut("Token Heatmap", Icons.Default.BarChart, ErrorRed, onNavigateToTokenHeatmap),
        ToolShortcut("Session Replay", Icons.Default.Videocam, AtomicCyan, onNavigateToReplayAnalytics),
        ToolShortcut("Conflict Resolver", Icons.Default.Balance, NuclearGreen, onNavigateToDiscrepancyResolver),
        ToolShortcut("Encrypted Vault", Icons.Default.Lock, AtomicCyan, onNavigateToEncryptedVault),
        ToolShortcut("Diagram Inspector", Icons.Default.Schema, AtomicCyan, onNavigateToDiagramInspector),
        ToolShortcut("Project Financing", Icons.Default.AccountBalance, NuclearGreen, onNavigateToFinancingTool),
        ToolShortcut("Power Peaking", Icons.Default.GridOn, NuclearAmber, onNavigateToPowerPeaking),
        ToolShortcut("Gap Analysis", Icons.Default.FindInPage, NuclearAmber, onNavigateToGapAnalysis),
        ToolShortcut("Refueling Scheduler", Icons.Default.Autorenew, AtomicCyan, onNavigateToRefuelingScheduler),
        ToolShortcut("Accident Risk", Icons.Default.Warning, ErrorRed, onNavigateToAccidentEstimator),
        ToolShortcut("Core Physics", Icons.Default.ElectricBolt, NuclearGreen, onNavigateToCoreKinetics),
        ToolShortcut("Cache Analytics", Icons.Default.Cached, AtomicCyan, onNavigateToCacheAnalytics),
        ToolShortcut("Citation Graph", Icons.Default.BubbleChart, AtomicCyan, onNavigateToCitationGraph),
        ToolShortcut("Patent Search", Icons.Default.Gavel, NuclearAmber, onNavigateToPatentSearch),
        ToolShortcut("Grid Simulator", Icons.Default.Bolt, NuclearGreen, onNavigateToEnergySim),
        ToolShortcut("LCOE Cost", Icons.Default.AttachMoney, NuclearAmber, onNavigateToLcoeCalculator),
        ToolShortcut("HALEU Fuel", Icons.Default.LocalShipping, AtomicCyan, onNavigateToHaleuTracker),
        ToolShortcut("IAEA Roadmap", Icons.Default.Gavel, AtomicCyan, onNavigateToRegulatoryChecklist),
        ToolShortcut("Peer Review", Icons.AutoMirrored.Filled.MenuBook, NuclearAmber, onNavigateToPeerReviewMatrix),
        ToolShortcut("Translator", Icons.Default.Translate, NuclearGreen, onNavigateToTranslator),
        ToolShortcut("Waste Strategy", Icons.Default.DeleteSweep, AtomicCyan, onNavigateToDecommissioning),
        ToolShortcut("IAEA Safeguards", Icons.Default.Security, NuclearGreen, onNavigateToSafeguardsAssessment),
        ToolShortcut("Fault Sandbox", Icons.Default.BugReport, ErrorRed, onNavigateToFaultSimulator)
    )

    val categorizedTools = listOf(
        CategorizedTool("SMR Readiness Index", "5-dimension readiness evaluator", Icons.Default.Assessment, AtomicCyan, "Regulatory, Safety & Waste", onNavigateToReadinessCalculator),
        CategorizedTool("Reactor Core Kinetics", "Point kinetics & reactivity simulator", Icons.Default.ElectricBolt, NuclearGreen, "Reactor Engineering & Physics", onNavigateToCoreKinetics),
        CategorizedTool("Power Peaking Inspector", "2D grid power peaking F_dH inspector", Icons.Default.GridOn, NuclearAmber, "Reactor Engineering & Physics", onNavigateToPowerPeaking),
        CategorizedTool("Subchannel Flow Profiler", "Thermal-hydraulic velocity & DNB margin", Icons.Default.WaterDrop, NuclearGreen, "Reactor Engineering & Physics", onNavigateToSubchannel),
        CategorizedTool("Decay Heat Simulator", "Isotopic decay heat & spent fuel cooling", Icons.Default.LocalFireDepartment, AtomicCyan, "Reactor Engineering & Physics", onNavigateToDecayHeat),
        CategorizedTool("Levelized Cost (LCOE)", "Financial $/MWh energy cost estimator", Icons.Default.AttachMoney, NuclearAmber, "Energy Economics & Grid Integration", onNavigateToLcoeCalculator),
        CategorizedTool("Project Financing Tool", "DSCR, WACC %, and ECA credit guarantees", Icons.Default.AccountBalance, NuclearGreen, "Energy Economics & Grid Integration", onNavigateToFinancingTool),
        CategorizedTool("AI Data Center Matcher", "SMR & Microgrid AI thermal matcher", Icons.Default.Memory, AtomicCyan, "Energy Economics & Grid Integration", onNavigateToDataCenterTool),
        CategorizedTool("Grid Load Following", "Thermal ramp rate & frequency deviation", Icons.Default.Bolt, NuclearGreen, "Energy Economics & Grid Integration", onNavigateToLoadFollowing),
        CategorizedTool("Cyber Security Analyzer", "IAEA NSS No. 33-G digital OT protection", Icons.Default.Security, ErrorRed, "Regulatory, Safety & Waste", onNavigateToCyberSecurity),
        CategorizedTool("SAR Brief Draft Generator", "IAEA SSG-16 Safety Analysis Report drafter", Icons.Default.Description, NuclearGreen, "Regulatory, Safety & Waste", onNavigateToSarGenerator),
        CategorizedTool("Sentry Tracing Spans", "Outbound distributed tracing spans", Icons.Default.Analytics, AtomicCyan, "AI Observability & Verification", { }),
        CategorizedTool("Token Heatmap", "Prompt vs completion token cost breakdown", Icons.Default.BarChart, ErrorRed, "AI Observability & Verification", onNavigateToTokenHeatmap),
        CategorizedTool("Session Replay Sync", "Sentry Session Replay event sync", Icons.Default.Videocam, AtomicCyan, "AI Observability & Verification", onNavigateToReplayAnalytics)
    )

    if (showToolRegistryDrawer) {
        ToolRegistryBottomSheet(
            tools = categorizedTools,
            onDismissRequest = { showToolRegistryDrawer = false }
        )
    }

    Scaffold(
        containerColor = DarkBackground,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToCreate,
                containerColor = AtomicCyan,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                icon = { Icon(Icons.Default.Add, contentDescription = "New Research") },
                text = { Text("New Research Session", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            NeraHeader(
                title = "NERA Intelligence Workspace",
                subtitle = "Nuclear Energy Autonomous AI Research Agent",
                actions = {
                    IconButton(onClick = { showToolRegistryDrawer = true }) {
                        Icon(Icons.Default.GridView, contentDescription = "Tool Drawer", tint = AtomicCyan)
                    }
                    IconButton(onClick = { researchViewModel.loadSessions() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = AtomicCyan)
                    }
                }
            )

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search sessions or research questions...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = TextMuted)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AtomicCyan,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = SurfaceLight,
                    unfocusedContainerColor = SurfaceLight
                )
            )

            // Sleek Horizontal Tool Shortcuts Carousel
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                items(tools) { tool ->
                    Surface(
                        onClick = tool.onClick,
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceLight,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(tool.icon, contentDescription = null, tint = tool.color, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Category Filter Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryFilter == null,
                        onClick = { selectedCategoryFilter = null },
                        label = { Text("All Categories") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AtomicCyan,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceLight,
                            labelColor = TextSecondary
                        )
                    )
                }
                items(ResearchCategory.entries) { category ->
                    FilterChip(
                        selected = selectedCategoryFilter == category,
                        onClick = {
                            selectedCategoryFilter = if (selectedCategoryFilter == category) null else category
                        },
                        label = { Text(category.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AtomicCyan,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceLight,
                            labelColor = TextSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            when (val state = listState) {
                is ResearchListUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AtomicCyan)
                    }
                }
                is ResearchListUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.message,
                            color = ErrorRed,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
                is ResearchListUiState.Success -> {
                    val filteredSessions = state.sessions.filter { session ->
                        val matchesSearch = searchQuery.isBlank() ||
                                session.title.contains(searchQuery, ignoreCase = true) ||
                                session.researchQuestion.contains(searchQuery, ignoreCase = true)
                        val matchesCategory = selectedCategoryFilter == null ||
                                session.researchCategory == selectedCategoryFilter
                        matchesSearch && matchesCategory
                    }

                    if (filteredSessions.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Science,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No matching research sessions",
                                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
                                )
                                Text(
                                    text = "Try adjusting your search query or filters",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            if (changeFeed.isNotEmpty()) {
                                item {
                                    ResearchChangeFeedCard(
                                        items = changeFeed,
                                        onItemClick = onSessionClick
                                    )
                                }
                            }
                            items(filteredSessions) { session ->
                                ResearchSessionItem(session = session, onClick = { onSessionClick(session.uuid) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResearchChangeFeedCard(
    items: List<ResearchChangeFeedItem>,
    onItemClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RESEARCH CHANGE FEED",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = AtomicCyan,
                        fontWeight = FontWeight.Bold
                    )
                )
                StatusBadge("${items.size} UPDATES")
            }

            items.take(3).forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onItemClick(item.sessionUuid) }
                        .background(BackgroundLight)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (item.kind) {
                                    ChangeFeedKind.STATUS -> if (item.title.contains("attention")) ErrorRed else NuclearAmber
                                    ChangeFeedKind.EVIDENCE -> NuclearGreen
                                    ChangeFeedKind.SOURCE -> AtomicCyan
                                }
                            )
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = item.sessionTitle,
                            style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.detail,
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResearchSessionItem(
    session: ResearchSession,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryChip(session.researchCategory.label)
                StatusBadge(session.status.value)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = session.title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = session.researchQuestion,
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Target Region: ${session.targetRegion ?: "Global"}",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                )
                Text(
                    text = session.createdAt?.substringBefore("T") ?: "",
                    style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}
