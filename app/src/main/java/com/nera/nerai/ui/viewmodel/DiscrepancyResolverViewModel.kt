package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DiscrepancyItem(
    val id: String,
    val metricName: String,
    val sourceA: String,
    val valueA: String,
    val sourceB: String,
    val valueB: String,
    val reconciledValue: String,
    val resolutionReasoning: String,
    val confidenceLevel: String // High Confidence, Moderate Confidence
)

class DiscrepancyResolverViewModel : ViewModel() {

    private val _discrepancies = MutableStateFlow(
        listOf(
            DiscrepancyItem(
                id = "disc_1",
                metricName = "SMR Overnight Capital Cost (OCC $/kW)",
                sourceA = "IAEA SMR Status Report (2024)",
                valueA = "\$4,200 / kW (Factory Modular Target)",
                sourceB = "IEA World Energy Outlook (2024)",
                valueB = "\$6,100 / kW (First-of-a-Kind Deployment)",
                reconciledValue = "\$5,150 / kW (Weighted Consensus)",
                resolutionReasoning = "IAEA reports target Nth-of-a-kind factory learning curve costs, whereas IEA reflects empirical FOAK construction expenditures.",
                confidenceLevel = "High Confidence"
            ),
            DiscrepancyItem(
                id = "disc_2",
                metricName = "TRISO Fuel Particle Thermal Limit (°C)",
                sourceA = "USNC Patent US10923241B2",
                valueA = "1,600°C (Continuous Operation)",
                sourceB = "Elsevier Nuclear Design Paper",
                valueB = "1,800°C (Transient Peak Threshold)",
                reconciledValue = "1,600°C Steady / 1,800°C Peak",
                resolutionReasoning = "1,600°C represents normal steady-state operating limit; 1,800°C represents transient accident limit without core melt.",
                confidenceLevel = "High Confidence"
            ),
            DiscrepancyItem(
                id = "disc_3",
                metricName = "First Commercial SMR Grid Integration Year in SE Asia",
                sourceA = "National Energy Policy Projections",
                valueA = "2028 (Optimistic Timeline)",
                sourceB = "BAPETEN Regulatory Roadmap",
                valueB = "2032 (Licensing & AMDAL Milestone)",
                reconciledValue = "2030 - 2032 Realistic Horizon",
                resolutionReasoning = "Policy goals target 2028, but regulatory licensing (AMDAL & site evaluation) mandates a 2032 commercial COD date.",
                confidenceLevel = "Moderate Confidence"
            )
        )
    )
    val discrepancies: StateFlow<List<DiscrepancyItem>> = _discrepancies.asStateFlow()
}
