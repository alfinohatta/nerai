package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class WasteStrategyOption(
    val id: String,
    val title: String,
    val description: String,
    val decayHalfLifeYears: String,
    val hlwVolumePerTwh: String,
    val decommissioningReserveCostPerKw: String,
    val proliferationRisk: String // Low, Medium, High
)

class DecommissioningViewModel : ViewModel() {

    private val _strategies = MutableStateFlow(
        listOf(
            WasteStrategyOption(
                id = "strat_1",
                title = "Deep Geological Repository (DGR)",
                description = "Permanent disposal in stable granite or clay formations 500 meters underground.",
                decayHalfLifeYears = "100,000+ years to natural background",
                hlwVolumePerTwh = "2.5 m³ / TWh",
                decommissioningReserveCostPerKw = "\$350 / kW",
                proliferationRisk = "Low Proliferation Risk"
            ),
            WasteStrategyOption(
                id = "strat_2",
                title = "Dry Cask Surface Storage (Interim)",
                description = "Shielded steel-and-concrete casks cooled by natural air convection for 60-100 years.",
                decayHalfLifeYears = "60-100 years interim cooling",
                hlwVolumePerTwh = "3.2 m³ / TWh",
                decommissioningReserveCostPerKw = "\$180 / kW",
                proliferationRisk = "Low Proliferation Risk (Monitored)"
            ),
            WasteStrategyOption(
                id = "strat_3",
                title = "Pyroprocessing & Transuranic Actinide Recycling",
                description = "Electrochemical reprocessing extracting plutonium and minor actinides for fast reactor re-use.",
                decayHalfLifeYears = "300 years (reduced by 99%)",
                hlwVolumePerTwh = "0.4 m³ / TWh",
                decommissioningReserveCostPerKw = "\$650 / kW",
                proliferationRisk = "Medium (Requires Safeguards)"
            )
        )
    )
    val strategies: StateFlow<List<WasteStrategyOption>> = _strategies.asStateFlow()
}
