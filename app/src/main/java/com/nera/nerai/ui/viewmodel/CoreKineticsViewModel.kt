package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CoreKineticsResult(
    val reactivityPcm: Float,
    val promptCriticalMargin: Float, // % below prompt critical (650 pcm)
    val dnbrThermalMargin: Float, // Departure from Nucleate Boiling Ratio (> 1.3 is safe)
    val coreStatus: String, // Safe, Warning, Trip Threshold
    val delayedNeutronFraction: Float = 0.0065f // beta
)

class CoreKineticsViewModel : ViewModel() {

    private val _controlRodInsertion = MutableStateFlow(25f) // % inserted
    val controlRodInsertion: StateFlow<Float> = _controlRodInsertion.asStateFlow()

    private val _moderatorTemperature = MutableStateFlow(290f) // °C
    val moderatorTemperature: StateFlow<Float> = _moderatorTemperature.asStateFlow()

    private val _corePowerLevel = MutableStateFlow(100f) // % thermal power
    val corePowerLevel: StateFlow<Float> = _corePowerLevel.asStateFlow()

    fun updateControlRodInsertion(v: Float) { _controlRodInsertion.value = v }
    fun updateModeratorTemperature(v: Float) { _moderatorTemperature.value = v }
    fun updateCorePowerLevel(v: Float) { _corePowerLevel.value = v }

    fun calculateKinetics(): CoreKineticsResult {
        val rod = _controlRodInsertion.value
        val temp = _moderatorTemperature.value
        val power = _corePowerLevel.value

        // Rod reactivity: 0% inserted = +300 pcm, 100% inserted = -3000 pcm
        val rodReactivityPcm = 300f - (rod * 33f)

        // Moderator temperature coefficient: -10 pcm/°C above 290°C baseline
        val tempReactivityPcm = (290f - temp) * 10f

        val totalReactivityPcm = rodReactivityPcm + tempReactivityPcm

        // Prompt critical threshold = +650 pcm (beta = 0.0065)
        val marginToPromptCritical = ((650f - totalReactivityPcm) / 650f) * 100f

        // DNBR estimate (base 2.1 at 100% power, decreases as power increases)
        val dnbr = (2.1f * (100f / power.coerceAtLeast(1f)))

        val status = when {
            totalReactivityPcm >= 600f || dnbr < 1.3f -> "Trip Threshold Exceeded (Automatic Scram)"
            totalReactivityPcm >= 200f || dnbr < 1.5f -> "Operational Warning (Reactivity Surge)"
            else -> "Safe Core Operation"
        }

        return CoreKineticsResult(
            reactivityPcm = totalReactivityPcm,
            promptCriticalMargin = marginToPromptCritical.coerceIn(0f, 100f),
            dnbrThermalMargin = dnbr,
            coreStatus = status
        )
    }
}
