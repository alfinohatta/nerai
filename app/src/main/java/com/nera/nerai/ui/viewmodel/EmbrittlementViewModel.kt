package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EmbrittlementResult(
    val dbttShiftTempC: Float, // Ductile-to-Brittle Transition Temp shift
    val ptsMarginSafetyFactor: Float,
    val rpvStructuralStatus: String // Safe Operation, PTS Warning, Thermal Annealing Recommended
)

class EmbrittlementViewModel : ViewModel() {

    private val _operatingLifespanYears = MutableStateFlow(60f) // 60-year plant life
    val operatingLifespanYears: StateFlow<Float> = _operatingLifespanYears.asStateFlow()

    private val _fastFluence10e19 = MutableStateFlow(3.2f) // 3.2 x 10^19 n/cm2
    val fastFluence10e19: StateFlow<Float> = _fastFluence10e19.asStateFlow()

    fun updateLifespan(v: Float) { _operatingLifespanYears.value = v }
    fun updateFluence(v: Float) { _fastFluence10e19.value = v }

    fun calculateEmbrittlement(): EmbrittlementResult {
        val years = _operatingLifespanYears.value
        val fluence = _fastFluence10e19.value

        val dbttShift = (fluence * 18.5f) + (years * 0.4f)
        val ptsMargin = (3.5f - (dbttShift / 60f)).coerceAtLeast(1.1f)

        val status = when {
            ptsMargin >= 1.6f -> "Safe RPV Integrity (Within 80-Year Life Extension Margin)"
            ptsMargin >= 1.3f -> "Pressurized Thermal Shock Warning (Increased Vessel Surveillance)"
            else -> "High Embrittlement Hazard (In-Situ Thermal Annealing Recommended)"
        }

        return EmbrittlementResult(
            dbttShiftTempC = dbttShift,
            ptsMarginSafetyFactor = ptsMargin,
            rpvStructuralStatus = status
        )
    }
}
