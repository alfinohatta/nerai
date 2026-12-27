package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DataCenterMatchResult(
    val powerUsageEffectivenessPue: Float, // PUE (Target < 1.08)
    val totalSmrElectricOutputMwe: Float,
    val co2AvoidedTonnesPerYear: Float,
    val thermalWasteHeatRecoveredMwth: Float,
    val gridUptimePercentage: Float
)

class DataCenterToolViewModel : ViewModel() {

    private val _dataCenterDemandMwe = MutableStateFlow(200f) // 200 MWe AI Data Center
    val dataCenterDemandMwe: StateFlow<Float> = _dataCenterDemandMwe.asStateFlow()

    private val _smrModuleCount = MutableStateFlow(4) // 4 SMR Modules (77 MWe each = 308 MWe)
    val smrModuleCount: StateFlow<Int> = _smrModuleCount.asStateFlow()

    private val _heatRecoveryPct = MutableStateFlow(65f) // 65% waste heat recovery
    val heatRecoveryPct: StateFlow<Float> = _heatRecoveryPct.asStateFlow()

    fun updateDemandMwe(v: Float) { _dataCenterDemandMwe.value = v }
    fun updateSmrCount(v: Int) { _smrModuleCount.value = v }
    fun updateHeatRecovery(v: Float) { _heatRecoveryPct.value = v }

    fun calculateDataCenterMatch(): DataCenterMatchResult {
        val demand = _dataCenterDemandMwe.value
        val count = _smrModuleCount.value
        val recovery = _heatRecoveryPct.value / 100f

        val smrOutput = count * 77f // 77 MWe per NuScale-style module
        val totalThermal = smrOutput * 2.1f // ~160 MWth per module
        val recoveredThermal = totalThermal * recovery

        // PUE calculation: Standard PUE = 1.25, with nuclear waste heat recovery = 1.05
        val pue = (1.25f - (recovery * 0.20f)).coerceIn(1.03f, 1.30f)

        val co2 = (smrOutput * 8760f * 0.95f * 0.65f) / 1000f

        val uptime = if (smrOutput >= demand) 99.999f else (smrOutput / demand) * 100f

        return DataCenterMatchResult(
            powerUsageEffectivenessPue = pue,
            totalSmrElectricOutputMwe = smrOutput,
            co2AvoidedTonnesPerYear = co2,
            thermalWasteHeatRecoveredMwth = recoveredThermal,
            gridUptimePercentage = uptime.coerceAtMost(99.999f)
        )
    }
}
