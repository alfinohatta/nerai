package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CogenerationResult(
    val hydrogenProductionTonnesPerYear: Float,
    val seawaterDesalinationM3PerDay: Float,
    val combinedSystemEfficiencyPercentage: Float,
    val co2EmissionsAvoidedTonnesPerYear: Float
)

class CogenerationViewModel : ViewModel() {

    private val _thermalPowerMwth = MutableStateFlow(600f) // 600 MWth SMR
    val thermalPowerMwth: StateFlow<Float> = _thermalPowerMwth.asStateFlow()

    private val _outletTemperatureC = MutableStateFlow(750f) // 750°C High Temp Gas Reactor
    val outletTemperatureC: StateFlow<Float> = _outletTemperatureC.asStateFlow()

    private val _cogenerationThermalFractionPct = MutableStateFlow(40f) // 40% thermal split
    val cogenerationThermalFractionPct: StateFlow<Float> = _cogenerationThermalFractionPct.asStateFlow()

    fun updatePowerMwth(v: Float) { _thermalPowerMwth.value = v }
    fun updateTemperatureC(v: Float) { _outletTemperatureC.value = v }
    fun updateThermalFraction(v: Float) { _cogenerationThermalFractionPct.value = v }

    fun calculateCogeneration(): CogenerationResult {
        val thermalPower = _thermalPowerMwth.value
        val temp = _outletTemperatureC.value
        val fraction = _cogenerationThermalFractionPct.value / 100f

        val thermalForProcess = thermalPower * fraction
        val thermalForElectric = thermalPower * (1f - fraction)

        // Hydrogen yield via High-Temp Steam Electrolysis (HTSE)
        val h2TonnesYear = (thermalForProcess * 0.45f * 8760f * 0.90f) / 33.3f

        // Seawater desalination yield (RO / MED)
        val waterM3Day = thermalForProcess * 120f

        // Combined Cogeneration Efficiency (Electricity + Process Heat utilization)
        val electricEfficiency = 0.35f + (temp - 300f) * 0.0003f
        val overallEfficiency = (thermalForElectric * electricEfficiency + thermalForProcess * 0.82f) / thermalPower

        val co2Avoided = (thermalPower * 8760f * 0.90f * 0.650f) / 1000f

        return CogenerationResult(
            hydrogenProductionTonnesPerYear = h2TonnesYear,
            seawaterDesalinationM3PerDay = waterM3Day,
            combinedSystemEfficiencyPercentage = overallEfficiency * 100f,
            co2EmissionsAvoidedTonnesPerYear = co2Avoided
        )
    }
}
