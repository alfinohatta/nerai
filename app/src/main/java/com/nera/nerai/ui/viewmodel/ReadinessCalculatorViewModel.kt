package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReadinessDimension(
    val id: String,
    val title: String,
    val description: String,
    var score: Float // 0.0 to 100.0
)

data class ReadinessResult(
    val totalScore: Float,
    val tierLabel: String,
    val recommendations: List<String>
)

class ReadinessCalculatorViewModel : ViewModel() {

    private val _regulatoryScore = MutableStateFlow(80f)
    val regulatoryScore: StateFlow<Float> = _regulatoryScore.asStateFlow()

    private val _gridScore = MutableStateFlow(65f)
    val gridScore: StateFlow<Float> = _gridScore.asStateFlow()

    private val _humanCapitalScore = MutableStateFlow(70f)
    val humanCapitalScore: StateFlow<Float> = _humanCapitalScore.asStateFlow()

    private val _financingScore = MutableStateFlow(55f)
    val financingScore: StateFlow<Float> = _financingScore.asStateFlow()

    private val _publicAcceptanceScore = MutableStateFlow(60f)
    val publicAcceptanceScore: StateFlow<Float> = _publicAcceptanceScore.asStateFlow()

    fun updateScore(dimensionId: String, newScore: Float) {
        when (dimensionId) {
            "regulatory" -> _regulatoryScore.value = newScore
            "grid" -> _gridScore.value = newScore
            "human_capital" -> _humanCapitalScore.value = newScore
            "financing" -> _financingScore.value = newScore
            "public_acceptance" -> _publicAcceptanceScore.value = newScore
        }
    }

    fun calculateResult(): ReadinessResult {
        val total = (_regulatoryScore.value + _gridScore.value + _humanCapitalScore.value + _financingScore.value + _publicAcceptanceScore.value) / 5.0f

        val tier = when {
            total >= 85f -> "Fully Deployment Ready"
            total >= 70f -> "Substantially Ready"
            total >= 50f -> "Emerging Readiness"
            else -> "Early Assessment Stage"
        }

        val recs = mutableListOf<String>()
        if (_regulatoryScore.value < 75f) recs.add("Strengthen BAPETEN/IAEA regulatory licensing frameworks for SMR passive safety systems.")
        if (_gridScore.value < 75f) recs.add("Upgrade regional transmission grid stability and load-following integration.")
        if (_financingScore.value < 75f) recs.add("Establish public-private partnership (PPP) financing and PPA guarantees.")
        if (_humanCapitalScore.value < 75f) recs.add("Expand university nuclear engineering, radiation protection, and operator training programs.")

        if (recs.isEmpty()) recs.add("National infrastructure demonstrates high readiness for preliminary SMR licensing applications.")

        return ReadinessResult(total, tier, recs)
    }
}
