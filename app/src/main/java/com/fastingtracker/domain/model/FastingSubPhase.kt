package com.fastingtracker.domain.model

/**
 * Represents the detailed sub-phase during fasting or the eating window.
 * Used across domain, service, and notification layers to avoid hardcoded strings.
 */
enum class FastingSubPhase {
    /** Currently in eating window */
    EATING_WINDOW,
    /** Basic fasting state (< 12h) */
    FASTING,
    /** Fat burning phase (12-16h) */
    FAT_BURNING,
    /** Ketosis phase (16-18h) */
    KETOSIS,
    /** Deep ketosis phase (18-24h) */
    DEEP_KETOSIS,
    /** Autophagy phase (24-48h) */
    AUTOPHAGY,
    /** Deep autophagy phase (48-72h) */
    EXTENDED_FASTING,
    /** Extended reset phase (72h+) */
    DEEP_AUTOPHAGY;

    companion object {
        /**
         * Determine the fasting sub-phase based on elapsed fasting hours.
         * Matches SPEC 2.1 Section 3.5:
         * 0h Settling -> 12h Fat Burning -> 16h Ketosis -> 18h Deep Ketosis
         * -> 24h Autophagy -> 48h Deep Autophagy -> 72h Extended Reset.
         */
        fun fromElapsedHours(elapsedHours: Long): FastingSubPhase {
            return when {
                elapsedHours < 12 -> FASTING
                elapsedHours < 16 -> FAT_BURNING
                elapsedHours < 18 -> KETOSIS
                elapsedHours < 24 -> DEEP_KETOSIS
                elapsedHours < 48 -> AUTOPHAGY
                elapsedHours < 72 -> EXTENDED_FASTING
                else -> DEEP_AUTOPHAGY
            }
        }
    }
}
