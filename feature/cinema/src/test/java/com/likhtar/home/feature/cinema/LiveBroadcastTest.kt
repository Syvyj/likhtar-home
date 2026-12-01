package com.likhtar.home.feature.cinema

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LiveBroadcastTest {
    @Test
    fun providerPlaceholdersAreNotEpg() {
        assertTrue(isPlaceholderProgramme("Програма відсутня"))
        assertTrue(isPlaceholderProgramme(" Brak programu. "))
        assertFalse(isPlaceholderProgramme("П'ятий елемент"))
        assertFalse(isPlaceholderProgramme("Pingwiny z Madagaskaru 2"))
    }
}
