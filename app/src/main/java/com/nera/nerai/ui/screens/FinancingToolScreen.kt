package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.FinancingToolViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinancingToolScreen(
    viewModel: FinancingToolViewModel,
    onBack: () -> Unit
) {
    val debtRatio by viewModel.debtRatioPercentage.collectAsState()
    val interest by viewModel.interestRate.collectAsState()
    val tenor by viewModel.loanTenorYears.collectAsState()
    val guarantee by viewModel.govGuaranteePercentage.collectAsState()

    val result = viewModel.calculateFinancing()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Project Financing & Bankability Tool", style = MaterialTheme.typography.titleLarge) },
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
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = AtomicCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DEBT SERVICE COVERAGE (DSCR)",
                                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "${String.format("%.2f", result.debtServiceCoverageRatio)}x",
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Bankability Rating: ${result.bankabilityRating}",
                        style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Weighted WACC", style = MaterialTheme.typography.labelSmall)
                            Text("${String.format("%.2f", result.waccPercentage)}%", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Annual Debt Service", style = MaterialTheme.typography.labelSmall)
                            Text("\$${result.annualDebtServiceMillion.toInt()}M / yr", style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold))
                        }
                        Column {
                            Text("Project CapEx", style = MaterialTheme.typography.labelSmall)
                            Text("\$${result.totalProjectCapExMillion.toInt()}M", style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "DEBT & LOAN STRUCTURE PARAMETERS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            FinancingSliderCard(
                title = "Debt vs Equity Ratio (Debt %)",
                value = debtRatio,
                unit = "%",
                maxRange = 90f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updateDebtRatio(it) }
            )

            FinancingSliderCard(
                title = "Commercial Loan Interest Rate",
                value = interest,
                unit = "%",
                maxRange = 12f,
                accentColor = NuclearAmber,
                onValueChange = { viewModel.updateInterestRate(it) }
            )

            FinancingSliderCard(
                title = "Loan Tenor (Repayment Duration)",
                value = tenor,
                unit = "Years",
                maxRange = 35f,
                accentColor = NuclearGreen,
                onValueChange = { viewModel.updateLoanTenor(it) }
            )

            FinancingSliderCard(
                title = "Government Loan Guarantee Coverage",
                value = guarantee,
                unit = "%",
                maxRange = 100f,
                accentColor = AtomicCyan,
                onValueChange = { viewModel.updateGovGuarantee(it) }
            )
        }
    }
}

@Composable
fun FinancingSliderCard(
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
