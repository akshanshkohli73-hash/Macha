package com.luna.app

import android.os.Bundle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.luna.app.ui.LunaApp
import com.luna.core.designsystem.theme.LunaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // AndroidX SplashScreen: the platform splash on API 31+, and the same splash drawn by the library
        // on API 24-30. It must run before super.onCreate. There is no second, in-app splash.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LunaTheme {
                LunaApp()
            }
        }
    }
}
