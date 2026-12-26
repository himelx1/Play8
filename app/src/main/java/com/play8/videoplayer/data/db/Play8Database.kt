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
    val isNetworkStream: Boolean = false
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val uriString: String,
    val title: String,
    val addedAt: Long
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long
)

@Entity(tableName = "playlist_items", primaryKeys = ["playlistId", "uriString"])
data class PlaylistItemEntity(
    val playlistId: Long,
    val uriString: String,
    val title: String,
    val addedAt: Long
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

@Dao
interface Play8Dao {
    @Query("SELECT * FROM playback_history ORDER BY lastPlayedAt DESC LIMIT 20")
    fun observeHistory(): Flow<List<PlaybackHistoryEntity>>

    @Query("SELECT * FROM playback_history WHERE uriString = :uri LIMIT 1")
    suspend fun getHistory(uri: String): PlaybackHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(entry: PlaybackHistoryEntity)

    @Query("DELETE FROM playback_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM favorites ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE uriString = :uri")
    suspend fun removeFavorite(uri: String)

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Delete
    suspend fun deletePlaylist(playlist: PlaylistEntity)

    @Query("SELECT * FROM playlist_items")
    fun observeAllPlaylistItems(): Flow<List<PlaylistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToPlaylist(item: PlaylistItemEntity)

    @Query("DELETE FROM playlist_items WHERE playlistId = :playlistId AND uriString = :uri")
    suspend fun removeFromPlaylist(playlistId: Long, uri: String)

    @Query("SELECT * FROM vault_items ORDER BY addedAt DESC")
    fun observeVaultItems(): Flow<List<VaultItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVaultItem(item: VaultItemEntity): Long

    @Delete
    suspend fun deleteVaultItem(item: VaultItemEntity)

    @Query("SELECT * FROM stream_history ORDER BY addedAt DESC LIMIT 20")
    fun observeStreamHistory(): Flow<List<StreamHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreamHistory(item: StreamHistoryEntity)

    @Query("DELETE FROM stream_history WHERE url = :url")
    suspend fun deleteStreamHistory(url: String)
}

@Database(
    entities = [
        PlaybackHistoryEntity::class,
        FavoriteEntity::class,
        PlaylistEntity::class,
        PlaylistItemEntity::class,
        VaultItemEntity::class,
        StreamHistoryEntity::class
    ],
    version = 2,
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
