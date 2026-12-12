package com.example

import com.example.ui.BirthdayViewModel
import com.example.ui.GiftStage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `box tap transitions from closed to opening to revealed after confetti delay`() = runTest {
        val viewModel = BirthdayViewModel(revealDelayMs = 950L)

        assertEquals(GiftStage.CLOSED, viewModel.uiState.value.stage)
        assertEquals(0, viewModel.uiState.value.confettiBurstId)

        viewModel.onBoxTapped()
        assertEquals(GiftStage.OPENING, viewModel.uiState.value.stage)
        assertEquals(1, viewModel.uiState.value.confettiBurstId)

        advanceTimeBy(949L)
        runCurrent()
        assertEquals(GiftStage.OPENING, viewModel.uiState.value.stage)

        advanceTimeBy(1L)
        runCurrent()
        assertEquals(GiftStage.REVEALED, viewModel.uiState.value.stage)

        viewModel.onMoreConfetti()
        assertEquals(2, viewModel.uiState.value.confettiBurstId)

        viewModel.onReplay()
        assertEquals(GiftStage.CLOSED, viewModel.uiState.value.stage)
    }

    @Test
    fun `music toggle updates playing state`() {
        val viewModel = BirthdayViewModel()
        assertTrue(viewModel.uiState.value.isMusicPlaying)

        viewModel.onToggleMusic()
        assertFalse(viewModel.uiState.value.isMusicPlaying)

        viewModel.onToggleMusic()
        assertTrue(viewModel.uiState.value.isMusicPlaying)
    }
}
