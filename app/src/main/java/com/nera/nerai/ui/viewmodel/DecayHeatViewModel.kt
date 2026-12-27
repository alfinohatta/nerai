package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.pow

data class DecayHeatResult(
    val decayHeatKwPerMtu: Float,
    val radioactivityKiloCuriesPerMtu: Float,
    val poolCoolingYearsRequired: Float,
    val dryCaskStorageReadiness: String // Ready for Dry Cask, Requires Wet Pool Cooling
)

class DecayHeatViewModel : ViewModel() {

    private val _fuelBurnupGwd = MutableStateFlow(45f) // 45 GWd/MTU
    val fuelBurnupGwd: StateFlow<Float> = _fuelBurnupGwd.asStateFlow()

    private val _coolingTimeYears = MutableStateFlow(5f) // 5 years post-shutdown
    val coolingTimeYears: StateFlow<Float> = _coolingTimeYears.asStateFlow()

    fun updateBurnup(v: Float) { _fuelBurnupGwd.value = v }
    fun updateCoolingTime(v: Float) { _coolingTimeYears.value = v }

    fun calculateDecayHeat(): DecayHeatResult {
        val burnup = _fuelBurnupGwd.value
        val tYears = _coolingTimeYears.value.coerceAtLeast(0.1f)

        // Empirical decay heat calculation P/P0 = 0.066 * t^(-0.2)
        val tDays = tYears * 365f
        val decayKw = (burnup / 45f) * (15f * tDays.pow(-0.28f))
        val curies = (burnup / 45f) * (350f * tDays.pow(-0.25f))

        val poolYears = (burnup / 45f) * 4.5f

        val readiness = when {
            tYears >= poolYears && decayKw <= 2.5f -> "Ready for Transfer to Dry Cask Storage (DGR Interim)"
            tYears >= 3.0f -> "Transition Phase (Forced Wet Pool Convection)"
            else -> "High Thermal Activity (Active Spent Fuel Pool Cooling Required)"
        }

        return DecayHeatResult(
            decayHeatKwPerMtu = decayKw.coerceAtLeast(0.1f),
            radioactivityKiloCuriesPerMtu = curies.coerceAtLeast(1f),
            poolCoolingYearsRequired = poolYears,
            dryCaskStorageReadiness = readiness
        )
    }
}
