package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LiteratureGapItem(
    val id: String,
    val topicTitle: String,
    val domainCategory: String,
    val gapSeverity: String, // High Gap, Moderate Gap, Low Gap
    val researchPriority: String, // Critical, High, Medium
    val affectedReactorTypes: String,
    val recommendedThesisFocus: String
)

class GapAnalysisViewModel : ViewModel() {

    private val _gaps = MutableStateFlow(
        listOf(
            LiteratureGapItem(
                id = "gap_1",
                topicTitle = "HALEU Fuel Transport Cask Licensing (19.75% U-235)",
                domainCategory = "Fuel Cycle & Logistics",
                gapSeverity = "High Gap",
                researchPriority = "Critical Priority",
                affectedReactorTypes = "Sodium Fast Reactors & HTGRs",
                recommendedThesisFocus = "Development of high-capacity Type B(U) transport cask shielding under IAEA SSG-26 guidelines."
            ),
            LiteratureGapItem(
                id = "gap_2",
                topicTitle = "High-Temperature Fluoride Salt Alloy Corrosion Rates (>700°C)",
                domainCategory = "Materials Science",
                gapSeverity = "Moderate Gap",
                researchPriority = "High Priority",
                affectedReactorTypes = "Molten Salt Reactors (MSR)",
                recommendedThesisFocus = "In-situ electrochemical corrosion monitoring of Nickel-based superalloys in molten LiF-BeF2."
            ),
            LiteratureGapItem(
                id = "gap_3",
                topicTitle = "Seismic Base Isolation Rubber Bearing Fatigue under High-Frequency Ground Motion",
                domainCategory = "Structural Safety",
                gapSeverity = "Low Gap",
                researchPriority = "Medium Priority",
                affectedReactorTypes = "Integral SMR PWRs",
                recommendedThesisFocus = "Non-linear finite element modeling of elastomeric seismic bearings under coastal earthquake spectrums."
            )
        )
    )
    val gaps: StateFlow<List<LiteratureGapItem>> = _gaps.asStateFlow()
}
