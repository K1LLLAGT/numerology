package net.k1lllagt.numerology.di

import androidx.room.Room
import net.k1lllagt.numerology.data.InterpretationRepository
import net.k1lllagt.numerology.data.ProfileRepository
import net.k1lllagt.numerology.data.db.NumerisDatabase
import net.k1lllagt.numerology.data.prefs.UserPreferencesRepository
import net.k1lllagt.numerology.ui.viewmodel.CompatibilityViewModel
import net.k1lllagt.numerology.ui.viewmodel.NameAnalyzerViewModel
import net.k1lllagt.numerology.ui.viewmodel.OnboardingViewModel
import net.k1lllagt.numerology.ui.viewmodel.ProfilesViewModel
import net.k1lllagt.numerology.ui.viewmodel.ReadingViewModel
import net.k1lllagt.numerology.ui.viewmodel.SettingsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    // ── Database ─────────────────────────────────────────────────────────────
    single {
        Room.databaseBuilder(
            androidContext(),
            NumerisDatabase::class.java,
            "numeris.db",
        ).build()
    }
    single { get<NumerisDatabase>().profileDao() }

    // ── Repositories ─────────────────────────────────────────────────────────
    single { ProfileRepository(get()) }
    single { InterpretationRepository(androidContext()) }
    single { UserPreferencesRepository(androidContext()) }

    // ── ViewModels ───────────────────────────────────────────────────────────
    viewModel { OnboardingViewModel(get(), get()) }
    viewModel { (profileId: Long) -> ReadingViewModel(profileId, get(), get()) }
    viewModel { ProfilesViewModel(get()) }
    viewModel { SettingsViewModel(get(), get()) }
    viewModel { CompatibilityViewModel(get()) }
    viewModel { NameAnalyzerViewModel() }
}
