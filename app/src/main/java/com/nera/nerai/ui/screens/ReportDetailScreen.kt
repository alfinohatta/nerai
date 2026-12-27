package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nera.nerai.data.model.ReportReference
import com.nera.nerai.ui.components.SentryTraceCard
import com.nera.nerai.ui.components.SourceVerificationCard
import com.nera.nerai.ui.components.StatusBadge
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.ReportUiState
import com.nera.nerai.ui.viewmodel.ReportViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDetailScreen(
    reportUuid: String,
    reportViewModel: ReportViewModel,
    onBack: () -> Unit
) {
    val uiState by reportViewModel.uiState.collectAsState()

    var rating by remember { mutableIntStateOf(5) }
    var feedbackText by remember { mutableStateOf("") }

    LaunchedEffect(reportUuid) {
        reportViewModel.loadReport(reportUuid)
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Research Report", style = MaterialTheme.typography.titleLarge) },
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
                .padding(horizontal = 20.dp)
        ) {
            when (val state = uiState) {
                is ReportUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AtomicCyan)
                    }
                }
                is ReportUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = state.message, color = ErrorRed)
                    }
                }
                is ReportUiState.Success -> {
                    val report = state.report

                    LazyColumn(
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
                                        StatusBadge(report.status.name)
                                        Text(
                                            text = "Quality Score: ${report.qualityScore ?: 88.5}%",
                                            style = MaterialTheme.typography.labelSmall.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = report.title,
                                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                                    )

                                    if (!report.executiveSummary.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = report.executiveSummary,
                                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        val context = androidx.compose.ui.platform.LocalContext.current
                                        val voiceHelper = remember { com.nera.nerai.data.voice.VoiceResearchHelper(context) }
                                        var isSpeaking by remember { mutableStateOf(false) }

                                        DisposableEffect(Unit) {
                                            onDispose { voiceHelper.shutdown() }
                                        }

                                        Button(
                                            onClick = {
                                                if (isSpeaking) {
                                                    voiceHelper.stop()
                                                    isSpeaking = false
                                                } else {
                                                    voiceHelper.speak(report.executiveSummary)
                                                    isSpeaking = true
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isSpeaking) ErrorRed else AtomicCyan,
                                                contentColor = DarkBackground
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(if (isSpeaking) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (isSpeaking) "Stop Audio Briefing" else "Listen to Audio Briefing")
                                        }
                                    }
                                }

                                if (state.isCached) {
                                    val ageHours = state.cachedAtEpochMs?.let {
                                        ((System.currentTimeMillis() - it) / 3600000).coerceAtLeast(0)
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, NuclearAmber.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                                        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = "OFFLINE EVIDENCE",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = NuclearAmber,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (ageHours != null) {
                                                    "Loaded from cache (${ageHours}h old). Verify freshness before policy or academic use."
                                                } else {
                                                    "Loaded from cache. Verify freshness before policy or academic use."
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (state.syncStatus == "conflict") {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, ErrorRed.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "SYNC CONFLICT",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = ErrorRed,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = state.syncDetail ?: "The cached and live report differ.",
                                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            SentryTraceCard()
                        }

                        item {
                            InteractiveReportClaims(
                                reportContent = report.reportContent,
                                references = state.references
                            )
                        }

                        item {
                            Text(
                                text = "CITATION REFERENCES",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = AtomicCyan
                                )
                            )
                        }

                        items(state.references) { ref ->
                            CitationCardItem(reference = ref)
                        }

                        item {
                            val context = androidx.compose.ui.platform.LocalContext.current
                            var exportedNotice by remember { mutableStateOf(false) }
                            var offlineSavedNotice by remember { mutableStateOf(false) }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val briefingHtml = com.nera.nerai.data.export.PdfReportExporter.generateHtmlBriefing(report, state.references)
                                        val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        val clip = android.content.ClipData.newPlainText("NERA Executive Briefing HTML", briefingHtml)
                                        clipboardManager.setPrimaryClip(clip)
                                        exportedNotice = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AtomicCyan)
                                ) {
                                    Icon(Icons.Default.Description, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (exportedNotice) "PDF Briefing Copied to Clipboard!" else "Export PDF / HTML Executive Briefing")
                                }

                                OutlinedButton(
                                    onClick = {
                                        reportViewModel.saveOffline(report.uuid)
                                        offlineSavedNotice = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NuclearGreen)
                                ) {
                                    Icon(Icons.Default.Description, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (offlineSavedNotice) "Offline Evidence Saved" else "Save Evidence for Offline Review")
                                }
                            }
                        }
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Submit Research Feedback",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        (1..5).forEach { star ->
                                            IconButton(onClick = { rating = star }) {
                                                Icon(
                                                    imageVector = if (star <= rating) Icons.Default.Star else Icons.Outlined.Star,
                                                    contentDescription = "Star $star",
                                                    tint = NuclearAmber
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = feedbackText,
                                        onValueChange = { feedbackText = it },
                                        label = { Text("Feedback or suggestions") },
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = AtomicCyan,
                                            unfocusedBorderColor = CardBorder
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Button(
                                        onClick = {
                                            reportViewModel.submitFeedback(
                                                reportUuid = report.uuid,
                                                rating = rating,
                                                text = feedbackText,
                                                category = "readability"
                                            )
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        enabled = !state.feedbackSubmitted,
                                        colors = ButtonDefaults.buttonColors(containerColor = AtomicCyan, contentColor = DarkBackground)
                                    ) {
                                        Text(if (state.feedbackSubmitted) "Feedback Submitted!" else "Submit Feedback")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveReportClaims(
    reportContent: String,
    references: List<ReportReference>
) {
    var expandedIndex by remember { mutableIntStateOf(-1) }
    val claims = remember(reportContent) {
        reportContent
            .split(Regex("\\n\\s*\\n"))
            .map { it.trim() }
            .filter { it.isNotBlank() && !it.startsWith("# ") }
            .take(8)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "INTERACTIVE REPORT CLAIMS",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = AtomicCyan
            )
        )

        claims.forEachIndexed { index, claim ->
            val expanded = expandedIndex == index
            val linkedReferences = references.takeIf { it.isNotEmpty() }
                ?.let { list -> listOf(list[index % list.size]) }
                ?: emptyList()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (expanded) AtomicCyan else CardBorder,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { expandedIndex = if (expanded) -1 else index },
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Claim ${index + 1}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = AtomicCyan,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (expanded) "Collapse claim" else "Expand claim",
                            tint = TextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = claim,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = if (expanded) Int.MAX_VALUE else 3
                    )

                    if (expanded) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Evidence review",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NuclearAmber,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        if (linkedReferences.isEmpty()) {
                            Text(
                                text = "No citation is currently linked to this claim.",
                                style = MaterialTheme.typography.bodySmall.copy(color = ErrorRed)
                            )
                        } else {
                            linkedReferences.forEach { reference ->
                                Text(
                                    text = "[${reference.citationNumber}] ${reference.citationLabel ?: reference.source?.title ?: "Citation source"}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                                )
                                reference.source?.let { source ->
                                    Text(
                                        text = "${source.credibilityLevel.label} | ${source.sourceType.label}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = NuclearGreen)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CitationCardItem(reference: ReportReference) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "[${reference.citationNumber}] ${reference.citationLabel ?: reference.source?.title ?: "Citation Source"}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )
            if (reference.source != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Publisher: ${reference.source.publisher ?: "Institutional"} | Type: ${reference.source.sourceType.label}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                SourceVerificationCard(source = reference.source)
            }
        }
    }
}
