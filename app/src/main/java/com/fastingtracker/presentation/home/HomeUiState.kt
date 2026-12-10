package com.fastingtracker.presentation.home

import androidx.annotation.StringRes
import com.fastingtracker.domain.model.FastingSubPhase
import com.fastingtracker.domain.model.Plan
import com.fastingtracker.domain.model.ShareCardPayload
import com.fastingtracker.domain.usecase.statistics.FastingProgress
import java.time.Instant

sealed class HomeUiState {
    data object Loading : HomeUiState()

    data class Idle(
        val selectedPlan: Plan?,
        val plans: List<Plan>,
        val lastEndedTime: Instant?,
        val eatingElapsedSeconds: Long,
        val eatingTargetSeconds: Long?,
        val currentStreak: Int
    ) : HomeUiState()

    data class ActiveFasting(
        val progress: FastingProgress,
        val selectedPlan: Plan?,
        val plans: List<Plan>,
        val currentStreak: Int
    ) : HomeUiState()
}

data class CompletionSummary(
    val durationSeconds: Long,
    val highestPhase: FastingSubPhase?,
    val updatedStreak: Int,
    val goalReached: Boolean,
    val planName: String,
    val completedSessionsCount: Int = 0,
    val mood: Int? = null,
    val startTime: Instant? = null,
    val endTime: Instant? = null,
    val notes: String? = null
) {
    fun toSharePayload(): ShareCardPayload.Completed {
        val resolvedEnd = endTime ?: Instant.now()
        val resolvedStart = startTime ?: resolvedEnd.minusSeconds(durationSeconds.coerceAtLeast(0L))
        return ShareCardPayload.Completed(
            planName = planName,
            startTime = resolvedStart,
            endTime = resolvedEnd,
            durationSeconds = durationSeconds,
            goalReached = goalReached,
            highestPhase = highestPhase ?: FastingSubPhase.FASTING,
            streakCount = updatedStreak,
            mood = mood,
            notes = notes
        )
    }
}

sealed interface HomeEffect {
    data class ShowMessage(@StringRes val messageRes: Int) : HomeEffect
    data class ShowPlanSwitched(val planName: String) : HomeEffect
    data class ShowCompletionSummary(val summary: CompletionSummary) : HomeEffect
    data object RequestInAppReview : HomeEffect
    data class ShowError(val message: String) : HomeEffect
}
