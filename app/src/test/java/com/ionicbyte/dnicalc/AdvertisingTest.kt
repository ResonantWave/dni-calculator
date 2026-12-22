package com.ionicbyte.dnicalc

import org.junit.Assert.*
import org.junit.Test

class AdvertisingTest {
    @Test fun calculatorAndValidatorShareBanner() {
        val dni = Screen(body = "12345678", attempt = true)
        assertFalse(Screen().bannerEligible)
        assertFalse(Screen(page = Page.CHECK, document = "123").bannerEligible)
        assertFalse(Screen(nie = true).bannerEligible)
        assertFalse(dni.copy(page = Page.GUIDE).bannerEligible)
        assertTrue(dni.bannerEligible)
        assertTrue(Screen(page = Page.CHECK, document = "B12345674").bannerEligible)
        assertTrue(Screen(nie = true, body = "X1234567", attempt = true).bannerEligible)
    }

    @Test fun interstitialNeedsThreeRestartsAndCooldown() {
        val gate = InterstitialFrequency()
        assertFalse(gate.onRestart(1, true))
        assertFalse(gate.onRestart(2, true))
        assertFalse(gate.onRestart(3, false))
        assertTrue(gate.onRestart(4, true))
        assertFalse(gate.onRestart(5, true))
        assertFalse(gate.onRestart(6, true))
        assertFalse(gate.onRestart(120003, true))
        assertTrue(gate.onRestart(120004, true))
        assertFalse(gate.onRestart(500000, true))
    }
}
