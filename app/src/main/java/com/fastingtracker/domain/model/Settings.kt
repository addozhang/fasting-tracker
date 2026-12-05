package com.fastingtracker.domain.model

/**
 * App theme preference
 */
enum class AppTheme {
    SYSTEM,
    LIGHT,
    DARK
}

/**
 * App language/locale preference (Spec v2.1.1 — 8 supported languages).
 * Note: Enum entry `CHINESE` is intentionally preserved for backward compatibility
 * with persisted DataStore values from v2.0/v2.1.
 */
enum class AppLanguage(val code: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    CHINESE("zh-Hans"),
    CHINESE_TRADITIONAL("zh-Hant"),
    JAPANESE("ja"),
    KOREAN("ko"),
    GERMAN("de"),
    SPANISH("es"),
    FRENCH("fr")
}
