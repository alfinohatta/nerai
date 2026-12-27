package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.TranslatorViewModel

private val SUPPORTED_LANGUAGES = listOf(
    "Indonesian (Bahasa)",
    "Japanese (日本語)",
    "French (Français)",
    "German (Deutsch)"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslatorScreen(
    viewModel: TranslatorViewModel,
    onBack: () -> Unit
) {
    val targetLang by viewModel.targetLanguage.collectAsState()
    val sourceText by viewModel.sourceText.collectAsState()
    var dropdownExpanded by remember { mutableStateOf(false) }

    val result = viewModel.translate()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Technical Brief Translator", style = MaterialTheme.typography.titleLarge) },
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
            // Language Selector Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AtomicCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = AtomicCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SELECT TARGET LANGUAGE",
                            style = MaterialTheme.typography.labelSmall.copy(color = AtomicCyan, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ExposedDropdownMenuBox(
                        expanded = dropdownExpanded,
                        onExpandedChange = { dropdownExpanded = !dropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = targetLang,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Target Language") },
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
                            SUPPORTED_LANGUAGES.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang) },
                                    onClick = {
                                        viewModel.updateTargetLanguage(lang)
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Source Input Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Original Technical Text (English)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = sourceText,
                        onValueChange = { viewModel.updateSourceText(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AtomicCyan,
                            unfocusedBorderColor = CardBorder
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Translated Result Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NuclearGreen.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = SurfaceDark)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Translate, contentDescription = null, tint = NuclearGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "TRANSLATED TECHNICAL BRIEF",
                            style = MaterialTheme.typography.labelSmall.copy(color = NuclearGreen, fontWeight = FontWeight.Bold)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = result.translatedText,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 24.sp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "PRESERVED TECHNICAL GLOSSARY TERMS",
                        style = MaterialTheme.typography.labelSmall.copy(color = NuclearAmber, fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        result.preservedGlossaryTerms.take(2).forEach { term ->
                            CategoryChip(term)
                        }
                    }
                }
            }
        }
    }
}
