package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.LoadFollowingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoadFollowingScreen(
    viewModel: LoadFollowingViewModel,
    onBack: () -> Unit
) {
    val rampCapability by viewModel.smrRampCapabilityPctPerMin.collectAsState()
    val renewablePct by viewModel.renewablePenetrationPct.collectAsState()
    val dropMw by viewModel.abruptDropMw.collectAsState()

    val result = viewModel.calculateLoadFollowing()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Grid Baseline Load-Following Sim", style = MaterialTheme.typography.titleLarge) },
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
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = NuclearGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "GRID FREQUENCY STABILITY",
                                style = MaterialTheme.typography.labelSmall.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${String.format("%.2f", result.gridFrequencyHz)} Hz",
                            style = MaterialTheme.typography.headlineLarge.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = result.gridStabilityStatus,
                        style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("SMR Ramp Rate", style = MaterialTheme.typography.labelSmall)
                            Text("${result.smrPowerRampMwPerMin.toInt()} MW / min", style = MaterialTheme.typography.titleMedium.copy(color = NuclearGreen, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Abrupt Renewable Drop", style = MaterialTheme.typography.labelSmall)
                            Text("${dropMw.toInt()} MW", style = MaterialTheme.typography.titleMedium.copy(color = ErrorRed, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "LOAD-FOLLOWING RAMP PARAMETERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LoadSliderCard(
                title = "SMR Thermal Ramp Capability (%/min)",
                value = rampCapability,
                unit = "%/min",
                maxRange = 10f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updateRampCapability(it) }
            )

            LoadSliderCard(
                title = "Renewable Intermittent Drop (MW)",
                value = dropMw,
                unit = "MW",
                maxRange = 250f,
                accentColor = ErrorRed,
                onValueChange = { viewModel.updateDropMw(it) }
            )
        }
    }
}

@Composable
fun LoadSliderCard(
    title: String,
    value: Float,
    unit: String,
    maxRange: Float,
    accentColor: androidx.compose.ui.graphics.Color,
    onValueChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.weight(1f))
                Text(text = "${value.toInt()} $unit", style = MaterialTheme.typography.titleMedium.copy(color = accentColor, fontWeight = FontWeight.Bold))
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = 0.5f..maxRange,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
            )
        }
    }
}
