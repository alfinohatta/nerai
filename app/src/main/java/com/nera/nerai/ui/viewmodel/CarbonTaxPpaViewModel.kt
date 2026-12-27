package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CarbonTaxPpaResult(
    val carbonPremiumPerMwh: Float,
    val adjustedPpaRevenuePerMwh: Float,
    val annualRevenueMillionUsd: Float,
    val projectPaybackYears: Float,
    val internalRateOfReturnPercentage: Float
)

class CarbonTaxPpaViewModel : ViewModel() {

    private val _carbonTaxRate = MutableStateFlow(50f) // $/tonne CO2
    val carbonTaxRate: StateFlow<Float> = _carbonTaxRate.asStateFlow()

    private val _basePpaPrice = MutableStateFlow(75f) // $/MWh
    val basePpaPrice: StateFlow<Float> = _basePpaPrice.asStateFlow()

    private val _plantCapacityMwe = MutableStateFlow(300f) // MWe
    val plantCapacityMwe: StateFlow<Float> = _plantCapacityMwe.asStateFlow()

    fun updateCarbonTaxRate(v: Float) { _carbonTaxRate.value = v }
    fun updateBasePpaPrice(v: Float) { _basePpaPrice.value = v }
    fun updatePlantCapacityMwe(v: Float) { _plantCapacityMwe.value = v }

    fun calculateSensitivity(): CarbonTaxPpaResult {
        val tax = _carbonTaxRate.value
        val ppa = _basePpaPrice.value
        val mwe = _plantCapacityMwe.value

        // Premium earned by zero-carbon nuclear replacing coal baseline (0.8 tonnes CO2/MWh)
        val premiumMwh = tax * 0.8f
        val effectivePpa = ppa + premiumMwh

        // Annual generation (90% capacity factor)
        val annualMwh = mwe * 8760f * 0.90f
        val annualRevenueMillion = (annualMwh * effectivePpa) / 1e6f

        // Estimated CapEx = $4500/kW * MWe * 1000
        val capexMillion = (mwe * 4500f * 1000f) / 1e6f
        val payback = capexMillion / (annualRevenueMillion * 0.65f) // 65% net margin
        val irr = (1f / payback) * 100f + 3f

        return CarbonTaxPpaResult(
            carbonPremiumPerMwh = premiumMwh,
            adjustedPpaRevenuePerMwh = effectivePpa,
            annualRevenueMillionUsd = annualRevenueMillion,
            projectPaybackYears = payback,
            internalRateOfReturnPercentage = irr
        )
    }
}
