package com.play8.videoplayer.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.DefaultPalettes
import com.play8.videoplayer.ui.components.AccentPill
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
fun ThemeStudioScreen(viewModel: Play8ViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val bgUri by viewModel.bgImageUri.collectAsState()
    val bgDim by viewModel.bgDimAlpha.collectAsState()

    var lock60 by remember { mutableStateOf(false) }
    var lock30 by remember { mutableStateOf(false) }
    var lock10 by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.setBgImageUri(uri.toString())
        }
    }

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", onClick = onBack, size = 38.dp)
            Spacer(Modifier.width(12.dp))
            Text("Theme Studio", color = Play8TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        }

        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // 3 Default Presets
            item {
                Text("Preset Palettes (60 / 30 / 10)", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                DefaultPalettes.forEach { preset ->
                    DarkCard(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        onClick = { viewModel.setThemePalette(preset) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                preset.name,
                                color = if (palette.accent10 == preset.accent10 && palette.dominant60 == preset.dominant60) palette.accent else Play8TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ColorSwatch(preset.bg60, 28)
                                ColorSwatch(preset.surface30, 24)
                                ColorSwatch(preset.accent, 24)
                            }
                        }
                    }
                }
            }

            // Smart 60/30/10 Generator with Lock Toggles
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Smart Contrast Generator", color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("Lock any slot and regenerate harmonious high-contrast colors.", color = Play8TextSecondary, fontSize = 12.sp)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SlotLockChip("60% BG", palette.bg60, lock60, Modifier.weight(1f)) { lock60 = !lock60 }
                            SlotLockChip("30% Card", palette.surface30, lock30, Modifier.weight(1f)) { lock30 = !lock30 }
                            SlotLockChip("10% Accent", palette.accent, lock10, Modifier.weight(1f)) { lock10 = !lock10 }
                        }
                        AccentPill(label = "Generate Balanced Theme", icon = Play8Icons.Palette, modifier = Modifier.fillMaxWidth()) {
                            viewModel.generateSmartTheme(lock60, lock30, lock10)
                        }
                    }
                }
            }

            // Custom Gallery Background Picker
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Custom Background Image", color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            AccentPill(label = "Pick from Gallery") { imagePicker.launch(arrayOf("image/*")) }
                            if (bgUri != null) {
                                FilterPill("Clear BG", selected = false) { viewModel.setBgImageUri(null) }
                            }
                        }
                        Text("Background Dim: ${(bgDim * 100).toInt()}%", color = Play8TextSecondary, fontSize = 12.sp)
                        Slider(
                            value = bgDim,
                            onValueChange = { viewModel.setBgDimAlpha(it) },
                            valueRange = 0.2f..0.95f,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorSwatch(color: Color, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp))
    )
}

@Composable
private fun SlotLockChip(label: String, color: Color, locked: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val palette = LocalPlay8Palette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.bg60.copy(alpha = 0.7f))
            .border(1.dp, if (locked) palette.accent else Color(0x28FFFFFF), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(color).border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp)))
        Spacer(Modifier.height(6.dp))
        Text(label, color = Play8TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Icon(Icons.Default.Lock, contentDescription = null, tint = if (locked) palette.accent else Play8TextSecondary, modifier = Modifier.size(14.dp))
    }
}
