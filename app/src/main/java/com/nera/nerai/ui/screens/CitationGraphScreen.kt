package com.nera.nerai.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.components.StatusBadge
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.CitationGraphViewModel
import com.nera.nerai.ui.viewmodel.CitationNode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitationGraphScreen(
    viewModel: CitationGraphViewModel,
    onBack: () -> Unit
) {
    val nodes by viewModel.nodes.collectAsState()
    val selectedNode by viewModel.selectedNode.collectAsState()

    var scale by remember { mutableFloatStateOf(1.0f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Citation Network Graph Visualizer", style = MaterialTheme.typography.titleLarge) },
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
            // Visual Graph Canvas Card with Multi-Touch Zoom & Pan
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .padding(vertical = 8.dp)
                    .border(1.dp, AtomicCyan.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceLight)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(0.6f, 3.2f)
                                offset = Offset(offset.x + pan.x, offset.y + pan.y)
                            }
                        }
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    ) {
                        val center = Offset(size.width / 2, size.height / 2)
                        val radius = 75.dp.toPx()

                        // Draw connection lines to 4 satellite nodes
                        val angles = listOf(0.0, 90.0, 180.0, 270.0)
                        angles.forEach { angleDeg ->
                            val rad = Math.toRadians(angleDeg)
                            val satellite = Offset(
                                (center.x + radius * Math.cos(rad)).toFloat(),
                                (center.y + radius * Math.sin(rad)).toFloat()
                            )
                            drawLine(
                                color = AtomicCyan.copy(alpha = 0.4f),
                                start = center,
                                end = satellite,
                                strokeWidth = 3f
                            )
                            drawCircle(
                                color = NuclearAmber,
                                radius = 18f,
                                center = satellite
                            )
                        }

                        // Draw central primary node
                        drawCircle(
                            color = AtomicCyan,
                            radius = 32f,
                            center = center
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.BubbleChart, contentDescription = null, tint = AtomicCyan, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PINCH TO ZOOM (${String.format("%.1f", scale)}x)",
                            style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                scale = 1.0f
                                offset = Offset.Zero
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(Icons.Default.RestartAlt, contentDescription = "Reset View", tint = TextMuted)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "CONNECTED CITATION NODES",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(nodes) { node ->
                    CitationNodeCard(
                        node = node,
                        isSelected = node.id == selectedNode.id,
                        onClick = { viewModel.selectNode(node.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun CitationNodeCard(
    node: CitationNode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isSelected) AtomicCyan else CardBorder,
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) AtomicCyan.copy(alpha = 0.08f) else SurfaceLight
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = node.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary),
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(node.nodeType)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryChip(node.publisher)
                CategoryChip("Year: ${node.year}")
            }
        }
    }
}
