package com.glassplayer.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.glassplayer.app.ui.GlassPlayerApp
import com.glassplayer.app.ui.theme.GlassPlayerTheme

class MainActivity : ComponentActivity() {
    private var audioPermissionGranted by mutableStateOf(false)

    private val audioPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        audioPermissionGranted = granted
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        audioPermissionGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.READ_MEDIA_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        setContent {
            GlassPlayerTheme(darkTheme = true, dynamicColor = false) {
                GlassPlayerApp(
                    hasAudioPermission = audioPermissionGranted,
                    onRequestAudioPermission = {
                        audioPermission.launch(Manifest.permission.READ_MEDIA_AUDIO)
                    }
                )
            }
        }
    }
}
