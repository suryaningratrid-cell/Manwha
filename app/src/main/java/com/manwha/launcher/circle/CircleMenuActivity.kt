package com.manwha.launcher.circle

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import com.manwha.launcher.ui.CircleMenuScreen

/** Translucent full-screen circular menu opened by the floating bubble. */
class CircleMenuActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                CircleMenuScreen(onClose = { finish() })
            }
        }
    }
}
