package com.play8.videoplayer.ui.screens

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.media.AudioManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.play8.videoplayer.R
import com.play8.videoplayer.data.model.AspectRatioMode
import com.play8.videoplayer.data.model.PlayMode
import com.play8.videoplayer.data.model.formatDuration
import com.play8.videoplayer.ui.components.FastVideoThumbnail
import com.play8.videoplayer.ui.components.FilterPill
import com.play8.videoplayer.ui.components.GlassCircleButton
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8Danger
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel
import kotlinx.coroutines.delay
import kotlin.math.abs

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    viewModel: Play8ViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit,
    onSwitchToAudio: () -> Unit,
    onMinimizeToPopup: () -> Unit
) {
    val palette = LocalPlay8Palette.current
    val context = LocalContext.current
    val activity = context as? Activity
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }

    val controller by viewModel.controllerFlow.collectAsState()
    val currentVideo by viewModel.currentVideo.collectAsState()
    val queue by viewModel.queue.collectAsState()
    val currentIndex by viewModel.currentIndex.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val playMode by viewModel.playMode.collectAsState()
    val playbackSpeed by viewModel.playbackSpeed.collectAsState()
    val subtitleStyle by viewModel.subtitleStyle.collectAsState()
    val subtitleOffsetMs by viewModel.subtitleOffsetMs.collectAsState()
    val audioBoostPercent by viewModel.audioBoostPercent.collectAsState()
    val pendingResumeMs by viewModel.pendingResumeMs.collectAsState()
    val lectureDonePrompt by viewModel.lectureCompletedPrompt.collectAsState()
    val allBookmarks by viewModel.allBookmarks.collectAsState()
    val abStart by viewModel.abStartMs.collectAsState()
    val abEnd by viewModel.abEndMs.collectAsState()
    val sleepMin by viewModel.sleepRemainingMin.collectAsState()
    val doubleTapSkipSec by viewModel.doubleTapSkipSec.collectAsState()
    val seekSens by viewModel.seekSens.collectAsState()
    val volSens by viewModel.volSens.collectAsState()
    val brightSens by viewModel.brightSens.collectAsState()

    var showControls by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var showSpeedBar by remember { mutableStateOf(false) }
    var showQueueDrawer by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var aspectMode by remember { mutableStateOf(AspectRatioMode.FIT) }
    var sleepDialog by remember { mutableStateOf(false) }
    var boostDialog by remember { mutableStateOf(false) }
    var subSyncDialog by remember { mutableStateOf(false) }
    var bookmarkDialog by remember { mutableStateOf(false) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosMs by remember { mutableLongStateOf(0L) }
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }

    var hudIcon by remember { mutableStateOf<ImageVector?>(null) }
    var hudText by remember { mutableStateOf<String?>(null) }
    var hudStamp by remember { mutableLongStateOf(0L) }
    var brightness by remember { mutableFloatStateOf(0.55f) }
    var isDragging by remember { mutableStateOf(false) }

    fun flashHud(icon: ImageVector, text: String) {
        showControls = false
        hudIcon = icon
        hudText = text
        hudStamp = System.currentTimeMillis()
    }

    BackHandler {
        if (showQueueDrawer) showQueueDrawer = false
        else onMinimizeToPopup()
    }

    val subtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            viewModel.attachExternalSubtitle(uri.toString())
        }
    }

    DisposableEffect(Unit) {
        activity?.let { act ->
            val ctrl = WindowCompat.getInsetsController(act.window, act.window.decorView)
            ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            ctrl.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            activity?.let { act ->
                WindowCompat.getInsetsController(act.window, act.window.decorView).show(WindowInsetsCompat.Type.systemBars())
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    LaunchedEffect(showControls, isPlaying, isScrubbing, showSpeedBar, showQueueDrawer, showMoreMenu) {
        if (showControls && isPlaying && !isScrubbing && !showSpeedBar && !showQueueDrawer && !showMoreMenu) {
            delay(3600L)
            showControls = false
        }
    }

    LaunchedEffect(hudStamp, isDragging) {
        if (hudText != null && !isDragging) {
            delay(950L)
            hudText = null
            hudIcon = null
        }
    }

    val modeIcon = when (playMode) {
        PlayMode.SERIAL -> Play8Icons.Serial
        PlayMode.SHUFFLE -> Play8Icons.Shuffle
        PlayMode.LOOP_ONE -> Play8Icons.Repeat
        PlayMode.STOP_AFTER -> Play8Icons.StopAfter
    }

    val displayPos = if (isScrubbing) scrubPosMs else positionMs
    val safeDur = durationMs.coerceAtLeast(1L)
    val videoBookmarks = remember(allBookmarks, currentVideo?.uriString) {
        allBookmarks.filter { it.videoUri == currentVideo?.uriString }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                (LayoutInflater.from(ctx).inflate(R.layout.play8_player_view, null, false) as PlayerView).apply {
                    useController = false
                    keepScreenOn = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    player = controller
                    playerViewRef = this
                }
            },
            update = { pv ->
                if (pv.player !== controller) pv.player = controller
                pv.resizeMode = when (aspectMode) {
                    AspectRatioMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    AspectRatioMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    AspectRatioMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    AspectRatioMode.RATIO_16_9 -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                }
                pv.subtitleView?.apply {
                    setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, subtitleStyle.fontSizeSp)
                    setStyle(
                        CaptionStyleCompat(
                            subtitleStyle.textColorArgb.toInt(),
                            android.graphics.Color.argb((subtitleStyle.bgAlpha * 255).toInt(), 0, 0, 0),
                            android.graphics.Color.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                            android.graphics.Color.BLACK,
                            null
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (!isInPipMode) {
            val skipMs = doubleTapSkipSec * 1000L
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isLocked, doubleTapSkipSec) {
                        detectTapGestures(
                            onTap = {
                                if (showQueueDrawer) showQueueDrawer = false
                                else showControls = !showControls
                            },
                            onDoubleTap = { offset ->
                                if (isLocked) return@detectTapGestures
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                when {
                                    offset.x < w * 0.35f -> {
                                        viewModel.skipBy(-skipMs)
                                        flashHud(Play8Icons.FastRewind, "-${doubleTapSkipSec}s • ${formatDuration((positionMs - skipMs).coerceAtLeast(0L))}")
                                    }
                                    offset.x > w * 0.65f -> {
                                        viewModel.skipBy(skipMs)
                                        flashHud(Play8Icons.FastForward, "+${doubleTapSkipSec}s • ${formatDuration(positionMs + skipMs)}")
                                    }
                                    else -> {
                                        viewModel.togglePlayPause()
                                        flashHud(if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow, if (isPlaying) "Paused" else "Playing")
                                    }
                                }
                            },
                            onLongPress = {
                                if (isLocked) return@detectTapGestures
                                viewModel.setPlaybackSpeed(2.0f)
                                flashHud(Play8Icons.FastForward, "2.0× Speed")
                            }
                        )
                    }
                    .pointerInput(isLocked, seekSens, volSens, brightSens) {
                        if (isLocked) return@pointerInput
                        var mode = 0
                        var dragStartPos = 0L
                        var startX = 0f
                        var totalDx = 0f
                        var totalDy = 0f
                        var startVol = 0f
                        var startBright = 0f
                        detectDragGestures(
                            onDragStart = { start ->
                                mode = 0
                                startX = start.x
                                totalDx = 0f
                                totalDy = 0f
                                dragStartPos = positionMs
                                startVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
                                startBright = brightness
                                isDragging = true
                            },
                            onDrag = { change, drag ->
                                change.consume()
                                totalDx += drag.x
                                totalDy += drag.y
                                if (mode == 0 && (abs(totalDx) > 18f || abs(totalDy) > 18f)) {
                                    mode = if (abs(totalDx) > abs(totalDy)) 1
                                    else if (startX < size.width / 2f) 2 else 3
                                    showControls = false
                                }
                                when (mode) {
                                    1 -> {
                                        val deltaMs = (totalDx / size.width.coerceAtLeast(1)) * 90_000f * seekSens
                                        val target = (dragStartPos + deltaMs.toLong()).coerceIn(0L, safeDur)
                                        scrubPosMs = target
                                        isScrubbing = true
                                        flashHud(if (deltaMs >= 0) Play8Icons.FastForward else Play8Icons.FastRewind, "${formatDuration(target)} / ${formatDuration(safeDur)}")
                                    }
                                    2 -> {
                                        val next = (startBright - (totalDy / size.height.coerceAtLeast(1)) * brightSens).coerceIn(0.05f, 1.0f)
                                        brightness = next
                                        activity?.window?.attributes = activity?.window?.attributes?.apply { screenBrightness = next }
                                        flashHud(Play8Icons.Brightness, "Bright ${(next * 100).toInt()}%")
                                    }
                                    3 -> {
                                        val nextVol = (startVol - (totalDy / size.height.coerceAtLeast(1)) * maxVolume * volSens).coerceIn(0f, maxVolume.toFloat())
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, nextVol.toInt(), 0)
                                        flashHud(Play8Icons.Volume, "Vol ${((nextVol / maxVolume) * 100).toInt()}%")
                                    }
                                }
                            },
                            onDragEnd = {
                                if (mode == 1 && isScrubbing) {
                                    viewModel.seekTo(scrubPosMs)
                                    isScrubbing = false
                                }
                                isDragging = false
                                mode = 0
                            },
                            onDragCancel = {
                                isScrubbing = false
                                isDragging = false
                                mode = 0
                            }
                        )
                    }
            )
        }

        // Snug Centered Gesture HUD Pill
        AnimatedVisibility(
            visible = !isInPipMode && hudText != null,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.80f))
                    .border(1.dp, palette.accent.copy(alpha = 0.75f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                hudIcon?.let { Icon(it, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp)) }
                Text(hudText ?: "", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        if (isLocked && showControls && !isInPipMode) {
            GlassCircleButton(
                icon = Icons.Default.Lock,
                contentDescription = "Unlock",
                active = true,
                size = 52.dp,
                iconSize = 24.dp,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)
            ) { isLocked = false }
        }

        // Clean v5 Overlay: Top Bar with ⋮ Menu + Single Bottom Control Row!
        AnimatedVisibility(
            visible = !isInPipMode && !isLocked && showControls && hudText == null,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.86f), Color.Transparent)))
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassCircleButton(icon = Icons.Default.ArrowBack, contentDescription = "Minimize", size = 38.dp) {
                        onMinimizeToPopup()
                    }
                    Text(
                        currentVideo?.title ?: "Play8",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    GlassCircleButton(icon = Play8Icons.Subtitles, contentDescription = "Subtitles", size = 36.dp) {
                        subtitlePicker.launch(arrayOf("*/*"))
                    }
                    GlassCircleButton(icon = Play8Icons.Headphones, contentDescription = "Audio", size = 36.dp) {
                        onSwitchToAudio()
                    }
                    GlassCircleButton(icon = Play8Icons.Queue, contentDescription = "Queue", active = showQueueDrawer, size = 36.dp) {
                        showQueueDrawer = !showQueueDrawer
                    }
                    Box {
                        GlassCircleButton(icon = Icons.Default.MoreVert, contentDescription = "More", size = 36.dp) {
                            showMoreMenu = true
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false },
                            modifier = Modifier.background(palette.surface30)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Rotate Screen", color = Play8TextPrimary) },
                                leadingIcon = { Icon(Play8Icons.Rotate, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = {
                                    showMoreMenu = false
                                    activity?.let { act ->
                                        val land = act.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
                                        act.requestedOrientation = if (land) ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Lock Screen", color = Play8TextPrimary) },
                                leadingIcon = { Icon(Icons.Default.Lock, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = { showMoreMenu = false; isLocked = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Screenshot", color = Play8TextPrimary) },
                                leadingIcon = { Icon(Play8Icons.Camera, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = { showMoreMenu = false; saveScreenshot(context, playerViewRef, currentVideo?.title ?: "play8") }
                            )
                            DropdownMenuItem(
                                text = { Text(if (sleepMin > 0) "Sleep Timer (${sleepMin}m)" else "Sleep Timer", color = Play8TextPrimary) },
                                leadingIcon = { Icon(Play8Icons.Timer, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = { showMoreMenu = false; sleepDialog = true }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        when {
                                            abStart != null && abEnd != null -> "A–B Repeat (Active)"
                                            abStart != null -> "A–B Repeat (Set B)"
                                            else -> "A–B Repeat"
                                        },
                                        color = Play8TextPrimary
                                    )
                                },
                                leadingIcon = { Icon(Play8Icons.Repeat, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = { showMoreMenu = false; viewModel.toggleAbPoint() }
                            )
                            DropdownMenuItem(
                                text = { Text("Audio Boost ($audioBoostPercent%)", color = Play8TextPrimary) },
                                leadingIcon = { Icon(Play8Icons.AudioBoost, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = { showMoreMenu = false; boostDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Subtitle Sync (${subtitleOffsetMs / 1000.0}s)", color = Play8TextPrimary) },
                                leadingIcon = { Icon(Play8Icons.Subtitles, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = { showMoreMenu = false; subSyncDialog = true }
                            )
                            DropdownMenuItem(
                                text = { Text("Bookmarks (${videoBookmarks.size})", color = Play8TextPrimary) },
                                leadingIcon = { Icon(Play8Icons.Bookmark, null, tint = palette.accent, modifier = Modifier.size(18.dp)) },
                                onClick = { showMoreMenu = false; bookmarkDialog = true }
                            )
                        }
                    }
                }

                // Bottom Bar — STRICTLY 1 clean row below the timeline!
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.90f))))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    if (showSpeedBar) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surface30.copy(alpha = 0.94f))
                                .border(1.dp, palette.accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("${String.format("%.2f", playbackSpeed)}×", color = palette.accent, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, modifier = Modifier.width(46.dp))
                            Slider(
                                value = playbackSpeed,
                                onValueChange = { viewModel.setPlaybackSpeed(it) },
                                valueRange = 0.25f..3.0f,
                                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
                                modifier = Modifier.weight(1f)
                            )
                            Text("1×", color = Play8TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { viewModel.setPlaybackSpeed(1.0f) }.padding(6.dp))
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(formatDuration(displayPos), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = (displayPos.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { isScrubbing = true; scrubPosMs = (it * safeDur).toLong() },
                            onValueChangeFinished = { viewModel.seekTo(scrubPosMs); isScrubbing = false },
                            colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        )
                        Text(formatDuration(safeDur), color = Play8TextSecondary, fontSize = 11.sp)
                    }

                    // SINGLE Clean Control Row!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassCircleButton(
                                icon = if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause", active = true, size = 46.dp, iconSize = 24.dp
                            ) { viewModel.togglePlayPause() }
                            GlassCircleButton(icon = Play8Icons.SkipPrev, contentDescription = "Prev", size = 36.dp) { viewModel.playPrevious() }
                            GlassCircleButton(icon = Play8Icons.SkipNext, contentDescription = "Next", size = 36.dp) { viewModel.playNext() }
                            GlassCircleButton(icon = modeIcon, contentDescription = "Mode", active = playMode != PlayMode.SERIAL, size = 36.dp) { viewModel.cyclePlayMode() }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            FilterPill(
                                "${String.format("%.1f", playbackSpeed)}×",
                                selected = showSpeedBar || playbackSpeed != 1.0f
                            ) { showSpeedBar = !showSpeedBar }
                            GlassCircleButton(
                                icon = Play8Icons.AspectRatio,
                                contentDescription = aspectMode.label,
                                active = aspectMode != AspectRatioMode.FIT,
                                size = 36.dp,
                                iconSize = 19.dp
                            ) {
                                val vals = AspectRatioMode.entries
                                aspectMode = vals[(vals.indexOf(aspectMode) + 1) % vals.size]
                                flashHud(Play8Icons.AspectRatio, aspectMode.label)
                            }
                            GlassCircleButton(
                                icon = Play8Icons.PiP,
                                contentDescription = "PiP",
                                size = 36.dp,
                                iconSize = 18.dp
                            ) { onEnterPip() }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showQueueDrawer && !isInPipMode,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(290.dp)
                    .background(palette.bg60.copy(alpha = 0.94f))
                    .border(1.dp, palette.borderSubtle)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Queue (${queue.size})", color = Play8TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    GlassCircleButton(icon = Icons.Default.Close, contentDescription = "Close", size = 32.dp, iconSize = 16.dp) { showQueueDrawer = false }
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(queue) { idx, item ->
                        val active = idx == currentIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) palette.accent.copy(alpha = 0.18f) else palette.surface30.copy(alpha = 0.65f))
                                .border(1.dp, if (active) palette.accent.copy(alpha = 0.7f) else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable { viewModel.playQueue(queue, idx); showQueueDrawer = false }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FastVideoThumbnail(item.uriString, item.title, Modifier.width(68.dp).height(40.dp).clip(RoundedCornerShape(8.dp)))
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = if (active) palette.accent else Play8TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(formatDuration(item.durationMs), color = Play8TextSecondary, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Clipped Course Lecture Completion Prompt
    lectureDonePrompt?.let { lec ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissLectureCompletedPrompt(false) },
            containerColor = palette.surface30,
            title = { Text("Lecture Finished!", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Mark \"${lec.title}\" as completed?", color = Play8TextSecondary, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissLectureCompletedPrompt(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent)
                ) { Text("Mark Complete") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissLectureCompletedPrompt(false) }) { Text("Not Yet", color = Play8TextSecondary) }
            }
        )
    }

    pendingResumeMs?.let { pos ->
        var rememberChoice by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { viewModel.resolveResumeChoice(false, false) },
            containerColor = palette.surface30,
            title = { Text("Resume from ${formatDuration(pos)}?", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { rememberChoice = !rememberChoice }) {
                    Checkbox(checked = rememberChoice, onCheckedChange = { rememberChoice = it })
                    Text("Remember my choice", color = Play8TextSecondary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.resolveResumeChoice(true, rememberChoice) }, colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent)) {
                    Text("Resume")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.resolveResumeChoice(false, rememberChoice) }) { Text("Start Over", color = Play8TextSecondary) }
            }
        )
    }

    if (sleepDialog) {
        AlertDialog(
            onDismissRequest = { sleepDialog = false },
            containerColor = palette.surface30,
            title = { Text("Sleep Timer", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 15, 30, 45, 60, 90).forEach { m ->
                        FilterPill(if (m == 0) "Off" else "$m min", selected = sleepMin == m, modifier = Modifier.fillMaxWidth()) {
                            viewModel.setSleepTimer(m); sleepDialog = false
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { sleepDialog = false }) { Text("Done", color = palette.accent) } }
        )
    }

    if (boostDialog) {
        AlertDialog(
            onDismissRequest = { boostDialog = false },
            containerColor = palette.surface30,
            title = { Text("Audio Boost ($audioBoostPercent%)", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Boost quiet dialogue up to 200% using hardware LoudnessEnhancer.", color = Play8TextSecondary, fontSize = 12.sp)
                    Slider(
                        value = audioBoostPercent.toFloat(),
                        onValueChange = { viewModel.setAudioBoostPercent(it.toInt()) },
                        valueRange = 100f..200f,
                        colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("100%", color = Play8TextSecondary, fontSize = 11.sp)
                        Text("150%", color = Play8TextSecondary, fontSize = 11.sp)
                        Text("200%", color = palette.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { boostDialog = false }) { Text("Done", color = palette.accent) } }
        )
    }

    if (subSyncDialog) {
        AlertDialog(
            onDismissRequest = { subSyncDialog = false },
            containerColor = palette.surface30,
            title = { Text("Subtitle Sync", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("${if (subtitleOffsetMs >= 0) "+" else ""}${subtitleOffsetMs / 1000.0} sec", color = palette.accent, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterPill("-0.5s", selected = false) { viewModel.shiftSubtitleOffset(-500L) }
                        FilterPill("Reset", selected = subtitleOffsetMs == 0L) { viewModel.shiftSubtitleOffset(-subtitleOffsetMs) }
                        FilterPill("+0.5s", selected = false) { viewModel.shiftSubtitleOffset(500L) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { subSyncDialog = false }) { Text("Done", color = palette.accent) } }
        )
    }

    if (bookmarkDialog) {
        var newLabel by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { bookmarkDialog = false },
            containerColor = palette.surface30,
            title = { Text("Bookmarks & Chapters", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newLabel,
                            onValueChange = { newLabel = it },
                            label = { Text("Pin at ${formatDuration(positionMs)}") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FilterPill("Save", selected = true) {
                            currentVideo?.let { v -> viewModel.addBookmark(v.uriString, newLabel, positionMs) }
                            newLabel = ""
                        }
                    }
                    if (videoBookmarks.isEmpty()) {
                        Text("No bookmarks yet.", color = Play8TextSecondary, fontSize = 12.sp)
                    } else {
                        LazyColumn(modifier = Modifier.height(180.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(videoBookmarks) { bm ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.bg60.copy(alpha = 0.7f))
                                        .clickable { viewModel.seekTo(bm.positionMs); bookmarkDialog = false }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(formatDuration(bm.positionMs), color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(10.dp))
                                    Text(bm.label, color = Play8TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Play8Danger,
                                        modifier = Modifier.size(18.dp).clickable { viewModel.deleteBookmark(bm) }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { bookmarkDialog = false }) { Text("Close", color = palette.accent) } }
        )
    }
}

private fun saveScreenshot(context: Context, pv: PlayerView?, baseName: String) {
    val tv = pv?.let { findTextureView(it) } ?: run {
        Toast.makeText(context, "Screenshot unavailable", Toast.LENGTH_SHORT).show()
        return
    }
    val bmp: Bitmap = tv.bitmap ?: run {
        Toast.makeText(context, "Frame not ready", Toast.LENGTH_SHORT).show()
        return
    }
    val name = "Play8_${baseName.substringBeforeLast('.').take(20)}_${System.currentTimeMillis()}.png"
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Play8")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return
            context.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
        }
        Toast.makeText(context, "Screenshot saved to Pictures/Play8", Toast.LENGTH_SHORT).show()
    }.onFailure {
        Toast.makeText(context, "Failed to save screenshot", Toast.LENGTH_SHORT).show()
    }
}

private fun findTextureView(view: View): TextureView? {
    if (view is TextureView) return view
    if (view is ViewGroup) {
        for (i in 0 until view.childCount) {
            findTextureView(view.getChildAt(i))?.let { return it }
        }
    }
    return null
}
