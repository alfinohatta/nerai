package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.data.model.ResearchCategory
import com.nera.nerai.data.model.ResearchConfig
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.ResearchViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateResearchScreen(
    researchViewModel: ResearchViewModel,
    onBack: () -> Unit,
    onCreated: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var researchQuestion by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ResearchCategory.SMALL_MODULAR_REACTORS) }
    var targetRegion by remember { mutableStateOf("Indonesia") }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var workflowPreset by remember { mutableStateOf("Standard") }
    var maxSources by remember { mutableFloatStateOf(10f) }
    var includeInstitutional by remember { mutableStateOf(true) }
    var includeScientific by remember { mutableStateOf(true) }
    var workflowExpanded by remember { mutableStateOf(false) }
    var sourceLanguage by remember { mutableStateOf("English") }
    var languageExpanded by remember { mutableStateOf(false) }

    val isCreating by researchViewModel.isCreating.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("New Research Session", style = MaterialTheme.typography.titleLarge) },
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
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Research Question & Parameters",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Research Session Title") },
                        placeholder = { Text("e.g., SMR Readiness in Southeast Asia") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtomicCyan,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = researchQuestion,
                        onValueChange = { researchQuestion = it },
                        label = { Text("Central Research Question") },
                        placeholder = { Text("e.g., What institutional and technological factors should be evaluated...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtomicCyan,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Category Dropdown
                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Research Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AtomicCyan,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = dropdownExpanded,
                            onDismissRequest = { dropdownExpanded = false }
                        ) {
                            ResearchCategory.entries.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.label) },
                                    onClick = {
                                        selectedCategory = cat
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = targetRegion,
                        onValueChange = { targetRegion = it },
                        label = { Text("Target Region / Jurisdiction") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtomicCyan,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    ExposedDropdownMenuBox(
                        expanded = languageExpanded,
                        onExpandedChange = { languageExpanded = !languageExpanded }
                    ) {
                        OutlinedTextField(
                            value = sourceLanguage,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Source Language") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = languageExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AtomicCyan,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = languageExpanded,
                            onDismissRequest = { languageExpanded = false }
                        ) {
                            listOf("English", "Bahasa Indonesia", "Japanese", "Korean", "Chinese").forEach { language ->
                                DropdownMenuItem(
                                    text = { Text(language) },
                                    onClick = {
                                        sourceLanguage = language
                                        languageExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ExposedDropdownMenuBox(
                        expanded = workflowExpanded,
                        onExpandedChange = { workflowExpanded = !workflowExpanded }
                    ) {
                        OutlinedTextField(
                            value = "$workflowPreset research",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Agent Workflow") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = workflowExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AtomicCyan,
                                unfocusedBorderColor = CardBorder
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = workflowExpanded,
                            onDismissRequest = { workflowExpanded = false }
                        ) {
                            listOf(
                                "Rapid" to "Prioritize speed and essential evidence.",
                                "Standard" to "Balance breadth, credibility, and latency.",
                                "Exhaustive" to "Collect more evidence and perform deeper synthesis."
                            ).forEach { (preset, description) ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(preset)
                                            Text(
                                                description,
                                                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
                                            )
                                        }
                                    },
                                    onClick = {
                                        workflowPreset = preset
                                        maxSources = when (preset) {
                                            "Rapid" -> 5f
                                            "Exhaustive" -> 20f
                                            else -> 10f
                                        }
                                        workflowExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Maximum sources: ${maxSources.toInt()}",
                        style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary)
                    )
                    Slider(
                        value = maxSources,
                        onValueChange = { maxSources = it },
                        valueRange = 5f..20f,
                        steps = 14,
                        colors = SliderDefaults.colors(
                            thumbColor = AtomicCyan,
                            activeTrackColor = AtomicCyan
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Institutional reports", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = includeInstitutional,
                            onCheckedChange = { includeInstitutional = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = AtomicCyan)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Scientific publications", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = includeScientific,
                            onCheckedChange = { includeScientific = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = AtomicCyan)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            if (title.isNotBlank() && researchQuestion.isNotBlank()) {
                                researchViewModel.createSession(
                                    title = title,
                                    question = researchQuestion,
                                    category = selectedCategory.value,
                                    targetRegion = targetRegion,
                                    researchConfig = ResearchConfig(
                                        language = when (sourceLanguage) {
                                            "Bahasa Indonesia" -> "id"
                                            "Japanese" -> "ja"
                                            "Korean" -> "ko"
                                            "Chinese" -> "zh"
                                            else -> "en"
                                        },
                                        maxSources = maxSources.toInt(),
                                        includeInstitutionalSources = includeInstitutional,
                                        includeScientificPapers = includeScientific
                                    ),
                                    onSuccess = onCreated
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        enabled = !isCreating && title.isNotBlank() && researchQuestion.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AtomicCyan, contentColor = DarkBackground)
                    ) {
                        if (isCreating) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = DarkBackground)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Initialize Autonomous AI Agent",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}
