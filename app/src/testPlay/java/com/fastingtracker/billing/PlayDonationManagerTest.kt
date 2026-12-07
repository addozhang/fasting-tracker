package com.fastingtracker.billing

import android.app.Activity
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class PlayDonationManagerTest {

    @Test
    fun `play flavor donation manager stays idle with zero billing flow`() {
        val manager = DonationManager()
        val activity = mockk<Activity>(relaxed = true)

        assertEquals(DonationState.Idle, manager.state.value)
        manager.startDonation(activity)
        assertEquals(DonationState.Idle, manager.state.value)
        manager.resetState()
        assertEquals(DonationState.Idle, manager.state.value)
        manager.destroy()
    }
}
