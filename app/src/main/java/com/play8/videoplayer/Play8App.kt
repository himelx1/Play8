package com.play8.videoplayer

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.play8.videoplayer.data.db.Play8Database
import com.play8.videoplayer.data.prefs.Play8Preferences
import com.play8.videoplayer.data.repository.VideoRepository

class Play8App : Application(), ImageLoaderFactory {
    lateinit var database: Play8Database
        private set
    lateinit var preferences: Play8Preferences
        private set
    lateinit var repository: VideoRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Play8Database.getInstance(this)
        preferences = Play8Preferences(this)
        repository = VideoRepository(this, database)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(VideoFrameDecoder.Factory())
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.22)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("video_thumbs"))
                    .maxSizeBytes(64L * 1024 * 1024)
                    .build()
            }
            .crossfade(true)
            .respectCacheHeaders(false)
            .build()
    }
}
