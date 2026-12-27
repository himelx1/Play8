package com.play8.videoplayer.ui.screens

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.media.AudioManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.theme.LocalPlay8Palette
import com.play8.videoplayer.ui.theme.Play8Danger
import com.play8.videoplayer.ui.theme.Play8TextPrimary
import com.play8.videoplayer.ui.theme.Play8TextSecondary
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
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
    val favorites by viewModel.favorites.collectAsState()
    val abStart by viewModel.abStartMs.collectAsState()
    val abEnd by viewModel.abEndMs.collectAsState()
    val sleepMin by viewModel.sleepRemainingMin.collectAsState()
    val doubleTapSkipSec by viewModel.doubleTapSkipSec.collectAsState()
    val seekSens by viewModel.seekSens.collectAsState()
    val volSens by viewModel.volSens.collectAsState()
    val brightSens by viewModel.brightSens.collectAsState()

    val isFav = remember(favorites, currentVideo?.uriString) {
        currentVideo?.uriString?.let { u -> favorites.any { it.uriString == u } } ?: false
    }

    var showControls by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var showSpeedBar by remember { mutableStateOf(false) }
    var showQueueDrawer by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }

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
    var showRemainingTime by remember { mutableStateOf(true) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPosMs by remember { mutableLongStateOf(0L) }
    var scrubDeltaMs by remember { mutableLongStateOf(0L) }
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }

    // Mute state
    var isMuted by remember { mutableStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) }
    var preMuteStep by remember { mutableIntStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).coerceAtLeast((maxVolume * 0.5f).roundToInt())) }

    // Real system brightness initialization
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

    // Gesture overlay states
    var activeDragMode by remember { mutableIntStateOf(0) } // 0=none, 1=seek, 2=brightness, 3=volume
    var hudIcon by remember { mutableStateOf<ImageVector?>(null) }
    var hudText by remember { mutableStateOf<String?>(null) }
    var hudStamp by remember { mutableLongStateOf(0L) }

    // Double-tap ripple & accumulating counter
    var doubleTapSide by remember { mutableIntStateOf(0) }
    var doubleTapAccumSec by remember { mutableIntStateOf(0) }
    var doubleTapStamp by remember { mutableLongStateOf(0L) }

    // Long-press 2x speed release restore
    var speedBeforeHold by remember { mutableFloatStateOf(1.0f) }
    var isHolding2x by remember { mutableStateOf(false) }

    // Live-updated states for pointerInput closures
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

    fun applyBrightness(next: Float) {
        val clamped = next.coerceIn(0.05f, 1.0f)
        brightness = clamped
        activity?.window?.attributes = activity?.window?.attributes?.apply { screenBrightness = clamped }
    }

    fun toggleMute() {
        val cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (!isMuted && cur > 0) {
            preMuteStep = cur
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
            volumeFraction = 0f
            isMuted = true
            flashToast(Play8Icons.Volume, "Muted")
        } else {
            val restore = preMuteStep.coerceIn(1, maxVolume)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, restore, 0)
            volumeFraction = restore.toFloat() / maxVolume
            isMuted = false
            flashToast(Play8Icons.Volume, "Unmuted")
        }
    }

    fun toggleOrientation() {
        activity?.let { act ->
            val land = act.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            act.requestedOrientation = if (land) ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    BackHandler {
        when {
            showMoreSheet -> showMoreSheet = false
            showQueueDrawer -> showQueueDrawer = false
            else -> onMinimizeToPopup()
        }
    }

    val subtitlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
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
            if (isHolding2x) viewModel.setPlaybackSpeed(speedBeforeHold)
            activity?.let { act ->
                WindowCompat.getInsetsController(act.window, act.window.decorView).show(WindowInsetsCompat.Type.systemBars())
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val anyOverlayOpen = showSpeedBar || showQueueDrawer || showMoreSheet ||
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

    val displayPos = if (isScrubbing) scrubPosMs else positionMs
    val videoBookmarks = remember(allBookmarks, currentVideo?.uriString) {
        allBookmarks.filter { it.videoUri == currentVideo?.uriString }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Video Surface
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

        // Gesture Layer (always live via rememberUpdatedState)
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
                                when {
                                    showMoreSheet -> showMoreSheet = false
                                    showQueueDrawer -> showQueueDrawer = false
                                    else -> showControls = !showControls
                                }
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
                                        viewModel.seekTo((livePosMs - skipMs).coerceAtLeast(0L))
                                    }
                                    offset.x > w * 0.65f -> {
                                        val isRepeat = doubleTapSide == 1 && (now - doubleTapStamp) < 750L
                                        doubleTapAccumSec = if (isRepeat) doubleTapAccumSec + sec else sec
                                        doubleTapSide = 1
                                        doubleTapStamp = now
                                        viewModel.seekTo((livePosMs + skipMs).coerceAtMost(liveSafeDur))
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
                                    flashToast(Play8Icons.FastForward, "2.0× Speed")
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
                                    showMoreSheet ||
                                    showQueueDrawer ||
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
                                        val seekSpanMs = (dur * 0.25f).coerceIn(30_000f, 180_000f)
                                        val deltaMs = (totalDx / size.width.coerceAtLeast(1)) * seekSpanMs * liveSeekSens
                                        val target = (dragStartPos + deltaMs.toLong()).coerceIn(0L, dur)
                                        currentScrubTarget = target
                                        scrubPosMs = target
                                        scrubDeltaMs = target - dragStartPos
                                        isScrubbing = true
                                    }
                                    2 -> applyBrightness(startBright - (totalDy / size.height.coerceAtLeast(1)) * liveBrightSens)
                                    3 -> {
                                        val nextFrac = (startVolFrac - (totalDy / size.height.coerceAtLeast(1)) * liveVolSens).coerceIn(0f, 1f)
                                        volumeFraction = nextFrac
                                        val targetStep = (nextFrac * maxVolume).roundToInt().coerceIn(0, maxVolume)
                                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetStep, 0)
                                        isMuted = targetStep == 0
                                    }
                                }
                            },
                            onDragEnd = {
                                if (mode == 1 && isScrubbing) viewModel.seekTo(currentScrubTarget)
                                isScrubbing = false
                                activeDragMode = 0
                                mode = 0
                            },
                            onDragCancel = {
                                if (mode == 1 && isScrubbing) viewModel.seekTo(currentScrubTarget)
                                isScrubbing = false
                                activeDragMode = 0
                                mode = 0
                            }
                        )
                    }
            )
        }

        // Double-Tap Edge Arc Ripple + Accumulating Counter
        AnimatedVisibility(
            visible = !isInPipMode && doubleTapSide == -1,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart).fillMaxHeight().width(140.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topEnd = 120.dp, bottomEnd = 120.dp)).background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Play8Icons.FastRewind, null, tint = Color.White, modifier = Modifier.size(30.dp))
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
                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(topStart = 120.dp, bottomStart = 120.dp)).background(Color.White.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Play8Icons.FastForward, null, tint = Color.White, modifier = Modifier.size(30.dp))
                    Text("+${doubleTapAccumSec}s", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        // Left Vertical Brightness Bar
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 2,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp)
        ) {
            VerticalGestureBar(Play8Icons.Brightness, brightness, "${(brightness * 100).roundToInt()}%", palette.accent)
        }

        // Right Vertical Volume Bar
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 3,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp)
        ) {
            VerticalGestureBar(Play8Icons.Volume, volumeFraction, "${(volumeFraction * 100).roundToInt()}%", palette.accent)
        }

        // Center Seek Preview Card
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 1,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            val deltaSign = if (scrubDeltaMs >= 0L) "+" else "-"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(204.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.82f))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    "${formatDuration(scrubPosMs)} / ${formatDuration(safeDur)}",
                    color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(3.dp))
                Text("$deltaSign${formatDuration(abs(scrubDeltaMs))}", color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Box(modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f))) {
                    Box(modifier = Modifier.fillMaxWidth((scrubPosMs.toFloat() / safeDur).coerceIn(0f, 1f)).height(3.dp).clip(CircleShape).background(palette.accent))
                }
            }
        }

        // Subtle Top Toast Pill (Play/Pause, Mute, 2x Hold, Aspect Ratio)
        AnimatedVisibility(
            visible = !isInPipMode && activeDragMode == 0 && hudText != null,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter).windowInsetsPadding(WindowInsets.statusBars).padding(top = 56.dp)
        ) {
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.72f))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                hudIcon?.let { Icon(it, null, tint = Color.White, modifier = Modifier.size(16.dp)) }
                Text(hudText ?: "", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        // Locked Screen Single Unlock Button
        if (isLocked && showControls && !isInPipMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 20.dp)
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                    .clickable { isLocked = false },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Lock, "Unlock", tint = palette.accent, modifier = Modifier.size(22.dp))
            }
        }

        // PLAYit-Style Minimal Controls Overlay
        AnimatedVisibility(
            visible = !isInPipMode && !isLocked && showControls && !showMoreSheet,
            enter = fadeIn(), exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 1. Clean Top Bar — bare white icons, zero heavy circles
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.85f), Color.Black.copy(alpha = 0.3f), Color.Transparent)))
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onMinimizeToPopup() }) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Text(
                        currentVideo?.title ?: "Play8",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 6.dp)
                    )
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
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }
                    IconButton(onClick = { subtitlePicker.launch(arrayOf("*/*")) }, modifier = Modifier.size(40.dp)) {
                        Icon(Play8Icons.Subtitles, "Subtitles", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    IconButton(onClick = { onSwitchToAudio() }, modifier = Modifier.size(40.dp)) {
                        Icon(Play8Icons.Headphones, "Audio", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                    IconButton(onClick = { showQueueDrawer = !showQueueDrawer }, modifier = Modifier.size(40.dp)) {
                        Icon(Play8Icons.Queue, "Queue", tint = if (showQueueDrawer) palette.accent else Color.White, modifier = Modifier.size(22.dp))
                    }
                    Box {
                        IconButton(onClick = { showMoreSheet = true }, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Default.MoreVert, "More", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                        if (audioBoostPercent > 100 || abStart != null || sleepMin > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 8.dp, end = 8.dp)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                            )
                        }
                    }
                }

                // 2. Left Side Floating Quick Buttons: Mute + Lock (PLAYit style)
                Column(
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SideQuickButton(
                        icon = Play8Icons.Volume,
                        contentDescription = if (isMuted) "Unmute" else "Mute",
                        highlighted = isMuted,
                        accent = palette.accent,
                        onClick = { toggleMute() }
                    )
                    SideQuickButton(
                        icon = Icons.Default.Lock,
                        contentDescription = "Lock",
                        onClick = { isLocked = true }
                    )
                }

                // 3. Right Side Floating Quick Buttons: Screenshot + Rotate (PLAYit style)
                Column(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SideQuickButton(
                        icon = Play8Icons.Camera,
                        contentDescription = "Screenshot",
                        onClick = { saveScreenshot(context, playerViewRef, currentVideo?.title ?: "play8") }
                    )
                    SideQuickButton(
                        icon = Play8Icons.Rotate,
                        contentDescription = "Rotate",
                        onClick = { toggleOrientation() }
                    )
                }

                // 4. Clean Bottom Controls Area (Thin white timeline + 1 minimal row)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f), Color.Black.copy(alpha = 0.90f))))
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    // Optional inline Speed Bar (only visible when Speed tapped)
                    AnimatedVisibility(visible = showSpeedBar) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xE61A1A1A))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("${String.format("%.2f", playbackSpeed)}×", color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.width(46.dp))
                            Slider(
                                value = playbackSpeed,
                                onValueChange = { viewModel.setPlaybackSpeed(it) },
                                valueRange = 0.25f..3.0f,
                                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent, inactiveTrackColor = Color.White.copy(alpha = 0.25f)),
                                modifier = Modifier.weight(1f)
                            )
                            Text("Reset", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable { viewModel.setPlaybackSpeed(1.0f) }.padding(6.dp))
                        }
                    }

                    // Thin clean timeline row
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(formatDuration(displayPos), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Slider(
                            value = (displayPos.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { isScrubbing = true; scrubPosMs = (it * safeDur).toLong() },
                            onValueChangeFinished = { viewModel.seekTo(scrubPosMs); isScrubbing = false },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.30f)
                            ),
                            modifier = Modifier.weight(1f).height(if (isScrubbing) 34.dp else 28.dp).padding(horizontal = 8.dp)
                        )
                        val rightLabel = if (showRemainingTime) "-${formatDuration((safeDur - displayPos).coerceAtLeast(0L))}" else formatDuration(safeDur)
                        Text(
                            rightLabel,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.clickable { showRemainingTime = !showRemainingTime }.padding(vertical = 4.dp)
                        )
                    }

                    // Single Clean Bottom Action Row (PLAYit layout)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Outlined Play/Pause circle (clean PLAYit signature)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.9f), CircleShape)
                                    .clickable { viewModel.togglePlayPause() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (isPlaying) Play8Icons.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            IconButton(onClick = { viewModel.playPrevious() }, modifier = Modifier.size(40.dp)) {
                                Icon(Play8Icons.SkipPrev, "Previous", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                            IconButton(onClick = { viewModel.playNext() }, modifier = Modifier.size(40.dp)) {
                                Icon(Play8Icons.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(26.dp))
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                if (playbackSpeed != 1.0f) "${String.format("%.1f", playbackSpeed)}×" else "Speed",
                                color = if (showSpeedBar || playbackSpeed != 1.0f) palette.accent else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.clickable { showSpeedBar = !showSpeedBar }.padding(horizontal = 6.dp, vertical = 6.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.2.dp, if (aspectMode != AspectRatioMode.FIT) palette.accent else Color.White.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                                    .clickable {
                                        val vals = AspectRatioMode.entries
                                        val nextMode = vals[(vals.indexOf(aspectMode) + 1) % vals.size]
                                        aspectMode = nextMode
                                        playerPrefs.edit().putString("aspect_mode", nextMode.name).apply()
                                        flashToast(Play8Icons.AspectRatio, nextMode.label)
                                    }
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    when (aspectMode) {
                                        AspectRatioMode.FIT -> "FIT"
                                        AspectRatioMode.FILL -> "FILL"
                                        AspectRatioMode.STRETCH -> "WIDE"
                                        AspectRatioMode.RATIO_16_9 -> "16:9"
                                    },
                                    color = if (aspectMode != AspectRatioMode.FIT) palette.accent else Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            IconButton(onClick = { onEnterPip() }, modifier = Modifier.size(38.dp)) {
                                Icon(Play8Icons.PiP, "PiP", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    }
                }
            }
        }

        // PLAYit-Style Full-Width Bottom Sheet for ⋮ More Menu
        if (showMoreSheet && !isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {
                        showMoreSheet = false
                    }
            )
        }
        AnimatedVisibility(
            visible = showMoreSheet && !isInPipMode,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color(0xF51A1A1A))
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier.align(Alignment.CenterHorizontally).width(38.dp).height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.25f))
                )

                // Row 1: 4 circular icon buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SheetActionTile(Play8Icons.AudioBoost, "Boost ${audioBoostPercent}%", active = audioBoostPercent > 100, accent = palette.accent) {
                        showMoreSheet = false; boostDialog = true
                    }
                    SheetActionTile(Play8Icons.Subtitles, "Sub Sync", active = subtitleOffsetMs != 0L, accent = palette.accent) {
                        showMoreSheet = false; subSyncDialog = true
                    }
                    SheetActionTile(Play8Icons.Camera, "Screenshot", accent = palette.accent) {
                        showMoreSheet = false; saveScreenshot(context, playerViewRef, currentVideo?.title ?: "play8")
                    }
                    SheetActionTile(Icons.Default.Share, "Share", accent = palette.accent) {
                        showMoreSheet = false
                        currentVideo?.let { v ->
                            runCatching {
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/*"
                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(v.uriString))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share video"))
                            }
                        }
                    }
                }

                // Row 2: 4 circular icon buttons
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SheetActionTile(Play8Icons.Bookmark, "Bookmark (${videoBookmarks.size})", active = videoBookmarks.isNotEmpty(), accent = palette.accent) {
                        showMoreSheet = false; bookmarkDialog = true
                    }
                    SheetActionTile(if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, if (isFav) "Favorited" else "Favorite", active = isFav, accent = palette.accent) {
                        currentVideo?.let { viewModel.toggleFavorite(it, isFav) }
                    }
                    SheetActionTile(Play8Icons.Timer, if (sleepMin > 0) "Timer ${sleepMin}m" else "Sleep Timer", active = sleepMin > 0, accent = palette.accent) {
                        showMoreSheet = false; sleepDialog = true
                    }
                    SheetActionTile(Play8Icons.Repeat, if (abStart != null) (if (abEnd != null) "A–B On" else "Set B") else "A–B Repeat", active = abStart != null, accent = palette.accent) {
                        showMoreSheet = false; viewModel.toggleAbPoint()
                    }
                }

                // Loop Mode Segmented Pill Bar (exact PLAYit style)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Loop", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(
                            PlayMode.SHUFFLE to Play8Icons.Shuffle,
                            PlayMode.LOOP_ONE to Play8Icons.Repeat,
                            PlayMode.SERIAL to Play8Icons.Serial,
                            PlayMode.STOP_AFTER to Play8Icons.StopAfter
                        ).forEach { (mode, icon) ->
                            val selected = playMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(if (selected) palette.accent else Color.Transparent)
                                    .clickable {
                                        while (viewModel.playMode.value != mode) viewModel.cyclePlayMode()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, mode.name, tint = if (selected) palette.onAccent else Color.White.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                // Brightness Slider Bar inside sheet
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Brightness", color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Play8Icons.Brightness, null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                        Slider(
                            value = brightness,
                            onValueChange = { applyBrightness(it) },
                            valueRange = 0.05f..1.0f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = palette.accent, inactiveTrackColor = Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier.weight(1f)
                        )
                        Text("${(brightness * 100).roundToInt()}%", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.width(36.dp), textAlign = TextAlign.End)
                    }
                }
            }
        }

        // Queue Side Drawer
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
                    .background(palette.bg60.copy(alpha = 0.95f))
                    .border(1.dp, palette.borderSubtle)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Queue (${queue.size})", color = Play8TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = { showQueueDrawer = false }) { Icon(Icons.Default.Close, "Close", tint = Play8TextPrimary) }
                }
                Spacer(Modifier.height(8.dp))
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

    // Dialogs (unchanged functionality, clean dark theme)
    lectureDonePrompt?.let { lec ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissLectureCompletedPrompt(false) },
            containerColor = palette.surface30,
            title = { Text("Lecture Finished!", color = Play8TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Mark \"${lec.title}\" as completed?", color = Play8TextSecondary, fontSize = 13.sp) },
            confirmButton = {
                Button(onClick = { viewModel.dismissLectureCompletedPrompt(true) }, colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent)) {
                    Text("Mark Complete")
                }
            },
            dismissButton = { TextButton(onClick = { viewModel.dismissLectureCompletedPrompt(false) }) { Text("Not Yet", color = Play8TextSecondary) } }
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
            dismissButton = { TextButton(onClick = { viewModel.resolveResumeChoice(false, rememberChoice) }) { Text("Start Over", color = Play8TextSecondary) } }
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
                    Slider(value = audioBoostPercent.toFloat(), onValueChange = { viewModel.setAudioBoostPercent(it.toInt()) }, valueRange = 100f..200f, colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent))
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
                        OutlinedTextField(value = newLabel, onValueChange = { newLabel = it }, label = { Text("Pin at ${formatDuration(positionMs)}") }, singleLine = true, modifier = Modifier.weight(1f))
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
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(palette.bg60.copy(alpha = 0.7f)).clickable { viewModel.seekTo(bm.positionMs); bookmarkDialog = false }.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(formatDuration(bm.positionMs), color = palette.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(10.dp))
                                    Text(bm.label, color = Play8TextPrimary, fontSize = 12.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Icon(Icons.Default.Delete, "Delete", tint = Play8Danger, modifier = Modifier.size(18.dp).clickable { viewModel.deleteBookmark(bm) })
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
private fun SideQuickButton(
    icon: ImageVector,
    contentDescription: String,
    highlighted: Boolean = false,
    accent: Color = Color.White,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(Color.Black.copy(alpha = 0.45f))
            .border(1.dp, if (highlighted) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f), RoundedCornerShape(11.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = if (highlighted) accent else Color.White, modifier = Modifier.size(20.dp).alpha(if (highlighted) 1f else 0.92f))
    }
}

@Composable
private fun SheetActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp).clickable { onClick() },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (active) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f))
                .border(1.dp, if (active) accent else Color.White.copy(alpha = 0.22f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = if (active) accent else Color.White, modifier = Modifier.size(22.dp))
        }
        Text(label, color = Color.White.copy(alpha = 0.88f), fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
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
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
        Box(
            modifier = Modifier.width(5.dp).height(106.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(fraction.coerceIn(0f, 1f)).clip(CircleShape).background(accent))
        }
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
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
