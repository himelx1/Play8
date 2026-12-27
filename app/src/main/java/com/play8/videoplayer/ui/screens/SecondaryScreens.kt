package com.play8.videoplayer.ui.screens
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.play8.videoplayer.util.AppIconManager

import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.AudioConvertFormat
import com.play8.videoplayer.data.model.DoubleTapSkipOptions
import com.play8.videoplayer.ui.components.MediaInfoDialog
import com.play8.videoplayer.data.model.EqPreset
import com.play8.videoplayer.data.model.ResumePolicy
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.data.model.formatFileSize
import com.play8.videoplayer.ui.components.AccentPill
import com.play8.videoplayer.ui.components.AudioArtworkThumb
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FastVideoThumbnail
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
private fun HeaderBar(title: String, onBack: () -> Unit) {
    BackHandler { onBack() }
    Row(
        modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 38.dp) { onBack() }
        Spacer(Modifier.width(12.dp))
        Text(title, color = Play8TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun SettingsScreen(viewModel: Play8ViewModel, onOpenSubtitles: () -> Unit, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val bgOff by viewModel.bgAudioScreenOff.collectAsState()
    val resumePolicy by viewModel.resumePolicy.collectAsState()
    val seekSens by viewModel.seekSens.collectAsState()
    val volSens by viewModel.volSens.collectAsState()
    val brightSens by viewModel.brightSens.collectAsState()
    val blacklist by viewModel.blacklist.collectAsState()
    val doubleTapSkipSec by viewModel.doubleTapSkipSec.collectAsState()
    val autoHideWatched by viewModel.autoHideWatched.collectAsState()
    val rememberTrackSpeed by viewModel.rememberTrackSpeed.collectAsState()
    val crossfadeMs by viewModel.crossfadeMs.collectAsState()
    val settingsContext = LocalContext.current
    val currentIconIdx = remember { mutableIntStateOf(AppIconManager.getCurrentIconIndex(settingsContext)) }
    var pendingIconIdx by remember { mutableStateOf<Int?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar("Settings", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("App Icon", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                        listOf(0..3, 4..7).forEach { rowRange ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowRange.forEach { idx ->
                                    val isActive = currentIconIdx.intValue == idx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .then(
                                                if (isActive) {
                                                    Modifier.border(2.5.dp, palette.accent, RoundedCornerShape(16.dp))
                                                } else {
                                                    Modifier
                                                }
                                            )
                                            .clickable {
                                                if (!isActive) pendingIconIdx = idx
                                            }
                                            .padding(if (isActive) 3.dp else 0.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = AppIconManager.previewDrawables[idx]),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(13.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Background Audio (Screen Off)", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Keep playing video audio when screen locks", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Switch(checked = bgOff, onCheckedChange = viewModel::setBgAudioScreenOff)
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resume Behavior", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResumePolicy.entries.forEach { p ->
                                FilterPill(p.label, selected = p == resumePolicy) { viewModel.setResumePolicy(p) }
                            }
                        }
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Gesture Sensitivity", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                        Text("Seek: ${String.format("%.1f", seekSens)}×", color = Play8TextSecondary, fontSize = 12.sp)
                        Slider(value = seekSens, onValueChange = viewModel::setSeekSensitivity, valueRange = 0.5f..2.5f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
                        Text("Volume: ${String.format("%.1f", volSens)}×", color = Play8TextSecondary, fontSize = 12.sp)
                        Slider(value = volSens, onValueChange = viewModel::setVolSensitivity, valueRange = 0.5f..2.5f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
                        Text("Brightness: ${String.format("%.1f", brightSens)}×", color = Play8TextSecondary, fontSize = 12.sp)
                        Slider(value = brightSens, onValueChange = viewModel::setBrightSensitivity, valueRange = 0.5f..2.5f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Double-Tap Edge Skip", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DoubleTapSkipOptions.forEach { sec ->
                                FilterPill("${sec}s", selected = doubleTapSkipSec == sec) { viewModel.setDoubleTapSkipSec(sec) }
                            }
                        }
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Hide Watched Videos", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Hide videos once 90%+ completed", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Switch(checked = autoHideWatched, onCheckedChange = viewModel::setAutoHideWatched)
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Remember Audio Speed / Pitch", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Save speed separately per story or song", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Switch(checked = rememberTrackSpeed, onCheckedChange = viewModel::setRememberTrackSpeed)
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Audio Crossfade: ${if (crossfadeMs == 0) "Gapless (Off)" else "${crossfadeMs / 1000}s"}", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                        Slider(
                            value = (crossfadeMs / 1000).toFloat(),
                            onValueChange = { viewModel.setCrossfadeMs(it.toInt() * 1000) },
                            valueRange = 0f..8f,
                            steps = 7,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenSubtitles) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Subtitle Appearance", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Font size, color, background opacity", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Icon(Play8Icons.Subtitles, null, tint = palette.accent)
                    }
                }
            }
            if (blacklist.isNotEmpty()) {
                item { Text("Hidden Folders (${blacklist.size})", color = Play8TextPrimary, fontWeight = FontWeight.Bold) }
                items(blacklist, key = { it.folderPath }) { bf ->
                    DarkCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(bf.folderName, color = Play8TextPrimary, modifier = Modifier.weight(1f))
                            FilterPill("Restore", selected = false) { viewModel.unhideFolder(bf.folderPath) }
                        }
                    }
                }
            }
        }
    }

    pendingIconIdx?.let { targetIdx ->
        AlertDialog(
            onDismissRequest = { pendingIconIdx = null },
            containerColor = palette.surface30,
            title = { Text("Change App Icon?", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Play8 will automatically restart to apply the new app icon on your phone. Your launcher may take 1–2 seconds to refresh the icon.",
                    color = Play8TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingIconIdx = null
                    currentIconIdx.intValue = targetIdx
                    AppIconManager.switchIconAndRestart(settingsContext, targetIdx)
                }) {
                    Text("Confirm & Restart", color = palette.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingIconIdx = null }) {
                    Text("Cancel", color = Play8TextSecondary)
                }
            }
        )
    }
}

