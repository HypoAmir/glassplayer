package com.glassplayer.app
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.glassplayer.app.ui.GlassPlayerApp
import com.glassplayer.app.ui.theme.GlassPlayerTheme

class MainActivity : ComponentActivity() {
    private val audioPermissionName: String
        get() = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE
    private var hasAudioPermission by mutableStateOf(false)
    private val audioPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasAudioPermission = it
    }
    private val notifPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hasAudioPermission = ContextCompat.checkSelfPermission(this, audioPermissionName) == PackageManager.PERMISSION_GRANTED
        setContent {
            GlassPlayerTheme(darkTheme = true, dynamicColor = false) {
                GlassPlayerApp(
                    hasAudioPermission = hasAudioPermission,
                    onRequestAudioPermission = { audioPermission.launch(audioPermissionName) }
                )
            }
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    override fun onResume() {
        super.onResume()
        hasAudioPermission = ContextCompat.checkSelfPermission(this, audioPermissionName) == PackageManager.PERMISSION_GRANTED
    }
}
