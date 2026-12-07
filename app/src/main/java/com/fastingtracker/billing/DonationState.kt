package com.fastingtracker.billing

sealed class DonationState {
    data object Idle : DonationState()
    data class Error(val message: String) : DonationState()
}