@Composable
fun SubtitleSettingsScreen(viewModel: Play8ViewModel, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val style by viewModel.subtitleStyle.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar("Subtitle Style", onBack)
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DarkCard(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth().height(90.dp).background(Color.Black), contentAlignment = Alignment.Center) {
                    Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Black.copy(alpha = style.bgAlpha)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("Sample Play8 Subtitle", color = style.composeColor, fontSize = style.fontSizeSp.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text("Font Size: ${style.fontSizeSp.toInt()}sp", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(value = style.fontSizeSp, onValueChange = { viewModel.updateSubtitleStyle(style.copy(fontSizeSp = it)) }, valueRange = 12f..32f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
            Text("Vertical Offset: ${style.bottomPaddingDp.toInt()}dp", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(value = style.bottomPaddingDp, onValueChange = { viewModel.updateSubtitleStyle(style.copy(bottomPaddingDp = it)) }, valueRange = 16f..110f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
            Text("Background Opacity: ${(style.bgAlpha * 100).toInt()}%", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(value = style.bgAlpha, onValueChange = { viewModel.updateSubtitleStyle(style.copy(bgAlpha = it)) }, valueRange = 0f..0.95f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0xFFFFFFFFL to "White", 0xFFFFEB3BL to "Yellow", 0xFF00C781L to "Green", 0xFF00E5FFL to "Cyan").forEach { (c, lbl) ->
                    FilterPill(lbl, selected = style.textColorArgb == c) { viewModel.updateSubtitleStyle(style.copy(textColorArgb = c)) }
                }
            }
        }
    }
}

// Upgraded Video-to-Audio Converter: File Picker + Search + MP3/M4A toggle + Public Music/Play8/ save + Progress Bar!
@Composable
fun AudioConverterScreen(viewModel: Play8ViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalPlay8Palette.current
    val videos by viewModel.videos.collectAsState()
    val status by viewModel.conversionStatus.collectAsState()
    val progress by viewModel.conversionProgress.collectAsState()
    val isConverting by viewModel.isConverting.collectAsState()

    var format by remember { mutableStateOf(AudioConvertFormat.MP3) }
    var search by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            var name = "video.mp4"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
                if (c.moveToFirst()) name = c.getString(0) ?: name
            }
            viewModel.convertVideoToAudio(uri.toString(), name, format)
        }
    }

    val filtered = remember(videos, search) {
        if (search.isBlank()) videos else videos.filter { it.title.contains(search, true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar("Video to Audio", onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioConvertFormat.entries.forEach { f ->
                        FilterPill(f.label, selected = format == f) { format = f }
                    }
                }
                AccentPill("Pick Video") { filePicker.launch(arrayOf("video/*")) }
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search device videos…") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = Play8TextSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (isConverting || status != null) {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(status ?: "Converting…", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        if (isConverting) {
                            LinearProgressIndicator(progress = { progress }, color = palette.accent, modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)))
                        }
                    }
                }
            }
            Text("Saves directly to Music/Play8/ on your device", color = Play8TextSecondary, fontSize = 11.sp)
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered, key = { it.id }) { v ->
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        FastVideoThumbnail(v.uriString, v.title, Modifier.width(80.dp).height(46.dp).clip(RoundedCornerShape(8.dp)))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${formatFileSize(v.sizeBytes)} • ${formatDuration(v.durationMs)}", color = Play8TextSecondary, fontSize = 11.sp)
                        }
                        AccentPill(format.label) { viewModel.convertVideoToAudio(v.uriString, v.title, format) }
                    }
                }
            }
        }
    }
}

