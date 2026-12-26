package com.personal.musicplayer.repository

import android.content.Context
import android.provider.MediaStore
import com.personal.musicplayer.database.AppDatabase
import com.personal.musicplayer.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MusicRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val dao = db.songDao()

    val songsFlow: Flow<List<Song>> = dao.getSongsFlow()
    val whatsappFlow: Flow<List<Song>> = dao.getWhatsAppFlow()
    val foldersFlow: Flow<List<String>> = dao.getFoldersFlow()

    private val scanScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var scanJob: Job? = null

    fun refresh() {
        if (scanJob?.isActive == true) return
        scanJob = scanScope.launch {
            val hasData = runCatching { dao.getAll().isNotEmpty() }.getOrDefault(false)
            if (hasData) return@launch
            scanAndReplace()
        }
    }

    fun forceRefresh() {
        if (scanJob?.isActive == true) return
        scanJob = scanScope.launch { scanAndReplace() }
    }

    fun incrementalRefresh() {
        if (scanJob?.isActive == true) return
        scanJob = scanScope.launch { scanIncremental() }
    }

    suspend fun getSongsInFolder(folder: String): List<Song> =
        withContext(Dispatchers.IO) { dao.getSongsInFolder(folder) }

    suspend fun getSongById(id: Long): Song? =
        withContext(Dispatchers.IO) { dao.getById(id) }

    suspend fun toggleFavorite(id: Long, favorite: Boolean) =
        withContext(Dispatchers.IO) { dao.toggleFavorite(id, favorite) }

    private suspend fun scanAndReplace() = withContext(Dispatchers.IO) {
        val songs = scanMediaStore()
        dao.deleteAll()
        dao.insertAll(songs)
    }

    private suspend fun scanIncremental() = withContext(Dispatchers.IO) {
        val fresh = scanMediaStore()
        val existing = dao.getAll()
        val existingIds = existing.map { it.id }.toSet()
        val freshIds = fresh.map { it.id }.toSet()
        val toInsert = fresh.filter { it.id !in existingIds }
        val removed = existing.filter { it.id !in freshIds }
        if (toInsert.isNotEmpty()) dao.insertAll(toInsert)
        removed.forEach { dao.delete(it) }
    }

    private suspend fun scanMediaStore(): List<Song> {
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Audio.Media.DISPLAY_NAME
        )
        val songs = mutableListOf<Song>()
        context.contentResolver.query(uri, projection, null, null, null)?.use { c ->
            val idIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durationIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val bucketIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.BUCKET_DISPLAY_NAME)
            val displayIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            while (c.moveToNext()) {
                val id = c.getLong(idIdx)
                val albumId = c.getLong(albumIdIdx)
                val path = c.getString(dataIdx).orEmpty()
                val bucket = c.getString(bucketIdx).orEmpty()
                val fileName = c.getString(displayIdx).orEmpty()
                val folder = folderFrom(path, bucket)
                val duration = c.getLong(durationIdx)
                val isWhatsApp = isWhatsAppAudio(fileName, folder, duration)
                val rawTitle = c.getString(titleIdx).orEmpty()
                val rawArtist = c.getString(artistIdx).orEmpty()
                val cleanTitle = if (rawTitle.isNotBlank()) rawTitle else cleanFileName(fileName, path)
                val cleanArtistValue = cleanArtist(rawArtist)
                songs.add(
                    Song(
                        id = id,
                        title = cleanTitle,
                        artist = rawArtist,
                        album = c.getString(albumIdx).orEmpty(),
                        albumId = albumId,
                        duration = duration,
                        uri = "${uri}/$id",
                        albumArtUri = if (albumId > 0) "content://media/external/audio/albumart/$albumId" else null,
                        isWhatsApp = isWhatsApp,
                        folderName = folder,
                        isFavorite = false,
                        displayTitle = if (cleanTitle != rawTitle) cleanTitle else null,
                        displayArtist = if (cleanArtistValue != rawArtist) cleanArtistValue else null
                    )
                )
            }
        }
        songs
    }

    private fun folderFrom(path: String, bucket: String): String {
        val raw = bucket.ifBlank { path }
        return raw.substringAfterLast('/').takeIf { it.isNotBlank() }
            ?: path.substringAfterLast('/').takeIf { it.isNotBlank() }
            ?: "Sin carpeta"
    }

    private fun cleanFileName(fileName: String, path: String): String {
        val name = fileName.ifBlank { path.substringAfterLast('/') }
        return name.substringBeforeLast('.').takeIf { it.isNotBlank() } ?: name
    }

    private fun cleanArtist(rawArtist: String): String {
        val trimmed = rawArtist.trim()
        return when {
            trimmed.isEmpty() -> ""
            trimmed.equals("<unknown>", ignoreCase = true) -> ""
            trimmed.equals("unknown artist", ignoreCase = true) -> ""
            else -> trimmed
        }
    }

    private fun isWhatsAppAudio(fileName: String, folder: String, durationMs: Long): Boolean {
        val fn = fileName.lowercase()
        val fl = folder.lowercase()
        val audPattern = Regex("^aud-\\d{8}-wa\\d+").containsMatchIn(fn)
        val short = durationMs > 0 && durationMs < 30000
        return fl.contains("whatsapp") || audPattern || short
    }
}

