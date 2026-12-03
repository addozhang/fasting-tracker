package com.fastingtracker.presentation.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.fastingtracker.R
import com.fastingtracker.domain.model.FastingSubPhase
import com.fastingtracker.domain.usecase.statistics.AchievementKey

data class MetabolicStageSpec(
    val hours: Int,
    val subPhase: FastingSubPhase,
    @DrawableRes val iconRes: Int,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int
)

data class MoodOption(
    val value: Int,
    @DrawableRes val iconRes: Int,
    @StringRes val labelRes: Int
)

/**
 * Single source of truth for SPEC 2.1 Organic Minimal vector icon mappings in Android UI.
 * All drawables come from the synced 28-icon `ic_ft_*.xml` vector family (zero UI emojis).
 */
object FastingVisuals {

    val ALL_METABOLIC_STAGES: List<MetabolicStageSpec> = listOf(
        MetabolicStageSpec(0, FastingSubPhase.FASTING, R.drawable.ic_ft_phase_settling, R.string.phase_settling, R.string.milestone_0h_desc),
        MetabolicStageSpec(12, FastingSubPhase.FAT_BURNING, R.drawable.ic_ft_phase_fat_burning, R.string.phase_fat_burning, R.string.milestone_12h_desc),
        MetabolicStageSpec(16, FastingSubPhase.KETOSIS, R.drawable.ic_ft_phase_ketosis, R.string.phase_ketosis, R.string.milestone_16h_desc),
        MetabolicStageSpec(18, FastingSubPhase.DEEP_KETOSIS, R.drawable.ic_ft_phase_deep_ketosis, R.string.phase_deep_ketosis, R.string.milestone_18h_desc),
        MetabolicStageSpec(24, FastingSubPhase.AUTOPHAGY, R.drawable.ic_ft_phase_autophagy, R.string.phase_autophagy, R.string.milestone_24h_desc),
        MetabolicStageSpec(48, FastingSubPhase.EXTENDED_FASTING, R.drawable.ic_ft_phase_deep_autophagy, R.string.phase_deep_autophagy, R.string.milestone_48h_desc),
        MetabolicStageSpec(72, FastingSubPhase.DEEP_AUTOPHAGY, R.drawable.ic_ft_phase_extended_reset, R.string.phase_extended_reset, R.string.milestone_72h_desc)
    )

    /** 5 major milestones displayed as clickable nodes on the 360° Hero Progress Ring. */
    val RING_MILESTONES: List<MetabolicStageSpec> = ALL_METABOLIC_STAGES.filter {
        it.hours in setOf(12, 16, 24, 48, 72)
    }

    val MOOD_OPTIONS: List<MoodOption> = listOf(
        MoodOption(1, R.drawable.ic_ft_mood_1, R.string.mood_tough),
        MoodOption(2, R.drawable.ic_ft_mood_2, R.string.mood_neutral),
        MoodOption(3, R.drawable.ic_ft_mood_3, R.string.mood_steady),
        MoodOption(4, R.drawable.ic_ft_mood_4, R.string.mood_good),
        MoodOption(5, R.drawable.ic_ft_mood_5, R.string.mood_radiant)
    )

    fun moodOption(value: Int?): MoodOption? = MOOD_OPTIONS.firstOrNull { it.value == value }

    @DrawableRes
    fun phaseIconRes(subPhase: FastingSubPhase?): Int = when (subPhase) {
        FastingSubPhase.EATING_WINDOW -> R.drawable.ic_ft_eating
        FastingSubPhase.FAT_BURNING -> R.drawable.ic_ft_phase_fat_burning
        FastingSubPhase.KETOSIS -> R.drawable.ic_ft_phase_ketosis
        FastingSubPhase.DEEP_KETOSIS -> R.drawable.ic_ft_phase_deep_ketosis
        FastingSubPhase.AUTOPHAGY -> R.drawable.ic_ft_phase_autophagy
        FastingSubPhase.EXTENDED_FASTING -> R.drawable.ic_ft_phase_deep_autophagy
        FastingSubPhase.DEEP_AUTOPHAGY -> R.drawable.ic_ft_phase_extended_reset
        else -> R.drawable.ic_ft_phase_settling
    }

    @StringRes
    fun phaseTitleRes(subPhase: FastingSubPhase?): Int = when (subPhase) {
        FastingSubPhase.EATING_WINDOW -> R.string.eating_window_label
        FastingSubPhase.FAT_BURNING -> R.string.phase_fat_burning
        FastingSubPhase.KETOSIS -> R.string.phase_ketosis
        FastingSubPhase.DEEP_KETOSIS -> R.string.phase_deep_ketosis
        FastingSubPhase.AUTOPHAGY -> R.string.phase_autophagy
        FastingSubPhase.EXTENDED_FASTING -> R.string.phase_deep_autophagy
        FastingSubPhase.DEEP_AUTOPHAGY -> R.string.phase_extended_reset
        else -> R.string.phase_settling
    }

    @DrawableRes
    fun achievementIconRes(key: AchievementKey): Int = when (key) {
        AchievementKey.FIRST_FAST -> R.drawable.ic_ft_badge_first
        AchievementKey.CLUB_16H -> R.drawable.ic_ft_phase_fat_burning
        AchievementKey.CLUB_18H -> R.drawable.ic_ft_phase_ketosis
        AchievementKey.WARRIOR_24H -> R.drawable.ic_ft_stat_longest
        AchievementKey.STREAK_7_DAYS -> R.drawable.ic_ft_badge_streak_7d
    }

    @StringRes
    fun achievementTitleRes(key: AchievementKey): Int = when (key) {
        AchievementKey.FIRST_FAST -> R.string.achievement_first_fast
        AchievementKey.CLUB_16H -> R.string.achievement_16h
        AchievementKey.CLUB_18H -> R.string.achievement_18h
        AchievementKey.WARRIOR_24H -> R.string.achievement_24h
        AchievementKey.STREAK_7_DAYS -> R.string.achievement_7d
    }
}
