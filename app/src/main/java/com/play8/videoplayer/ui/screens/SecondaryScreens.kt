package com.play8.videoplayer.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.ResumePolicy
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.data.model.formatFileSize
import com.play8.videoplayer.ui.components.AccentPill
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
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassCircleButton(Icons.Default.ArrowBack, "Back", onClick = onBack, size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Text(title, color = Play8TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun SettingsScreen(viewModel: Play8ViewModel, onOpenSubtitles: () -> Unit, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val bgAudio by viewModel.bgAudioScreenOff.collectAsState()
    val resumePolicy by viewModel.resumePolicy.collectAsState()
    val seekSens by viewModel.seekSens.collectAsState()
    val volSens by viewModel.volSens.collectAsState()
    val brightSens by viewModel.brightSens.collectAsState()
    val blacklist by viewModel.blacklist.collectAsState()

    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar("Settings", onBack)
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Background Audio (Screen Off)", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Continue playing audio when screen turns off", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Switch(checked = bgAudio, onCheckedChange = viewModel::setBgAudioScreenOff, colors = SwitchDefaults.colors(checkedThumbColor = palette.onAccent, checkedTrackColor = palette.accent))
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Resume Playback Behavior", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ResumePolicy.entries.forEach { p ->
                                FilterPill(p.label, selected = resumePolicy == p) { viewModel.setResumePolicy(p) }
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
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenSubtitles) {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Subtitle Appearance", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Size, color, vertical offset & background", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Icon(Play8Icons.Subtitles, null, tint = palette.accent)
                    }
                }
            }
            if (blacklist.isNotEmpty()) {
                item { Text("Hidden Folders (${blacklist.size})", color = Play8TextPrimary, fontWeight = FontWeight.Bold) }
                items(blacklist, key = { it.folderPath }) { bf ->
                    DarkCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(bf.folderName, color = Play8TextPrimary, fontWeight = FontWeight.SemiBold)
                            FilterPill("Restore", selected = false) { viewModel.unhideFolder(bf.folderPath) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SubtitleSettingsScreen(viewModel: Play8ViewModel, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val style by viewModel.subtitleStyle.collectAsState()
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar("Subtitles", onBack)
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            DarkCard(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier.padding(bottom = (style.bottomPaddingDp / 3f).coerceIn(8f, 44f).dp)
                            .background(Color.Black.copy(alpha = style.bgAlpha), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) { Text("Sample Play8 Subtitle", color = style.composeColor, fontSize = style.fontSizeSp.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Text("Font Size: ${style.fontSizeSp.toInt()}sp", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(value = style.fontSizeSp, onValueChange = { viewModel.updateSubtitleStyle(style.copy(fontSizeSp = it)) }, valueRange = 12f..32f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
            Text("Vertical Offset: ${style.bottomPaddingDp.toInt()}dp", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(value = style.bottomPaddingDp, onValueChange = { viewModel.updateSubtitleStyle(style.copy(bottomPaddingDp = it)) }, valueRange = 16f..140f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
            Text("Background Opacity: ${(style.bgAlpha * 100).toInt()}%", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(value = style.bgAlpha, onValueChange = { viewModel.updateSubtitleStyle(style.copy(bgAlpha = it)) }, valueRange = 0f..0.9f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0xFFFFFFFFL to "White", 0xFFFFFF00L to "Yellow", palette.accent10 to "Accent").forEach { (argb, name) ->
                    FilterPill(name, selected = style.textColorArgb == argb) { viewModel.updateSubtitleStyle(style.copy(textColorArgb = argb)) }
                }
            }
        }
    }
}

@Composable
fun AudioConverterScreen(viewModel: Play8ViewModel, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val videos by viewModel.videos.collectAsState()
    val status by viewModel.conversionStatus.collectAsState()
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar("Video to Audio", onBack)
        status?.let {
            DarkCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 6.dp)) {
                Text(it, color = palette.accent, fontWeight = FontWeight.Bold, modifier = Modifier.padding(14.dp))
            }
        }
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(videos, key = { it.id }) { v ->
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        FastVideoThumbnail(v.uriString, v.title, Modifier.size(width = 76.dp, height = 48.dp).clip(RoundedCornerShape(10.dp)))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.title, color = Play8TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(formatFileSize(v.sizeBytes), color = Play8TextSecondary, fontSize = 11.sp)
                        }
                        AccentPill("Extract") { viewModel.convertVideoToAudio(v) }
                    }
                }
            }
        }
    }
}

@Composable
fun EqualizerScreen(viewModel: Play8ViewModel, onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    val bass by viewModel.bassStrength.collectAsState()
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar("Equalizer & Bass", onBack)
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            DarkCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Bass Boost: ${bass / 10}%", color = Play8TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = bass.toFloat(),
                        onValueChange = { viewModel.setBassStrength(it.toInt()) },
                        valueRange = 0f..1000f,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                    )
                    Text("Applies natively via Android AudioEffect with zero extra APK bloat.", color = Play8TextSecondary, fontSize = 12.sp)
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
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", onClick = onBack, size = 38.dp)
            Spacer(Modifier.width(12.dp))
            Text("Watch History", color = Play8TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            FilterPill("Clear", selected = false) { viewModel.clearHistory() }
        }
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(history, key = { it.uriString }) { h ->
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = {
                    val found = videos.firstOrNull { it.uriString == h.uriString }
                    onPlayVideo(found ?: VideoItem(h.uriString.hashCode().toLong(), h.title, h.uriString, "", "History", "", h.durationMs, 0L, 0, 0, h.lastPlayedAt / 1000L, isNetworkStream = h.isNetworkStream))
                }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        FastVideoThumbnail(h.uriString, h.title, Modifier.size(width = 88.dp, height = 52.dp).clip(RoundedCornerShape(10.dp)))
                        Spacer(Modifier.width(12.dp))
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
    val history by viewModel.streamHistory.collectAsState()
    var url by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar("Network Stream", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = url, onValueChange = { url = it }, placeholder = { Text("https://example.com/video.m3u8") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            AccentPill("Play Stream", Icons.Default.PlayArrow, Modifier.fillMaxWidth()) {
                if (url.isNotBlank()) onPlayStream(viewModel.saveAndPlayStream(url))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(history, key = { it.url }) { s ->
                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayStream(viewModel.saveAndPlayStream(s.url)) }) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.label, color = Play8TextPrimary, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(s.url, color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Default.Delete, null, tint = Play8TextSecondary, modifier = Modifier.clickable { viewModel.deleteStreamHistory(s.url) }.padding(6.dp))
                        }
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
    onCreateCourseFor: (VideoItem) -> Unit,
    onScheduleReminderFor: (VideoItem) -> Unit,
    onBack: () -> Unit
) {
    val favs by viewModel.favorites.collectAsState()
    val favSet = remember(favs) { favs.map { it.uriString }.toSet() }
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar(folder.name, onBack)
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(folder.videos, key = { _, v -> v.id }) { idx, v ->
                Play8VideoRow(
                    video = v, isFavorite = v.uriString in favSet,
                    onPlay = { onPlayQueue(folder.videos, idx) },
                    onLongPress = { onCreateCourseFor(v) },
                    onToggleFavorite = { viewModel.toggleFavorite(v, v.uriString in favSet) },
                    onAddToPlaylist = {},
                    onMoveToVault = { viewModel.moveToVault(v) },
                    onConvertAudio = { viewModel.convertVideoToAudio(v) },
                    onCreateCourse = { onCreateCourseFor(v) },
                    onRemind = { onScheduleReminderFor(v) }
                )
            }
        }
    }
}

