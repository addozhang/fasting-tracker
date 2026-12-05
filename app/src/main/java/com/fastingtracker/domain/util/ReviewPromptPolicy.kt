package com.fastingtracker.domain.util

/**
 * Deterministic eligibility evaluator for the zero-nag native in-app review prompt (SPEC.md §3.7).
 *
 * Evaluated ONLY right after the user dismisses the calm completion summary card of a newly
 * completed live fast on the phone. Never evaluated at launch, while fasting, after discarding
 * an < 1h fast, after manual log entry, or after JSON backup import.
 */
object ReviewPromptPolicy {
    const val MIN_COMPLETED_FASTS: Int = 7
    const val COOLDOWN_DAYS: Long = 90L
    const val COOLDOWN_MILLIS: Long = COOLDOWN_DAYS * 24L * 60L * 60L * 1000L
    const val TOUGH_MOOD_VALUE: Int = 1

    fun shouldPrompt(
        completedSessionsCount: Int,
        isGoalReached: Boolean,
        mood: Int?,
        nowMillis: Long,
        lastPromptTimestampMillis: Long?,
        lastPromptVersion: String?,
        currentAppVersion: String
    ): Boolean {
        if (completedSessionsCount < MIN_COMPLETED_FASTS) return false
        if (!isGoalReached) return false
        if (mood == TOUGH_MOOD_VALUE) return false
        if (lastPromptVersion != null && lastPromptVersion == currentAppVersion) return false
        if (lastPromptTimestampMillis != null && (nowMillis - lastPromptTimestampMillis) < COOLDOWN_MILLIS) {
            return false
        }
        return true
    }
}
