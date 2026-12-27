package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PeerReviewEvaluation(
    val paperTitle: String,
    val authors: String,
    val journalPublisher: String,
    val methodology: String,
    val sampleSizeData: String,
    val peerConsensusLevel: String, // High, Moderate, Contested
    val keyAssumptions: String
)

class PeerReviewMatrixViewModel : ViewModel() {

    private val _evaluations = MutableStateFlow(
        listOf(
            PeerReviewEvaluation(
                paperTitle = "Thermal-Hydraulic Passive Safety Testing for Natural Circulation SMRs",
                authors = "Dr. H. Sukmana et al.",
                journalPublisher = "Nuclear Engineering and Design (Elsevier)",
                methodology = "Full-Scale Experimental Test Rig & RELAP5 System Code Modeling",
                sampleSizeData = "150 Transients & Thermal Runs",
                peerConsensusLevel = "High Consensus",
                keyAssumptions = "Single-phase natural convection without emergency electrical power."
            ),
            PeerReviewEvaluation(
                paperTitle = "Economic Viability of SMRs in Decentralized Island Grids",
                authors = "M. R. Tanaka & A. Santos",
                journalPublisher = "Energy Policy Journal",
                methodology = "Stochastic Monte Carlo Net Present Value (NPV) Grid Simulation",
                sampleSizeData = "10,000 Island Energy Demand Scenarios",
                peerConsensusLevel = "Moderate Consensus",
                keyAssumptions = "Overnight capital costs scale with factory learning rate curves."
            ),
            PeerReviewEvaluation(
                paperTitle = "HALEU Fuel Swelling & Irradiation Stability in HTGR Cores",
                authors = "International Atomic Energy Agency Working Group",
                journalPublisher = "IAEA Nuclear Energy Series",
                methodology = "In-Pile Irradiated Fuel Capsule Microstructure Analysis",
                sampleSizeData = "12 TRISO Particle Fuel Assemblies",
                peerConsensusLevel = "High Consensus",
                keyAssumptions = "Burnup threshold up to 160 MWd/kgU under high temperature."
            )
        )
    )
    val evaluations: StateFlow<List<PeerReviewEvaluation>> = _evaluations.asStateFlow()
}
