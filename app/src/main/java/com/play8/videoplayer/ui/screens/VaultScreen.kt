package com.play8.videoplayer.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatFileSize
import com.play8.videoplayer.ui.components.GlassCard
import com.play8.videoplayer.ui.components.GlassIconButton
import com.play8.videoplayer.ui.components.GlassPill
import com.play8.videoplayer.ui.theme.Play8Cyan
import com.play8.videoplayer.ui.theme.Play8Danger
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.MainViewModel

@Composable
fun VaultScreen(
    viewModel: MainViewModel,
    onPlayVideo: (VideoItem) -> Unit
) {
    val context = LocalContext.current
    val unlocked by viewModel.vaultUnlocked.collectAsState()
    val vaultItems by viewModel.vaultItems.collectAsState()
    val hasPin = remember { viewModel.preferences.hasVaultPin() }
    var pinSetState by remember { mutableStateOf(hasPin) }
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    if (!unlocked) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            GlassCard(modifier = Modifier.padding(24.dp)) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Play8Cyan, modifier = Modifier.size(44.dp))
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (pinSetState) "Unlock Private Vault" else "Set Vault PIN",
                        color = Play8TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Videos copied here stay hidden inside Play8's private storage.",
                        color = Play8TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            if (it.length <= 6 && it.all(Char::isDigit)) {
                                pinInput = it
                                errorMsg = null
                            }
                        },
                        label = { Text("4–6 digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                    errorMsg?.let {
                        Spacer(Modifier.height(6.dp))
                        Text(it, color = Play8Danger, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassPill(
                            text = if (pinSetState) "Unlock" else "Save PIN",
                            selected = true,
                            onClick = {
                                if (pinInput.length < 4) {
                                    errorMsg = "Enter at least 4 digits"
                                } else if (!pinSetState) {
                                    viewModel.preferences.setVaultPin(pinInput)
                                    pinSetState = true
                                    pinInput = ""
                                    viewModel.unlockVault()
                                } else if (viewModel.preferences.verifyVaultPin(pinInput)) {
                                    pinInput = ""
                                    viewModel.unlockVault()
                                } else {
                                    errorMsg = "Incorrect PIN"
                                }
                            }
                        )
                        if (pinSetState && context is FragmentActivity) {
                            GlassIconButton(
                                icon = Icons.Default.Fingerprint,
                                contentDescription = "Use Fingerprint",
                                onClick = {
                                    showBiometricPrompt(
                                        activity = context,
                                        onSuccess = { viewModel.unlockVault() },
                                        onError = { errorMsg = it }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${vaultItems.size} private video(s)",
                        color = Play8TextSecondary,
                        fontSize = 13.sp
                    )
                    GlassPill(
                        text = "Lock Vault",
                        selected = false,
                        onClick = { viewModel.lockVault() }
                    )
                }
            }
            if (vaultItems.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, tint = Play8Cyan, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Vault is empty", color = Play8TextSecondary)
                            Text("Use the ⋮ menu on any video to copy it here.", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                items(vaultItems, key = { it.id }) { item ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onPlayVideo(viewModel.vaultEntityToVideoItem(item)) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Play8Cyan)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Play8TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatFileSize(item.sizeBytes), color = Play8TextSecondary, fontSize = 12.sp)
                            }
                            GlassIconButton(
                                icon = Icons.Default.Delete,
                                contentDescription = "Delete from vault",
                                onClick = { viewModel.deleteVaultItem(item) },
                                size = 34.dp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun showBiometricPrompt(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val manager = BiometricManager.from(activity)
    val canAuth = manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
    if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
        onError("Biometric unlock not available on this device")
        return
    }
    val executor = ContextCompat.getMainExecutor(activity)
    val prompt = BiometricPrompt(
        activity,
        executor,
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                onError(errString.toString())
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Unlock Play8 Vault")
        .setSubtitle("Authenticate with your fingerprint or face")
        .setNegativeButtonText("Use PIN")
        .build()
    prompt.authenticate(info)
}
