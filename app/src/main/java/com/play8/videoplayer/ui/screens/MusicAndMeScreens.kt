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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.data.model.formatFileSize
import com.play8.videoplayer.ui.components.DarkCard
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
fun MusicTabScreen(
    viewModel: Play8ViewModel,
    onPlayAudioQueue: (List<VideoItem>, Int) -> Unit
) {
    val palette = LocalPlay8Palette.current
    val deviceAudio by viewModel.audioFiles.collectAsState()
    val converted by viewModel.convertedAudio.collectAsState()
    val convertedItems = converted.map { viewModel.convertedToVideoItem(it) }
    val combined = convertedItems + deviceAudio

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 18.dp)
    ) {
        Text("Music", color = Play8TextPrimary, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 12.dp))
        LazyColumn(
            contentPadding = PaddingValues(bottom = 156.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (convertedItems.isNotEmpty()) {
                item { Text("Converted from Video (${convertedItems.size})", color = palette.accent, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
            }
            if (combined.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 56.dp), contentAlignment = Alignment.Center) {
                        Text("No local audio files found yet.\nConvert any video to M4A from the Video tab!", color = Play8TextSecondary, textAlign = TextAlign.Center)
                    }
                }
            } else {
                itemsIndexed(combined, key = { _, a -> a.id }) { idx, track ->
                    DarkCard(modifier = Modifier.fillMaxWidth(), onClick = { onPlayAudioQueue(combined, idx) }) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(palette.accent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Play8Icons.MusicTab, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(track.title, color = Play8TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${track.folderName} • ${formatFileSize(track.sizeBytes)}", color = Play8TextSecondary, fontSize = 11.sp, maxLines = 1)
                            }
                            Text(formatDuration(track.durationMs), color = Play8TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MeTabScreen(
    onOpenVault: () -> Unit,
    onOpenConverter: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenThemeStudio: () -> Unit,
    onOpenStream: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val palette = LocalPlay8Palette.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 18.dp)
    ) {
        Text("Me", color = Play8TextPrimary, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(vertical = 12.dp))

        // Section 1: 3-column grid of Extra Features
        Text("Tools & Features", color = Play8TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        val gridTools = listOf(
            Triple("Audio\nConverter", Play8Icons.Headphones, onOpenConverter),
            Triple("Private\nVault", Icons.Default.Lock, onOpenVault),
            Triple("Watch\nHistory", Play8Icons.Timer, onOpenHistory),
            Triple("Theme\nStudio", Play8Icons.Palette, onOpenThemeStudio),
            Triple("Network\nStream", Play8Icons.Link, onOpenStream),
            Triple("Equalizer", Play8Icons.Equalizer, onOpenEqualizer)
        )
        gridTools.chunked(3).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (label, icon, action) ->
                    DarkCard(modifier = Modifier.weight(1f), cornerRadius = 16.dp, onClick = action) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(palette.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(label, color = Play8TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center, lineHeight = 14.sp)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Section 2: Icon List for Main Settings
        Text("General", color = Play8TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        DarkCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
            Column {
                MeListRow(Icons.Default.Settings, "Settings", "Playback, gestures, resume & hidden folders", onOpenSettings)
                MeListRow(Icons.Default.Info, "About Play8", "Version 3.0 • Optimized R8 build", onOpenAbout)
                MeListRow(Icons.Default.Share, "Follow Us", "Updates & community links", onOpenAbout)
            }
        }
    }
}

@Composable
private fun MeListRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    val palette = LocalPlay8Palette.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Play8TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Play8TextSecondary, fontSize = 12.sp)
        }
    }
}
