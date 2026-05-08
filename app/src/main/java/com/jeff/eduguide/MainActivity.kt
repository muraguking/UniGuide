package com.jeff.eduguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import com.jeff.eduguide.ui.theme.EduGuideTheme
import com.jeff.eduguide.screens.SplashViewModel
import com.jeff.eduguide.preferences.ThemePreferencesRepository

import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val splashViewModel: SplashViewModel by viewModels()
    @Inject lateinit var themePreferencesRepository: ThemePreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        var keepSplashOnScreen = true
        splashScreen.setKeepOnScreenCondition { keepSplashOnScreen }
        lifecycleScope.launch {
            splashViewModel.isLoading.collect { isLoading ->
                keepSplashOnScreen = isLoading
            }
        }
        lifecycleScope.launch {
            themePreferencesRepository.seedFromFirestoreIfAvailable()
        }

        setContent {
            val isDarkMode by themePreferencesRepository.darkModeFlow.collectAsState(initial = false)
            EduGuideTheme(darkTheme = isDarkMode) {
                MainScreen()
            }
        }
    }
}