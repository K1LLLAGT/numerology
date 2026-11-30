package net.k1lllagt.numerology.ui

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import net.k1lllagt.numerology.data.prefs.UserPrefs
import net.k1lllagt.numerology.ui.screens.AboutScreen
import net.k1lllagt.numerology.ui.screens.CompatibilityScreen
import net.k1lllagt.numerology.ui.screens.NameAnalyzerScreen
import net.k1lllagt.numerology.ui.screens.OnboardingScreen
import net.k1lllagt.numerology.ui.screens.ProfilesScreen
import net.k1lllagt.numerology.ui.screens.ReadingScreen
import net.k1lllagt.numerology.ui.screens.SettingsScreen

sealed class Screen(val route: String) {
    object Onboarding     : Screen("onboarding")
    object Profiles       : Screen("profiles")
    object Reading        : Screen("reading/{profileId}") {
        fun go(id: Long) = "reading/$id"
    }
    object Compatibility  : Screen("compatibility")
    object NameAnalyzer   : Screen("name_analyzer")
    object Settings       : Screen("settings")
    object About          : Screen("about")
}

/** True when running on a medium or expanded tablet/foldable window. */
val WindowSizeClass.isExpanded: Boolean
    get() = widthSizeClass >= WindowWidthSizeClass.Medium

@Composable
fun NumerisNavGraph(
    userPrefs: UserPrefs,
    windowSizeClass: WindowSizeClass,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val start = if (userPrefs.onboardingDone) Screen.Profiles.route else Screen.Onboarding.route

    NavHost(
        navController    = navController,
        startDestination = start,
        modifier         = modifier,
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onDone = {
                    navController.navigate(Screen.Profiles.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Profiles.route) {
            ProfilesScreen(
                onOpenReading       = { id -> navController.navigate(Screen.Reading.go(id)) },
                onOpenCompatibility = { navController.navigate(Screen.Compatibility.route) },
                onOpenNameAnalyzer  = { navController.navigate(Screen.NameAnalyzer.route) },
                onOpenSettings      = { navController.navigate(Screen.Settings.route) },
                isExpanded          = windowSizeClass.isExpanded,
            )
        }

        composable(
            route     = Screen.Reading.route,
            arguments = listOf(navArgument("profileId") { type = NavType.LongType }),
        ) { back ->
            val profileId = back.arguments?.getLong("profileId") ?: return@composable
            ReadingScreen(
                profileId    = profileId,
                onNavigateUp = { navController.navigateUp() },
            )
        }

        composable(Screen.Compatibility.route) {
            CompatibilityScreen(onNavigateUp = { navController.navigateUp() })
        }

        composable(Screen.NameAnalyzer.route) {
            NameAnalyzerScreen(onNavigateUp = { navController.navigateUp() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateUp = { navController.navigateUp() },
                onOpenAbout  = { navController.navigate(Screen.About.route) },
            )
        }

        composable(Screen.About.route) {
            AboutScreen(onNavigateUp = { navController.navigateUp() })
        }
    }
}
