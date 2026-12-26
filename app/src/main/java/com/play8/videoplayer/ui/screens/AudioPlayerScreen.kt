package com.play8.videoplayer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.play8.videoplayer.data.model.LoopMode
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.Play8Black
import com.play8.videoplayer.ui.theme.Play8Green
import com.play8.videoplayer.ui.theme.Play8GreenDeep
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.MainViewModel

@Composable
fun AudioPlayerScreen(
    viewModel: MainViewModel,
    onSwitchToVideo: () -> Unit,
    onBack: () -> Unit
) {
    val video by viewModel.currentVideo.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val shuffleEnabled by viewModel.shuffleEnabled.collectAsState()
    val loopMode by viewModel.loopMode.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val isFav = video?.let { v -> favorites.any { it.uriString == v.uriString } } ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A2416), Play8Black, Play8Black))
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            GlassCircleButton(icon = Icons.Default.ArrowBack, contentDescription = "Back", onClick = onBack, size = 40.dp)
            Text("Audio Mode", color = Play8Green, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            FilterPill(text = "Video", selected = true, onClick = onSwitchToVideo)
        }

        Spacer(Modifier.height(28.dp))

        // Large rounded artwork card (Suno-style)
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(Play8GreenDeep)
                .border(1.dp, Play8Green.copy(alpha = 0.25f), RoundedCornerShape(26.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (video != null) {
                AsyncImage(
                    model = video!!.uriString,
                    contentDescription = video!!.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Play8Icons.Headphones, contentDescription = null, tint = Play8Green, modifier = Modifier.size(84.dp))
            }
        }

        Spacer(Modifier.height(28.dp))

        // Title + Favorite
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video?.title ?: "No track playing",
                    color = Play8TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${video?.folderName ?: "Play8"} • Plays when screen is off",
                    color = Play8TextSecondary,
                    fontSize = 13.sp
                )
            }
            Spacer(Modifier.width(12.dp))
            GlassCircleButton(
                icon = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                active = isFav,
                onClick = { video?.let { viewModel.toggleFavorite(it, isFav) } },
                size = 42.dp
            )
        }

        Spacer(Modifier.height(18.dp))

        // Action pills row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterPill(
                text = "${String.format("%.2g", playbackSpeed)}× Speed",
                selected = playbackSpeed != 1f,
                onClick = {
                    val next = when (playbackSpeed) {
                        1f -> 1.25f
                        1.25f -> 1.5f
                        1.5f -> 2f
                        else -> 1f
                    }
                    viewModel.setPlaybackSpeed(next)
                }
            )
            FilterPill(
                text = loopMode.label,
                selected = loopMode != LoopMode.OFF,
                onClick = { viewModel.cycleLoopMode() }
            )
        }

        Spacer(Modifier.height(18.dp))

        // Seekbar
        Slider(
            value = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
            onValueChange = { viewModel.seekTo((it * durationMs).toLong()) },
            colors = SliderDefaults.colors(
                thumbColor = Play8Green,
                activeTrackColor = Play8Green,
                inactiveTrackColor = Color(0x33FFFFFF)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration(positionMs), color = Play8TextSecondary, fontSize = 12.sp)
            Text(formatDuration(durationMs), color = Play8TextSecondary, fontSize = 12.sp)
        }

        Spacer(Modifier.height(22.dp))

        // Transport controls (Shuffle / Prev / Play-Pause / Next / Loop)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            GlassCircleButton(icon = Play8Icons.Shuffle, contentDescription = "Shuffle", active = shuffleEnabled, onClick = { viewModel.toggleShuffle() }, size = 44.dp)
            GlassCircleButton(icon = Play8Icons.SkipPrev, contentDescription = "Prev", onClick = { viewModel.playPrevious() }, size = 50.dp)
            GlassCircleButton(
                icon = if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause",
                active = true,
                onClick = { viewModel.togglePlayPause() },
                size = 72.dp,
                iconSize = 36.dp
            )
            GlassCircleButton(icon = Play8Icons.SkipNext, contentDescription = "Next", onClick = { viewModel.playNext() }, size = 50.dp)
            GlassCircleButton(icon = Play8Icons.Repeat, contentDescription = "Loop", active = loopMode != LoopMode.OFF, onClick = { viewModel.cycleLoopMode() }, size = 44.dp)
        }
    }
}
