package com.fastingtracker.billing

import android.app.Activity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Google Play distribution no-op donation handler.
 *
 * The Play build ships with zero in-app purchases and zero Play Billing SDK
 * dependencies so the Play Store listing remains completely free of the
 * "In-app purchases" badge and `com.android.vending.BILLING` permission.
 */
@Singleton
class DonationManager @Inject constructor() {

    private val _state = MutableStateFlow<DonationState>(DonationState.Idle)
    val state: StateFlow<DonationState> = _state.asStateFlow()

    fun startDonation(@Suppress("UNUSED_PARAMETER") activity: Activity) {
        _state.value = DonationState.Idle
    }

    fun resetState() {
        _state.value = DonationState.Idle
    }

    fun destroy() = Unit
}
