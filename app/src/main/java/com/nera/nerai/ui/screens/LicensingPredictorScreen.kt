package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.LicensingPredictorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicensingPredictorScreen(
    viewModel: LicensingPredictorViewModel,
    onBack: () -> Unit
) {
    val foak by viewModel.isFoakDesign.collectAsState()
    val safety by viewModel.passiveSafetyLevel.collectAsState()
    val amdal by viewModel.siteAmdalCompleted.collectAsState()

    val result = viewModel.predictLicensing()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Licensing Timeline & Risk Predictor", style = MaterialTheme.typography.titleLarge) },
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Gavel, contentDescription = null, tint = AtomicCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ESTIMATED REVIEW DURATION",
                                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${result.estimatedReviewMonths} mos",
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Approval Probability: ${String.format("%.1f", result.approvalProbabilityPercentage)}%",
                        style = MaterialTheme.typography.titleMedium.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Regulatory Risk: ${result.regulatoryRiskRating}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Critical Path: ${result.criticalPathMilestone}",
                        style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "LICENSING CONFIGURATION",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // FOAK Switch
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("First-of-a-Kind (FOAK) Design", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        Text("Unproven FOAK designs require longer initial licensing reviews", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    }
                    Switch(
                        checked = foak,
                        onCheckedChange = { viewModel.toggleFoak() },
                        colors = SwitchDefaults.colors(checkedThumbColor = AtomicCyan)
                    )
                }
            }

            // AMDAL Switch
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Environmental Impact Study (AMDAL) Complete", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        Text("Completed AMDAL accelerates BAPETEN site evaluation approval", style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary))
                    }
                    Switch(
                        checked = amdal,
                        onCheckedChange = { viewModel.toggleAmdal() },
                        colors = SwitchDefaults.colors(checkedThumbColor = NuclearGreen)
                    )
                }
            }
        }
    }
}
