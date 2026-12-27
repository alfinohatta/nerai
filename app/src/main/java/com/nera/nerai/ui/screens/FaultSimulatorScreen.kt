package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.components.StatusBadge
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.FaultScenario
import com.nera.nerai.ui.viewmodel.FaultSimulatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaultSimulatorScreen(
    viewModel: FaultSimulatorViewModel,
    onBack: () -> Unit
) {
    val scenarios by viewModel.scenarios.collectAsState()

    LaunchedEffect(Unit) {
        try {
            io.sentry.Sentry.captureException(RuntimeException("Sentry Onboarding Verification Test Error [NERA]"))
        } catch (_: Exception) {}
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Sentry Fault Injection & Error Sandbox", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Summary Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BugReport, contentDescription = null, tint = ErrorRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "PROJECT.MD FAULT SCENARIO TESTING (SECTION 6.2)",
                            style = MaterialTheme.typography.labelSmall.copy(color = ErrorRed, fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Demonstrates how Sentry agent tracing observes and recovers from real-world AI failures.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "SIMULATED FAILURE SCENARIOS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(scenarios) { scenario ->
                    FaultScenarioCard(scenario = scenario)
                }
            }
        }
    }
}

@Composable
fun FaultScenarioCard(scenario: FaultScenario) {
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
                CategoryChip(scenario.projectMdCode)
                StatusBadge(scenario.traceStatus)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = scenario.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = "Error: ${scenario.simulatedError}", style = MaterialTheme.typography.bodyMedium.copy(color = ErrorRed))

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = NuclearGreen, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Recovery: ${scenario.sentryRecoveryMechanism}",
                    style = MaterialTheme.typography.labelSmall.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
