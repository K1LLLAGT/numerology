package net.k1lllagt.numerology

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import net.k1lllagt.numerology.data.InterpretationRepository
import net.k1lllagt.numerology.ui.viewmodel.CompatibilityViewModel
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock

@OptIn(ExperimentalCoroutinesApi::class)
class CompatibilityViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var vm: CompatibilityViewModel

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        vm = CompatibilityViewModel(mock<InterpretationRepository>())
    }

    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `initial state is empty`() = runTest {
        val s = vm.state.first()
        assertNull(s.result)
        assertNull(s.error)
    }

    @Test fun `calculate with two names produces 0-100 score`() = runTest {
        vm.update(nameA = "John Smith", nameB = "Jane Doe")
        vm.calculate()
        advanceUntilIdle()

        val result = vm.state.first().result
        assertNotNull(result)
        assertTrue("Score should be 0–100", result!!.score in 0..100)
    }

    @Test fun `calculate with birth dates succeeds`() = runTest {
        vm.update(nameA = "John Smith", birthA = "1985-04-10", nameB = "Jane Doe", birthB = "1990-07-22")
        vm.calculate()
        advanceUntilIdle()

        val s = vm.state.first()
        assertNull(s.error)
        assertNotNull(s.result)
    }

    @Test fun `calculate does nothing with blank names`() = runTest {
        vm.update(nameA = "", nameB = "Jane")
        vm.calculate()
        advanceUntilIdle()
        assertNull(vm.state.first().result)
    }

    @Test fun `update clears previous result`() = runTest {
        vm.update(nameA = "Alice", nameB = "Bob")
        vm.calculate()
        advanceUntilIdle()
        assertNotNull(vm.state.first().result)

        vm.update(nameA = "Charlie")
        assertNull(vm.state.first().result)
    }
}
