package com.play8.videoplayer.ui.screens

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.draw.clip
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
import com.play8.videoplayer.ui.components.AccentPill
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8Danger
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
fun VaultScreen(
    viewModel: Play8ViewModel,
    onPlayVideo: (VideoItem) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val context = LocalContext.current
    val unlocked by viewModel.vaultUnlocked.collectAsState()
    val items by viewModel.vaultItems.collectAsState()
    var pinSet by remember { mutableStateOf(viewModel.preferences.hasVaultPin()) }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", onClick = onBack, size = 38.dp)
            Spacer(Modifier.width(12.dp))
            Text("Private Vault", color = Play8TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }

        if (!unlocked) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                DarkCard(modifier = Modifier.padding(24.dp), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier.size(58.dp).clip(RoundedCornerShape(18.dp)).background(palette.accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Default.Lock, null, tint = palette.accent, modifier = Modifier.size(30.dp)) }
                        Spacer(Modifier.height(12.dp))
                        Text(if (pinSet) "Unlock Private Vault" else "Create Vault PIN", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Moved videos are hidden from your gallery & other apps.", color = Play8TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(16.dp))
                        OutlinedTextField(
                            value = pin,
                            onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) { pin = it; error = null } },
                            label = { Text("4–6 digit PIN") }, singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        error?.let { Spacer(Modifier.height(6.dp)); Text(it, color = Play8Danger, fontSize = 12.sp) }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AccentPill(label = if (pinSet) "Unlock" else "Save PIN") {
                                when {
                                    pin.length < 4 -> error = "Enter at least 4 digits"
                                    !pinSet -> { viewModel.preferences.setVaultPin(pin); pinSet = true; pin = ""; viewModel.unlockVault() }
                                    viewModel.preferences.verifyVaultPin(pin) -> { pin = ""; viewModel.unlockVault() }
                                    else -> error = "Incorrect PIN"
                                }
                            }
                            if (pinSet && context is FragmentActivity) {
                                FilterPill("Biometric", selected = false) {
                                    showBio(context, { viewModel.unlockVault() }, { error = it })
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${items.size} hidden video(s)", color = Play8TextSecondary)
                        FilterPill("Lock", selected = false) { viewModel.lockVault() }
                    }
                }
                items(items, key = { it.id }) { item ->
                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayVideo(viewModel.vaultToVideoItem(item)) }) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, null, tint = palette.accent)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = Play8TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatFileSize(item.sizeBytes), color = Play8TextSecondary, fontSize = 12.sp)
                            }
                            GlassCircleButton(Icons.Default.Delete, "Delete", size = 34.dp) { viewModel.deleteVaultItem(item) }
                        }
                    }
                }
            }
        }
    }
}

private fun showBio(activity: FragmentActivity, onSuccess: () -> Unit, onError: (String) -> Unit) {
    val canAuth = BiometricManager.from(activity).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
    if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) { onError("Biometric unavailable"); return }
    val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) { onSuccess() }
        override fun onAuthenticationError(code: Int, err: CharSequence) { onError(err.toString()) }
    })
    prompt.authenticate(BiometricPrompt.PromptInfo.Builder().setTitle("Unlock Play8 Vault").setSubtitle("Verify fingerprint or face").setNegativeButtonText("Use PIN").build())
}
