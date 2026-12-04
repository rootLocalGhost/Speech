package com.example.whistletranscribe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.whistletranscribe.theme.SpeechTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    val splashScreen = installSplashScreen()
    super.onCreate(savedInstanceState)

    // Hand off quickly and cleanly to our dynamic Compose launch animation
    splashScreen.setOnExitAnimationListener { splashViewProvider ->
      splashViewProvider.view
        .animate()
        .alpha(0f)
        .setDuration(140L)
        .withEndAction { splashViewProvider.remove() }
        .start()
    }

    enableEdgeToEdge()
    setContent {
      SpeechTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.surface
        ) {
          MainNavigation()
        }
      }
    }
  }
}
