package com.personal.musicplayer.viewmodel

import android.app.Application
import android.content.ComponentName
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.personal.musicplayer.model.PlaybackState
import com.personal.musicplayer.model.Song
import com.personal.musicplayer.player.MusicPlaybackService
import com.personal.musicplayer.repository.MusicRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MusicViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = MusicRepository(app)
    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()
    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()
    var controller: MediaController? = null
        private set

    init {
        val token = SessionToken(app, ComponentName(app, MusicPlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        future.addListener({
            controller = future.get()
            controller?.addListener(playerListener)
            sync()
            viewModelScope.launch { while (true) { delay(500); sync() } }
        }, MoreExecutors.directExecutor())
    }

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            _songs.value = runCatching { repo.getAllSongs() }.getOrDefault(emptyList())
            _loading.value = false
        }
    }

    fun playFrom(list: List<Song>, index: Int) {
        val c = controller ?: return
        c.setMediaItems(list.map { it.toMediaItem() }, index, 0)
        c.prepare()
        c.play()
    }
    fun togglePlay() { controller?.let { if (it.isPlaying) it.pause() else it.play() } }
    fun next() { controller?.seekToNextMediaItem() }
    fun prev() { controller?.seekToPreviousMediaItem() }
    fun seek(ms: Long) { controller?.seekTo(ms) }
    fun toggleShuffle() { controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }
    fun cycleRepeat() {
        controller?.let {
            it.repeatMode = when (it.repeatMode) {
                Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
                Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
                else -> Player.REPEAT_MODE_OFF
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(s: Int) = sync()
        override fun onIsPlayingChanged(p: Boolean) = sync()
        override fun onMediaItemTransition(m: MediaItem?, r: Int) = sync()
        override fun onRepeatModeChanged(r: Int) = sync()
        override fun onShuffleModeEnabledChanged(s: Boolean) = sync()
    }

    private fun sync() {
        val c = controller ?: return
        val item = c.currentMediaItem
        val song = item?.let { m ->
            _songs.value.firstOrNull { it.id.toString() == m.mediaId }
                ?: Song(item.mediaId.toLongOrNull() ?: -1, m.mediaMetadata.title?.toString() ?: "",
                    m.mediaMetadata.artist?.toString() ?: "", m.mediaMetadata.albumTitle?.toString() ?: "",
                    -1, c.duration.coerceAtLeast(0), m.localConfiguration?.uri?.toString() ?: "")
        }
        _state.value = PlaybackState(
            isPlaying = c.isPlaying,
            isBuffering = c.playbackState == Player.STATE_BUFFERING,
            currentSong = song,
            positionMs = c.currentPosition.coerceAtLeast(0),
            durationMs = when (c.duration) { C.TIME_UNSET -> song?.duration ?: 0; else -> c.duration },
            shuffle = c.shuffleModeEnabled,
            repeatMode = c.repeatMode
        )
    }

    override fun onCleared() {
        controller?.removeListener(playerListener)
        controller?.release()
        super.onCleared()
    }
}
