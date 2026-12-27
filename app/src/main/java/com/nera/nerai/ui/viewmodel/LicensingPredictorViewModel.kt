package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LicensingPredictorResult(
    val estimatedReviewMonths: Int,
    val approvalProbabilityPercentage: Float,
    val regulatoryRiskRating: String, // Low Risk, Moderate Risk, High Risk
    val criticalPathMilestone: String
)

class LicensingPredictorViewModel : ViewModel() {

    private val _isFoakDesign = MutableStateFlow(false) // FOAK vs NOAK
    val isFoakDesign: StateFlow<Boolean> = _isFoakDesign.asStateFlow()

    private val _passiveSafetyLevel = MutableStateFlow(85f) // % Passive safety
    val passiveSafetyLevel: StateFlow<Float> = _passiveSafetyLevel.asStateFlow()

    private val _siteAmdalCompleted = MutableStateFlow(true)
    val siteAmdalCompleted: StateFlow<Boolean> = _siteAmdalCompleted.asStateFlow()

    fun toggleFoak() { _isFoakDesign.value = !_isFoakDesign.value }
    fun updatePassiveSafety(v: Float) { _passiveSafetyLevel.value = v }
    fun toggleAmdal() { _siteAmdalCompleted.value = !_siteAmdalCompleted.value }

    fun predictLicensing(): LicensingPredictorResult {
        val foak = _isFoakDesign.value
        val safety = _passiveSafetyLevel.value
        val amdal = _siteAmdalCompleted.value

        var baseMonths = if (foak) 48 else 24
        if (!amdal) baseMonths += 12
        baseMonths -= ((safety / 100f) * 6f).toInt()

        var probability = 85f
        if (foak) probability -= 15f
        if (!amdal) probability -= 20f
        probability += (safety / 100f) * 10f

        val rating = when {
            probability >= 80f -> "Low Regulatory Risk (Standard SMR Licensing)"
            probability >= 60f -> "Moderate Risk (Requires Environmental Clarifications)"
            else -> "High Risk (Unresolved Site Safety Review)"
        }

        val milestone = if (!amdal) "Site Environmental Impact Assessment (AMDAL)" else "BAPETEN Construction Permit Issuance"

        return LicensingPredictorResult(
            estimatedReviewMonths = baseMonths.coerceAtLeast(18),
            approvalProbabilityPercentage = probability.coerceIn(30f, 98f),
            regulatoryRiskRating = rating,
            criticalPathMilestone = milestone
        )
    }
}
