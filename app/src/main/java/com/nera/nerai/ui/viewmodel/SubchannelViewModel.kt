package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SubchannelResult(
    val maxCoolantVelocityMetersPerSec: Float,
    val pressureDropKpa: Float,
    val dnbMarginFactor: Float, // Target > 1.30
    val subchannelFlowStatus: String
)

class SubchannelViewModel : ViewModel() {

    private val _inletVelocityMetersPerSec = MutableStateFlow(4.5f) // 4.5 m/s
    val inletVelocityMetersPerSec: StateFlow<Float> = _inletVelocityMetersPerSec.asStateFlow()

    private val _inletTempC = MutableStateFlow(290f) // 290°C inlet
    val inletTempC: StateFlow<Float> = _inletTempC.asStateFlow()

    fun updateVelocity(v: Float) { _inletVelocityMetersPerSec.value = v }
    fun updateInletTemp(v: Float) { _inletTempC.value = v }

    fun calculateSubchannel(): SubchannelResult {
        val vel = _inletVelocityMetersPerSec.value
        val temp = _inletTempC.value

        val maxVel = vel * 1.25f
        val deltaP = (vel * vel * 2.8f) + (temp * 0.05f)
        val dnbMargin = (maxVel / 3.0f) * (1.6f - (temp / 350f))

        val status = when {
            dnbMargin >= 1.35f -> "Adequate Thermal Hydraulic Margin (DNBR Compliant)"
            dnbMargin >= 1.15f -> "Elevated Heat Flux Warning (Reduced DNB Margin)"
            else -> "Boiling Transition Hazard (Localized Voiding Risk)"
        }

        return SubchannelResult(
            maxCoolantVelocityMetersPerSec = maxVel,
            pressureDropKpa = deltaP,
            dnbMarginFactor = dnbMargin.coerceIn(0.8f, 2.5f),
            subchannelFlowStatus = status
        )
    }
}
