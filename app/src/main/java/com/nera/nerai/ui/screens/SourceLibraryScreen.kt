package com.nera.nerai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.data.model.CredibilityLevel
import com.nera.nerai.data.model.ResearchSource
import com.nera.nerai.data.model.SourceType
import com.nera.nerai.ui.components.SourceVerificationCard
import com.nera.nerai.ui.theme.*

private val librarySources = listOf(
    ResearchSource(
        uuid = "88888888-8888-4888-8888-888888888888",
        title = "Advances in Small Modular Reactor Technology Developments",
        authors = listOf("International Atomic Energy Agency"),
        publisher = "IAEA",
        sourceType = SourceType.INSTITUTIONAL_REPORT,
        url = "https://www.iaea.org/",
        publicationDate = "2024-01-01",
        credibilityLevel = CredibilityLevel.HIGH
    ),
    ResearchSource(
        uuid = "99999999-9999-4999-8999-999999999999",
        title = "Nuclear Energy and the Clean Energy Transition",
        authors = listOf("International Energy Agency"),
        publisher = "IEA",
        sourceType = SourceType.INSTITUTIONAL_REPORT,
        url = "https://www.iea.org/",
        publicationDate = "2024-01-01",
        credibilityLevel = CredibilityLevel.HIGH
    ),
    ResearchSource(
        uuid = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
        title = "Nuclear Energy Development in Indonesia",
        authors = listOf("Government of Indonesia"),
        publisher = "BAPETEN",
        sourceType = SourceType.GOVERNMENT_PUBLICATION,
        url = "https://www.bapeten.go.id/",
        credibilityLevel = CredibilityLevel.HIGH
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceLibraryScreen(onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var savedSources by remember { mutableStateOf(setOf<String>()) }

    val filtered = remember(query) {
        librarySources.filter {
            query.isBlank() ||
                it.title.contains(query, ignoreCase = true) ||
                it.publisher.orEmpty().contains(query, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Personal Source Library") },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search sources") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AtomicCyan,
                        unfocusedBorderColor = CardBorder
                    )
                )
            }

            item {
                Text(
                    text = "${savedSources.size} saved | ${filtered.size} sources",
                    style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary)
                )
            }

            items(filtered) { source ->
                val saved = source.uuid in savedSources
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SourceCredibilityBadge(publisher = source.publisher, sourceType = source.sourceType)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        SourceVerificationCard(source = source)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    savedSources = if (saved) {
                                        savedSources - source.uuid
                                    } else {
                                        savedSources + source.uuid
                                    }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = if (saved) NuclearGreen else AtomicCyan
                                )
                            ) {
                                Icon(
                                    imageVector = if (saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (saved) "Saved" else "Save Source")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SourceCredibilityBadge(publisher: String?, sourceType: SourceType) {
    val (tierLabel, badgeColor) = when {
        publisher in listOf("IAEA", "IEA", "BAPETEN") -> "Institutional Gold Tier" to NuclearGreen
        sourceType == SourceType.SCIENTIFIC_PAPER -> "Academic Silver Tier" to AtomicCyan
        else -> "Public Bronze Tier" to NuclearAmber
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(badgeColor.copy(alpha = 0.15f))
            .border(1.dp, badgeColor.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Verified, contentDescription = null, tint = badgeColor, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = tierLabel,
                style = MaterialTheme.typography.labelSmall.copy(color = badgeColor, fontWeight = FontWeight.Bold)
            )
        }
    }
}
