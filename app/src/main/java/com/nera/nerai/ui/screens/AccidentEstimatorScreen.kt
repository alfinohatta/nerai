package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.AccidentEstimatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccidentEstimatorScreen(
    viewModel: AccidentEstimatorViewModel,
    onBack: () -> Unit
) {
    val powerMwth by viewModel.coreThermalPowerMwth.collectAsState()
    val pressureMargin by viewModel.containmentPressureMargin.collectAsState()
    val coolingDegradation by viewModel.passiveCoolingDegradation.collectAsState()

    val result = viewModel.calculateEstimate()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Severe Accident & Source Term Estimator", style = MaterialTheme.typography.titleLarge) },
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
            // Summary Banner Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = NuclearAmber)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CONTAINMENT BOUNDARY STATUS",
                                style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = result.containmentIntegrityStatus,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (result.containmentIntegrityStatus.contains("Intact")) NuclearGreen else ErrorRed,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("I-131 Release Fraction", style = MaterialTheme.typography.labelSmall)
                            Text("${String.format("%.2f", result.iodine131ReleaseFraction)}%", style = MaterialTheme.typography.titleMedium.copy(color = ErrorRed, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Cs-137 Release Fraction", style = MaterialTheme.typography.labelSmall)
                            Text("${String.format("%.2f", result.cesium137ReleaseFraction)}%", style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Buffer Radius", style = MaterialTheme.typography.labelSmall)
                            Text("${String.format("%.1f", result.recommendedBufferKm)} km", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ACCIDENT SIMULATION PARAMETERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            AccidentSliderCard(
                title = "Core Thermal Power Output",
                value = powerMwth,
                unit = "MWth",
                maxRange = 3000f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updatePowerMwth(it) }
            )

            AccidentSliderCard(
                title = "Containment Pressure Margin",
                value = pressureMargin,
                unit = "%",
                maxRange = 100f,
                accentColor = NuclearGreen,
                onValueChange = { viewModel.updatePressureMargin(it) }
            )

            AccidentSliderCard(
                title = "Passive Cooling Degradation",
                value = coolingDegradation,
                unit = "%",
                maxRange = 100f,
                accentColor = ErrorRed,
                onValueChange = { viewModel.updateCoolingDegradation(it) }
            )
        }
    }
}

@Composable
fun AccidentSliderCard(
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
                valueRange = 0f..maxRange,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
            )
        }
    }
}
