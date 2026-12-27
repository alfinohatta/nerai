package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.SubchannelViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubchannelScreen(
    viewModel: SubchannelViewModel,
    onBack: () -> Unit
) {
    val velocity by viewModel.inletVelocityMetersPerSec.collectAsState()
    val tempC by viewModel.inletTempC.collectAsState()

    val result = viewModel.calculateSubchannel()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Fuel Subchannel Flow Profiler", style = MaterialTheme.typography.titleLarge) },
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
                            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = AtomicCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DNB MARGIN FACTOR",
                                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${String.format("%.2f", result.dnbMarginFactor)}x",
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = result.subchannelFlowStatus,
                        style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Max Coolant Velocity", style = MaterialTheme.typography.labelSmall)
                            Text("${String.format("%.1f", result.maxCoolantVelocityMetersPerSec)} m/s", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Subchannel ΔP", style = MaterialTheme.typography.labelSmall)
                            Text("${result.pressureDropKpa.toInt()} kPa", style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "SUBCHANNEL THERMAL HYDRAULIC PARAMETERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            SubSliderCard(
                title = "Inlet Coolant Velocity (m/s)",
                value = velocity,
                unit = "m/s",
                maxRange = 10f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updateVelocity(it) }
            )

            SubSliderCard(
                title = "Inlet Coolant Temperature (°C)",
                value = tempC,
                unit = "°C",
                maxRange = 340f,
                accentColor = NuclearAmber,
                onValueChange = { viewModel.updateInletTemp(it) }
            )
        }
    }
}

@Composable
fun SubSliderCard(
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
                valueRange = 1f..maxRange,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
            )
        }
    }
}
