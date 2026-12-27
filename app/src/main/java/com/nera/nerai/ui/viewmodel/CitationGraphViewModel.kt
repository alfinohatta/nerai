package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CitationNode(
    val id: String,
    val title: String,
    val publisher: String,
    val year: String,
    val nodeType: String, // Report, Paper, Standard, Patent
    val connectedNodeIds: List<String>
)

class CitationGraphViewModel : ViewModel() {

    private val _nodes = MutableStateFlow(
        listOf(
            CitationNode(
                id = "root",
                title = "Assessing Indonesia's SMR Readiness",
                publisher = "NERA Autonomous Agent",
                year = "2026",
                nodeType = "Primary Report",
                connectedNodeIds = listOf("n1", "n2", "n3", "n4")
            ),
            CitationNode(
                id = "n1",
                title = "Advances in SMR Technology Developments",
                publisher = "IAEA (Vienna)",
                year = "2024",
                nodeType = "Institutional Report",
                connectedNodeIds = listOf("n2")
            ),
            CitationNode(
                id = "n2",
                title = "Nuclear Energy in Clean Energy Transitions",
                publisher = "IEA (Paris)",
                year = "2024",
                nodeType = "Institutional Report",
                connectedNodeIds = listOf("n1", "n3")
            ),
            CitationNode(
                id = "n3",
                title = "BAPETEN Safety & Licensing Standards for SMRs",
                publisher = "Government of Indonesia",
                year = "2023",
                nodeType = "Regulatory Standard",
                connectedNodeIds = listOf("n1")
            ),
            CitationNode(
                id = "n4",
                title = "Thermal-Hydraulic Testing for Passive Decay Heat Removal",
                publisher = "Elsevier Nuclear Design",
                year = "2024",
                nodeType = "Scientific Paper",
                connectedNodeIds = listOf("n1")
            )
        )
    )
    val nodes: StateFlow<List<CitationNode>> = _nodes.asStateFlow()

    private val _selectedNode = MutableStateFlow(_nodes.value[0])
    val selectedNode: StateFlow<CitationNode> = _selectedNode.asStateFlow()

    fun selectNode(id: String) {
        _nodes.value.find { it.id == id }?.let {
            _selectedNode.value = it
        }
    }
}
