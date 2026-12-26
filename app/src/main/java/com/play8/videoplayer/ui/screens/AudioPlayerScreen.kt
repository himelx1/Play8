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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.play8.videoplayer.data.model.PlayMode
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.FastVideoThumbnail
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

@Composable
fun AudioPlayerScreen(
    viewModel: Play8ViewModel,
    onSwitchToVideo: () -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val video by viewModel.currentVideo.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val playMode by viewModel.playMode.collectAsState()
    val speed by viewModel.playbackSpeed.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val isFav = video?.let { v -> favorites.any { it.uriString == v.uriString } } ?: false

    val modeIcon = when (playMode) {
        PlayMode.SERIAL -> Play8Icons.Serial
        PlayMode.SHUFFLE -> Play8Icons.Shuffle
        PlayMode.LOOP_ONE -> Play8Icons.Repeat
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(palette.accent.copy(alpha = 0.22f), palette.bg60, palette.bg60)))
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            GlassCircleButton(Icons.Default.ArrowBack, "Back", onClick = onBack, size = 40.dp)
            Text("Now Playing", color = palette.accent, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
            FilterPill("Video", selected = true, onClick = onSwitchToVideo)
        }
        Spacer(Modifier.height(26.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(palette.surface30)
                .border(1.dp, palette.accent.copy(alpha = 0.30f), RoundedCornerShape(26.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (video != null && !video!!.isAudio) {
                FastVideoThumbnail(video!!.uriString, video!!.title, Modifier.fillMaxSize())
            } else {
                Icon(Play8Icons.Headphones, null, tint = palette.accent, modifier = Modifier.size(86.dp))
            }
        }
        Spacer(Modifier.height(26.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(video?.title ?: "Nothing playing", color = Play8TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${video?.folderName ?: "Play8"} • Plays when screen is off", color = Play8TextSecondary, fontSize = 13.sp)
            }
            Spacer(Modifier.width(10.dp))
            GlassCircleButton(
                icon = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite", active = isFav, size = 42.dp,
                onClick = { video?.let { viewModel.toggleFavorite(it, isFav) } }
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterPill("${String.format("%.2g", speed)}×", selected = speed != 1f) {
                viewModel.setPlaybackSpeed(if (speed >= 2f) 1f else speed + 0.25f)
            }
            FilterPill(playMode.label, selected = playMode != PlayMode.SERIAL) { viewModel.cyclePlayMode() }
        }
        Spacer(Modifier.height(18.dp))
        Slider(
            value = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f,
            onValueChange = { viewModel.seekTo((it * durationMs).toLong()) },
            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = Color(0x33FFFFFF)),
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatDuration(positionMs), color = Play8TextSecondary, fontSize = 12.sp)
            Text(formatDuration(durationMs), color = Play8TextSecondary, fontSize = 12.sp)
        }
        Spacer(Modifier.height(22.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            GlassCircleButton(modeIcon, "Mode", active = playMode != PlayMode.SERIAL, size = 44.dp) { viewModel.cyclePlayMode() }
            GlassCircleButton(Play8Icons.SkipPrev, "Prev", size = 50.dp) { viewModel.playPrevious() }
            GlassCircleButton(
                if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow, "Play/Pause",
                active = true, size = 72.dp, iconSize = 34.dp
            ) { viewModel.togglePlayPause() }
            GlassCircleButton(Play8Icons.SkipNext, "Next", size = 50.dp) { viewModel.playNext() }
            GlassCircleButton(Play8Icons.FastForward, "+10s", size = 44.dp) { viewModel.skipBy(10_000L) }
        }
    }
}
