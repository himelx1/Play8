package com.play8.videoplayer.data.db

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "playback_history")
data class PlaybackHistoryEntity(
    @PrimaryKey val uriString: String,
    val title: String,
    val positionMs: Long,
    val durationMs: Long,
    val lastPlayedAt: Long,
    val isNetworkStream: Boolean = false,
    val isWatched: Boolean = false
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val uriString: String,
    val title: String,
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L,
    val folderName: String = "Favorites",
    val addedAt: Long
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val coverUri: String? = null,
    val createdAt: Long
)

@Entity(tableName = "playlist_items", primaryKeys = ["playlistId", "uriString"])
data class PlaylistItemEntity(
    val playlistId: Long,
    val uriString: String,
    val title: String,
    val durationMs: Long = 0L,
    val orderIndex: Int = 0,
    val addedAt: Long
)

@Entity(tableName = "audio_playlists")
data class AudioPlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val isStoryCollection: Boolean = false,
    val coverUri: String? = null,
    val createdAt: Long
)

@Entity(tableName = "audio_playlist_items", primaryKeys = ["playlistId", "uriString"])
data class AudioPlaylistItemEntity(
    val playlistId: Long,
    val uriString: String,
    val title: String,
    val artist: String = "",
    val durationMs: Long = 0L,
    val orderIndex: Int = 0,
    val addedAt: Long
)

@Entity(tableName = "audio_artwork")
data class AudioArtworkEntity(
    @PrimaryKey val uriString: String,
    val artworkUri: String
)

@Entity(tableName = "vault_items")
data class VaultItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val privateFilePath: String,
    val originalPath: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val addedAt: Long
)

@Entity(tableName = "stream_history")
data class StreamHistoryEntity(
    @PrimaryKey val url: String,
    val label: String,
    val addedAt: Long
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val sourceUri: String,
    val sourceTitle: String,
    val totalDurationMs: Long,
    val deadlineAtMs: Long = 0L,
    val coverUri: String? = null,
    val createdAt: Long
)

@Entity(tableName = "course_lectures")
data class CourseLectureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: Long,
    val orderIndex: Int,
    val title: String,
    val startMs: Long,
    val endMs: Long,
    val note: String = "",
    val thumbnailUri: String? = null,
    val completed: Boolean = false
)

@Entity(tableName = "blacklisted_folders")
data class BlacklistedFolderEntity(
    @PrimaryKey val folderPath: String,
    val folderName: String
)

@Entity(tableName = "pinned_folders")
data class PinnedFolderEntity(
    @PrimaryKey val folderPath: String,
    val pinnedAt: Long
)

@Entity(tableName = "converted_audio")
data class ConvertedAudioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val createdAt: Long
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val note: String,
    val triggerAtMs: Long,
    val isAlarm: Boolean,
    val ringtoneUri: String? = null
)

@Entity(tableName = "video_bookmarks")
data class VideoBookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoUri: String,
    val label: String,
    val positionMs: Long,
    val createdAt: Long
)

@Entity(tableName = "track_speed_memory")
data class TrackSpeedEntity(
    @PrimaryKey val uriString: String,
    val speed: Float,
    val pitch: Float,
    val updatedAt: Long
)

@Dao
interface Play8Dao {
    // History
    @Query("SELECT * FROM playback_history ORDER BY lastPlayedAt DESC LIMIT 100")
    fun observeHistory(): Flow<List<PlaybackHistoryEntity>>

