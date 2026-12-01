package com.likhtar.home.core.designsystem

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Світло слайдера з кольорів кадру: живе, але не кисле; сірий кадр — без кольору. */
class CinematicFloorTest {
    private fun sl(c: Color): Pair<Float, Float> {
        val max = maxOf(c.red, c.green, c.blue)
        val min = minOf(c.red, c.green, c.blue)
        val l = (max + min) / 2f
        val d = max - min
        return (if (d == 0f) 0f else d / (1f - kotlin.math.abs(2f * l - 1f))) to l
    }

    private fun argb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    @Test fun `червоно-синій кадр — два кольори в межах`() {
        val pixels = IntArray(200) { if (it % 2 == 0) argb(230, 30, 20) else argb(20, 40, 220) }
        val lights = ambientColors(pixels)
        assertEquals(2, lights.size)
        assertTrue(lights.any { it.red > it.blue } && lights.any { it.blue > it.red })
        // Допуск на 8 біт на канал.
        lights.forEach { val (s, l) = sl(it); assertTrue("s=$s", s in 0.33f..0.62f); assertTrue("l=$l", l in 0.30f..0.47f) }
    }

    @Test fun `сірий кадр — без кольору`() {
        assertTrue(ambientColors(IntArray(100) { argb(128, 128, 128) }).isEmpty())
        // Сіро-бежевий і тіні — теж порожньо, а не жовто-оливковий.
        assertTrue(ambientColors(IntArray(100) { if (it % 2 == 0) argb(150, 140, 125) else argb(25, 22, 20) }).isEmpty())
        // Теплі обличчя й бежевий туман («Герої»): насиченість до ~0,45 — не акцент.
        assertTrue(ambientColors(IntArray(100) { if (it % 2 == 0) argb(130, 100, 75) else argb(200, 170, 130) }).isEmpty())
    }

    @Test fun `темний кадр із червоною плямою — приглушений червоний`() {
        // 85 % тіні, 5 % сіро-коричневих облич, 10 % червоного акценту.
        val pixels = IntArray(200) {
            when {
                it < 170 -> argb(40, 35, 32)
                it < 180 -> argb(150, 120, 100)
                else -> argb(140, 20, 25)
            }
        }
        val first = ambientColors(pixels).first()
        assertTrue("$first", first.red > first.green * 1.6f && first.red > first.blue * 1.6f)
        val (s, l) = sl(first)
        assertTrue("s=$s", s in 0.33f..0.62f); assertTrue("l=$l", l in 0.30f..0.47f)
    }

    @Test fun `синій кадр — синій`() {
        val first = ambientColors(IntArray(100) { if (it % 3 == 0) argb(10, 15, 40) else argb(20, 40, 200) }).first()
        assertTrue("$first", first.blue > first.red && first.blue > first.green)
    }

    @Test fun `білий і чорний затискаються`() {
        listOf(Color.White, Color.Black, Color.Yellow).forEach { c ->
            val (_, l) = sl(clampHsl(c, 0f, 0.45f, 0.08f, 0.16f))
            assertTrue("$c → l=$l", l in 0.075f..0.165f)
        }
    }
}
