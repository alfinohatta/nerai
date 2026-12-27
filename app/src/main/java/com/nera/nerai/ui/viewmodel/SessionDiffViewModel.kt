package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DiffMetricItem(
    val metricName: String,
    val sessionAValue: String,
    val sessionBValue: String,
    val diffDelta: String,
    val isAdvantageA: Boolean
)

data class SessionDiffModel(
    val sessionATitle: String = "SMR Readiness in Indonesia (BAPETEN 2026)",
    val sessionBTitle: String = "SMR Prospects in SE Asia (IAEA 2026)",
    val metrics: List<DiffMetricItem> = listOf(
        DiffMetricItem("Levelized Cost (LCOE $/MWh)", "\$68 / MWh", "\$82 / MWh", "-\$14 / MWh (17% cheaper)", true),
        DiffMetricItem("Project CapEx (\$M)", "\$1,350 M", "\$1,620 M", "-\$270 M (16% savings)", true),
        DiffMetricItem("Licensing Lead Time", "28 Months", "42 Months", "-14 Months faster", true),
        DiffMetricItem("HALEU Enrichment Level", "19.75% U-235", "4.95% U-235", "+14.8% enrichment", false),
        DiffMetricItem("Thermal Cogeneration Output", "240 MWth", "180 MWth", "+60 MWth higher", true)
    )
)

class SessionDiffViewModel : ViewModel() {

    private val _diffData = MutableStateFlow(SessionDiffModel())
    val diffData: StateFlow<SessionDiffModel> = _diffData.asStateFlow()
}
