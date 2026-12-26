package com.jsacademy.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsacademy.app.domain.model.UserPreferences
import com.jsacademy.app.ui.navigation.JSAcademyNavApp
import com.jsacademy.app.ui.theme.JSAcademyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as JSAcademyApp).container

        setContent {
            val prefs by container.preferencesRepository.preferences.collectAsStateWithLifecycle(UserPreferences())
            JSAcademyTheme(themeMode = prefs.themeMode) {
                JSAcademyNavApp(container = container)
            }
        }
    }
}
