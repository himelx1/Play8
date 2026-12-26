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
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.VideoFolder
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.GreenActionPill
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.Play8Black
import com.play8.videoplayer.ui.theme.Play8Green
import com.play8.videoplayer.ui.theme.Play8Surface
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.MainViewModel

@Composable
private fun PageHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassCircleButton(icon = Icons.Default.ArrowBack, contentDescription = "Back", onClick = onBack, size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Text(title, color = Play8TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onOpenSubtitles: () -> Unit,
    onBack: () -> Unit
) {
    val autoPlayNext by viewModel.autoPlayNext.collectAsState()
    val bgAudio by viewModel.bgAudioScreenOff.collectAsState()
    val isGrid by viewModel.isGridMode.collectAsState()
    val defaultSpeed by viewModel.defaultSpeed.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Play8Black)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        PageHeader("Settings", onBack)
        LazyColumn(
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SettingSwitchCard(
                    title = "Background Audio (Screen Off)",
                    subtitle = "Keep playing audio when you lock your phone or exit Play8",
                    checked = bgAudio,
                    onCheckedChange = viewModel::setBgAudioScreenOff
                )
            }
            item {
                SettingSwitchCard(
                    title = "Auto-Play Next Video",
                    subtitle = "Automatically play the next video in serial order",
                    checked = autoPlayNext,
                    onCheckedChange = viewModel::setAutoPlayNext
                )
            }
            item {
                SettingSwitchCard(
                    title = "Grid Library Layout",
                    subtitle = "Use 2-column video cards instead of compact rows",
                    checked = isGrid,
                    onCheckedChange = { viewModel.toggleGridMode() }
                )
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Default Speed", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(0.75f, 1f, 1.25f, 1.5f, 2f).forEach { s ->
                                FilterPill(text = "${s}×", selected = defaultSpeed == s) {
                                    viewModel.setDefaultSpeed(s)
                                }
                            }
                        }
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenSubtitles) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Subtitle Appearance", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Customize size, color, offset & background", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Icon(Play8Icons.Subtitles, contentDescription = null, tint = Play8Green)
                    }
                }
            }
            item {
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { viewModel.clearHistory() }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Clear Watch History", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
                            Text("Remove all Continue Watching entries", color = Play8TextSecondary, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.Delete, contentDescription = null, tint = Play8TextSecondary)
                    }
                }
            }
            item {
                Spacer(Modifier.height(10.dp))
                Text("Play8 v2.0 • Optimized R8 Build (Android 8+)", color = Play8TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SettingSwitchCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    DarkCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(title, color = Play8TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = Play8TextSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF03140A),
                    checkedTrackColor = Play8Green
                )
            )
        }
    }
}

