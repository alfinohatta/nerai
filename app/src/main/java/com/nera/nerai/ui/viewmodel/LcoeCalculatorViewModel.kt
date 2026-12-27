package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.pow

data class LcoeResult(
    val lcoeDollarsPerMwh: Float,
    val capitalCostComponent: Float,
    val omCostComponent: Float,
    val fuelCostComponent: Float,
    val technologyName: String
)

class LcoeCalculatorViewModel : ViewModel() {

    private val _overnightCapitalCost = MutableStateFlow(4500f) // $/kW for SMR
    val overnightCapitalCost: StateFlow<Float> = _overnightCapitalCost.asStateFlow()

    private val _discountRate = MutableStateFlow(7.0f) // %
    val discountRate: StateFlow<Float> = _discountRate.asStateFlow()

    private val _capacityFactor = MutableStateFlow(90.0f) // %
    val capacityFactor: StateFlow<Float> = _capacityFactor.asStateFlow()

    private val _fixedOmCost = MutableStateFlow(90.0f) // $/kW-year
    val fixedOmCost: StateFlow<Float> = _fixedOmCost.asStateFlow()

    private val _fuelCost = MutableStateFlow(12.0f) // $/MWh
    val fuelCost: StateFlow<Float> = _fuelCost.asStateFlow()

    fun updateOvernightCapitalCost(v: Float) { _overnightCapitalCost.value = v }
    fun updateDiscountRate(v: Float) { _discountRate.value = v }
    fun updateCapacityFactor(v: Float) { _capacityFactor.value = v }
    fun updateFixedOmCost(v: Float) { _fixedOmCost.value = v }
    fun updateFuelCost(v: Float) { _fuelCost.value = v }

    fun calculateLcoe(): LcoeResult {
        val occ = _overnightCapitalCost.value // $/kW
        val r = _discountRate.value / 100f
        val cf = _capacityFactor.value / 100f
        val n = 40f // 40-year operational lifetime

        // Capital Recovery Factor (CRF)
        val crf = (r * (1f + r).pow(n)) / ((1f + r).pow(n) - 1f)

        // Annualized capital cost per kW per year
        val annualizedCapitalKw = occ * crf

        // Generation per kW per year = 8760 hours * Capacity Factor
        val annualKwhPerKw = 8760f * cf
        val annualMwhPerKw = annualKwhPerKw / 1000f

        // Capital Component $/MWh
        val capComponent = (annualizedCapitalKw / annualMwhPerKw)

        // O&M Component $/MWh
        val omComponent = (_fixedOmCost.value / annualMwhPerKw)

        // Fuel Component $/MWh
        val fuelComponent = _fuelCost.value

        val totalLcoe = capComponent + omComponent + fuelComponent

        return LcoeResult(
            lcoeDollarsPerMwh = totalLcoe,
            capitalCostComponent = capComponent,
            omCostComponent = omComponent,
            fuelCostComponent = fuelComponent,
            technologyName = "Small Modular Reactor (SMR)"
        )
    }
}
