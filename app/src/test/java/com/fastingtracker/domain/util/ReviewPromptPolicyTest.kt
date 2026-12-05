package com.fastingtracker.domain.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewPromptPolicyTest {

    private val baseNowMillis = 1_800_000_000_000L

    @Test
    fun `rejects when completed fasts below 7`() {
        assertFalse(
            ReviewPromptPolicy.shouldPrompt(
                completedSessionsCount = 6,
                isGoalReached = true,
                mood = 4,
                nowMillis = baseNowMillis,
                lastPromptTimestampMillis = null,
                lastPromptVersion = null,
                currentAppVersion = "2.1.1"
            )
        )
    }

    @Test
    fun `rejects when goal not reached`() {
        assertFalse(
            ReviewPromptPolicy.shouldPrompt(
                completedSessionsCount = 10,
                isGoalReached = false,
                mood = 4,
                nowMillis = baseNowMillis,
                lastPromptTimestampMillis = null,
                lastPromptVersion = null,
                currentAppVersion = "2.1.1"
            )
        )
    }

    @Test
    fun `rejects when mood is tough (1)`() {
        assertFalse(
            ReviewPromptPolicy.shouldPrompt(
                completedSessionsCount = 7,
                isGoalReached = true,
                mood = 1,
                nowMillis = baseNowMillis,
                lastPromptTimestampMillis = null,
                lastPromptVersion = null,
                currentAppVersion = "2.1.1"
            )
        )
    }

    @Test
    fun `allows null mood or moods 2 through 5 at threshold`() {
        for (mood in listOf(null, 2, 3, 4, 5)) {
            assertTrue(
                "Expected eligible for mood=$mood",
                ReviewPromptPolicy.shouldPrompt(
                    completedSessionsCount = 7,
                    isGoalReached = true,
                    mood = mood,
                    nowMillis = baseNowMillis,
                    lastPromptTimestampMillis = null,
                    lastPromptVersion = null,
                    currentAppVersion = "2.1.1"
                )
            )
        }
    }

    @Test
    fun `rejects when within 90-day cooldown`() {
        val eightyNineDaysAgo = baseNowMillis - (89L * 24L * 60L * 60L * 1000L)
        assertFalse(
            ReviewPromptPolicy.shouldPrompt(
                completedSessionsCount = 12,
                isGoalReached = true,
                mood = 5,
                nowMillis = baseNowMillis,
                lastPromptTimestampMillis = eightyNineDaysAgo,
                lastPromptVersion = "2.1.0",
                currentAppVersion = "2.1.1"
            )
        )
    }

    @Test
    fun `rejects when already prompted in same app version even after 90 days`() {
        val hundredDaysAgo = baseNowMillis - (100L * 24L * 60L * 60L * 1000L)
        assertFalse(
            ReviewPromptPolicy.shouldPrompt(
                completedSessionsCount = 20,
                isGoalReached = true,
                mood = 5,
                nowMillis = baseNowMillis,
                lastPromptTimestampMillis = hundredDaysAgo,
                lastPromptVersion = "2.1.1",
                currentAppVersion = "2.1.1"
            )
        )
    }

    @Test
    fun `allows prompt when 90 days passed and app version increased`() {
        val ninetyDaysAgo = baseNowMillis - ReviewPromptPolicy.COOLDOWN_MILLIS
        assertTrue(
            ReviewPromptPolicy.shouldPrompt(
                completedSessionsCount = 15,
                isGoalReached = true,
                mood = 4,
                nowMillis = baseNowMillis,
                lastPromptTimestampMillis = ninetyDaysAgo,
                lastPromptVersion = "2.1.0",
                currentAppVersion = "2.1.1"
            )
        )
    }
}
