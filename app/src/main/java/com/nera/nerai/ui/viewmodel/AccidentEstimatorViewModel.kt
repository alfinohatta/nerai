package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AccidentEstimatorResult(
    val iodine131ReleaseFraction: Float, // %
    val cesium137ReleaseFraction: Float, // %
    val containmentIntegrityStatus: String, // Intact, Pressurized, Vented, Rupture Risk
    val recommendedBufferKm: Float
)

class AccidentEstimatorViewModel : ViewModel() {

    private val _coreThermalPowerMwth = MutableStateFlow(900f) // MWth
    val coreThermalPowerMwth: StateFlow<Float> = _coreThermalPowerMwth.asStateFlow()

    private val _containmentPressureMargin = MutableStateFlow(85f) // %
    val containmentPressureMargin: StateFlow<Float> = _containmentPressureMargin.asStateFlow()

    private val _passiveCoolingDegradation = MutableStateFlow(10f) // % degraded
    val passiveCoolingDegradation: StateFlow<Float> = _passiveCoolingDegradation.asStateFlow()

    fun updatePowerMwth(v: Float) { _coreThermalPowerMwth.value = v }
    fun updatePressureMargin(v: Float) { _containmentPressureMargin.value = v }
    fun updateCoolingDegradation(v: Float) { _passiveCoolingDegradation.value = v }

    fun calculateEstimate(): AccidentEstimatorResult {
        val power = _coreThermalPowerMwth.value
        val margin = _containmentPressureMargin.value
        val degradation = _passiveCoolingDegradation.value

        // Fission product release fractions based on containment pressure & cooling degradation
        val i131Fraction = (degradation * 0.05f) + ((100f - margin) * 0.03f)
        val cs137Fraction = (degradation * 0.03f) + ((100f - margin) * 0.02f)

        val status = when {
            margin < 30f -> "Rupture Risk (High Pressure Warning)"
            degradation > 60f -> "Filtered Venting Required"
            margin < 70f -> "Pressurized Containment Boundary"
            else -> "Intact Containment Boundary (Passive Cooling Active)"
        }

        // Buffer radius calculation (SMRs require < 1 km vs 16 km for large reactors)
        val bufferKm = (power / 900f) * (0.8f + (degradation / 100f) * 2f)

        return AccidentEstimatorResult(
            iodine131ReleaseFraction = i131Fraction.coerceIn(0.01f, 10f),
            cesium137ReleaseFraction = cs137Fraction.coerceIn(0.01f, 5f),
            containmentIntegrityStatus = status,
            recommendedBufferKm = bufferKm
        )
    }
}
