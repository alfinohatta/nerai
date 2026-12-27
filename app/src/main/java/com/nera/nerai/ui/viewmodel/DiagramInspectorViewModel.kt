package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DiagramComponentAnalysis(
    val componentName: String,
    val functionType: String, // Safety, Thermal, Containment, Control
    val description: String,
    val iaeaStandardReference: String
)

data class ReactorSchematic(
    val id: String,
    val title: String,
    val reactorDesign: String,
    val summary: String,
    val components: List<DiagramComponentAnalysis>
)

class DiagramInspectorViewModel : ViewModel() {

    private val _schematics = MutableStateFlow(
        listOf(
            ReactorSchematic(
                id = "sch_1",
                title = "SMR Passive Containment & Decay Heat Removal System",
                reactorDesign = "NuScale VOYGR (Integral PWR)",
                summary = "Submerged high-pressure steel containment vessel operating in a water-filled pool for passive decay heat removal.",
                components = listOf(
                    DiagramComponentAnalysis(
                        componentName = "Reactor Pressure Vessel (RPV)",
                        functionType = "Containment & Pressure Boundary",
                        description = "Houses the reactor core, steam generators, and pressurizer in a compact integral configuration.",
                        iaeaStandardReference = "IAEA SSR-2/1 Req. 43"
                    ),
                    DiagramComponentAnalysis(
                        componentName = "Decay Heat Removal System (DHRS)",
                        functionType = "Passive Emergency Safety",
                        description = "Closed-loop heat exchangers submerged in the reactor pool that remove core decay heat via natural circulation without AC power.",
                        iaeaStandardReference = "IAEA SSR-2/1 Req. 65"
                    ),
                    DiagramComponentAnalysis(
                        componentName = "Containment Isolation Valves (CIVs)",
                        functionType = "Primary Containment Protection",
                        description = "Fail-closed safety valves mounted directly on RPV nozzles to isolate primary coolant loops.",
                        iaeaStandardReference = "IAEA SSR-2/1 Req. 56"
                    )
                )
            ),
            ReactorSchematic(
                id = "sch_2",
                title = "Advanced Gas-Cooled HALEU Microreactor Core",
                reactorDesign = "High-Temperature Gas Reactor (HTGR)",
                summary = "Helium-cooled TRISO-fueled microreactor core engineered for high-temperature thermal output and inherent meltdown resistance.",
                components = listOf(
                    DiagramComponentAnalysis(
                        componentName = "TRISO Particle Fuel Matrix",
                        functionType = "Core Fuel & Fission Barrier",
                        description = "Triple-coated isotropic fuel particles retaining fission products up to 1600°C under severe accident conditions.",
                        iaeaStandardReference = "IAEA TECDOC-1645"
                    ),
                    DiagramComponentAnalysis(
                        componentName = "Helium Primary Circulator",
                        functionType = "Thermal Heat Transport",
                        description = "Inert helium gas coolant loop driving high-efficiency power conversion turbines.",
                        iaeaStandardReference = "IAEA Safety Guide SSG-54"
                    )
                )
            )
        )
    )
    val schematics: StateFlow<List<ReactorSchematic>> = _schematics.asStateFlow()

    private val _selectedSchematic = MutableStateFlow(_schematics.value[0])
    val selectedSchematic: StateFlow<ReactorSchematic> = _selectedSchematic.asStateFlow()

    fun selectSchematic(id: String) {
        _schematics.value.find { it.id == id }?.let {
            _selectedSchematic.value = it
        }
    }
}
