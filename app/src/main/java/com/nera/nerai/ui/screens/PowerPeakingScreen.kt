package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.FuelAssemblyFlux
import com.nera.nerai.ui.viewmodel.PowerPeakingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PowerPeakingScreen(
    viewModel: PowerPeakingViewModel,
    onBack: () -> Unit
) {
    val assemblies by viewModel.assemblies.collectAsState()
    val result = viewModel.calculatePeaking()

    var selectedAssembly by remember { mutableStateOf<FuelAssemblyFlux?>(null) }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Reactor Core Power Peaking & Flux Grid", style = MaterialTheme.typography.titleLarge) },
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
        ) {
            // Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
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
                            Icon(Icons.Default.GridOn, contentDescription = null, tint = AtomicCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "PEAK RADIAL FACTOR (F_ΔH)",
                                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = String.format("%.2f", result.peakRadialFactorFdH),
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Thermal Margin: ${result.thermalMarginStatus}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = if (result.thermalMarginStatus.contains("Normal")) NuclearGreen else ErrorRed,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Peak Heat Flux (Fq)", style = MaterialTheme.typography.labelSmall)
                            Text(String.format("%.2f", result.peakHeatFluxFq), style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Hot Channel Temp", style = MaterialTheme.typography.labelSmall)
                            Text("${result.hotChannelTempC.toInt()} °C", style = MaterialTheme.typography.titleMedium.copy(color = ErrorRed, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Radial Limit", style = MaterialTheme.typography.labelSmall)
                            Text("1.65", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            // Tapped Assembly Inspection Tooltip Card
            selectedAssembly?.let { assembly ->
                val linearPowerKwFt = assembly.powerPeakingFactor * 8.2f
                val cladTempC = 310f + (assembly.powerPeakingFactor * 25f)
                val vel = 4.2f + (assembly.powerPeakingFactor * 0.5f)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .border(1.dp, NuclearAmber.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceLight)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ASSEMBLY ${assembly.assemblyId} LOCALIZED INSPECTION",
                                style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                            )
                            IconButton(onClick = { selectedAssembly = null }, modifier = Modifier.size(20.dp)) {
                                Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = NuclearAmber)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Linear Power", style = MaterialTheme.typography.labelSmall)
                                Text("${String.format("%.1f", linearPowerKwFt)} kW/ft", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                            }
                            Column {
                                Text("Clad Temp", style = MaterialTheme.typography.labelSmall)
                                Text("${cladTempC.toInt()} °C", style = MaterialTheme.typography.titleMedium.copy(color = ErrorRed, fontWeight = FontWeight.Bold))
                            }
                            Column {
                                Text("Coolant Velocity", style = MaterialTheme.typography.labelSmall)
                                Text("${String.format("%.1f", vel)} m/s", style = MaterialTheme.typography.titleMedium.copy(color = NuclearGreen, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "TAP ASSEMBLY TO INSPECT FLUX (4x4 QUADRANT)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(assemblies) { assembly ->
                    AssemblyGridItem(
                        assembly = assembly,
                        isSelected = assembly.assemblyId == selectedAssembly?.assemblyId,
                        onClick = { selectedAssembly = assembly }
                    )
                }
            }
        }
    }
}

@Composable
fun AssemblyGridItem(
    assembly: FuelAssemblyFlux,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = when {
        assembly.isHotSpot -> ErrorRed.copy(alpha = 0.15f)
        assembly.powerPeakingFactor >= 1.45f -> NuclearAmber.copy(alpha = 0.15f)
        else -> AtomicCyan.copy(alpha = 0.10f)
    }

    val textColor = when {
        assembly.isHotSpot -> ErrorRed
        assembly.powerPeakingFactor >= 1.45f -> NuclearAmber
        else -> AtomicCyan
    }

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(
                if (isSelected) 2.dp else 1.dp,
                if (isSelected) AtomicCyan else textColor.copy(alpha = 0.4f),
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = assembly.assemblyId,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = TextPrimary)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = String.format("%.2f", assembly.powerPeakingFactor),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = textColor)
            )
        }
    }
}
