package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class FnppResult(
    val pitchRollAngleDegrees: Float,
    val mooringLineTensionSafetyFactor: Float,
    val tsunamiSurgeDampingIndexPct: Float,
    val floatingPlatformSafetyClass: String // Normal Operable, Dynamic Damping Active, Emergency Ballast Warning
)

class FnppViewModel : ViewModel() {

    private val _bargeDisplacementTonnes = MutableStateFlow(25000f) // 25,000 Tonnes FNPP Barge
    val bargeDisplacementTonnes: StateFlow<Float> = _bargeDisplacementTonnes.asStateFlow()

    private val _waveHeightMeters = MutableStateFlow(4.5f) // 4.5m Wave Height
    val waveHeightMeters: StateFlow<Float> = _waveHeightMeters.asStateFlow()

    private val _breakwaterDampingPct = MutableStateFlow(75f) // 75% Breakwater Damping
    val breakwaterDampingPct: StateFlow<Float> = _breakwaterDampingPct.asStateFlow()

    fun updateDisplacement(v: Float) { _bargeDisplacementTonnes.value = v }
    fun updateWaveHeight(v: Float) { _waveHeightMeters.value = v }
    fun updateDamping(v: Float) { _breakwaterDampingPct.value = v }

    fun calculateFnpp(): FnppResult {
        val disp = _bargeDisplacementTonnes.value
        val wave = _waveHeightMeters.value
        val damping = _breakwaterDampingPct.value / 100f

        val effectiveWave = wave * (1f - 0.7f * damping)
        val pitchAngle = (effectiveWave / (disp / 10000f)) * 2.2f

        val tensionSf = (4.5f - (effectiveWave * 0.25f)).coerceAtLeast(1.1f)
        val surgeDamping = (1f - (effectiveWave / 12f)) * 100f

        val safetyClass = when {
            pitchAngle <= 3.0f -> "Normal Operable Motion (Reactor Within Pitch Limits)"
            pitchAngle <= 6.0f -> "Dynamic Motion Damping Active (Active Ballast Engaged)"
            else -> "High Motion Hazard (Reactor Shutdown & Mooring Lockout Recommended)"
        }

        return FnppResult(
            pitchRollAngleDegrees = pitchAngle,
            mooringLineTensionSafetyFactor = tensionSf,
            tsunamiSurgeDampingIndexPct = surgeDamping.coerceIn(20f, 98f),
            floatingPlatformSafetyClass = safetyClass
        )
    }
}
