package com.personal.musicplayer.repository

import android.content.Context
import android.provider.MediaStore
import com.personal.musicplayer.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MusicRepository(private val context: Context) {
    suspend fun getAllSongs(): List<Song> = withContext(Dispatchers.IO) {
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC}!=0 AND ${MediaStore.Audio.Media.DURATION}>5000"
        val songs = mutableListOf<Song>()
        context.contentResolver.query(uri, projection, selection, null, "${MediaStore.Audio.Media.TITLE} ASC")?.use { c ->
            val idI = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val tI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val aI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albIdI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val dI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (c.moveToNext()) {
                val id = c.getLong(idI)
                val albumId = c.getLong(albIdI)
                songs.add(Song(
                    id = id,
                    title = c.getString(tI) ?: "Desconocido",
                    artist = c.getString(aI)?.takeIf { it.isNotBlank() } ?: "Artista desconocido",
                    album = c.getString(albI) ?: "",
                    albumId = albumId,
                    duration = c.getLong(dI),
                    uri = "${MediaStore.Audio.Media.EXTERNAL_CONTENT_URI}/$id",
                    albumArtUri = if (albumId > 0) "content://media/external/audio/albumart/$albumId" else null
                ))
            }
        }
        songs
    }
}