@Composable
fun SubtitleSettingsScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val style by viewModel.subtitleStyle.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Play8Black)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        PageHeader("Subtitles", onBack)
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Live Preview Box
            DarkCard(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    Box(
                        modifier = Modifier
                            .padding(bottom = (style.bottomPaddingDp / 3f).coerceIn(8f, 48f).dp)
                            .background(Color.Black.copy(alpha = style.bgAlpha), RoundedCornerShape(6.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "Sample Play8 Subtitle",
                            color = style.composeColor,
                            fontSize = style.fontSizeSp.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Text("Font Size: ${style.fontSizeSp.toInt()}sp", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(
                value = style.fontSizeSp,
                onValueChange = { viewModel.updateSubtitleStyle(style.copy(fontSizeSp = it)) },
                valueRange = 12f..32f,
                colors = SliderDefaults.colors(thumbColor = Play8Green, activeTrackColor = Play8Green)
            )

            Text("Vertical Offset: ${style.bottomPaddingDp.toInt()}dp", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(
                value = style.bottomPaddingDp,
                onValueChange = { viewModel.updateSubtitleStyle(style.copy(bottomPaddingDp = it)) },
                valueRange = 16f..140f,
                colors = SliderDefaults.colors(thumbColor = Play8Green, activeTrackColor = Play8Green)
            )

            Text("Background Opacity: ${(style.bgAlpha * 100).toInt()}%", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Slider(
                value = style.bgAlpha,
                onValueChange = { viewModel.updateSubtitleStyle(style.copy(bgAlpha = it)) },
                valueRange = 0f..0.9f,
                colors = SliderDefaults.colors(thumbColor = Play8Green, activeTrackColor = Play8Green)
            )

            Text("Text Color", color = Play8TextPrimary, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(0xFFFFFFFFL to "White", 0xFFFFFF00L to "Yellow", 0xFF22C55EL to "Green").forEach { (argb, name) ->
                    FilterPill(text = name, selected = style.textColorArgb == argb) {
                        viewModel.updateSubtitleStyle(style.copy(textColorArgb = argb))
                    }
                }
            }
        }
    }
}

@Composable
fun StreamScreen(
    viewModel: MainViewModel,
    onPlayStream: (VideoItem) -> Unit,
    onBack: () -> Unit
) {
    val history by viewModel.streamHistory.collectAsState()
    var url by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Play8Black)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        PageHeader("Network Stream", onBack)
        Column(modifier = Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                placeholder = { Text("https://example.com/video.m3u8 or .mp4", color = Play8TextSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Play8Green,
                    unfocusedBorderColor = Color(0x22FFFFFF),
                    focusedTextColor = Play8TextPrimary,
                    unfocusedTextColor = Play8TextPrimary,
                    focusedContainerColor = Play8Surface,
                    unfocusedContainerColor = Play8Surface
                ),
                modifier = Modifier.fillMaxWidth()
            )
            GreenActionPill(
                text = "Play Stream",
                icon = Icons.Default.PlayArrow,
                modifier = Modifier.fillMaxWidth(),
                onClick = { if (url.isNotBlank()) onPlayStream(viewModel.saveAndPlayStream(url)) }
            )
            if (history.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text("Recent Streams", color = Play8TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(history, key = { it.url }) { item ->
                        DarkCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onPlayStream(viewModel.saveAndPlayStream(item.url)) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.label, color = Play8TextPrimary, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(item.url, color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = Play8TextSecondary,
                                    modifier = Modifier.clickable { viewModel.deleteStreamHistory(item.url) }.padding(6.dp)
                                )
                            }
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
    viewModel: MainViewModel,
    onPlayQueue: (List<VideoItem>, Int, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val favorites by viewModel.favorites.collectAsState()
    val favSet = remember(favorites) { favorites.map { it.uriString }.toSet() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Play8Black)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        PageHeader(folder.name, onBack)
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GreenActionPill(text = "Play All", icon = Icons.Default.PlayArrow, onClick = { onPlayQueue(folder.videos, 0, false) })
            FilterPill(text = "Shuffle", selected = false, onClick = { onPlayQueue(folder.videos, 0, true) })
        }
        LazyColumn(
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(folder.videos, key = { _, v -> v.id }) { idx, video ->
                CleanVideoRow(
                    video = video,
                    isFavorite = video.uriString in favSet,
                    onPlay = { onPlayQueue(folder.videos, idx, false) },
                    onToggleFavorite = { viewModel.toggleFavorite(video, video.uriString in favSet) },
                    onAddToPlaylist = {},
                    onMoveToVault = { viewModel.moveVideoToVault(video) }
                )
            }
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlistId: Long,
    playlistName: String,
    viewModel: MainViewModel,
    onPlayQueue: (List<VideoItem>, Int, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val allItems by viewModel.playlistItems.collectAsState()
    val allVideos by viewModel.videos.collectAsState()
    val entries = allItems.filter { it.playlistId == playlistId }
    val resolvedVideos = entries.map { entry ->
        allVideos.firstOrNull { it.uriString == entry.uriString } ?: VideoItem(
            entry.uriString.hashCode().toLong(), entry.title, entry.uriString, "",
            playlistName, "", 0L, 0L, 0, 0, entry.addedAt / 1000L
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Play8Black)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        PageHeader(playlistName, onBack)
        if (resolvedVideos.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GreenActionPill(text = "Play All", icon = Icons.Default.PlayArrow, onClick = { onPlayQueue(resolvedVideos, 0, false) })
                FilterPill(text = "Shuffle", selected = false, onClick = { onPlayQueue(resolvedVideos, 0, true) })
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(resolvedVideos) { idx, video ->
                DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayQueue(resolvedVideos, idx, false) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(video.title, color = Play8TextPrimary, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Remove",
                            tint = Play8TextSecondary,
                            modifier = Modifier.clickable { viewModel.removeFromPlaylist(playlistId, video.uriString) }.padding(6.dp)
                        )
                    }
                }
            }
        }
    }
}
