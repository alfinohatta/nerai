package com.nera.nerai.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nera.nerai.ui.components.CategoryChip
import com.nera.nerai.ui.components.StatusBadge
import com.nera.nerai.ui.theme.*
import com.nera.nerai.ui.viewmodel.EncryptedVaultFile
import com.nera.nerai.ui.viewmodel.EncryptedVaultViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncryptedVaultScreen(
    viewModel: EncryptedVaultViewModel,
    onBack: () -> Unit
) {
    val isUnlocked by viewModel.isUnlocked.collectAsState()
    val files by viewModel.vaultFiles.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Encrypted Literature Vault", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            // Biometric Unlock Animation Banner Card
            BiometricUnlockAnimationCard(
                isUnlocked = isUnlocked,
                onUnlockClick = {
                    if (isUnlocked) viewModel.lockVault() else viewModel.unlockVault()
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "ENCRYPTED VAULT FILES",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = AtomicCyan)
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (!isUnlocked) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = TextMuted, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Authenticate with Biometrics or PIN to view encrypted files", style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    items(files) { file ->
                        VaultFileCardItem(file = file)
                    }
                }
            }
        }
    }
}

@Composable
fun BiometricUnlockAnimationCard(
    isUnlocked: Boolean,
    onUnlockClick: () -> Unit
) {
    val alphaAnim by animateFloatAsState(
        targetValue = if (isUnlocked) 1f else 0.4f,
        animationSpec = tween(600),
        label = "UnlockAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .border(
                1.dp,
                if (isUnlocked) NuclearGreen.copy(alpha = alphaAnim) else ErrorRed.copy(alpha = 0.5f),
                RoundedCornerShape(16.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) NuclearGreen.copy(alpha = 0.12f) else ErrorRed.copy(alpha = 0.12f))
                    .border(2.dp, if (isUnlocked) NuclearGreen else ErrorRed, CircleShape)
                    .clickable { onUnlockClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Default.LockOpen else Icons.Default.Fingerprint,
                    contentDescription = null,
                    tint = if (isUnlocked) NuclearGreen else AtomicCyan,
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isUnlocked) "BIOMETRIC AUTHENTICATION PASSED" else "ENCRYPTED VAULT LOCKED",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = if (isUnlocked) NuclearGreen else ErrorRed,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isUnlocked) "Decryption Key: AES-256 GCM Active" else "Tap Fingerprint Icon to Authenticate",
                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary)
            )
        }
    }
}

@Composable
fun VaultFileCardItem(file: EncryptedVaultFile) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CardBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = file.fileName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TextPrimary),
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(file.classificationLevel)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CategoryChip(file.encryptionAlgorithm)
                CategoryChip("Size: ${file.fileSizeMb}")
            }
        }
    }
}
