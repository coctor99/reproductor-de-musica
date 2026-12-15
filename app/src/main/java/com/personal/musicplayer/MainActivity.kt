package com.personal.musicplayer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.personal.musicplayer.ui.MainScreen
import com.personal.musicplayer.ui.theme.MusicPlayer
import com.personal.musicplayer.viewmodel.MusicViewModel

class MainActivity : ComponentActivity() {
    private var granted by mutableStateOf(false)
    private val launcher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        granted = res.values.any { it }
        if (granted) vm.load()
    }
    private val vm: MusicViewModel by lazy { androidx.lifecycle.ViewModelProvider(this)[MusicViewModel::class.java] }

    private fun required(): Array<String> = if (Build.VERSION.SDK_INT >= 33)
        arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
    else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)

    private fun hasAudioPermission(): Boolean {
        val p = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
        return ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        granted = hasAudioPermission()
        if (granted) vm.load() else launcher.launch(required())
        setContent {
            MusicPlayer {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    if (granted) MainScreen(vm) else PermissionDenied(
                        onRetry = { launcher.launch(required()) },
                        onSettings = { startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName"))) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionDenied(onRetry: () -> Unit, onSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Se necesita acceso a tu música local", fontSize = 20.sp)
        Spacer(Modifier.height(12.dp))
        Text("Concede el permiso de audio para escanear y reproducir tus archivos MP3, FLAC, WAV, M4A y OGG.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onRetry) { Text("Conceder permiso") }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onSettings) { Text("Abrir ajustes") }
    }
}
