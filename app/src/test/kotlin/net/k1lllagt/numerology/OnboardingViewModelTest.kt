package net.k1lllagt.numerology

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import net.k1lllagt.numerology.data.ProfileRepository
import net.k1lllagt.numerology.data.db.Profile
import net.k1lllagt.numerology.data.prefs.UserPreferencesRepository
import net.k1lllagt.numerology.ui.viewmodel.OnboardingViewModel
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var profileRepo: ProfileRepository
    private lateinit var prefsRepo: UserPreferencesRepository
    private lateinit var vm: OnboardingViewModel

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        profileRepo = mock()
        prefsRepo   = mock()
        whenever(profileRepo.profiles).thenReturn(MutableStateFlow(emptyList()))
        vm = OnboardingViewModel(profileRepo, prefsRepo)
    }

    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `done is false initially`() = runTest {
        assertFalse(vm.done.first())
    }

    @Test fun `finish saves profile and sets done`() = runTest {
        whenever(profileRepo.save(any())).thenReturn(1L)

        vm.finish("Jane Doe", "1990-06-15", "PYTHAGOREAN", "AUTO")
        advanceUntilIdle()

        assertTrue(vm.done.first())
        verify(profileRepo).save(any<Profile>())
        verify(prefsRepo).setOnboardingDone()
    }
}
