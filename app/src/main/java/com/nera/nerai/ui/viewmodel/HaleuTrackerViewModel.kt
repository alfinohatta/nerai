package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HaleuSupplierFacility(
    val id: String,
    val name: String,
    val location: String,
    val enrichmentCapacityTons: String,
    val status: String, // Operational, Under Construction, Planned
    val targetFuelTypes: List<String>
)

class HaleuTrackerViewModel : ViewModel() {

    private val _facilities = MutableStateFlow(
        listOf(
            HaleuSupplierFacility(
                id = "fac_1",
                name = "Centrus Energy Piketon Facility",
                location = "Ohio, USA",
                enrichmentCapacityTons = "900 kg/year (scaling to 10 MTU/yr)",
                status = "Operational",
                targetFuelTypes = listOf("TRISO Pebbles", "Light Water HALEU", "Metallic Alloy")
            ),
            HaleuSupplierFacility(
                id = "fac_2",
                name = "URENCO USA Enrichment Facility",
                location = "New Mexico, USA / UK",
                enrichmentCapacityTons = "Commercial Scaling Target 2027",
                status = "Under Construction",
                targetFuelTypes = listOf("HALEU UF6 Feedstock", "PWR Assemblies")
            ),
            HaleuSupplierFacility(
                id = "fac_3",
                name = "TENEX / Rosatom Enrichment Complex",
                location = "Seversk / Zelenogorsk, Russia",
                enrichmentCapacityTons = "Operational Export Capacity",
                status = "Operational (Restricted)",
                targetFuelTypes = listOf("HTGR Oxide Fuel", "Fast Reactor Fuel")
            )
        )
    )
    val facilities: StateFlow<List<HaleuSupplierFacility>> = _facilities.asStateFlow()
}
