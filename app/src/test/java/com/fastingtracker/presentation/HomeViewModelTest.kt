package com.fastingtracker.presentation

import app.cash.turbine.test
import com.fastingtracker.domain.coordinator.FastingSessionCoordinator
import com.fastingtracker.domain.model.FastingPhase
import com.fastingtracker.domain.model.FastingSession
import com.fastingtracker.domain.model.FastingSubPhase
import com.fastingtracker.domain.model.Plan
import com.fastingtracker.domain.model.PlanType
import com.fastingtracker.domain.repository.FastingSessionRepository
import com.fastingtracker.domain.repository.PlanRepository
import com.fastingtracker.domain.repository.SettingsRepository
import com.fastingtracker.domain.usecase.fasting.EndFastOutcome
import com.fastingtracker.domain.usecase.plan.CreatePlanUseCase
import com.fastingtracker.domain.usecase.plan.DeletePlanUseCase
import com.fastingtracker.domain.usecase.statistics.GetCurrentFastingProgressUseCase
import com.fastingtracker.presentation.home.HomeEffect
import com.fastingtracker.presentation.home.HomeUiState
import com.fastingtracker.presentation.home.HomeViewModel
import com.fastingtracker.review.ReviewPromptManager
import com.fastingtracker.util.TickerProvider
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val plan168 = Plan(1L, "16:8", PlanType.DAILY, 16, 8, true, Instant.now(), Instant.now())

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `emits Idle when no active session and ActiveFasting when active`() = runTest {
        val coordinator = mockk<FastingSessionCoordinator>(relaxed = true)
        val sessionRepo = mockk<FastingSessionRepository>()
        val planRepo = mockk<PlanRepository>()
        val settingsRepo = mockk<SettingsRepository>(relaxed = true)
        val progressUseCase = GetCurrentFastingProgressUseCase(sessionRepo, planRepo)
        val createPlan = mockk<CreatePlanUseCase>(relaxed = true)
        val deletePlan = mockk<DeletePlanUseCase>(relaxed = true)
        val reviewPromptManager = mockk<ReviewPromptManager>(relaxed = true)
        val ticker = mockk<TickerProvider>()

        every { sessionRepo.observeActiveSession() } returns flowOf(null)
        every { planRepo.observeAllPlans() } returns flowOf(listOf(plan168))
        every { sessionRepo.observeAllSessions() } returns flowOf(emptyList())
        every { settingsRepo.observeSelectedPlanId() } returns flowOf(1L)
        every { ticker.ticker(any()) } returns emptyFlow()

        val vm = HomeViewModel(
            coordinator, sessionRepo, planRepo, settingsRepo, progressUseCase, createPlan, deletePlan, reviewPromptManager, ticker
        )

        vm.uiState.test {
            assertTrue(awaitItem() is HomeUiState.Loading)
            val idle = awaitItem() as HomeUiState.Idle
            assertEquals("16:8", idle.selectedPlan?.name)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `start, switch plan, and end fast delegate to coordinator and emit completion summary`() = runTest {
        val coordinator = mockk<FastingSessionCoordinator>(relaxed = true)
        val sessionRepo = mockk<FastingSessionRepository>(relaxed = true)
        val planRepo = mockk<PlanRepository>(relaxed = true)
        val settingsRepo = mockk<SettingsRepository>(relaxed = true)
        val progressUseCase = GetCurrentFastingProgressUseCase(sessionRepo, planRepo)
        val createPlan = mockk<CreatePlanUseCase>(relaxed = true)
        val deletePlan = mockk<DeletePlanUseCase>(relaxed = true)
        val reviewPromptManager = mockk<ReviewPromptManager>(relaxed = true)
        val ticker = mockk<TickerProvider>()

        val now = Instant.now()
        val active = FastingSession(7L, now.minusSeconds(16L * 3600), null, 1L, FastingPhase.FASTING, null, null, null, null, now, now)
        val saved = active.copy(endTime = now, mood = 4, notes = "Great")
        val plan186 = Plan(2L, "18:6", PlanType.DAILY, 18, 6, true, now, now)

        every { sessionRepo.observeActiveSession() } returns flowOf(active)
        every { planRepo.observeAllPlans() } returns flowOf(listOf(plan168, plan186))
        every { sessionRepo.observeAllSessions() } returns flowOf(listOf(active))
        every { settingsRepo.observeSelectedPlanId() } returns flowOf(1L)
        every { ticker.ticker(any()) } returns emptyFlow()
        coEvery { planRepo.getPlanById(1L) } returns plan168
        coEvery { sessionRepo.getAllSessions() } returns listOf(saved)
        coEvery { coordinator.startFast(1L, 0L) } returns Result.success(7L)
        coEvery { coordinator.switchPlan(2L) } returns Result.success(Unit)
        coEvery { coordinator.endFast(any(), any(), any()) } returns Result.success(EndFastOutcome.Saved(saved))

        val vm = HomeViewModel(
            coordinator, sessionRepo, planRepo, settingsRepo, progressUseCase, createPlan, deletePlan, reviewPromptManager, ticker
        )

        vm.effects.test {
            vm.onStartFasting(1L, 0L)
            vm.onSelectPlan(plan186)
            vm.onEndFasting(endTime = now, mood = 4, notes = "Great")
            advanceUntilIdle()

            val effect = awaitItem() as HomeEffect.ShowCompletionSummary
            assertEquals(16L * 3600, effect.summary.durationSeconds)
            assertEquals(FastingSubPhase.KETOSIS, effect.summary.highestPhase)
            assertEquals(true, effect.summary.goalReached)
            assertEquals(1, effect.summary.updatedStreak)
            assertEquals("16:8", effect.summary.planName)
            cancelAndIgnoreRemainingEvents()
        }

        coVerify(exactly = 1) { coordinator.startFast(1L, 0L) }
        coVerify(exactly = 1) { coordinator.switchPlan(2L) }
        coVerify(exactly = 1) { coordinator.endFast(any(), 4, "Great") }
    }
}
