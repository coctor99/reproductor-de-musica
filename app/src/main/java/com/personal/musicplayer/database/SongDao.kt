package com.personal.musicplayer.database

import androidx.room.*
import com.personal.musicplayer.model.Song
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Query("SELECT * FROM songs ORDER BY title COLLATE NOCASE ASC")
    suspend fun getAll(): List<Song>

    @Query("SELECT * FROM songs WHERE isWhatsApp = 0 ORDER BY title COLLATE NOCASE ASC")
    suspend fun getSongs(): List<Song>

    @Query("SELECT * FROM songs WHERE isWhatsApp = 1 ORDER BY title COLLATE NOCASE ASC")
    suspend fun getWhatsApp(): List<Song>

    @Query("SELECT DISTINCT folderName FROM songs WHERE folderName IS NOT NULL AND folderName != '' ORDER BY folderName COLLATE NOCASE ASC")
    suspend fun getFolders(): List<String>

    @Query("SELECT * FROM songs WHERE folderName = :folder ORDER BY title COLLATE NOCASE ASC")
    suspend fun getSongsInFolder(folder: String): List<Song>

    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getById(id: Long): Song?

    @Query("SELECT * FROM songs WHERE isWhatsApp = 0 ORDER BY title COLLATE NOCASE ASC")
    fun getSongsFlow(): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE isWhatsApp = 1 ORDER BY title COLLATE NOCASE ASC")
    fun getWhatsAppFlow(): Flow<List<Song>>

    @Query("SELECT DISTINCT folderName FROM songs WHERE folderName IS NOT NULL AND folderName != '' ORDER BY folderName COLLATE NOCASE ASC")
    fun getFoldersFlow(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(songs: List<Song>)

    @Delete
    suspend fun delete(song: Song)

    @Query("DELETE FROM songs")
    suspend fun deleteAll()

    @Query("UPDATE songs SET isFavorite = :favorite WHERE id = :id")
    suspend fun toggleFavorite(id: Long, favorite: Boolean)
}
