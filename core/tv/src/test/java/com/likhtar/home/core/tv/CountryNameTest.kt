package com.likhtar.home.core.tv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Назви країн у налаштуваннях — мовою інтерфейсу, а не англійською з iptv-org. */
class CountryNameTest {
    @Test
    fun `код країни дає українську назву`() {
        assertEquals("Україна", countryName("ua", java.util.Locale("uk")))
        assertEquals("Польща", countryName("PL", java.util.Locale("uk")))
        assertEquals("Germany", countryName("DE", java.util.Locale.ENGLISH))
    }

    @Test
    fun `невідомий код — без назви, береться запасна`() {
        assertNull(countryName("ZZ"))
    }
}
