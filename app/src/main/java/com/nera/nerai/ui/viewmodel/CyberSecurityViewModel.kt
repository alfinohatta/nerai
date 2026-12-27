package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class CyberThreatItem(
    val threatName: String,
    val vectorCategory: String, // OT Network, Field Bus, Firmware
    val riskLevel: String, // High, Medium, Low
    val mitigationStrategy: String
)

data class CyberSecurityResult(
    val cyberResilienceIndexPct: Float,
    val iaeaSecurityComplianceStatus: String,
    val activeThreatsCount: Int,
    val threats: List<CyberThreatItem>
)

class CyberSecurityViewModel : ViewModel() {

    private val _networkIsolationPct = MutableStateFlow(85f) // 85% Air-Gap
    val networkIsolationPct: StateFlow<Float> = _networkIsolationPct.asStateFlow()

    private val _hsmEnforcementPct = MutableStateFlow(90f) // 90% HSM
    val hsmEnforcementPct: StateFlow<Float> = _hsmEnforcementPct.asStateFlow()

    fun updateIsolation(v: Float) { _networkIsolationPct.value = v }
    fun updateHsm(v: Float) { _hsmEnforcementPct.value = v }

    fun calculateCyberSecurity(): CyberSecurityResult {
        val iso = _networkIsolationPct.value
        val hsm = _hsmEnforcementPct.value

        val resilience = (iso * 0.55f) + (hsm * 0.45f)

        val status = when {
            resilience >= 85f -> "Fully Compliant with IAEA NSS No. 33-G (Air-Gapped OT Network)"
            resilience >= 65f -> "Substantially Compliant (Requires Mandatory Hardware Encryption)"
            else -> "High Risk (Critical Vulnerabilities in Digital I&C Architecture)"
        }

        val threatList = listOf(
            CyberThreatItem(
                threatName = "PLC Firmware Tampering (Stuxnet Vector)",
                vectorCategory = "Field Bus OT Layer",
                riskLevel = if (hsm < 80f) "High Risk" else "Low Risk",
                mitigationStrategy = "Cryptographic HSM Signature Verification & Unidirectional Data Diodes."
            ),
            CyberThreatItem(
                threatName = "Sensor Spoofing on Core Flux Detectors",
                vectorCategory = "Instrumentation & Control",
                riskLevel = if (iso < 80f) "Moderate Risk" else "Low Risk",
                mitigationStrategy = "Triple Modular Redundancy (TMR) voting logic on neutron detectors."
            ),
            CyberThreatItem(
                threatName = "Maintenance Laptop Air-Gap Bridge",
                vectorCategory = "Physical Maintenance Port",
                riskLevel = "Moderate Risk",
                mitigationStrategy = "Sanitized Maintenance Terminal & Strict USB Physical Lockout Protocols."
            )
        )

        return CyberSecurityResult(
            cyberResilienceIndexPct = resilience,
            iaeaSecurityComplianceStatus = status,
            activeThreatsCount = threatList.count { it.riskLevel.contains("High") },
            threats = threatList
        )
    }
}
