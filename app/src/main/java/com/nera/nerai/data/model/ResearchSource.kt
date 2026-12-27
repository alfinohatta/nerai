package com.nera.nerai.data.model

import com.google.gson.annotations.SerializedName

enum class CredibilityLevel(val label: String) {
    @SerializedName("high") HIGH("High Credibility"),
    @SerializedName("medium") MEDIUM("Medium Credibility"),
    @SerializedName("low") LOW("Low Credibility"),
    @SerializedName("unverified") UNVERIFIED("Unverified")
}

enum class SourceType(val label: String) {
    @SerializedName("scientific_paper") SCIENTIFIC_PAPER("Scientific Paper"),
    @SerializedName("institutional_report") INSTITUTIONAL_REPORT("Institutional Report"),
    @SerializedName("government_publication") GOVERNMENT_PUBLICATION("Government Publication"),
    @SerializedName("news") NEWS("News Article"),
    @SerializedName("website") WEBSITE("Website"),
    @SerializedName("dataset") DATASET("Dataset"),
    @SerializedName("other") OTHER("Other")
}

data class ResearchSource(
    val id: Long? = null,
    val uuid: String,
    val title: String,
    val authors: List<String>? = null,
    val publisher: String? = null,
    @SerializedName("source_type") val sourceType: SourceType = SourceType.OTHER,
    val url: String,
    val doi: String? = null,
    @SerializedName("publication_date") val publicationDate: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    val abstract: String? = null,
    @SerializedName("language_code") val languageCode: String = "en",
    @SerializedName("credibility_level") val credibilityLevel: CredibilityLevel = CredibilityLevel.UNVERIFIED,
    @SerializedName("citation_number") val citationNumber: Int? = null,
    @SerializedName("citation_label") val citationLabel: String? = null
)

data class SourceHealth(
    val score: Int,
    val level: String,
    val reasons: List<String>
)

fun ResearchSource.calculateHealth(todayEpochMs: Long = System.currentTimeMillis()): SourceHealth {
    var score = 20
    val reasons = mutableListOf<String>()

    score += when (credibilityLevel) {
        CredibilityLevel.HIGH -> 45
        CredibilityLevel.MEDIUM -> 30
        CredibilityLevel.LOW -> 12
        CredibilityLevel.UNVERIFIED -> 5
    }
    reasons += when (credibilityLevel) {
        CredibilityLevel.HIGH -> "High-source credibility"
        CredibilityLevel.MEDIUM -> "Medium-source credibility"
        CredibilityLevel.LOW -> "Low-source credibility"
        CredibilityLevel.UNVERIFIED -> "Unverified source"
    }

    score += when (sourceType) {
        SourceType.SCIENTIFIC_PAPER -> 15
        SourceType.INSTITUTIONAL_REPORT -> 12
        SourceType.GOVERNMENT_PUBLICATION -> 12
        SourceType.DATASET -> 10
        SourceType.WEBSITE -> 5
        SourceType.NEWS -> 3
        SourceType.OTHER -> 2
    }
    reasons += "${sourceType.label} publication"

    val date = publicationDate ?: updatedAt
    val ageDays = date?.let {
        runCatching {
            val parsed = java.time.LocalDate.parse(it.take(10))
            java.time.temporal.ChronoUnit.DAYS.between(parsed, java.time.Instant.ofEpochMilli(todayEpochMs).atZone(java.time.ZoneOffset.UTC).toLocalDate()).toInt()
        }.getOrNull()
    }

    if (ageDays == null) {
        score -= 10
        reasons += "Publication date unavailable"
    } else if (ageDays < 0) {
        score += 5
        reasons += "Future-dated or recently updated"
    } else if (ageDays <= 365) {
        score += 10
        reasons += "Published within 1 year"
    } else if (ageDays <= 1095) {
        score += 5
        reasons += "Published 1–3 years ago"
    } else {
        score -= 15
        reasons += "Published more than 3 years ago"
    }

    score += if (!doi.isNullOrBlank()) 5 else 0
    if (!doi.isNullOrBlank()) reasons += "DOI available"

    val bounded = score.coerceIn(0, 100)
    val level = when {
        bounded >= 85 -> "Strong"
        bounded >= 65 -> "Moderate"
        bounded >= 40 -> "Limited"
        else -> "Poor"
    }
    return SourceHealth(bounded, level, reasons)
}
