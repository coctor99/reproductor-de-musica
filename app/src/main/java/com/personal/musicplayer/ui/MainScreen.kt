package com.personal.musicplayer.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.musicplayer.model.Song
import com.personal.musicplayer.model.formatTime
import com.personal.musicplayer.viewmodel.MusicViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun AlbumArt(song: Song?, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var bmp by remember(song?.albumArtUri) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(song?.albumArtUri) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                song?.albumArtUri?.let { u ->
                    ctx.contentResolver.openInputStream(Uri.parse(u))?.use { BitmapFactory.decodeStream(it) }
                }
            }.getOrNull()
        }
    }
    Box(modifier.background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
        val b = bmp
        if (b != null) Image(b.asImageBitmap(), song?.album, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        else Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun MainScreen(vm: MusicViewModel) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val songs by vm.songs.collectAsStateWithLifecycle()
    val loading by vm.loading.collectAsStateWithLifecycle()
    val st by vm.state.collectAsStateWithLifecycle()
    val filtered = if (query.isBlank()) songs else songs.filter {
        it.title.contains(query, true) || it.artist.contains(query, true) || it.album.contains(query, true)
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        if (!expanded) {
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Buscar canciones...") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true, shape = RoundedCornerShape(28.dp))
            if (loading) Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) { CircularProgressIndicator() }
            else if (filtered.isEmpty()) Box(Modifier.weight(1f).fillMaxWidth(), Alignment.Center) { Text("No se encontraron canciones") }
            else LazyColumn(Modifier.weight(1f)) {
                itemsIndexed(filtered, key = { _, s -> s.id }) { i, s ->
                    Row(Modifier.fillMaxWidth().clickable { vm.playFrom(filtered, i) }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AlbumArt(s, Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)))
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium,
                                color = if (st.currentSong?.id == s.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground)
                            Text(s.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                        }
                        Text(formatTime(s.duration), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }
        } else {
            FullPlayer(vm, onCollapse = { expanded = false }, Modifier.weight(1f))
        }
        if (!expanded && st.currentSong != null) {
            MiniPlayer(vm, onExpand = { expanded = true })
        }
    }
}
