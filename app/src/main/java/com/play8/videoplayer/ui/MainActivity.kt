package com.play8.videoplayer.ui

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Rational
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import coil.compose.AsyncImage
import com.play8.videoplayer.data.model.AppRoute
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.ui.components.FloatingPillBottomNav
import com.play8.videoplayer.ui.components.FloatingVideoPopup
import com.play8.videoplayer.ui.components.MiniNowPlayingBar
import com.play8.videoplayer.ui.components.NavTab
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.components.SmartReminderDialog
import com.play8.videoplayer.ui.screens.AboutScreen
import com.play8.videoplayer.ui.screens.AudioConverterScreen
import com.play8.videoplayer.ui.screens.AudioGroupDetailScreen
import com.play8.videoplayer.ui.screens.AudioPlayerScreen
import com.play8.videoplayer.ui.screens.AudioPlaylistDetailScreen
import com.play8.videoplayer.ui.screens.CourseDetailScreen
import com.play8.videoplayer.ui.screens.CourseEditorScreen
import com.play8.videoplayer.ui.screens.EqualizerScreen
import com.play8.videoplayer.ui.screens.FolderDetailScreen
import com.play8.videoplayer.ui.screens.HistoryScreen
import com.play8.videoplayer.ui.screens.MeTabScreen
import com.play8.videoplayer.ui.screens.MusicTabScreen
import com.play8.videoplayer.ui.screens.PlayerScreen
import com.play8.videoplayer.ui.screens.PlaylistDetailScreen
import com.play8.videoplayer.ui.screens.SettingsScreen
import com.play8.videoplayer.ui.screens.SplashScreen
import com.play8.videoplayer.ui.screens.StreamScreen
import com.play8.videoplayer.ui.screens.SubtitleSettingsScreen
import com.play8.videoplayer.ui.screens.ThemeStudioScreen
import com.play8.videoplayer.ui.screens.VaultScreen
import com.play8.videoplayer.ui.screens.VideoTabScreen
import com.play8.videoplayer.ui.theme.Play8Theme
import com.play8.videoplayer.ui.viewmodel.Play8ViewModel

class MainActivity : FragmentActivity() {
    private val viewModel: Play8ViewModel by viewModels()
    private var currentRoute by mutableStateOf<AppRoute>(AppRoute.Home)
    private var previousRoute by mutableStateOf<AppRoute>(AppRoute.Home)
    private var isInPipMode by mutableStateOf(false)

    private fun navigateTo(route: AppRoute) {
        if (currentRoute != AppRoute.VideoPlayer && currentRoute != AppRoute.AudioPlayer) {
            previousRoute = currentRoute
        }
        currentRoute = route
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleViewIntent(intent)

        setContent {
            val palette by viewModel.themePalette.collectAsState()
            val bgUri by viewModel.bgImageUri.collectAsState()
            val bgDim by viewModel.bgDimAlpha.collectAsState()
            val folders by viewModel.folders.collectAsState()
            val currentVideo by viewModel.currentVideo.collectAsState()
            val controller by viewModel.controllerFlow.collectAsState()
            val isPlaying by viewModel.isPlaying.collectAsState()
            val isPopupVisible by viewModel.isMiniVideoPopupVisible.collectAsState()
            val artworkMap by viewModel.audioArtworkMap.collectAsState()
            val pendingDeleteUri by viewModel.pendingVaultDeleteUri.collectAsState()
            val pendingBatchDelete by viewModel.pendingBatchDeleteUris.collectAsState()
            val statusBanner by viewModel.statusBanner.collectAsState()

            Play8Theme(palette) {
                var showSplash by remember { mutableStateOf(true) }
                var homeTab by remember { mutableIntStateOf(0) }
                var reminderTitleTarget by remember { mutableStateOf<String?>(null) }

                val videoPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    Manifest.permission.READ_MEDIA_VIDEO else Manifest.permission.READ_EXTERNAL_STORAGE

                var hasPermission by remember {
                    mutableStateOf(ContextCompat.checkSelfPermission(this, videoPerm) == PackageManager.PERMISSION_GRANTED)
                }

                val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
                    hasPermission = result[videoPerm] == true
                    if (hasPermission) viewModel.refreshMedia()
                }

                val vaultDeleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
                    viewModel.clearPendingVaultDeleteUri()
                }

                val batchDeleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
                    viewModel.clearPendingBatchDeleteUris()
                }

