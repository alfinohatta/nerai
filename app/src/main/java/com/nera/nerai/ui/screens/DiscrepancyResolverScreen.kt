package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.components.StatusBadge
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.DiscrepancyItem
import com.nera.nerai.ui.viewmodel.DiscrepancyResolverViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscrepancyResolverScreen(
    viewModel: DiscrepancyResolverViewModel,
    onBack: () -> Unit
) {
    val discrepancies by viewModel.discrepancies.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Literature Discrepancy Resolver", style = MaterialTheme.typography.titleLarge) },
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
                .padding(horizontal = 20.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Balance, contentDescription = null, tint = AtomicCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AUTOMATED CONFLICT RECONCILIATION",
                            style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "NERA reconciles conflicting data points across scientific publications, government roadmaps, and institutional reports.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "RECONCILED CONFLICTS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(discrepancies) { item ->
                    DiscrepancyCardItem(item = item)
                }
            }
        }
    }
}

@Composable
fun DiscrepancyCardItem(item: DiscrepancyItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.metricName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary),
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(item.confidenceLevel)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Source A vs Source B Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.sourceA, style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Text(text = item.valueA, style = MaterialTheme.typography.bodyMedium.copy(color = NuclearAmber, fontWeight = FontWeight.SemiBold))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.sourceB, style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                    Text(text = item.valueB, style = MaterialTheme.typography.bodyMedium.copy(color = NuclearAmber, fontWeight = FontWeight.SemiBold))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Reconciled Consensus Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NuclearGreen.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = NuclearGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Reconciled Consensus: ${item.reconciledValue}",
                            style = MaterialTheme.typography.titleMedium.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = item.resolutionReasoning, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
                }
            }
        }
    }
}
