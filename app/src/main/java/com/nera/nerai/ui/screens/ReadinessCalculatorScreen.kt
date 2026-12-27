package com.nera.nerai.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.ReadinessCalculatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadinessCalculatorScreen(
    viewModel: ReadinessCalculatorViewModel,
    onBack: () -> Unit
) {
    val regScore by viewModel.regulatoryScore.collectAsState()
    val gridScore by viewModel.gridScore.collectAsState()
    val humanScore by viewModel.humanCapitalScore.collectAsState()
    val finScore by viewModel.financingScore.collectAsState()
    val pubScore by viewModel.publicAcceptanceScore.collectAsState()

    val result = viewModel.calculateResult()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("SMR Readiness Index Calculator", style = MaterialTheme.typography.titleLarge) },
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
            // Readiness Score Banner with Radial Score Gauge
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "OVERALL SMR READINESS SCORE",
                        style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ReadinessRadialGauge(score = result.totalScore)

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Classification: ${result.tierLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "EVALUATION DIMENSIONS",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(12.dp))

            DimensionSliderCard(
                title = "1. Regulatory & Licensing Framework (BAPETEN/IAEA)",
                value = regScore,
                onValueChange = { viewModel.updateScore("regulatory", it) }
            )

            DimensionSliderCard(
                title = "2. Grid Infrastructure & Transmission Capacity",
                value = gridScore,
                onValueChange = { viewModel.updateScore("grid", it) }
            )

            DimensionSliderCard(
                title = "3. Nuclear Engineering & Human Capital",
                value = humanScore,
                onValueChange = { viewModel.updateScore("human_capital", it) }
            )

            DimensionSliderCard(
                title = "4. CapEx Financing & PPA Guarantees",
                value = finScore,
                onValueChange = { viewModel.updateScore("financing", it) }
            )

            DimensionSliderCard(
                title = "5. Public Acceptance & Environmental Strategy",
                value = pubScore,
                onValueChange = { viewModel.updateScore("public_acceptance", it) }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Actionable Recommendations Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Strategic Infrastructure Recommendations",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = NuclearAmber)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    result.recommendations.forEach { rec ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AtomicCyan, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = rec, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReadinessRadialGauge(score: Float) {
    val animatedScore by animateFloatAsState(
        targetValue = score,
        animationSpec = tween(800),
        label = "ScoreGauge"
    )
    val scoreColor = when {
        score >= 85f -> NuclearGreen
        score >= 65f -> NuclearAmber
        else -> ErrorRed
    }

    Box(
        modifier = Modifier
            .size(140.dp)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 12.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            val centerPoint = Offset(size.width / 2, size.height / 2)

            // Track Arc
            drawArc(
                color = CardBorder,
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(centerPoint.x - radius, centerPoint.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Animated Score Arc
            drawArc(
                color = scoreColor,
                startAngle = 135f,
                sweepAngle = 270f * (animatedScore / 100f),
                useCenter = false,
                topLeft = Offset(centerPoint.x - radius, centerPoint.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${animatedScore.toInt()}",
                style = MaterialTheme.typography.headlineLarge.copy(color = scoreColor, fontWeight = FontWeight.Bold)
            )
            Text(
                text = "READINESS",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary, fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

@Composable
fun DimensionSliderCard(
    title: String,
    value: Float,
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
                Text(text = "${value.toInt()}%", style = MaterialTheme.typography.titleMedium.copy(color = AtomicCyan, fontWeight = FontWeight.Bold))
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(thumbColor = AtomicCyan, activeTrackColor = AtomicCyan)
            )
        }
    }
}