                LaunchedEffect(pendingDeleteUri) {
                    val uri = pendingDeleteUri ?: return@LaunchedEffect
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val pi = MediaStore.createDeleteRequest(contentResolver, listOf(uri))
                        vaultDeleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                    } else viewModel.clearPendingVaultDeleteUri()
                }

                LaunchedEffect(pendingBatchDelete) {
                    if (pendingBatchDelete.isEmpty()) return@LaunchedEffect
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val pi = MediaStore.createDeleteRequest(contentResolver, pendingBatchDelete)
                        batchDeleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                    } else viewModel.clearPendingBatchDeleteUris()
                }

                LaunchedEffect(hasPermission) { if (hasPermission) viewModel.refreshMedia() }

                val navTabs = remember {
                    listOf(
                        NavTab(0, "Video", Play8Icons.VideoTab),
                        NavTab(1, "Music", Play8Icons.MusicTab),
                        NavTab(2, "Me", Icons.Default.Person)
                    )
                }

                Box(modifier = Modifier.fillMaxSize().background(palette.bg60)) {
                    if (bgUri != null && currentRoute != AppRoute.VideoPlayer) {
                        AsyncImage(
                            model = bgUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(modifier = Modifier.fillMaxSize().background(palette.bg60.copy(alpha = bgDim)))
                    }

                    if (showSplash) {
                        SplashScreen { showSplash = false }
                    } else {
                        when (val route = currentRoute) {
                            AppRoute.Home -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    when (homeTab) {
                                        0 -> VideoTabScreen(
                                            viewModel = viewModel,
                                            hasStoragePermission = hasPermission,
                                            onRequestPermission = {
                                                val perms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                    arrayOf(Manifest.permission.READ_MEDIA_VIDEO, Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                                                }
                                                permLauncher.launch(perms)
                                            },
                                            onPlayQueue = { list, idx -> viewModel.playQueue(list, idx); navigateTo(AppRoute.VideoPlayer) },
                                            onOpenFolder = { f -> navigateTo(AppRoute.FolderDetail(f.path)) },
                                            onOpenPlaylist = { p -> navigateTo(AppRoute.PlaylistDetail(p.id, p.name)) },
                                            onOpenCourse = { c -> navigateTo(AppRoute.CourseDetail(c.id)) },
                                            onOpenCourseEditor = { v -> navigateTo(AppRoute.CourseEditor(v)) },
                                            onOpenConverter = { navigateTo(AppRoute.AudioConverter) },
                                            onScheduleReminderFor = { v -> reminderTitleTarget = v.title }
                                        )
                                        1 -> MusicTabScreen(
                                            viewModel = viewModel,
                                            onPlayAudioQueue = { list, idx -> viewModel.playQueue(list, idx); navigateTo(AppRoute.AudioPlayer) },
                                            onOpenAudioPlaylist = { pl -> navigateTo(AppRoute.AudioPlaylistDetail(pl.id, pl.name)) },
                                            onOpenAudioGroup = { kind, title, key ->
                                                navigateTo(AppRoute.AudioGroupDetail(kind, title, key))
                                            }
                                        )
                                        2 -> MeTabScreen(
                                            onOpenVault = { navigateTo(AppRoute.Vault) },
                                            onOpenConverter = { navigateTo(AppRoute.AudioConverter) },
                                            onOpenHistory = { navigateTo(AppRoute.History) },
                                            onOpenThemeStudio = { navigateTo(AppRoute.ThemeStudio) },
                                            onOpenStream = { navigateTo(AppRoute.StreamPage) },
                                            onOpenEqualizer = { navigateTo(AppRoute.Equalizer) },
                                            onOpenSettings = { navigateTo(AppRoute.Settings) },
                                            onOpenAbout = { navigateTo(AppRoute.About) }
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        val active = currentVideo
                                        if (active != null && (active.isAudio || !isPopupVisible)) {
                                            MiniNowPlayingBar(
                                                title = active.title,
                                                subtitle = if (active.isAudio) active.artistName.ifBlank { active.folderName } else "Playing video • Tap to open",
                                                artUri = artworkMap[active.uriString] ?: active.albumArtUri,
                                                isPlaying = isPlaying,
                                                onPlayPause = { viewModel.togglePlayPause() },
                                                onOpenAudio = {
                                                    if (active.isAudio) navigateTo(AppRoute.AudioPlayer)
                                                    else { viewModel.setMiniVideoPopupVisible(false); navigateTo(AppRoute.VideoPlayer) }
                                                },
                                                onClose = { viewModel.stopAndClearQueue() },
                                                onNext = { viewModel.playNext() },
                                                onPrev = { viewModel.playPrevious() }
                                            )
                                        }
                                        FloatingPillBottomNav(navTabs, homeTab) { homeTab = it }
                                    }
                                }
                            }

                            AppRoute.VideoPlayer -> PlayerScreen(
                                viewModel = viewModel, isInPipMode = isInPipMode,
                                onEnterPip = { enterPlay8Pip() },
                                onSwitchToAudio = { viewModel.setMiniVideoPopupVisible(false); currentRoute = AppRoute.AudioPlayer },
                                onMinimizeToPopup = {
                                    viewModel.setMiniVideoPopupVisible(true)
                                    currentRoute = previousRoute
                                }
                            )

                            AppRoute.AudioPlayer -> AudioPlayerScreen(
                                viewModel = viewModel,
                                onSwitchToVideo = { viewModel.setMiniVideoPopupVisible(false); currentRoute = AppRoute.VideoPlayer },
                                onOpenEqualizer = { navigateTo(AppRoute.Equalizer) },
                                onBack = { currentRoute = previousRoute }
                            )

                            AppRoute.Settings -> SettingsScreen(viewModel, { navigateTo(AppRoute.SubtitlesSettings) }) { currentRoute = AppRoute.Home }
                            AppRoute.SubtitlesSettings -> SubtitleSettingsScreen(viewModel) { currentRoute = AppRoute.Settings }
                            AppRoute.ThemeStudio -> ThemeStudioScreen(viewModel) { currentRoute = AppRoute.Home }
                            AppRoute.Vault -> VaultScreen(viewModel, { v -> viewModel.playQueue(listOf(v), 0); navigateTo(AppRoute.VideoPlayer) }) { currentRoute = AppRoute.Home }
                            AppRoute.History -> HistoryScreen(viewModel, { v -> viewModel.playQueue(listOf(v), 0); navigateTo(AppRoute.VideoPlayer) }) { currentRoute = AppRoute.Home }
                            AppRoute.StreamPage -> StreamScreen(viewModel, { s -> viewModel.playQueue(listOf(s), 0); navigateTo(AppRoute.VideoPlayer) }) { currentRoute = AppRoute.Home }
                            AppRoute.AudioConverter -> AudioConverterScreen(viewModel) { currentRoute = AppRoute.Home }
                            AppRoute.Equalizer -> EqualizerScreen(viewModel) { currentRoute = previousRoute }
                            AppRoute.About -> AboutScreen { currentRoute = AppRoute.Home }

                            is AppRoute.FolderDetail -> {
                                val f = folders.firstOrNull { it.path == route.folderPath }
                                if (f != null) FolderDetailScreen(f, viewModel, { l, i -> viewModel.playQueue(l, i); navigateTo(AppRoute.VideoPlayer) }, { navigateTo(AppRoute.CourseEditor(it)) }, { reminderTitleTarget = it.title }) { currentRoute = AppRoute.Home }
                                else currentRoute = AppRoute.Home
                            }

                            is AppRoute.PlaylistDetail -> PlaylistDetailScreen(route.playlistId, route.name, viewModel, { l, i -> viewModel.playQueue(l, i); navigateTo(AppRoute.VideoPlayer) }) { currentRoute = AppRoute.Home }
                            is AppRoute.AudioPlaylistDetail -> AudioPlaylistDetailScreen(route.playlistId, route.name, viewModel, { l, i -> viewModel.playQueue(l, i); navigateTo(AppRoute.AudioPlayer) }) {
                                homeTab = 1
                                currentRoute = AppRoute.Home
                            }
                            is AppRoute.AudioGroupDetail -> AudioGroupDetailScreen(route.kind, route.title, route.key, viewModel, { l, i -> viewModel.playQueue(l, i); navigateTo(AppRoute.AudioPlayer) }) {
                                homeTab = 1
                                currentRoute = AppRoute.Home
                            }
                            is AppRoute.CourseDetail -> CourseDetailScreen(route.courseId, viewModel, { v, lec ->
                                viewModel.playClippedLecture(v, lec)
                                navigateTo(AppRoute.VideoPlayer)
                            }) { currentRoute = AppRoute.Home }
                            is AppRoute.CourseEditor -> CourseEditorScreen(route.video, viewModel, onSaved = { currentRoute = AppRoute.Home }, onBack = { currentRoute = AppRoute.Home })
                        }

                        val active = currentVideo
                        if (!isInPipMode && isPopupVisible && active != null && !active.isAudio && currentRoute != AppRoute.VideoPlayer) {
                            FloatingVideoPopup(
                                controller = controller,
                                title = active.title,
                                isPlaying = isPlaying,
                                onPlayPause = { viewModel.togglePlayPause() },
                                onExpand = {
                                    viewModel.setMiniVideoPopupVisible(false)
                                    navigateTo(AppRoute.VideoPlayer)
                                },
                                onClose = { viewModel.stopAndClearQueue() },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 14.dp, bottom = 96.dp)
                            )
                        }
                    }

                    // Transient status banner
                    AnimatedVisibility(
                        visible = statusBanner != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 160.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surface30.copy(alpha = 0.96f))
                                .border(1.dp, palette.accent.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                .padding(horizontal = 16.dp, vertical = 9.dp)
                        ) {
                            Text(statusBanner.orEmpty(), color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    reminderTitleTarget?.let { title ->
                        SmartReminderDialog(
                            initialTitle = title,
                            onDismiss = { reminderTitleTarget = null },
                            onSchedule = { t, n, triggerMs, isAlarm, ringUri ->
                                viewModel.scheduleReminderAt(t, n, triggerMs, isAlarm, ringUri)
                                reminderTitleTarget = null
                            }
                        )
                    }
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val active = viewModel.currentVideo.value
        if (active != null && !active.isAudio && viewModel.isPlaying.value && !isInPipMode) {
            enterPlay8Pip()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleViewIntent(intent)
    }

    private fun handleViewIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            val v = VideoItem(uri.hashCode().toLong(), uri.lastPathSegment ?: "Video", uri.toString(), "", "External", "", 0L, 0L, 0, 0, System.currentTimeMillis() / 1000L)
            viewModel.playQueue(listOf(v), 0)
            currentRoute = AppRoute.VideoPlayer
        }
    }

    private fun enterPlay8Pip() {
        runCatching {
            val params = PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build()
            enterPictureInPictureMode(params)
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
        if (isInPictureInPictureMode && viewModel.currentVideo.value?.isAudio == false) {
            currentRoute = AppRoute.VideoPlayer
        }
    }
}