@Composable
fun PlaylistDetailScreen(playlistId: Long, name: String, viewModel: Play8ViewModel, onPlayQueue: (List<VideoItem>, Int) -> Unit, onBack: () -> Unit) {
    val allItems by viewModel.playlistItems.collectAsState()
    val allVideos by viewModel.videos.collectAsState()
    val resolved = allItems.filter { it.playlistId == playlistId }.map { e ->
        allVideos.firstOrNull { it.uriString == e.uriString } ?: VideoItem(e.uriString.hashCode().toLong(), e.title, e.uriString, "", name, "", e.durationMs, 0L, 0, 0, e.addedAt / 1000L)
    }
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar(name, onBack)
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(resolved) { idx, v ->
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayQueue(resolved, idx) }) {
                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        FastVideoThumbnail(v.uriString, v.title, Modifier.size(width = 88.dp, height = 52.dp).clip(RoundedCornerShape(10.dp)))
                        Spacer(Modifier.width(12.dp))
                        Text(v.title, color = Play8TextPrimary, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(Icons.Default.Delete, null, tint = Play8TextSecondary, modifier = Modifier.clickable { viewModel.removeFromPlaylist(playlistId, v.uriString) }.padding(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val palette = LocalPlay8Palette.current
    Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
        HeaderBar("About Play8", onBack)
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DarkCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Play8 v3.0", color = palette.accent, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Built for Android 8.0+ with Media3, Jetpack Compose, adaptive frosted glass UI, 60/30/10 Theme Studio, Courses & Alarms, Private Vault, and native Video-to-Audio conversion.", color = Play8TextSecondary, fontSize = 13.sp)
                }
            }
        }
    }
}
