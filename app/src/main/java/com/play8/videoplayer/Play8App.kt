package com.play8.videoplayer

import android.app.Application
import com.play8.videoplayer.data.db.Play8Database
import com.play8.videoplayer.data.prefs.Play8Preferences
import com.play8.videoplayer.data.repository.VideoRepository

class Play8App : Application() {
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
}
