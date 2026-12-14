package com.manwha.launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.manwha.launcher.ui.LauncherRoot

/**
 * HOME launcher activity. Registered in AndroidManifest with
 * MAIN + HOME + DEFAULT + LAUNCHER so the system can offer it as the
 * default home app; use "Aktifkan launcher utama" in-app (RoleManager)
 * to actually make it the utama/default launcher.
 */
class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Bubble long-press (Snap Key) arrives here while the launcher is running.
        setIntent(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                LauncherRoot()
            }
        }
    }
}
