package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.CogenerationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CogenerationScreen(
    viewModel: CogenerationViewModel,
    onBack: () -> Unit
) {
    val powerMwth by viewModel.thermalPowerMwth.collectAsState()
    val tempC by viewModel.outletTemperatureC.collectAsState()
    val fractionPct by viewModel.cogenerationThermalFractionPct.collectAsState()

    val result = viewModel.calculateCogeneration()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Nuclear Cogeneration & Industrial Heat", style = MaterialTheme.typography.titleLarge) },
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
                            Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = NuclearAmber)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "COMBINED SYSTEM EFFICIENCY",
                                style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${String.format("%.1f", result.combinedSystemEfficiencyPercentage)}%",
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Clean H2 Yield", style = MaterialTheme.typography.labelSmall)
                            Text("${result.hydrogenProductionTonnesPerYear.toInt()} t / yr", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Desalinated Water", style = MaterialTheme.typography.labelSmall)
                            Text("${result.seawaterDesalinationM3PerDay.toInt()} m³/day", style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("CO2 Avoided", style = MaterialTheme.typography.labelSmall)
                            Text("${(result.co2EmissionsAvoidedTonnesPerYear / 1000).toInt()}k t / yr", style = MaterialTheme.typography.titleMedium.copy(color = NuclearGreen, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "THERMAL & COGENERATION PARAMETERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            CogenSliderCard(
                title = "Reactor Thermal Output (MWth)",
                value = powerMwth,
                unit = "MWth",
                maxRange = 2000f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updatePowerMwth(it) }
            )

            CogenSliderCard(
                title = "Coolant Outlet Temperature",
                value = tempC,
                unit = "°C",
                maxRange = 950f,
                accentColor = NuclearAmber,
                onValueChange = { viewModel.updateTemperatureC(it) }
            )

            CogenSliderCard(
                title = "Process Heat Cogeneration Split",
                value = fractionPct,
                unit = "%",
                maxRange = 80f,
                accentColor = NuclearGreen,
                onValueChange = { viewModel.updateThermalFraction(it) }
            )
        }
    }
}

@Composable
fun CogenSliderCard(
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
