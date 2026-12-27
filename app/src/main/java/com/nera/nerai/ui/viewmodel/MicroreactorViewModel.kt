package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class MicroreactorResult(
    val annualDieselDisplacedLitersMillion: Float,
    val microgridStabilityIndex: Float, // % Margin
    val microreactorLcoePerMwh: Float, // $/MWh
    val transportabilityFootprint: String, // Single 40ft ISO Container
    val fuelCoreLifeYears: Int
)

class MicroreactorViewModel : ViewModel() {

    private val _powerOutputMwe = MutableStateFlow(10f) // 10 MWe Microreactor
    val powerOutputMwe: StateFlow<Float> = _powerOutputMwe.asStateFlow()

    private val _loadVariabilityPct = MutableStateFlow(35f) // 35% load fluctuation
    val loadVariabilityPct: StateFlow<Float> = _loadVariabilityPct.asStateFlow()

    private val _dieselCostPerLiter = MutableStateFlow(1.20f) // $1.20 / Liter
    val dieselCostPerLiter: StateFlow<Float> = _dieselCostPerLiter.asStateFlow()

    fun updatePowerMwe(v: Float) { _powerOutputMwe.value = v }
    fun updateLoadVariability(v: Float) { _loadVariabilityPct.value = v }
    fun updateDieselCost(v: Float) { _dieselCostPerLiter.value = v }

    fun calculateMicroreactor(): MicroreactorResult {
        val power = _powerOutputMwe.value
        val variability = _loadVariabilityPct.value
        val dieselPrice = _dieselCostPerLiter.value

        // Diesel fuel displaced: ~0.25 L per kWh
        val annualKwh = power * 1000f * 8760f * 0.90f
        val dieselDisplacedLiters = (annualKwh * 0.25f) / 1000000f // Million Liters

        // Microgrid stability margin (solid state heat pipe / gas reactor load following)
        val stabilityMargin = 95f - (variability * 0.3f)

        // Estimated Microreactor LCOE ($/MWh) vs Diesel ($0.30/kWh = $300/MWh)
        val microreactorLcoe = 110f + (20f / (power / 5f))

        val footprint = if (power <= 5f) "Single 20ft ISO Shipping Container" else "Dual 40ft ISO Shipping Containers"

        return MicroreactorResult(
            annualDieselDisplacedLitersMillion = dieselDisplacedLiters,
            microgridStabilityIndex = stabilityMargin,
            microreactorLcoePerMwh = microreactorLcoe,
            transportabilityFootprint = footprint,
            fuelCoreLifeYears = 10
        )
    }
}
