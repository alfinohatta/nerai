package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.LcoeCalculatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LcoeCalculatorScreen(
    viewModel: LcoeCalculatorViewModel,
    onBack: () -> Unit
) {
    val occ by viewModel.overnightCapitalCost.collectAsState()
    val discount by viewModel.discountRate.collectAsState()
    val cf by viewModel.capacityFactor.collectAsState()
    val omCost by viewModel.fixedOmCost.collectAsState()
    val fuelCost by viewModel.fuelCost.collectAsState()

    val result = viewModel.calculateLcoe()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("LCOE Financial Calculator", style = MaterialTheme.typography.titleLarge) },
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
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = AtomicCyan)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "CALCULATED LCOE",
                                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "\$${result.lcoeDollarsPerMwh.toInt()} / MWh",
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Capital Component", style = MaterialTheme.typography.labelSmall)
                            Text("\$${result.capitalCostComponent.toInt()}/MWh", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("O&M Component", style = MaterialTheme.typography.labelSmall)
                            Text("\$${result.omCostComponent.toInt()}/MWh", style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Fuel Component", style = MaterialTheme.typography.labelSmall)
                            Text("\$${result.fuelCostComponent.toInt()}/MWh", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2D LCOE Sensitivity Heatmap Matrix Card
            LcoeSensitivityHeatmapCard(currentOcc = occ, currentDiscount = discount)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "ECONOMIC ASSUMPTION SLIDERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(12.dp))

            LcoeSliderCard(
                title = "Overnight Capital Cost (OCC)",
                value = occ,
                unit = "\$/kW",
                minRange = 2500f,
                maxRange = 8500f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updateOvernightCapitalCost(it) }
            )

            LcoeSliderCard(
                title = "Discount Rate (WACC)",
                value = discount,
                unit = "%",
                minRange = 3f,
                maxRange = 12f,
                accentColor = NuclearAmber,
                onValueChange = { viewModel.updateDiscountRate(it) }
            )

            LcoeSliderCard(
                title = "Capacity Factor",
                value = cf,
                unit = "%",
                minRange = 60f,
                maxRange = 98f,
                accentColor = NuclearGreen,
                onValueChange = { viewModel.updateCapacityFactor(it) }
            )

            LcoeSliderCard(
                title = "Fixed O&M Cost",
                value = omCost,
                unit = "\$/kW-yr",
                minRange = 40f,
                maxRange = 150f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updateFixedOmCost(it) }
            )

            LcoeSliderCard(
                title = "Nuclear Fuel Cost",
                value = fuelCost,
                unit = "\$/MWh",
                minRange = 5f,
                maxRange = 25f,
                accentColor = NuclearAmber,
                onValueChange = { viewModel.updateFuelCost(it) }
            )
        }
    }
}

@Composable
fun LcoeSensitivityHeatmapCard(currentOcc: Float, currentDiscount: Float) {
    val occValues = listOf(3500f, 4500f, 5500f, 6500f)
    val discountValues = listOf(5f, 7f, 9f, 11f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "LCOE SENSITIVITY MATRIX (\$/MWh)",
                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("CapEx \\ WACC", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted), modifier = Modifier.weight(1.2f))
                    discountValues.forEach { d ->
                        Text("${d.toInt()}%", style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                    }
                }

                // Heatmap Rows
                occValues.forEach { occ ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("\$${occ.toInt()}/kW", style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary), modifier = Modifier.weight(1.2f))
                        discountValues.forEach { d ->
                            val estimatedLcoe = (occ * (d / 100f) * 0.12f + 25f).toInt()
                            val cellColor = when {
                                estimatedLcoe <= 60 -> NuclearGreen
                                estimatedLcoe <= 80 -> NuclearAmber
                                else -> ErrorRed
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(cellColor.copy(alpha = 0.20f))
                                    .border(1.dp, cellColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("\$$estimatedLcoe", style = MaterialTheme.typography.labelSmall.copy(color = cellColor, fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LcoeSliderCard(
    title: String,
    value: Float,
    unit: String,
    minRange: Float,
    maxRange: Float,
    accentColor: androidx.compose.ui.graphics.Color,
    onValueChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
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
                valueRange = minRange..maxRange,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
            )
        }
    }
}
