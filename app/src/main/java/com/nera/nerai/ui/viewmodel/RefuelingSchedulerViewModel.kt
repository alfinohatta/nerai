package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RefuelingScheme(
    val id: String,
    val schemeName: String,
    val cycleLengthMonths: Int,
    val dischargeBurnupGwd: String,
    val enrichmentPercentage: String,
    val radialPeakingFactor: Float,
    val targetReactorType: String,
    val description: String
)

class RefuelingSchedulerViewModel : ViewModel() {

    private val _schemes = MutableStateFlow(
        listOf(
            RefuelingScheme(
                id = "ref_1",
                schemeName = "SMR Factory Module Swap (Single-Batch Core)",
                cycleLengthMonths = 60,
                dischargeBurnupGwd = "55 GWd/MTU",
                enrichmentPercentage = "4.95% U-235",
                radialPeakingFactor = 1.35f,
                targetReactorType = "Integral SMR PWR (e.g. NuScale / AP300)",
                description = "Entire core module is refueled offsite after 5 years, eliminating onsite fresh fuel storage facilities."
            ),
            RefuelingScheme(
                id = "ref_2",
                schemeName = "Standard 3-Batch Core Reload Scheme",
                cycleLengthMonths = 18,
                dischargeBurnupGwd = "45 GWd/MTU",
                enrichmentPercentage = "4.20% U-235",
                radialPeakingFactor = 1.48f,
                targetReactorType = "Commercial Light Water SMR / PWR",
                description = "One-third of core fuel assemblies are replaced every 18 months, shuffling twice-burned fuel to the core center."
            ),
            RefuelingScheme(
                id = "ref_3",
                schemeName = "Extended 24-Month 4-Batch Reload Scheme",
                cycleLengthMonths = 24,
                dischargeBurnupGwd = "62 GWd/MTU",
                enrichmentPercentage = "4.90% U-235",
                radialPeakingFactor = 1.52f,
                targetReactorType = "High-Capacity SMR / Microreactor",
                description = "Extended 2-year operational cycle utilizing burnable poison rods (Erbium/Gadolinium) to control initial reactivity."
            )
        )
    )
    val schemes: StateFlow<List<RefuelingScheme>> = _schemes.asStateFlow()
}
