package net.k1lllagt.numerology

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import net.k1lllagt.numerology.data.prefs.UserPreferencesRepository
import net.k1lllagt.numerology.ui.NumerisNavGraph
import net.k1lllagt.numerology.ui.theme.AppTheme
import net.k1lllagt.numerology.ui.theme.NumerisTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val userPrefsRepo: UserPreferencesRepository by inject()

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val userPrefs by userPrefsRepo.userPrefs.collectAsState(initial = net.k1lllagt.numerology.data.prefs.UserPrefs())
            val theme = try { AppTheme.valueOf(userPrefs.theme) } catch (_: Exception) { AppTheme.SYSTEM }
            val windowSizeClass = calculateWindowSizeClass(this)
            NumerisTheme(theme = theme) {
                NumerisNavGraph(
                    userPrefs       = userPrefs,
                    windowSizeClass = windowSizeClass,
                )
            }
        }
    }
}
