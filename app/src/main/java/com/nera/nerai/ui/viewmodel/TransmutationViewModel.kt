package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TransmutationResult(
    val radiotoxicityReductionFactor: Float, // e.g. 50x
    val actinideConsumptionPct: Float,
    val dgrFootprintReductionPct: Float,
    val wasteHazardLifetimeYears: Int
)

class TransmutationViewModel : ViewModel() {

    private val _fastNeutronFlux10e15 = MutableStateFlow(3.5f) // 3.5x10^15 n/cm2-s
    val fastNeutronFlux10e15: StateFlow<Float> = _fastNeutronFlux10e15.asStateFlow()

    private val _minorActinideLoadingPct = MutableStateFlow(5.0f) // 5% Am/Np loading
    val minorActinideLoadingPct: StateFlow<Float> = _minorActinideLoadingPct.asStateFlow()

    fun updateFlux(v: Float) { _fastNeutronFlux10e15.value = v }
    fun updateLoading(v: Float) { _minorActinideLoadingPct.value = v }

    fun calculateTransmutation(): TransmutationResult {
        val flux = _fastNeutronFlux10e15.value
        val loading = _minorActinideLoadingPct.value

        val consumption = (flux * 8.5f * (loading / 5.0f)).coerceIn(15f, 85f)
        val reductionFactor = (consumption * 1.2f).coerceAtLeast(10f)
        val footprintReduction = 85f + (consumption * 0.12f)
        val lifetime = if (consumption > 40f) 300 else 10000

        return TransmutationResult(
            radiotoxicityReductionFactor = reductionFactor,
            actinideConsumptionPct = consumption,
            dgrFootprintReductionPct = footprintReduction.coerceAtMost(98f),
            wasteHazardLifetimeYears = lifetime
        )
    }
}
