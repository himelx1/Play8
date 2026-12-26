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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.play8.videoplayer.data.model.VideoItem
import com.play8.videoplayer.ui.screens.HomeScreen
import com.play8.videoplayer.ui.screens.PlayerScreen
import com.play8.videoplayer.ui.theme.Play8Theme
import com.play8.videoplayer.ui.viewmodel.MainViewModel

class MainActivity : FragmentActivity() {
    private val viewModel: MainViewModel by viewModels()
    private var activeVideo by mutableStateOf<VideoItem?>(null)
    private var isInPipMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleViewIntent(intent)

        setContent {
            Play8Theme {
                val storagePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Manifest.permission.READ_MEDIA_VIDEO
                } else {
                    Manifest.permission.READ_EXTERNAL_STORAGE
                }

                var hasPermission by mutableStateOf(
                    ContextCompat.checkSelfPermission(this, storagePermission) == PackageManager.PERMISSION_GRANTED
                )

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasPermission = granted
                    if (granted) viewModel.refreshVideos()
                }

                LaunchedEffect(hasPermission) {
                    if (hasPermission) viewModel.refreshVideos()
                }

                val currentVideo = activeVideo
                if (currentVideo != null) {
                    PlayerScreen(
                        video = currentVideo,
                        viewModel = viewModel,
                        isInPipMode = isInPipMode,
                        onEnterPip = { enterPlay8Pip() },
                        onBack = { activeVideo = null }
                    )
                } else {
                    HomeScreen(
                        viewModel = viewModel,
                        hasStoragePermission = hasPermission,
                        onRequestPermission = { permissionLauncher.launch(storagePermission) },
                        onPlayVideo = { activeVideo = it }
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
            val title = uri.lastPathSegment ?: "External Video"
            activeVideo = VideoItem(
                id = uri.hashCode().toLong(),
                title = title,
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
