package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EnergySimResult(
    val baseloadStabilityIndex: Float, // 0 - 100%
    val annualCo2AvoidedMton: Float,
    val gridIntermittencyRisk: String, // Low, Moderate, High
    val totalCleanEnergyGWh: Float,
    val landFootprintHectares: Float
)

class EnergySimViewModel : ViewModel() {

    private val _smrCapacityMwe = MutableStateFlow(300f) // MWe
    val smrCapacityMwe: StateFlow<Float> = _smrCapacityMwe.asStateFlow()

    private val _solarCapacityMwe = MutableStateFlow(200f) // MWe
    val solarCapacityMwe: StateFlow<Float> = _solarCapacityMwe.asStateFlow()

    private val _windCapacityMwe = MutableStateFlow(150f) // MWe
    val windCapacityMwe: StateFlow<Float> = _windCapacityMwe.asStateFlow()

    fun updateSmrCapacity(value: Float) {
        _smrCapacityMwe.value = value
    }

    fun updateSolarCapacity(value: Float) {
        _solarCapacityMwe.value = value
    }

    fun updateWindCapacity(value: Float) {
        _windCapacityMwe.value = value
    }

    fun calculateSimulation(): EnergySimResult {
        val smr = _smrCapacityMwe.value
        val solar = _solarCapacityMwe.value
        val wind = _windCapacityMwe.value

        // Energy generation estimates (8760 hours/yr with capacity factors)
        val smrGwh = smr * 8760 * 0.90f / 1000f // 90% capacity factor
        val solarGwh = solar * 8760 * 0.20f / 1000f // 20% capacity factor
        val windGwh = wind * 8760 * 0.35f / 1000f // 35% capacity factor

        val totalGwh = smrGwh + solarGwh + windGwh

        // Baseload stability: weighted by dispatchable nuclear power
        val baseloadRatio = if (totalGwh > 0) (smrGwh / totalGwh) * 100f else 0f

        val risk = when {
            baseloadRatio >= 60f -> "Low Intermittency Risk (High Baseload)"
            baseloadRatio >= 35f -> "Moderate Risk (Requires Battery Storage)"
            else -> "High Intermittency Risk (Requires Heavy Storage)"
        }

        // CO2 Avoided vs Coal baseline (800g CO2 / kWh)
        val co2AvoidedMton = (totalGwh * 1000f * 800f) / 1e9f

        // Land Footprint (Nuclear: ~1.5 ha/MW, Solar: ~15 ha/MW, Wind: ~30 ha/MW)
        val landHa = (smr * 1.5f) + (solar * 15f) + (wind * 30f)

        return EnergySimResult(
            baseloadStabilityIndex = baseloadRatio,
            annualCo2AvoidedMton = co2AvoidedMton,
            gridIntermittencyRisk = risk,
            totalCleanEnergyGWh = totalGwh,
            landFootprintHectares = landHa
        )
    }
}
