package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FuelAssemblyFlux(
    val assemblyId: String,
    val powerPeakingFactor: Float, // F_delta_H (1.0 to 1.65)
    val isHotSpot: Boolean = false
)

data class PowerPeakingResult(
    val peakRadialFactorFdH: Float, // F_delta_H (Limit 1.65)
    val peakHeatFluxFq: Float, // F_Q (Limit 2.30)
    val hotChannelTempC: Float,
    val thermalMarginStatus: String
)

class PowerPeakingViewModel : ViewModel() {

    private val _assemblies = MutableStateFlow(
        listOf(
            FuelAssemblyFlux("A1", 1.15f), FuelAssemblyFlux("A2", 1.32f), FuelAssemblyFlux("A3", 1.35f), FuelAssemblyFlux("A4", 1.12f),
            FuelAssemblyFlux("B1", 1.30f), FuelAssemblyFlux("B2", 1.58f, isHotSpot = true), FuelAssemblyFlux("B3", 1.55f), FuelAssemblyFlux("B4", 1.28f),
            FuelAssemblyFlux("C1", 1.34f), FuelAssemblyFlux("C2", 1.52f), FuelAssemblyFlux("C3", 1.45f), FuelAssemblyFlux("C4", 1.25f),
            FuelAssemblyFlux("D1", 1.10f), FuelAssemblyFlux("D2", 1.24f), FuelAssemblyFlux("D3", 1.22f), FuelAssemblyFlux("D4", 1.05f)
        )
    )
    val assemblies: StateFlow<List<FuelAssemblyFlux>> = _assemblies.asStateFlow()

    fun calculatePeaking(): PowerPeakingResult {
        val peakFdH = _assemblies.value.maxOfOrNull { it.powerPeakingFactor } ?: 1.58f
        val peakFq = peakFdH * 1.42f
        val hotChannelTemp = 290f + (peakFdH * 32f)

        val status = when {
            peakFdH >= 1.65f || peakFq >= 2.30f -> "Thermal Overheating Limit Exceeded (Insert Control Rods)"
            peakFdH >= 1.50f -> "Elevated Peaking Factor (Hot Channel Warning)"
            else -> "Normal Flux Distribution (Uniform Core Peaking)"
        }

        return PowerPeakingResult(
            peakRadialFactorFdH = peakFdH,
            peakHeatFluxFq = peakFq,
            hotChannelTempC = hotChannelTemp,
            thermalMarginStatus = status
        )
    }
}
