package com.nera.nerai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.theme.*

enum class ScenarioAudience(val label: String) {
    STUDENT("Student"),
    ANALYST("Energy Analyst"),
    POLICYMAKER("Policymaker")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScenarioBriefScreen(onBack: () -> Unit) {
    var audience by remember { mutableStateOf(ScenarioAudience.ANALYST) }
    var audienceExpanded by remember { mutableStateOf(false) }
    var region by remember { mutableStateOf("Indonesia") }
    var technology by remember { mutableStateOf("Small Modular Reactor") }
    var copied by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val brief = buildScenarioBrief(audience, region, technology)

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Scenario Briefing") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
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
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = audienceExpanded,
                        onExpandedChange = { audienceExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = audience.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Audience") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = audienceExpanded)
                            },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AtomicCyan,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = audienceExpanded,
                            onDismissRequest = { audienceExpanded = false }
                        ) {
                            ScenarioAudience.entries.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.label) },
                                    onClick = {
                                        audience = item
                                        audienceExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = region,
                        onValueChange = { region = it },
                        label = { Text("Region or jurisdiction") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtomicCyan,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    OutlinedTextField(
                        value = technology,
                        onValueChange = { technology = it },
                        label = { Text("Nuclear technology") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtomicCyan,
                            unfocusedBorderColor = CardBorder
                        )
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AtomicCyan.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "$region $technology Brief",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    brief.forEach { section ->
                        Text(
                            text = section,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (section.startsWith("#")) AtomicCyan else TextSecondary
                            )
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                        as android.content.ClipboardManager
                    clipboard.setPrimaryClip(
                        android.content.ClipData.newPlainText("NERA Scenario Brief", brief.joinToString("\n"))
                    )
                    copied = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AtomicCyan,
                    contentColor = DarkBackground
                )
            ) {
                Icon(Icons.Default.Description, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (copied) "Brief Copied" else "Copy Scenario Brief")
            }
        }
    }
}

private fun buildScenarioBrief(
    audience: ScenarioAudience,
    region: String,
    technology: String
): List<String> = listOf(
    "# Executive Perspective",
    "Evaluate $technology deployment in $region through integrated technology, economics, regulation, infrastructure, safeguards, and public acceptance criteria.",
    "# Priority Checks",
    "- Regulatory authority and licensing readiness\n- Grid and transmission capacity\n- Human capital and institutional coordination\n- Financing, PPA, and cost assumptions\n- IAEA safeguards and physical security\n- Decommissioning and waste strategy",
    "# Audience Focus",
    when (audience) {
        ScenarioAudience.STUDENT ->
            "Build a clear evidence trail. Compare primary institutional sources, distinguish projections from established evidence, and document research limitations."
        ScenarioAudience.ANALYST ->
            "Compare technology maturity, deployment cost, grid contribution, schedule risk, and institutional readiness against verifiable scenarios."
        ScenarioAudience.POLICYMAKER ->
            "Prioritize regulatory capacity, national energy security, safeguards, public trust, infrastructure sequencing, and independent expert review."
    },
    "# Required Evidence",
    "Use primary IAEA, IEA, NEA, national regulator, scientific publication, and government sources. Independently verify every numerical finding before policy use.",
    "# Decision Boundary",
    "This is a research and educational brief, not a reactor operating plan or safety-critical engineering determination."
)
