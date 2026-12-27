package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SupplyChainResult(
    val totalModuleLeadTimeMonths: Int,
    val primaryBottleneckComponent: String,
    val factoryLearningCurveSavingsPct: Float,
    val annualModuleOutputUnits: Int
)

class SupplyChainViewModel : ViewModel() {

    private val _annualFactoryTargetUnits = MutableStateFlow(6f) // 6 SMR modules/yr
    val annualFactoryTargetUnits: StateFlow<Float> = _annualFactoryTargetUnits.asStateFlow()

    private val _heavyForgingCapacityUnits = MutableStateFlow(4f) // Heavy forge capacity = 4/yr
    val heavyForgingCapacityUnits: StateFlow<Float> = _heavyForgingCapacityUnits.asStateFlow()

    fun updateTargetUnits(v: Float) { _annualFactoryTargetUnits.value = v }
    fun updateForgingCapacity(v: Float) { _heavyForgingCapacityUnits.value = v }

    fun calculateSupplyChain(): SupplyChainResult {
        val target = _annualFactoryTargetUnits.value
        val forgeCap = _heavyForgingCapacityUnits.value

        val isBottleneck = target > forgeCap
        val bottleneckName = if (isBottleneck) "Ultra-Heavy RPV Shell Forgings (Forging Press Deficit)" else "Steam Generator Tube Fabrication"

        var leadTime = 36 // Months for FOAK
        if (isBottleneck) leadTime += 14

        val learningSavings = (target * 2.5f).coerceAtMost(35f)
        val actualOutput = if (isBottleneck) forgeCap.toInt() else target.toInt()

        return SupplyChainResult(
            totalModuleLeadTimeMonths = leadTime,
            primaryBottleneckComponent = bottleneckName,
            factoryLearningCurveSavingsPct = learningSavings,
            annualModuleOutputUnits = actualOutput
        )
    }
}
