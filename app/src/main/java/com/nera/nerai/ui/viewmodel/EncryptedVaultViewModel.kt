package com.nera.nerai.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EncryptedVaultFile(
    val id: String,
    val fileName: String,
    val fileSizeMb: String,
    val classificationLevel: String, // Restrict / Confidential / Institutional
    val encryptionAlgorithm: String = "AES-256 GCM",
    val dateEncrypted: String
)

class EncryptedVaultViewModel : ViewModel() {

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    private val _vaultFiles = MutableStateFlow(
        listOf(
            EncryptedVaultFile(
                id = "v_1",
                fileName = "IAEA_SMR_Readiness_Indonesia_Report_2026.pdf",
                fileSizeMb = "4.2 MB",
                classificationLevel = "Confidential",
                dateEncrypted = "2026-12-10"
            ),
            EncryptedVaultFile(
                id = "v_2",
                fileName = "BAPETEN_Site_Evaluation_Seismic_Survey.pdf",
                fileSizeMb = "12.8 MB",
                classificationLevel = "Institutional Restricted",
                dateEncrypted = "2026-12-11"
            ),
            EncryptedVaultFile(
                id = "v_3",
                fileName = "HALEU_Transport_Safeguards_INFCIRC540.pdf",
                fileSizeMb = "2.1 MB",
                classificationLevel = "Restricted",
                dateEncrypted = "2026-12-12"
            )
        )
    )
    val vaultFiles: StateFlow<List<EncryptedVaultFile>> = _vaultFiles.asStateFlow()

    fun unlockVault() {
        _isUnlocked.value = true
    }

    fun lockVault() {
        _isUnlocked.value = false
    }
}
