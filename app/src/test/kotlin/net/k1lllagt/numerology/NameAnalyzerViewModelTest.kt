package net.k1lllagt.numerology

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import net.k1lllagt.numerology.engine.NumerologySystem
import net.k1lllagt.numerology.engine.YRule
import net.k1lllagt.numerology.ui.viewmodel.NameAnalyzerViewModel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NameAnalyzerViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var vm: NameAnalyzerViewModel

    @Before fun setUp() {
        Dispatchers.setMain(dispatcher)
        vm = NameAnalyzerViewModel()
    }

    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `initial state has empty query and null result`() = runTest {
        val s = vm.state.first()
        assertEquals("", s.query)
        assertNull(s.result)
        assertNull(s.error)
    }

    @Test fun `setQuery clears previous result`() = runTest {
        vm.setQuery("John")
        advanceUntilIdle()
        vm.analyze()
        advanceUntilIdle()
        // result is set
        assertNotNull(vm.state.first().result)

        vm.setQuery("Jane")
        assertNull(vm.state.first().result)
        assertEquals("Jane", vm.state.first().query)
    }

    @Test fun `analyze produces expression number for valid name`() = runTest {
        vm.setQuery("Gregory Allen Turner")
        vm.analyze()
        advanceUntilIdle()

        val state = vm.state.first()
        assertNull(state.error)
        assertNotNull(state.result)
        // Expression for Gregory Allen Turner (Pythagorean, AUTO): compound 100 → reduced 1
        assertEquals(1, state.result?.nameNumbers?.expression)
    }

    @Test fun `analyze with Chaldean system gives different result`() = runTest {
        vm.setQuery("Gregory Allen Turner")
        vm.setSystem(NumerologySystem.CHALDEAN)
        vm.analyze()
        advanceUntilIdle()

        val chaldean = vm.state.first().result?.nameNumbers?.expression

        vm.setSystem(NumerologySystem.PYTHAGOREAN)
        vm.analyze()
        advanceUntilIdle()
        val pythagorean = vm.state.first().result?.nameNumbers?.expression

        // Pythagorean = 1 (compound 100), Chaldean = 1 (compound 64) — same reduced result.
        // Verify the compound differs instead (100 vs 64).
        val compoundPy = vm.state.first().result?.nameNumbers?.expressionCompound
        vm.setSystem(NumerologySystem.CHALDEAN)
        vm.analyze()
        advanceUntilIdle()
        val compoundCh = vm.state.first().result?.nameNumbers?.expressionCompound
        assert(compoundPy != compoundCh) {
            "Expected Pythagorean compound ($compoundPy) ≠ Chaldean compound ($compoundCh)"
        }
    }

    @Test fun `analyze does nothing when query is blank`() = runTest {
        vm.setQuery("   ")
        vm.analyze()
        advanceUntilIdle()
        assertNull(vm.state.first().result)
    }

    @Test fun `setYRule updates state`() = runTest {
        vm.setYRule(YRule.ALWAYS_VOWEL)
        assertEquals(YRule.ALWAYS_VOWEL, vm.state.first().yRule)
    }
}
