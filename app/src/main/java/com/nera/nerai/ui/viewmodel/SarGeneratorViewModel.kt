package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SarChapter(
    val chapterNumber: Int,
    val title: String,
    val iaeaGuidelineRef: String,
    val completionStatus: String // Drafted, Verified, Pending Review
)

class SarGeneratorViewModel : ViewModel() {

    private val _chapters = MutableStateFlow(
        listOf(
            SarChapter(1, "General Description of Facility & Site Characteristics", "IAEA SSG-16 Chapter 1", "Verified"),
            SarChapter(4, "Reactor Core Thermal-Hydraulic & Neutronic Design", "IAEA SSG-16 Chapter 4", "Drafted"),
            SarChapter(6, "Engineered Safety Features (Passive Containment & PRHR)", "IAEA SSG-16 Chapter 6", "Verified"),
            SarChapter(15, "Transient & Accident Analysis (LOCA, SBO, ATWS)", "IAEA SSG-16 Chapter 15", "Drafted")
        )
    )
    val chapters: StateFlow<List<SarChapter>> = _chapters.asStateFlow()
}
