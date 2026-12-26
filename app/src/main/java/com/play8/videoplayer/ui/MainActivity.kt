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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import coil.compose.AsyncImage
import com.play8.videoplayer.data.model.AppRoute
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.ui.components.FloatingPillBottomNav
import com.play8.videoplayer.ui.components.MiniNowPlayingBar
import com.play8.videoplayer.ui.components.NavTab
import com.play8.videoplayer.ui.components.Play8Icons
import com.play8.videoplayer.ui.screens.AboutScreen
import com.play8.videoplayer.ui.screens.AudioConverterScreen
import com.play8.videoplayer.ui.screens.AudioPlayerScreen
import com.play8.videoplayer.ui.screens.CourseDetailScreen
import com.play8.videoplayer.ui.screens.CreateCourseDialog
import com.play8.videoplayer.ui.screens.EqualizerScreen
import com.play8.videoplayer.ui.screens.FolderDetailScreen
import com.play8.videoplayer.ui.screens.HistoryScreen
import com.play8.videoplayer.ui.screens.MeTabScreen
import com.play8.videoplayer.ui.screens.MusicTabScreen
import com.play8.videoplayer.ui.screens.PlayerScreen
import com.play8.videoplayer.ui.screens.PlaylistDetailScreen
import com.play8.videoplayer.ui.screens.ReminderDialog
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
    private var isInPipMode by mutableStateOf(false)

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
            val isPlaying by viewModel.isPlaying.collectAsState()
            val pendingDeleteUri by viewModel.pendingVaultDeleteUri.collectAsState()

            Play8Theme(palette) {
                var showSplash by remember { mutableStateOf(true) }
                var homeTab by remember { mutableIntStateOf(0) }
                var courseVideoTarget by remember { mutableStateOf<VideoItem?>(null) }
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

                // True Vault Move delete confirmation on Android 11+
                val deleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
                    viewModel.clearPendingVaultDeleteUri()
                }

                LaunchedEffect(pendingDeleteUri) {
                    val uri = pendingDeleteUri ?: return@LaunchedEffect
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        val pi = MediaStore.createDeleteRequest(contentResolver, listOf(uri))
                        deleteLauncher.launch(IntentSenderRequest.Builder(pi.intentSender).build())
                    } else {
                        viewModel.clearPendingVaultDeleteUri()
                    }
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
                    // Custom Gallery Background behind entire app!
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
                                            onPlayQueue = { list, idx -> viewModel.playQueue(list, idx); currentRoute = AppRoute.VideoPlayer },
                                            onOpenFolder = { f -> currentRoute = AppRoute.FolderDetail(f.path) },
                                            onOpenPlaylist = { p -> currentRoute = AppRoute.PlaylistDetail(p.id, p.name) },
                                            onOpenCourse = { c -> currentRoute = AppRoute.CourseDetail(c.id) },
                                            onCreateCourseFor = { v -> courseVideoTarget = v },
                                            onScheduleReminderFor = { v -> reminderTitleTarget = v.title }
                                        )
                                        1 -> MusicTabScreen(
                                            viewModel = viewModel,
                                            onPlayAudioQueue = { list, idx -> viewModel.playQueue(list, idx); currentRoute = AppRoute.AudioPlayer }
                                        )
                                        2 -> MeTabScreen(
                                            onOpenVault = { currentRoute = AppRoute.Vault },
                                            onOpenConverter = { currentRoute = AppRoute.AudioConverter },
                                            onOpenHistory = { currentRoute = AppRoute.History },
                                            onOpenThemeStudio = { currentRoute = AppRoute.ThemeStudio },
                                            onOpenStream = { currentRoute = AppRoute.StreamPage },
                                            onOpenEqualizer = { currentRoute = AppRoute.Equalizer },
                                            onOpenSettings = { currentRoute = AppRoute.Settings },
                                            onOpenAbout = { currentRoute = AppRoute.About }
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        currentVideo?.let { active ->
                                            MiniNowPlayingBar(
                                                title = active.title,
                                                isPlaying = isPlaying,
                                                onPlayPause = { viewModel.togglePlayPause() },
                                                onOpenAudio = { currentRoute = AppRoute.AudioPlayer }
                                            )
                                        }
                                        FloatingPillBottomNav(navTabs, homeTab) { homeTab = it }
                                    }
                                }
                            }

                            AppRoute.VideoPlayer -> PlayerScreen(
                                viewModel = viewModel, isInPipMode = isInPipMode,
                                onEnterPip = { enterPlay8Pip() },
                                onSwitchToAudio = { currentRoute = AppRoute.AudioPlayer },
                                onBack = { currentRoute = AppRoute.Home }
                            )

                            AppRoute.AudioPlayer -> AudioPlayerScreen(
                                viewModel = viewModel,
                                onSwitchToVideo = { currentRoute = AppRoute.VideoPlayer },
                                onBack = { currentRoute = AppRoute.Home }
                            )

                            AppRoute.Settings -> SettingsScreen(viewModel, { currentRoute = AppRoute.SubtitlesSettings }) { currentRoute = AppRoute.Home }
                            AppRoute.SubtitlesSettings -> SubtitleSettingsScreen(viewModel) { currentRoute = AppRoute.Settings }
                            AppRoute.ThemeStudio -> ThemeStudioScreen(viewModel) { currentRoute = AppRoute.Home }
                            AppRoute.Vault -> VaultScreen(viewModel, { v -> viewModel.playQueue(listOf(v), 0); currentRoute = AppRoute.VideoPlayer }) { currentRoute = AppRoute.Home }
                            AppRoute.History -> HistoryScreen(viewModel, { v -> viewModel.playQueue(listOf(v), 0); currentRoute = AppRoute.VideoPlayer }) { currentRoute = AppRoute.Home }
                            AppRoute.StreamPage -> StreamScreen(viewModel, { s -> viewModel.playQueue(listOf(s), 0); currentRoute = AppRoute.VideoPlayer }) { currentRoute = AppRoute.Home }
                            AppRoute.AudioConverter -> AudioConverterScreen(viewModel) { currentRoute = AppRoute.Home }
                            AppRoute.Equalizer -> EqualizerScreen(viewModel) { currentRoute = AppRoute.Home }
                            AppRoute.About -> AboutScreen { currentRoute = AppRoute.Home }

                            is AppRoute.FolderDetail -> {
                                val f = folders.firstOrNull { it.path == route.folderPath }
                                if (f != null) FolderDetailScreen(f, viewModel, { l, i -> viewModel.playQueue(l, i); currentRoute = AppRoute.VideoPlayer }, { courseVideoTarget = it }, { reminderTitleTarget = it.title }) { currentRoute = AppRoute.Home }
                                else currentRoute = AppRoute.Home
                            }

                            is AppRoute.PlaylistDetail -> PlaylistDetailScreen(route.playlistId, route.name, viewModel, { l, i -> viewModel.playQueue(l, i); currentRoute = AppRoute.VideoPlayer }) { currentRoute = AppRoute.Home }
                            is AppRoute.CourseDetail -> CourseDetailScreen(route.courseId, viewModel, { v, startMs -> viewModel.playQueue(listOf(v), 0, startAtMs = startMs); currentRoute = AppRoute.VideoPlayer }, { reminderTitleTarget = it }) { currentRoute = AppRoute.Home }
                        }
                    }
                }

                courseVideoTarget?.let { v ->
                    CreateCourseDialog(
                        video = v,
                        onDismiss = { courseVideoTarget = null },
                        onCreateFixed = { t, m -> viewModel.createFixedCourse(v, t, m) },
                        onCreateCustom = { t, list -> viewModel.createCustomCourse(v, t, list) }
                    )
                }

                reminderTitleTarget?.let { title ->
                    ReminderDialog(
                        defaultTitle = title,
                        onDismiss = { reminderTitleTarget = null },
                        onSave = { t, n, m, a -> viewModel.scheduleReminder(t, n, m, a) }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleViewIntent(intent)
    }

    private fun handleViewIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW && intent.data != null) {
            val uri = intent.data!!
            viewModel.playQueue(listOf(VideoItem(uri.hashCode().toLong(), uri.lastPathSegment ?: "Video", uri.toString(), "", "External", "", 0L, 0L, 0, 0, System.currentTimeMillis() / 1000L)), 0)
            currentRoute = AppRoute.VideoPlayer
        }
    }

    private fun enterPlay8Pip() {
        enterPictureInPictureMode(PictureInPictureParams.Builder().setAspectRatio(Rational(16, 9)).build())
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }
}
