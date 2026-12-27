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
import android.provider.Settings
import java.util.Locale
import java.util.Date
import java.text.SimpleDateFormat
import android.os.BatteryManager
import android.content.res.Configuration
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.roundToInt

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
    val density = LocalDensity.current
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
    val playerPrefs = remember { context.getSharedPreferences("play8_player_ui", Context.MODE_PRIVATE) }
    var aspectMode by remember {
        mutableStateOf(
            runCatching {
                AspectRatioMode.valueOf(playerPrefs.getString("aspect_mode", AspectRatioMode.FIT.name) ?: AspectRatioMode.FIT.name)
            }.getOrDefault(AspectRatioMode.FIT)
        )
    }
    var sleepDialog by remember { mutableStateOf(false) }
    var boostDialog by remember { mutableStateOf(false) }
    var subSyncDialog by remember { mutableStateOf(false) }
    var bookmarkDialog by remember { mutableStateOf(false) }
    var showRemainingTime by remember { mutableStateOf(false) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosMs by remember { mutableLongStateOf(0L) }
    var scrubDeltaMs by remember { mutableLongStateOf(0L) }
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }

    // Real system brightness initialization so first left swipe never jumps
    val initialBrightness = remember {
        runCatching {
            val winB = activity?.window?.attributes?.screenBrightness ?: -1f
            if (winB in 0.05f..1.0f) winB
            else (Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f).coerceIn(0.05f, 1.0f)
        }.getOrDefault(0.5f)
    }
    var brightness by remember { mutableFloatStateOf(initialBrightness) }
    var volumeFraction by remember {
        mutableFloatStateOf((audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume).coerceIn(0f, 1f))
    }

    // Dedicated gesture overlay states
    var activeDragMode by remember { mutableIntStateOf(0) } // 0=none, 1=seek, 2=brightness, 3=volume
    var hudIcon by remember { mutableStateOf<ImageVector?>(null) }
    var hudText by remember { mutableStateOf<String?>(null) }
    var hudStamp by remember { mutableLongStateOf(0L) }

    // Double-tap ripple & accumulating skip counter
    var doubleTapSide by remember { mutableIntStateOf(0) } // -1=left, 1=right, 0=none
    var doubleTapAccumSec by remember { mutableIntStateOf(0) }
    var doubleTapStamp by remember { mutableLongStateOf(0L) }

    // Long-press 2x speed temp restore state
    var speedBeforeHold by remember { mutableFloatStateOf(1.0f) }
    var isHolding2x by remember { mutableStateOf(false) }

    // Live-updated states for pointerInput closures (fixes stale positionMs/brightness/isPlaying!)
    val safeDur = durationMs.coerceAtLeast(1L)
    val livePosMs by rememberUpdatedState(positionMs)
    val liveSafeDur by rememberUpdatedState(safeDur)
    val liveIsPlaying by rememberUpdatedState(isPlaying)
    val liveBrightness by rememberUpdatedState(brightness)
    val liveSpeed by rememberUpdatedState(playbackSpeed)
    val liveSkipSec by rememberUpdatedState(doubleTapSkipSec)
    val liveSeekSens by rememberUpdatedState(seekSens)
    val liveVolSens by rememberUpdatedState(volSens)
    val liveBrightSens by rememberUpdatedState(brightSens)
    val liveLocked by rememberUpdatedState(isLocked)

    val edgeDeadZonePx = with(density) { 26.dp.toPx() }

    fun flashToast(icon: ImageVector, text: String) {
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
            if (isHolding2x) {
                viewModel.setPlaybackSpeed(speedBeforeHold)
            }
            activity?.let { act ->
                WindowCompat.getInsetsController(act.window, act.window.decorView).show(WindowInsetsCompat.Type.systemBars())
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val anyOverlayOpen = showSpeedBar || showQueueDrawer || showMoreMenu ||
        sleepDialog || boostDialog || subSyncDialog || bookmarkDialog || isScrubbing || activeDragMode != 0

    LaunchedEffect(showControls, isPlaying, anyOverlayOpen) {
        if (showControls && isPlaying && !anyOverlayOpen) {
            delay(3800L)
            showControls = false
        }
    }

    LaunchedEffect(hudStamp, isHolding2x) {
        if (hudText != null && !isHolding2x) {
            delay(900L)
            hudText = null
            hudIcon = null
        }
    }

    LaunchedEffect(doubleTapStamp) {
        if (doubleTapSide != 0) {
            delay(750L)
            doubleTapSide = 0
            doubleTapAccumSec = 0
        }
    }

    val modeIcon = when (playMode) {
        PlayMode.SERIAL -> Play8Icons.Serial
        PlayMode.SHUFFLE -> Play8Icons.Shuffle
        PlayMode.LOOP_ONE -> Play8Icons.Repeat
        PlayMode.STOP_AFTER -> Play8Icons.StopAfter
    }

    val displayPos = if (isScrubbing) scrubPosMs else positionMs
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

        // Gesture layer (uses rememberUpdatedState so closures NEVER read stale values!)
        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                tryAwaitRelease()
                                if (isHolding2x) {
                                    isHolding2x = false
                                    viewModel.setPlaybackSpeed(speedBeforeHold)
                                    hudText = null
                                    hudIcon = null
                                }
                            },
                            onTap = {
                                if (showQueueDrawer) showQueueDrawer = false
                                else showControls = !showControls
                            },
                            onDoubleTap = { offset ->
                                if (liveLocked) return@detectTapGestures
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val sec = liveSkipSec
                                val skipMs = sec * 1000L
                                val now = System.currentTimeMillis()
                                when {
                                    offset.x < w * 0.35f -> {
                                        val isRepeat = doubleTapSide == -1 && (now - doubleTapStamp) < 750L
                                        doubleTapAccumSec = if (isRepeat) doubleTapAccumSec + sec else sec
                                        doubleTapSide = -1
                                        doubleTapStamp = now
                                        val target = (livePosMs - skipMs).coerceAtLeast(0L)
                                        viewModel.seekTo(target)
                                    }
                                    offset.x > w * 0.65f -> {
                                        val isRepeat = doubleTapSide == 1 && (now - doubleTapStamp) < 750L
                                        doubleTapAccumSec = if (isRepeat) doubleTapAccumSec + sec else sec
                                        doubleTapSide = 1
                                        doubleTapStamp = now
                                        val target = (livePosMs + skipMs).coerceAtMost(liveSafeDur)
                                        viewModel.seekTo(target)
                                    }
                                    else -> {
                                        val wasPlaying = liveIsPlaying
                                        viewModel.togglePlayPause()
                                        flashToast(
                                            if (wasPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                                            if (wasPlaying) "Paused" else "Playing"
                                        )
                                    }
                                }
                            },
                            onLongPress = {
                                if (liveLocked) return@detectTapGestures
                                if (!isHolding2x) {
                                    speedBeforeHold = liveSpeed
                                    isHolding2x = true
                                    viewModel.setPlaybackSpeed(2.0f)
                                    flashToast(Play8Icons.FastForward, "2.0× Speed (hold)")
                                }
                            }
                        )
                    }
                    .pointerInput(edgeDeadZonePx) {
                        var mode = 0
                        var ignoredEdge = false
                        var dragStartPos = 0L
                        var startX = 0f
                        var totalDx = 0f
                        var totalDy = 0f
                        var startVolFrac = 0f
                        var startBright = 0.5f
                        var currentScrubTarget = 0L
                        detectDragGestures(
                            onDragStart = { start ->
                                val w = size.width.toFloat()
                                val h = size.height.toFloat()
                                ignoredEdge = liveLocked ||
                                    start.x < edgeDeadZonePx ||
                                    start.x > (w - edgeDeadZonePx) ||
                                    start.y < edgeDeadZonePx ||
                                    start.y > (h - edgeDeadZonePx)
                                mode = 0
                                startX = start.x
                                totalDx = 0f
                                totalDy = 0f
                                dragStartPos = livePosMs
                                currentScrubTarget = livePosMs
                                startVolFrac = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVolume
                                startBright = liveBrightness
                            },
                            onDrag = { change, drag ->
                                if (ignoredEdge) return@detectDragGestures
                                change.consume()
                                totalDx += drag.x
                                totalDy += drag.y
                                val slop = 16f
                                if (mode == 0 && (abs(totalDx) > slop || abs(totalDy) > slop)) {
                                    mode = if (abs(totalDx) > abs(totalDy)) 1
                                    else if (startX < size.width / 2f) 2 else 3
                                    activeDragMode = mode
                                }
                                when (mode) {
                                    1 -> {
                                        val dur = liveSafeDur
                                        // Adaptive seek span: 25% of duration, clamped 30s..180s
                                        val seekSpanMs = (dur * 0.25f).coerceIn(30_000f, 180_000f)
                                        val deltaMs = (totalDx / size.width.coerceAtLeast(1)) * seekSpanMs * liveSeekSens
                                        val target = (dragStartPos + deltaMs.toLong()).coerceIn(0L, dur)
                                        currentScrubTarget = target
                                        scrubPosMs = target
                                        scrubDeltaMs = target - dragStartPos
                                        isScrubbing = true
                                    }
                                    2 -> {
                                        val next = (startBright - (totalDy / size.height.coerceAtLeast(1)) * liveBrightSens).coerceIn(0.05f, 1.0f)
                                        brightness = next
                                        activity?.window?.attributes = activity?.window?.attributes?.apply { screenBrightness = next }
                                    }
                                    3 -> {
                                        val nextFrac = (startVolFrac - (totalDy / size.height.coerceAtLeast(1)) * liveVolSens).coerceIn(0f, 1f)
                                        volumeFraction = nextFrac
                                        val targetStep = (nextFrac * maxVolume).roundToInt().coerceIn(0, maxVolume)
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
                                    }
                                }
                            },
                            onDragEnd = {
                                if (mode == 1 && isScrubbing) {
                                    viewModel.seekTo(currentScrubTarget)
                                }
                                isScrubbing = false
                                activeDragMode = 0
                                mode = 0
                            },
                            onDragCancel = {
                                if (mode == 1 && isScrubbing) {
                                    viewModel.seekTo(currentScrubTarget)
                                }
                                isScrubbing = false
                                activeDragMode = 0
                                mode = 0
                            }
                        )
                    }
            )
        }

        // Double-Tap Edge Arc Ripple + Accumulating Skip Counter (Left / Right)
        AnimatedVisibility(
            visible = !isInPipMode && doubleTapSide == -1,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart).fillMaxHeight().width(140.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topEnd = 120.dp, bottomEnd = 120.dp))
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Play8Icons.FastRewind, contentDescription = null, tint = palette.accent, modifier = Modifier.size(30.dp))
                    Text("-${doubleTapAccumSec}s", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
        AnimatedVisibility(
            visible = !isInPipMode && doubleTapSide == 1,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(140.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(topStart = 120.dp, bottomStart = 120.dp))
                    .background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Play8Icons.FastForward, contentDescription = null, tint = palette.accent, modifier = Modifier.size(30.dp))
                    Text("+${doubleTapAccumSec}s", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Left-side Vertical Brightness Slider Bar
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 2,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)
        ) {
            VerticalGestureBar(
                icon = Play8Icons.Brightness,
                fraction = brightness,
                label = "${(brightness * 100).roundToInt()}%",
                accent = palette.accent
            )
        }

        // Right-side Vertical Volume Slider Bar
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 3,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp)
        ) {
            VerticalGestureBar(
                icon = Play8Icons.Volume,
                fraction = volumeFraction,
                label = "${(volumeFraction * 100).roundToInt()}%",
                accent = palette.accent
            )
        }

        // Center Seek Preview Card (during horizontal swipe-seek)
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 1,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val deltaSign = if (scrubDeltaMs >= 0L) "+" else "-"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.84f))
                    .border(1.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        if (scrubDeltaMs >= 0L) Play8Icons.FastForward else Play8Icons.FastRewind,
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "${formatDuration(scrubPosMs)} / ${formatDuration(safeDur)}",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "$deltaSign${formatDuration(abs(scrubDeltaMs))}",
                    color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((scrubPosMs.toFloat() / safeDur).coerceIn(0f, 1f))
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(palette.accent)
                    )
                }
            }
        }

        // Compact Status Toast Pill (Play/Pause, 2x Hold, Aspect Ratio ONLY)
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 0 && hudText != null,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars).padding(top = 60.dp)
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black.copy(alpha = 0.78f))
                    .border(1.dp, palette.accent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                hudIcon?.let { Icon(it, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp)) }
                Text(hudText ?: "", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        // Easy-to-hit Lock Screen Unlock Button
        if (isLocked && showControls && !isInPipMode) {
            GlassCircleButton(
                icon = Icons.Default.Lock,
                contentDescription = "Unlock",
                active = true,
                size = 54.dp,
                iconSize = 24.dp,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)
            ) { isLocked = false }
        }

        // Clean Top & Bottom Controls Overlay with Gradient Scrims
        AnimatedVisibility(
            visible = !isInPipMode && !isLocked && showControls,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.88f), Color.Black.copy(alpha = 0.35f), Color.Transparent)))
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GlassCircleButton(icon = Icons.Default.ArrowBack, contentDescription = "Minimize", size = 38.dp) {
                        onMinimizeToPopup()
                    }
                    Text(
                        currentVideo?.title ?: "Play8",
                        color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    // Landscape clock & battery readout (subtle & crisp)
                    val isLandscape = androidx.compose.ui.platform.LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
                    if (isLandscape) {
                        val clockText = remember(positionMs / 30_000L) {
                            SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date())
                        }
                        val batteryPct = remember(positionMs / 30_000L) {
                            runCatching {
                                val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
                                bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
                            }.getOrDefault(-1)
                        }
                        Text(
                            if (batteryPct in 0..100) "$clockText • $batteryPct%" else clockText,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(end = 2.dp)
                        )
                    }
                    // Live active feature badges
                    if (playbackSpeed != 1.0f) {
                        StatusChip("${String.format("%.1f", playbackSpeed)}×", palette.accent) { showSpeedBar = !showSpeedBar }
                    }
                    if (audioBoostPercent > 100) {
                        StatusChip("${audioBoostPercent}%", palette.accent) { boostDialog = true }
                    }
                    if (abStart != null) {
                        StatusChip(if (abEnd != null) "A–B" else "A…", palette.accent) { viewModel.toggleAbPoint() }
                    }
                    if (sleepMin > 0) {
                        StatusChip("${sleepMin}m", palette.accent) { sleepDialog = true }
                    }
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

                // Bottom Bar — Gradient scrim + thicker scrubber + 1 clean control row
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.92f))))
                        .windowInsetsPadding(WindowInsets.navigationBars)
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
                        Text(formatDuration(displayPos), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = (displayPos.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { isScrubbing = true; scrubPosMs = (it * safeDur).toLong() },
                            onValueChangeFinished = { viewModel.seekTo(scrubPosMs); isScrubbing = false },
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier.weight(1f).height(if (isScrubbing) 36.dp else 30.dp).padding(horizontal = 8.dp)
                        )
                        // Tap to toggle total duration vs remaining time
                        val rightLabel = if (showRemainingTime) {
                            "-${formatDuration((safeDur - displayPos).coerceAtLeast(0L))}"
                        } else {
                            formatDuration(safeDur)
                        }
                        Text(
                            rightLabel,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { showRemainingTime = !showRemainingTime }.padding(horizontal = 2.dp, vertical = 4.dp)
                        )
                    }

                    // SINGLE Clean Control Row
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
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
                                val nextMode = vals[(vals.indexOf(aspectMode) + 1) % vals.size]
                                aspectMode = nextMode
                                playerPrefs.edit().putString("aspect_mode", nextMode.name).apply()
                                flashToast(Play8Icons.AspectRatio, aspectMode.label)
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

@Composable
private fun VerticalGestureBar(
    icon: ImageVector,
    fraction: Float,
    label: String,
    accent: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black.copy(alpha = 0.78f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(110.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(fraction.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(accent)
            )
        }
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun StatusChip(label: String, accent: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(accent.copy(alpha = 0.22f))
            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(label, color = accent, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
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
