package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

data class LoadFollowingResult(
    val gridFrequencyHz: Float, // Target 50.0 Hz
    val smrPowerRampMwPerMin: Float,
    val gridStabilityStatus: String,
    val thermalStressWarning: String
)

class LoadFollowingViewModel : ViewModel() {

    private val _smrRampCapabilityPctPerMin = MutableStateFlow(5.0f) // 5% / min
    val smrRampCapabilityPctPerMin: StateFlow<Float> = _smrRampCapabilityPctPerMin.asStateFlow()

    private val _renewablePenetrationPct = MutableStateFlow(40f) // 40% Solar/Wind
    val renewablePenetrationPct: StateFlow<Float> = _renewablePenetrationPct.asStateFlow()

    private val _abruptDropMw = MutableStateFlow(150f) // 150 MW sudden drop
    val abruptDropMw: StateFlow<Float> = _abruptDropMw.asStateFlow()

    fun updateRampCapability(v: Float) { _smrRampCapabilityPctPerMin.value = v }
    fun updateRenewablePenetration(v: Float) { _renewablePenetrationPct.value = v }
    fun updateDropMw(v: Float) { _abruptDropMw.value = v }

    fun calculateLoadFollowing(): LoadFollowingResult {
        val rampPct = _smrRampCapabilityPctPerMin.value
        val drop = _abruptDropMw.value

        val rampMwPerMin = 300f * (rampPct / 100f) // 300 MWe SMR

        // Frequency deviation delta f = drop / (rampMwPerMin * 10)
        val deltaFreq = (drop / (rampMwPerMin * 12f)).coerceIn(0.05f, 1.2f)
        val freq = 50.0f - deltaFreq

        val status = when {
            abs(50.0f - freq) <= 0.2f -> "Stable Grid Frequency (Grid Code Compliant)"
            abs(50.0f - freq) <= 0.5f -> "Moderate Frequency Fluctuation (Spinning Reserve Engaged)"
            else -> "Frequency Excursion Risk (Automatic Load Shedding Recommended)"
        }

        val stress = if (rampPct > 8.0f) "High Thermal Stress on Pressure Vessel & Turbine" else "Normal Thermal Gradient Margin"

        return LoadFollowingResult(
            gridFrequencyHz = freq,
            smrPowerRampMwPerMin = rampMwPerMin,
            gridStabilityStatus = status,
            thermalStressWarning = stress
        )
    }
}