// Full 5-band Equalizer + Reverb + Lo-Fi / Slowed+Reverb / Nightcore Presets!
@Composable
fun EqualizerScreen(viewModel: Play8ViewModel, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val bands by viewModel.eqBandsDb.collectAsState()
    val bass by viewModel.bassStrength.collectAsState()
    val reverb by viewModel.reverbEnabled.collectAsState()
    val activePreset by viewModel.activeEqPreset.collectAsState()
    val bandLabels = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")

    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar("Equalizer & Effects", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Text("Sound Mood Presets", color = Play8TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EqPreset.entries) { preset ->
                        FilterPill(preset.label, selected = activePreset == preset) { viewModel.applyEqPreset(preset) }
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("5-Band Equalizer", color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        bandLabels.forEachIndexed { idx, lbl ->
                            val db = bands.getOrElse(idx) { 0 }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Text(lbl, color = Play8TextSecondary, fontSize = 11.sp, modifier = Modifier.width(46.dp))
                                Slider(
                                    value = db.toFloat(),
                                    onValueChange = { viewModel.setEqBand(idx, it.toInt()) },
                                    valueRange = -12f..12f,
                                    colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                                    modifier = Modifier.weight(1f)
                                )
                                Text("${if (db > 0) "+" else ""}${db}dB", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(42.dp))
                            }
                        }
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Bass Boost: ${bass / 10}%", color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Slider(
                            value = bass.toFloat(),
                            onValueChange = { viewModel.setBassStrength(it.toInt()) },
                            valueRange = 0f..1000f,
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                        )
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Hall Reverb", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Adds warm atmospheric space for Lo-Fi & slowed music", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Switch(checked = reverb, onCheckedChange = viewModel::setReverbEnabled)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(viewModel: Play8ViewModel, onPlayVideo: (VideoItem) -> Unit, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val history by viewModel.history.collectAsState()
    val videos by viewModel.videos.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", size = 38.dp) { onBack() }
            Spacer(Modifier.width(12.dp))
            Text("Watch History", color = Play8TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            FilterPill("Clear", selected = false) { viewModel.clearHistory() }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(history, key = { it.uriString }) { h ->
                val matched = videos.firstOrNull { it.uriString == h.uriString }
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = {
                    onPlayVideo(matched ?: VideoItem(h.uriString.hashCode().toLong(), h.title, h.uriString, "", "History", "", h.durationMs, 0L, 0, 0, 0L, isNetworkStream = h.isNetworkStream))
                }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        FastVideoThumbnail(h.uriString, h.title, Modifier.width(88.dp).height(50.dp).clip(RoundedCornerShape(8.dp)))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(h.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${formatDuration(h.positionMs)} / ${formatDuration(h.durationMs)}", color = palette.accent, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StreamScreen(viewModel: Play8ViewModel, onPlayStream: (VideoItem) -> Unit, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    var url by remember { mutableStateOf("") }
    val history by viewModel.streamHistory.collectAsState()
    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar("Network Stream", onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = url, onValueChange = { url = it }, placeholder = { Text("https://example.com/video.m3u8") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            AccentPill("Stream Now", Play8Icons.Link) { if (url.isNotBlank()) onPlayStream(viewModel.saveAndPlayStream(url)) }
        }
        Spacer(Modifier.height(14.dp))
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(history, key = { it.url }) { s ->
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayStream(viewModel.saveAndPlayStream(s.url)) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.label, color = Play8TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(s.url, color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { viewModel.deleteStreamHistory(s.url) }) { Icon(Icons.Default.Delete, null, tint = Play8TextSecondary) }
                    }
                }
            }
        }
    }
}

@Composable
fun FolderDetailScreen(
    folder: VideoFolder,
    viewModel: Play8ViewModel,
    onPlayQueue: (List<VideoItem>, Int) -> Unit,
    onOpenCourseEditor: (VideoItem) -> Unit,
    onReminder: (VideoItem) -> Unit,
    onBack: () -> Unit
) {
    val favorites by viewModel.favorites.collectAsState()
    val currentVideo by viewModel.currentVideo.collectAsState()
    val favUris = remember(favorites) { favorites.map { it.uriString }.toSet() }
    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(folder.name, onBack)
        if (folder.videos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("No videos in this folder", color = Play8TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        } else {
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 148.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(folder.videos, key = { _, v -> v.id }) { idx, v ->
                VideoListCard(
                    video = v, isFav = v.uriString in favUris,
                    isPlayingNow = currentVideo?.uriString == v.uriString,
                    onClick = { onPlayQueue(folder.videos, idx) },
                    onFavorite = { viewModel.toggleFavorite(v, v.uriString in favUris) },
                    onAddToPlaylist = {}, onMoveToVault = { viewModel.moveToVault(v) },
                    onCreateCourse = { onOpenCourseEditor(v) },
                    onReminder = { onReminder(v) },
                    onDelete = { viewModel.requestDeleteVideos(listOf(v)) }
                )
            }
        }
    }
        }
}

@Composable
fun PlaylistDetailScreen(playlistId: Long, name: String, viewModel: Play8ViewModel, onPlayQueue: (List<VideoItem>, Int) -> Unit, onBack: () -> Unit) {
    val allItems by viewModel.playlistItems.collectAsState()
    val allVideos by viewModel.videos.collectAsState()
    val entries = remember(allItems, playlistId) { allItems.filter { it.playlistId == playlistId } }
    val queue = remember(entries, allVideos) {
        entries.map { e -> allVideos.firstOrNull { it.uriString == e.uriString } ?: VideoItem(e.uriString.hashCode().toLong(), e.title, e.uriString, "", name, "", e.durationMs, 0L, 0, 0, e.addedAt / 1000L) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(name, onBack)
        if (queue.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("No videos in this playlist", color = Play8TextSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        } else {
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 148.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(queue, key = { _, v -> v.uriString }) { idx, v ->
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayQueue(queue, idx) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        FastVideoThumbnail(v.uriString, v.title, Modifier.width(92.dp).height(52.dp).clip(RoundedCornerShape(8.dp)))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatDuration(v.durationMs), color = Play8TextSecondary, fontSize = 11.sp)
                        }
                        if (idx > 0) {
                            Text("↑", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                val next = queue.map { it.uriString }.toMutableList()
                                java.util.Collections.swap(next, idx, idx - 1)
                                viewModel.reorderPlaylistItems(playlistId, next)
                            }.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        if (idx < queue.lastIndex) {
                            Text("↓", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                val next = queue.map { it.uriString }.toMutableList()
                                java.util.Collections.swap(next, idx, idx + 1)
                                viewModel.reorderPlaylistItems(playlistId, next)
                            }.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        IconButton(onClick = { viewModel.removeFromPlaylist(playlistId, v.uriString) }) { Icon(Icons.Default.Delete, null, tint = Play8TextSecondary) }
                    }
                }
            }
        }
    }
}

@Composable
fun AudioPlaylistDetailScreen(playlistId: Long, name: String, viewModel: Play8ViewModel, onPlayAudioQueue: (List<VideoItem>, Int) -> Unit, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val allItems by viewModel.audioPlaylistItems.collectAsState()
    val artworkMap by viewModel.audioArtworkMap.collectAsState()
    val entries = remember(allItems, playlistId) { allItems.filter { it.playlistId == playlistId } }
    val queue = remember(entries) {
        entries.map { e -> VideoItem(e.uriString.hashCode().toLong(), e.title, e.uriString, "", e.artist.ifBlank { name }, "", e.durationMs, 0L, 0, 0, e.addedAt / 1000L, isAudio = true) }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar(name, onBack)
        if (queue.isNotEmpty()) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                AccentPill("Play All", Icons.Default.PlayArrow) { onPlayAudioQueue(queue, 0) }
            }
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(queue, key = { _, a -> a.uriString }) { idx, track ->
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayAudioQueue(queue, idx) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AudioArtworkThumb(artworkMap[track.uriString], Modifier.size(44.dp), 10.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${track.folderName} • ${formatDuration(track.durationMs)}", color = Play8TextSecondary, fontSize = 11.sp)
                        }
                        if (idx > 0) {
                            Text("↑", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                val next = queue.map { it.uriString }.toMutableList()
                                java.util.Collections.swap(next, idx, idx - 1)
                                viewModel.reorderAudioPlaylistItems(playlistId, next)
                            }.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        if (idx < queue.lastIndex) {
                            Text("↓", color = Play8TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable {
                                val next = queue.map { it.uriString }.toMutableList()
                                java.util.Collections.swap(next, idx, idx + 1)
                                viewModel.reorderAudioPlaylistItems(playlistId, next)
                            }.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                        IconButton(onClick = { viewModel.removeFromAudioPlaylist(playlistId, track.uriString) }) { Icon(Icons.Default.Delete, null, tint = Play8TextSecondary) }
                    }
                }
            }
            if (queue.isEmpty()) {
                item { Text("No tracks added yet. Use ⋮ on any song in Music tab to add it here.", color = Play8TextSecondary, fontSize = 13.sp) }
            }
        }
    }
        }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    Column(modifier = Modifier.fillMaxSize()) {
        HeaderBar("About Play8", onBack)
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DarkCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Play8 v6.0", color = palette.accent, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Play8 v5: Auto-PiP on minimize, independent Video/Folder/Playlist sort & grid, clipped Course lectures, 1-row player overlay with Audio Boost 200%, Subtitle Sync & Bookmarks, Visualizer Ring & .lrc Lyrics, Light/Dark HEX Theme Studio, Crossfade, and Alarm Ringtone Picker.", color = Play8TextSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}
