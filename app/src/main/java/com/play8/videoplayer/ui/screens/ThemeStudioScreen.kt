package com.play8.videoplayer.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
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
import com.play8.videoplayer.data.model.toHexRgb
import com.play8.videoplayer.ui.components.AccentPill
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel
import com.play8.videoplayer.util.ThemeGenerator

@Composable
fun ThemeStudioScreen(
    viewModel: Play8ViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val bgUri by viewModel.bgImageUri.collectAsState()
    val bgDim by viewModel.bgDimAlpha.collectAsState()

    var lock60 by remember { mutableStateOf(false) }
    var lock30 by remember { mutableStateOf(false) }
    var lock10 by remember { mutableStateOf(true) }

    var hex60 by remember(palette.dominant60) { mutableStateOf(palette.dominant60.toHexRgb()) }
    var hex30 by remember(palette.secondary30) { mutableStateOf(palette.secondary30.toHexRgb()) }
    var hex10 by remember(palette.accent10) { mutableStateOf(palette.accent10.toHexRgb()) }

    val bgPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.setBgImageUri(uri.toString())
        }
    }

    BackHandler { onBack() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 40.dp) { onBack() }
                Text("Theme Studio", color = Play8TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        // Light / Dark Toggle
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                FilterPill("Dark Mode", selected = !palette.isLight, modifier = Modifier.weight(1f)) {
                    viewModel.generateSmartTheme(lock60, lock30, lock10, isLight = false)
                }
                FilterPill("Light Mode", selected = palette.isLight, modifier = Modifier.weight(1f)) {
                    viewModel.generateSmartTheme(lock60, lock30, lock10, isLight = true)
                }
            }
        }

        // Preset Palettes (Dark & Light!)
        item {
            Text("Presets", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(DefaultPalettes) { p ->
                    DarkCard(
                        highlighted = p.name == palette.name,
                        onClick = { viewModel.setThemePalette(p) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(Modifier.size(20.dp).clip(CircleShape).background(p.bg60).border(1.dp, Color.Gray.copy(alpha = 0.4f), CircleShape))
                                Box(Modifier.size(20.dp).clip(CircleShape).background(p.surface30).border(1.dp, Color.Gray.copy(alpha = 0.4f), CircleShape))
                                Box(Modifier.size(20.dp).clip(CircleShape).background(p.accent))
                            }
                            Text(p.name, color = Play8TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Direct 60 / 30 / 10 HEX Editors with Lock
        item {
            Text("60 / 30 / 10 Direct HEX Colors", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        item {
            HexSlotEditor(
                label = "60% Background",
                hex = hex60,
                color = palette.bg60,
                locked = lock60,
                onToggleLock = { lock60 = !lock60 },
                onHexChange = { v ->
                    hex60 = v
                    ThemeGenerator.parseHex(v)?.let { c -> viewModel.setThemePalette(palette.copy(name = "Custom HEX", dominant60 = c)) }
                }
            )
        }
        item {
            HexSlotEditor(
                label = "30% Cards & Surfaces",
                hex = hex30,
                color = palette.surface30,
                locked = lock30,
                onToggleLock = { lock30 = !lock30 },
                onHexChange = { v ->
                    hex30 = v
                    ThemeGenerator.parseHex(v)?.let { c -> viewModel.setThemePalette(palette.copy(name = "Custom HEX", secondary30 = c)) }
                }
            )
        }
        item {
            HexSlotEditor(
                label = "10% Accent",
                hex = hex10,
                color = palette.accent,
                locked = lock10,
                onToggleLock = { lock10 = !lock10 },
                onHexChange = { v ->
                    hex10 = v
                    ThemeGenerator.parseHex(v)?.let { c -> viewModel.setThemePalette(palette.copy(name = "Custom HEX", accent10 = c)) }
                }
            )
        }

        item {
            AccentPill(
                label = "Smart Generate Unlocked Slots",
                icon = Play8Icons.Palette,
                modifier = Modifier.fillMaxWidth()
            ) {
                viewModel.generateSmartTheme(lock60, lock30, lock10, palette.isLight)
            }
        }

        // Custom Background Image
        item {
            DarkCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Custom App Background", color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterPill("Pick Image", selected = true) { bgPicker.launch(arrayOf("image/*")) }
                        if (bgUri != null) {
                            FilterPill("Clear", selected = false) { viewModel.setBgImageUri(null) }
                        }
                    }
                    if (bgUri != null) {
                        Text("Overlay Dim: ${(bgDim * 100).toInt()}%", color = Play8TextSecondary, fontSize = 12.sp)
                        Slider(
                            value = bgDim,
                            onValueChange = { viewModel.setBgDimAlpha(it) },
                            valueRange = 0.2f..0.92f,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(30.dp)) }
    }
}

@Composable
private fun HexSlotEditor(
    label: String,
    hex: String,
    color: Color,
    locked: Boolean,
    onToggleLock: () -> Unit,
    onHexChange: (String) -> Unit
) {
    val palette = LocalPlay8Palette.current
    DarkCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(color)
                    .border(1.dp, palette.borderSubtle, RoundedCornerShape(10.dp))
            )
            OutlinedTextField(
                value = hex,
                onValueChange = { if (it.length <= 7) onHexChange(it) },
                label = { Text(label) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (locked) palette.accent.copy(alpha = 0.22f) else Color.Transparent)
                    .border(1.dp, if (locked) palette.accent else palette.borderSubtle, CircleShape)
                    .clickable { onToggleLock() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, contentDescription = "Lock", tint = if (locked) palette.accent else Play8TextSecondary, modifier = Modifier.size(18.dp))
            }
        }
    }
}
