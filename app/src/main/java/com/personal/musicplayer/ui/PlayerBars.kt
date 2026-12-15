package com.personal.musicplayer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.personal.musicplayer.model.formatTime
import com.personal.musicplayer.viewmodel.MusicViewModel

@Composable
fun MiniPlayer(vm: MusicViewModel, onExpand: () -> Unit) {
    val st = vm.state.collectAsState()
    val s = st.value
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)).background(MaterialTheme.colorScheme.surface).clickable { onExpand() }.padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AlbumArt(s.currentSong, Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)))
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(s.currentSong?.title ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(s.currentSong?.artist ?: "", maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { vm.togglePlay() }) { Icon(if (s.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null) }
            IconButton(onClick = { vm.next() }) { Icon(Icons.Default.SkipNext, null) }
        }
        if (s.durationMs > 0) LinearProgressIndicator(progress = { s.positionMs.toFloat() / s.durationMs }, Modifier.fillMaxWidth().padding(top = 8.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullPlayer(vm: MusicViewModel, onCollapse: () -> Unit, modifier: Modifier = Modifier) {
    val st by vm.state.collectAsState()
    var scrub by remember(st.currentSong?.id) { mutableStateOf<Float?>(null) }
    val dur = st.durationMs.coerceAtLeast(0L)
    val pos = ((scrub ?: st.positionMs.toFloat())).coerceIn(0f, dur.toFloat().coerceAtLeast(1f))
    Column(modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onCollapse, Modifier.align(Alignment.Start)) { Icon(Icons.Default.KeyboardArrowDown, "Contraer") }
        AlbumArt(st.currentSong, Modifier.size(280.dp).clip(RoundedCornerShape(24.dp)))
        Spacer(Modifier.height(24.dp))
        Text(st.currentSong?.title ?: "", style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(st.currentSong?.artist ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Slider(value = pos, onValueChange = { scrub = it }, valueRange = 0f..dur.toFloat().coerceAtLeast(1f),
            onValueChangeFinished = { scrub?.let { vm.seek(it.toLong()) }; scrub = null }, enabled = dur > 0)
        Row(Modifier.fillMaxWidth()) {
            Text(formatTime(pos.toLong()))
            Spacer(Modifier.weight(1f))
            Text(formatTime(dur))
        }
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.toggleShuffle() }) {
                Icon(Icons.Default.Shuffle, "Aleatorio", tint = if (st.shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { vm.prev() }) { Icon(Icons.Default.SkipPrevious, "Anterior", Modifier.size(36.dp)) }
            FilledIconButton(onClick = { vm.togglePlay() }, Modifier.size(64.dp)) {
                Icon(if (st.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, null, Modifier.size(36.dp))
            }
            IconButton(onClick = { vm.next() }) { Icon(Icons.Default.SkipNext, "Siguiente", Modifier.size(36.dp)) }
            IconButton(onClick = { vm.cycleRepeat() }) {
                val rep = st.repeatMode == Player.REPEAT_MODE_ONE
                Icon(if (rep) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repetir",
                    tint = if (st.repeatMode != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
