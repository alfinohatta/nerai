package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.RegulatoryChecklistViewModel
import com.nera.nerai.ui.viewmodel.RegulatoryMilestone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegulatoryChecklistScreen(
    viewModel: RegulatoryChecklistViewModel,
    onBack: () -> Unit
) {
    val milestones by viewModel.milestones.collectAsState()
    val completionPercentage = viewModel.getCompletionPercentage()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("IAEA & BAPETEN Regulatory Roadmap", style = MaterialTheme.typography.titleLarge) },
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
            // Progress Banner Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Gavel, contentDescription = null, tint = AtomicCyan)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LICENSING COMPLIANCE PROGRESS",
                                style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = "$completionPercentage%",
                            style = MaterialTheme.typography.headlineLarge.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LinearProgressIndicator(
                        progress = { completionPercentage / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = NuclearGreen,
                        trackColor = CardBorder
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(milestones) { milestone ->
                    MilestoneChecklistItemCard(
                        milestone = milestone,
                        onToggle = { viewModel.toggleMilestone(milestone.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun MilestoneChecklistItemCard(
    milestone: RegulatoryMilestone,
    onToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (milestone.isCompleted) NuclearGreen.copy(alpha = 0.4f) else CardBorder, RoundedCornerShape(12.dp))
            .clickable { onToggle() },
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = if (milestone.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                contentDescription = null,
                tint = if (milestone.isCompleted) NuclearGreen else TextMuted,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                CategoryChip(milestone.standardCode)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = milestone.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (milestone.isCompleted) TextPrimary else TextSecondary
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = milestone.description,
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                )
            }
        }
    }
}
