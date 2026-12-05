package com.fastingtracker.review

import android.app.Activity
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Strict no-op review manager for the FOSS flavor.
 * Keeps FOSS 100% free of proprietary Google Play SDKs and permissions.
 */
@Singleton
class ReviewPromptManager @Inject constructor() {
    fun requestReview(activity: Activity) = Unit
}
