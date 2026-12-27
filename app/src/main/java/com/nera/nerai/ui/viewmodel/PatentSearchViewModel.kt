package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NuclearPatent(
    val patentNumber: String,
    val title: String,
    val assignee: String,
    val patentOffice: String, // USPTO, WIPO, EPO
    val filingYear: String,
    val abstractSummary: String
)

class PatentSearchViewModel : ViewModel() {

    private val _patents = MutableStateFlow(
        listOf(
            NuclearPatent(
                patentNumber = "US11282607B2",
                title = "Integral Reactor Pressure Vessel with Natural Circulation Passive Decay Cooling",
                assignee = "NuScale Power LLC",
                patentOffice = "USPTO (USA)",
                filingYear = "2022",
                abstractSummary = "An integral nuclear reactor vessel arrangement having natural circulation fluid channels connecting the core directly to submerged emergency heat exchangers."
            ),
            NuclearPatent(
                patentNumber = "US10923241B2",
                title = "Tri-Structural Isotropic (TRISO) Particle Fuel Pebble Manufacturing Method",
                assignee = "Ultra Safe Nuclear Corporation (USNC)",
                patentOffice = "USPTO (USA)",
                filingYear = "2021",
                abstractSummary = "High-temperature silicon carbide matrix coating method for encapsulating enriched uranium fuel grains resistant to oxidation above 1600°C."
            ),
            NuclearPatent(
                patentNumber = "WO2023041920A1",
                title = "Modular Reactor Containment Vessel with Steel Passive Heat Sink Base",
                assignee = "Rolls-Royce SMR Ltd",
                patentOffice = "WIPO (Global)",
                filingYear = "2023",
                abstractSummary = "Factory-fabricated steel containment structure engineered for road transport and rapid site assembly on seismic dampening pads."
            )
        )
    )
    val patents: StateFlow<List<NuclearPatent>> = _patents.asStateFlow()
}
