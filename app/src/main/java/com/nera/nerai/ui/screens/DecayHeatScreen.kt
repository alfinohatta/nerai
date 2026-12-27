package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.DecayHeatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DecayHeatScreen(
    viewModel: DecayHeatViewModel,
    onBack: () -> Unit
) {
    val burnup by viewModel.fuelBurnupGwd.collectAsState()
    val coolingTime by viewModel.coolingTimeYears.collectAsState()

    val result = viewModel.calculateDecayHeat()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Spent Fuel Decay Heat & Isotopic Sim", style = MaterialTheme.typography.titleLarge) },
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
                                text = "DECAY HEAT OUTPUT (kW/MTU)",
                                style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${String.format("%.2f", result.decayHeatKwPerMtu)} kW",
                            style = MaterialTheme.typography.headlineLarge.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Dry Cask Readiness: ${result.dryCaskStorageReadiness}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (result.dryCaskStorageReadiness.contains("Ready")) NuclearGreen else NuclearAmber,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Radioactivity", style = MaterialTheme.typography.labelSmall)
                            Text("${result.radioactivityKiloCuriesPerMtu.toInt()} kCi / MTU", style = MaterialTheme.typography.titleMedium.copy(color = ErrorRed, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Pool Duration", style = MaterialTheme.typography.labelSmall)
                            Text("${String.format("%.1f", result.poolCoolingYearsRequired)} Years", style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Cooling Time", style = MaterialTheme.typography.labelSmall)
                            Text("${coolingTime.toInt()} Years", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "SPENT FUEL BURNUP PARAMETERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            DecaySliderCard(
                title = "Fuel Discharge Burnup (GWd/MTU)",
                value = burnup,
                unit = "GWd/MTU",
                maxRange = 80f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updateBurnup(it) }
            )

            DecaySliderCard(
                title = "Post-Shutdown Cooling Time",
                value = coolingTime,
                unit = "Years",
                maxRange = 30f,
                accentColor = NuclearAmber,
                onValueChange = { viewModel.updateCoolingTime(it) }
            )
        }
    }
}

@Composable
fun DecaySliderCard(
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
