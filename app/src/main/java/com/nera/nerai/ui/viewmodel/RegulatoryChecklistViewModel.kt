package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RegulatoryMilestone(
    val id: String,
    val standardCode: String, // e.g. IAEA SSG-9 or BAPETEN Reg. 4/2013
    val title: String,
    val description: String,
    var isCompleted: Boolean = false
)

class RegulatoryChecklistViewModel : ViewModel() {

    private val _milestones = MutableStateFlow(
        listOf(
            RegulatoryMilestone(
                id = "m1",
                standardCode = "IAEA SSG-9 / BAPETEN Reg 3/2013",
                title = "Site Evaluation & Seismic Hazard Risk Assessment",
                description = "Evaluation of geological stability, tsunami risks, and cooling water accessibility for candidate sites.",
                isCompleted = true
            ),
            RegulatoryMilestone(
                id = "m2",
                standardCode = "BAPETEN Reg 4/2013",
                title = "Environmental Impact Assessment (AMDAL) & Public Consultation",
                description = "Comprehensive environmental baseline survey and public hearings with local stakeholders.",
                isCompleted = true
            ),
            RegulatoryMilestone(
                id = "m3",
                standardCode = "IAEA SSR-2/1 (Rev. 1)",
                title = "Design Safety Review & Passive Cooling Validation",
                description = "Independent verification of passive decay heat removal systems without external AC power.",
                isCompleted = false
            ),
            RegulatoryMilestone(
                id = "m4",
                standardCode = "BAPETEN Reg 8/2014 & IAEA INFCIRC/225",
                title = "Physical Protection & Nuclear Material Safeguards",
                description = "Physical security barrier validation and nuclear material accounting procedures.",
                isCompleted = false
            ),
            RegulatoryMilestone(
                id = "m5",
                standardCode = "BAPETEN Operator Licensing",
                title = "Control Room Operator Certification & Training",
                description = "Simulator operator training and BAPETEN licensing certification for plant engineers.",
                isCompleted = false
            )
        )
    )
    val milestones: StateFlow<List<RegulatoryMilestone>> = _milestones.asStateFlow()

    fun toggleMilestone(id: String) {
        _milestones.value = _milestones.value.map { milestone ->
            if (milestone.id == id) milestone.copy(isCompleted = !milestone.isCompleted) else milestone
        }
    }

    fun getCompletionPercentage(): Int {
        val total = _milestones.value.size
        val completed = _milestones.value.count { it.isCompleted }
        return if (total > 0) (completed * 100) / total else 0
    }
}