    @Query("SELECT * FROM playback_history WHERE uriString = :uri LIMIT 1")
    suspend fun getHistory(uri: String): PlaybackHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: PlaybackHistoryEntity)

    @Query("UPDATE playback_history SET isWatched = :watched WHERE uriString = :uri")
    suspend fun setWatched(uri: String, watched: Boolean)

    @Query("DELETE FROM playback_history")
    suspend fun clearHistory()

    // Favorites
    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE uriString = :uri")
    suspend fun removeFavorite(uri: String)

    // Video Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :newName WHERE id = :id")
    suspend fun renamePlaylist(id: Long, newName: String)

    @Query("UPDATE playlists SET coverUri = :coverUri WHERE id = :id")
    suspend fun updatePlaylistCover(id: Long, coverUri: String?)

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlist_items ORDER BY orderIndex ASC, addedAt ASC")
    fun observeAllPlaylistItems(): Flow<List<PlaylistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToPlaylist(item: PlaylistItemEntity)

    @Query("UPDATE playlist_items SET orderIndex = :index WHERE playlistId = :playlistId AND uriString = :uri")
    suspend fun updatePlaylistItemOrder(playlistId: Long, uri: String, index: Int)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND uriString = :uri")
    suspend fun removeFromPlaylist(playlistId: Long, uri: String)

    // Audio Playlists & Stories
    @Query("SELECT * FROM audio_playlists ORDER BY createdAt DESC")
    fun observeAudioPlaylists(): Flow<List<AudioPlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAudioPlaylist(playlist: AudioPlaylistEntity): Long

    @Query("UPDATE audio_playlists SET name = :newName WHERE id = :id")
    suspend fun renameAudioPlaylist(id: Long, newName: String)

    @Query("UPDATE audio_playlists SET coverUri = :coverUri WHERE id = :id")
    suspend fun updateAudioPlaylistCover(id: Long, coverUri: String?)

    @Delete
    suspend fun deleteAudioPlaylist(playlist: AudioPlaylistEntity)

    @Query("SELECT * FROM audio_playlist_items ORDER BY orderIndex ASC, addedAt ASC")
    fun observeAllAudioPlaylistItems(): Flow<List<AudioPlaylistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToAudioPlaylist(item: AudioPlaylistItemEntity)

    @Query("UPDATE audio_playlist_items SET orderIndex = :index WHERE playlistId = :playlistId AND uriString = :uri")
    suspend fun updateAudioPlaylistItemOrder(playlistId: Long, uri: String, index: Int)

    @Query("DELETE FROM audio_playlist_items WHERE playlistId = :playlistId AND uriString = :uri")
    suspend fun removeFromAudioPlaylist(playlistId: Long, uri: String)

    // Custom Audio Artwork / GIF
    @Query("SELECT * FROM audio_artwork")
    fun observeAudioArtwork(): Flow<List<AudioArtworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAudioArtwork(entity: AudioArtworkEntity)

    // Vault
    @Query("SELECT * FROM vault_items ORDER BY addedAt DESC")
    fun observeVaultItems(): Flow<List<VaultItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItem(item: VaultItemEntity): Long

    @Delete
    suspend fun deleteVaultItem(item: VaultItemEntity)

    // Stream History
    @Query("SELECT * FROM stream_history ORDER BY addedAt DESC LIMIT 20")
    fun observeStreamHistory(): Flow<List<StreamHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreamHistory(item: StreamHistoryEntity)

    @Query("DELETE FROM stream_history WHERE url = :url")
    suspend fun deleteStreamHistory(url: String)

    // Courses
    @Query("SELECT * FROM courses ORDER BY createdAt DESC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: CourseEntity): Long

    @Delete
    suspend fun deleteCourse(course: CourseEntity)

    @Query("UPDATE courses SET title = :title, deadlineAtMs = :deadline WHERE id = :courseId")
    suspend fun updateCourse(courseId: Long, title: String, deadline: Long)

    @Query("UPDATE courses SET coverUri = :coverUri WHERE id = :courseId")
    suspend fun updateCourseCover(courseId: Long, coverUri: String?)

    @Query("SELECT * FROM course_lectures WHERE courseId = :courseId ORDER BY orderIndex ASC")
    fun observeLectures(courseId: Long): Flow<List<CourseLectureEntity>>

    @Query("SELECT * FROM course_lectures ORDER BY orderIndex ASC")
    fun observeAllLectures(): Flow<List<CourseLectureEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLectures(lectures: List<CourseLectureEntity>)

    @Query("UPDATE course_lectures SET completed = :done WHERE id = :id")
    suspend fun setLectureCompleted(id: Long, done: Boolean)

    @Query("DELETE FROM course_lectures WHERE courseId = :courseId")
    suspend fun deleteLecturesForCourse(courseId: Long)

    // Folder Blacklist & Pinning
    @Query("SELECT * FROM blacklisted_folders")
    fun observeBlacklist(): Flow<List<BlacklistedFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun blacklistFolder(item: BlacklistedFolderEntity)

    @Query("DELETE FROM blacklisted_folders WHERE folderPath = :path")
    suspend fun unblacklistFolder(path: String)

    @Query("SELECT * FROM pinned_folders ORDER BY pinnedAt DESC")
    fun observePinnedFolders(): Flow<List<PinnedFolderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun pinFolder(item: PinnedFolderEntity)

    @Query("DELETE FROM pinned_folders WHERE folderPath = :path")
    suspend fun unpinFolder(path: String)

    // Converted Audio
    @Query("SELECT * FROM converted_audio ORDER BY createdAt DESC")
    fun observeConvertedAudio(): Flow<List<ConvertedAudioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConvertedAudio(item: ConvertedAudioEntity)

    @Delete
    suspend fun deleteConvertedAudio(item: ConvertedAudioEntity)

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY triggerAtMs ASC")
    fun observeReminders(): Flow<List<ReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(item: ReminderEntity): Long

    @Delete
    suspend fun deleteReminder(item: ReminderEntity)

    // Video Bookmarks / Chapters
    @Query("SELECT * FROM video_bookmarks ORDER BY positionMs ASC")
    fun observeAllBookmarks(): Flow<List<VideoBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(item: VideoBookmarkEntity): Long

    @Query("UPDATE video_bookmarks SET label = :label WHERE id = :id")
    suspend fun renameBookmark(id: Long, label: String)

    @Delete
    suspend fun deleteBookmark(item: VideoBookmarkEntity)

    // Track Speed & Pitch Memory
    @Query("SELECT * FROM track_speed_memory WHERE uriString = :uri LIMIT 1")
    suspend fun getTrackSpeed(uri: String): TrackSpeedEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrackSpeed(item: TrackSpeedEntity)
}

@Database(
    entities = [
        PlaybackHistoryEntity::class,
        FavoriteEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        AudioPlaylistEntity::class,
        AudioPlaylistItemEntity::class,
        AudioArtworkEntity::class,
        VaultItemEntity::class,
        StreamHistoryEntity::class,
        CourseEntity::class,
        CourseLectureEntity::class,
        BlacklistedFolderEntity::class,
        PinnedFolderEntity::class,
        ConvertedAudioEntity::class,
        ReminderEntity::class,
        VideoBookmarkEntity::class,
        TrackSpeedEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class Play8Database : RoomDatabase() {
    abstract fun dao(): Play8Dao

    companion object {
        @Volatile
        private var INSTANCE: Play8Database? = null

        fun getInstance(context: Context): Play8Database {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    Play8Database::class.java,
                    "play8.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
