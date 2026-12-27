package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SafeguardsAssessmentResult(
    val riskRating: String, // Low Proliferation Risk, Moderate Risk, High Risk
    val complianceScore: Int, // 0 - 100
    val recommendations: List<String>
)

class SafeguardsAssessmentViewModel : ViewModel() {

    private val _enrichmentLevelScore = MutableStateFlow(85f) // LEU/HALEU
    val enrichmentLevelScore: StateFlow<Float> = _enrichmentLevelScore.asStateFlow()

    private val _reprocessingRiskScore = MutableStateFlow(90f) // Direct disposal vs pyroprocessing
    val reprocessingRiskScore: StateFlow<Float> = _reprocessingRiskScore.asStateFlow()

    private val _inspectorAccessScore = MutableStateFlow(95f) // IAEA INFCIRC/540
    val inspectorAccessScore: StateFlow<Float> = _inspectorAccessScore.asStateFlow()

    private val _physicalSecurityScore = MutableStateFlow(88f) // INFCIRC/225
    val physicalSecurityScore: StateFlow<Float> = _physicalSecurityScore.asStateFlow()

    fun updateEnrichmentScore(v: Float) { _enrichmentLevelScore.value = v }
    fun updateReprocessingScore(v: Float) { _reprocessingRiskScore.value = v }
    fun updateInspectorAccessScore(v: Float) { _inspectorAccessScore.value = v }
    fun updatePhysicalSecurityScore(v: Float) { _physicalSecurityScore.value = v }

    fun calculateAssessment(): SafeguardsAssessmentResult {
        val total = (_enrichmentLevelScore.value + _reprocessingRiskScore.value + _inspectorAccessScore.value + _physicalSecurityScore.value) / 4f

        val rating = when {
            total >= 85f -> "Low Proliferation Risk (Fully Safeguarded)"
            total >= 70f -> "Moderate Risk (Requires Enhanced IAEA Surveillance)"
            else -> "High Proliferation Risk (Additional Controls Required)"
        }

        val recs = mutableListOf<String>()
        if (_enrichmentLevelScore.value < 80f) recs.add("Ensure HALEU enrichment (19.75% U-235) remains strictly under 20% proliferation threshold.")
        if (_inspectorAccessScore.value < 80f) recs.add("Ratify IAEA Additional Protocol (INFCIRC/540) to permit unannounced site inspections.")
        if (_reprocessingRiskScore.value < 80f) recs.add("Implement proliferation-resistant dry cask storage prior to reprocessing evaluation.")

        if (recs.isEmpty()) recs.add("Facility design fully satisfies IAEA INFCIRC/225 physical protection and safeguards standards.")

        return SafeguardsAssessmentResult(rating, total.toInt(), recs)
    }
}
