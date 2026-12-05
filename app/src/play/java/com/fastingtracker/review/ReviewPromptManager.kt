package com.fastingtracker.review

import android.app.Activity
import com.google.android.play.core.review.ReviewManagerFactory
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Google Play In-App Review wrapper (play flavor only).
 * Invokes the OS-native silent review flow with zero custom dialogs and safe failure suppression.
 */
@Singleton
class ReviewPromptManager @Inject constructor() {

    fun requestReview(activity: Activity) {
        runCatching {
            val manager = ReviewManagerFactory.create(activity)
            manager.requestReviewFlow().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    runCatching {
                        manager.launchReviewFlow(activity, task.result)
                    }
                }
            }
        }
    }
}
