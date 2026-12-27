package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.MicroreactorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MicroreactorScreen(
    viewModel: MicroreactorViewModel,
    onBack: () -> Unit
) {
    val powerMwe by viewModel.powerOutputMwe.collectAsState()
    val variabilityPct by viewModel.loadVariabilityPct.collectAsState()
    val dieselCost by viewModel.dieselCostPerLiter.collectAsState()

    val result = viewModel.calculateMicroreactor()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Microreactor Off-Grid Simulator", style = MaterialTheme.typography.titleLarge) },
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
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = AtomicCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MICROGRID STABILITY MARGIN",
                                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${String.format("%.1f", result.microgridStabilityIndex)}%",
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Transport Footprint: ${result.transportabilityFootprint}",
                        style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Diesel Displaced", style = MaterialTheme.typography.labelSmall)
                            Text("${String.format("%.1f", result.annualDieselDisplacedLitersMillion)}M L/yr", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Power Cost", style = MaterialTheme.typography.labelSmall)
                            Text("\$${result.microreactorLcoePerMwh.toInt()} / MWh", style = MaterialTheme.typography.titleMedium.copy(color = NuclearGreen, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Core Life", style = MaterialTheme.typography.labelSmall)
                            Text("${result.fuelCoreLifeYears} Years", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "OFF-GRID DEPLOYMENT PARAMETERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            MicroSliderCard(
                title = "Microreactor Capacity (MWe)",
                value = powerMwe,
                unit = "MWe",
                maxRange = 20f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updatePowerMwe(it) }
            )

            MicroSliderCard(
                title = "Microgrid Load Variability",
                value = variabilityPct,
                unit = "%",
                maxRange = 60f,
                accentColor = NuclearAmber,
                onValueChange = { viewModel.updateLoadVariability(it) }
            )

            MicroSliderCard(
                title = "Local Diesel Price",
                value = dieselCost,
                unit = "\$/L",
                maxRange = 3.0f,
                accentColor = NuclearGreen,
                onValueChange = { viewModel.updateDieselCost(it) }
            )
        }
    }
}

@Composable
fun MicroSliderCard(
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
                Text(
                    text = if (unit == "\$/L") "\$${String.format("%.2f", value)} /L" else "${value.toInt()} $unit",
                    style = MaterialTheme.typography.titleMedium.copy(color = accentColor, fontWeight = FontWeight.Bold)
                )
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
