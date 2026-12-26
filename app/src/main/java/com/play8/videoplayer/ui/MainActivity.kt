package com.play8.videoplayer.ui

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.play8.videoplayer.data.model.AppRoute
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.ui.screens.AudioPlayerScreen
import com.play8.videoplayer.ui.screens.FolderDetailScreen
import com.play8.videoplayer.ui.screens.HomeScreen
import com.play8.videoplayer.ui.screens.PlayerScreen
import com.play8.videoplayer.ui.screens.PlaylistDetailScreen
import com.play8.videoplayer.ui.screens.SettingsScreen
import com.play8.videoplayer.ui.screens.SplashScreen
import com.play8.videoplayer.ui.screens.StreamScreen
import com.play8.videoplayer.ui.screens.SubtitleSettingsScreen
import com.play8.videoplayer.ui.theme.Play8Theme
import com.play8.videoplayer.ui.viewmodel.MainViewModel

class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var currentRoute by mutableStateOf<AppRoute>(AppRoute.Home)
    private var isInPipMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleViewIntent(intent)

        setContent {
            Play8Theme {
                var showSplash by remember { mutableStateOf(true) }
                val folders by viewModel.folders.collectAsState()

                val storagePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.READ_MEDIA_VIDEO
                } else {
                    Manifest.permission.READ_EXTERNAL_STORAGE
                }

                var hasPermission by mutableStateOf(
                    ContextCompat.checkSelfPermission(this, storagePermission) == PackageManager.PERMISSION_GRANTED
                )

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasPermission = granted
                    if (granted) viewModel.refreshVideos()
                }

                LaunchedEffect(hasPermission) {
                    if (hasPermission) viewModel.refreshVideos()
                }

                if (showSplash) {
                    SplashScreen(onFinished = { showSplash = false })
                } else {
                    when (val route = currentRoute) {
                        AppRoute.Home -> HomeScreen(
                            viewModel = viewModel,
                            hasStoragePermission = hasPermission,
                            onRequestPermission = { permissionLauncher.launch(storagePermission) },
                            onPlayQueue = { items, idx, shuffle ->
                                viewModel.playQueue(items, idx, shuffle, audioOnly = false)
                                currentRoute = AppRoute.VideoPlayer
                            },
                            onOpenAudio = { currentRoute = AppRoute.AudioPlayer },
                            onOpenFolder = { folder -> currentRoute = AppRoute.FolderDetail(folder.path) },
                            onOpenPlaylist = { pl -> currentRoute = AppRoute.PlaylistDetail(pl.id, pl.name) },
                            onOpenStreamPage = { currentRoute = AppRoute.StreamPage },
                            onOpenSettings = { currentRoute = AppRoute.Settings }
                        )

                        AppRoute.VideoPlayer -> PlayerScreen(
                            viewModel = viewModel,
                            isInPipMode = isInPipMode,
                            onEnterPip = { enterPlay8Pip() },
                            onSwitchToAudio = {
                                viewModel.setAudioOnlyMode(true)
                                currentRoute = AppRoute.AudioPlayer
                            },
                            onOpenSubtitleSettings = { currentRoute = AppRoute.SubtitlesSettings },
                            onBack = { currentRoute = AppRoute.Home }
                        )

                        AppRoute.AudioPlayer -> AudioPlayerScreen(
                            viewModel = viewModel,
                            onSwitchToVideo = {
                                viewModel.setAudioOnlyMode(false)
                                currentRoute = AppRoute.VideoPlayer
                            },
                            onBack = { currentRoute = AppRoute.Home }
                        )

                        AppRoute.Settings -> SettingsScreen(
                            viewModel = viewModel,
                            onOpenSubtitles = { currentRoute = AppRoute.SubtitlesSettings },
                            onBack = { currentRoute = AppRoute.Home }
                        )

                        AppRoute.SubtitlesSettings -> SubtitleSettingsScreen(
                            viewModel = viewModel,
                            onBack = { currentRoute = AppRoute.Settings }
                        )

                        AppRoute.StreamPage -> StreamScreen(
                            viewModel = viewModel,
                            onPlayStream = { stream ->
                                viewModel.playQueue(listOf(stream), 0, false, audioOnly = false)
                                currentRoute = AppRoute.VideoPlayer
                            },
                            onBack = { currentRoute = AppRoute.Home }
                        )

                        is AppRoute.FolderDetail -> {
                            val folder = folders.firstOrNull { it.path == route.folderPath }
                            if (folder != null) {
                                FolderDetailScreen(
                                    folder = folder,
                                    viewModel = viewModel,
                                    onPlayQueue = { items, idx, shuffle ->
                                        viewModel.playQueue(items, idx, shuffle, audioOnly = false)
                                        currentRoute = AppRoute.VideoPlayer
                                    },
                                    onBack = { currentRoute = AppRoute.Home }
                                )
                            } else {
                                currentRoute = AppRoute.Home
                            }
                        }

                        is AppRoute.PlaylistDetail -> PlaylistDetailScreen(
                            playlistId = route.playlistId,
                            playlistName = route.name,
                            viewModel = viewModel,
                            onPlayQueue = { items, idx, shuffle ->
                                viewModel.playQueue(items, idx, shuffle, audioOnly = false)
                                currentRoute = AppRoute.VideoPlayer
                            },
                            onBack = { currentRoute = AppRoute.Home }
                        )
                    }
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
            val item = VideoItem(
                id = uri.hashCode().toLong(),
                title = uri.lastPathSegment ?: "External Video",
                uriString = uri.toString(),
                path = "",
                folderName = "External",
                folderPath = "",
                durationMs = 0L,
                sizeBytes = 0L,
                width = 0,
                height = 0,
                dateAddedSec = System.currentTimeMillis() / 1000L
            )
            viewModel.playQueue(listOf(item), 0, false, audioOnly = false)
            currentRoute = AppRoute.VideoPlayer
        }
    }

    private fun enterPlay8Pip() {
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(Rational(16, 9))
            .build()
        enterPictureInPictureMode(params)
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }
}
