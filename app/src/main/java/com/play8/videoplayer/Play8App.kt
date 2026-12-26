package com.play8.videoplayer

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.graphics.Bitmap
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.VideoFrameDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.play8.videoplayer.data.db.Play8Database
import com.play8.videoplayer.data.prefs.Play8Preferences
import com.play8.videoplayer.data.repository.MediaRepository

class Play8App : Application(), ImageLoaderFactory {
    lateinit var database: Play8Database
        private set
    lateinit var preferences: Play8Preferences
        private set
    lateinit var repository: MediaRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Play8Database.getInstance(this)
        preferences = Play8Preferences(this)
        repository = MediaRepository(this, database)
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_REMINDER,
                    "Watch Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Gentle reminders to watch videos or course lectures" }
            )
            nm.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ALARM,
                    "Course & Movie Alarms",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "High-priority alarm reminders for course deadlines"
                    enableVibration(true)
                }
            )
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .components {
                add(VideoFrameDecoder.Factory())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .bitmapConfig(Bitmap.Config.RGB_565)
            .memoryCache {
                MemoryCache.Builder(this).maxSizePercent(0.25).build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("play8_thumbs"))
                    .maxSizeBytes(96L * 1024 * 1024)
                    .build()
            }
            .diskCachePolicy(CachePolicy.ENABLED)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }

    companion object {
        const val CHANNEL_REMINDER = "play8_reminder"
        const val CHANNEL_ALARM = "play8_alarm"
    }
}
