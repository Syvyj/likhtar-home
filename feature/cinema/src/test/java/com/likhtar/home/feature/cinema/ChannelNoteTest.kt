package com.likhtar.home.feature.cinema

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChannelNoteTest {
    private fun note(n: String) = channelNote(n, "Додано %1\$s", "Доступно до %1\$s")

    @Test
    fun datesGetTheirMeaning() {
        assertEquals("Додано 15.11", note("15.11"))
        assertEquals("Доступно до 20.11", note("до 20.11"))
        assertEquals("вийде 1 грудня", note("вийде 1 грудня"))
        assertNull(note("  "))
    }
}
