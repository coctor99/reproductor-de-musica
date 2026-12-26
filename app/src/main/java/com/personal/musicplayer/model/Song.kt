package com.personal.musicplayer.model

import android.net.Uri
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumId: Long,
    val duration: Long,
    val uri: String,
    val albumArtUri: String? = null,
    val isWhatsApp: Boolean = false,
    val folderName: String? = null,
    val isFavorite: Boolean = false,
    @Ignore val displayTitle: String? = null,
    @Ignore val displayArtist: String? = null
) {

    fun toMediaItem(): MediaItem = MediaItem.Builder()
        .setMediaId(id.toString())
        .setUri(Uri.parse(uri))
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(displayTitle ?: title)
                .setArtist(displayArtist ?: artist)
                .setAlbumTitle(album)
                .setArtworkUri(albumArtUri?.let { Uri.parse(it) })
                .build()
        )
        .build()

    /** Title limpio: usa el título real, o el nombre de archivo sin extensión si falta. */
    fun cleanTitle(): String {
        return if (title.isNotBlank()) title
        else {
            uri.substringAfterLast("/", "/").substringBeforeLast(".")
                .takeIf { it.isNotBlank() } ?: "Desconocido"
        }
    }

    /** Nombre de carpeta legible para agrupar por carpetas. */
    fun cleanFolder(): String {
        return folderName
            ?: uri.split("/").dropLast(1).lastOrNull()
            ?: "Sin carpeta"
    }
}

fun formatTime(ms: Long): String {
    val totalSec = (ms.coerceAtLeast(0) / 1000)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}
