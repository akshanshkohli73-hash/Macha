package com.luna.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.luna.app.ui.LunaApp
import com.luna.app.ui.ThemeViewModel
import com.luna.core.designsystem.components.rememberArtworkSwatches
import com.luna.core.designsystem.theme.LunaTheme
import com.luna.core.designsystem.theme.LunaThemeConfig
import com.luna.core.domain.model.ThemeMode
import com.luna.core.domain.model.ThemeModeCodec
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val themeViewModel: ThemeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // AndroidX SplashScreen: the platform splash on API 31+, and the same splash drawn by the library
        // on API 24-30. It must run before super.onCreate. There is no second, in-app splash.
        val splash = installSplashScreen()
        // Hold the splash until the saved theme has loaded, so the first visible frame uses the saved theme.
        splash.setKeepOnScreenCondition { themeViewModel.mode.value == null }
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val savedMode by themeViewModel.mode.collectAsState()
            val artworkUri by themeViewModel.artworkUri.collectAsState()
            val themeMode = savedMode ?: ThemeModeCodec.DEFAULT
            // Artwork is only decoded in ARTWORK mode. Other modes never read it.
            val swatches = rememberArtworkSwatches(
                artwork = artworkUri.takeIf { themeMode == ThemeMode.ARTWORK },
            )
            LunaTheme(config = LunaThemeConfig(themeMode = themeMode), artwork = swatches) {
                LunaApp()
            }
        }
    }
}
