package com.likhtar.home

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.SystemClock
import android.text.TextPaint
import android.text.TextUtils
import android.view.View
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Режим музика поверх чужого застосунку (Spotify, YouTube Music): нічний годинник, як у «Ліхтар ТБ»
 * (justplus `tv/MusicMode.Screen`, перенесено один до одного): час, смужки, виконавець і пісня —
 * тьмяно, і все переїжджає кожні 90 с, щоб нічого не випалити в панелі.
 */
internal class MusicClockView(context: Context, private val line: () -> Triple<String?, String?, Boolean>) : View(context) {
    // Тьмяний теплий сірий на чорному: видно з дивана, не світильник у кімнаті.
    private val clock = paint(104f, 0xFF5E574F.toInt(), false).apply {
        typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        textAlign = Paint.Align.CENTER
    }
    private val station = paint(28f, 0xFF6E665C.toInt(), true).apply { textAlign = Paint.Align.CENTER }
    private val song = paint(20f, 0xFF524C45.toInt(), false).apply { textAlign = Paint.Align.CENTER }
    private val bars = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF7A5E34.toInt() }
    private val r = RectF()
    private val hm = SimpleDateFormat("HH:mm", Locale.getDefault())

    init {
        setBackgroundColor(0xFF000000.toInt())
    }

    private fun dp(v: Float) = v * resources.displayMetrics.density

    private fun paint(sp: Float, color: Int, bold: Boolean) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp * resources.displayMetrics.scaledDensity
        this.color = color
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    private fun Canvas.text(s: String?, x: Float, y: Float, max: Float, p: TextPaint) {
        if (s.isNullOrEmpty() || max <= 0) return
        drawText(TextUtils.ellipsize(s, p, max, TextUtils.TruncateAt.END).toString(), x, y, p)
    }

    override fun onDraw(c: Canvas) {
        val time = hm.format(Date())
        val (name, songLine, playing) = line()
        val maxW = width * 0.6f
        val w = min(maxW, max(clock.measureText(time), max(name?.let(station::measureText) ?: 0f, songLine?.let(song::measureText) ?: 0f)))
        val barH = dp(26f)
        val barW = dp(6f)
        val barGap = dp(5f)
        val gap = dp(18f)
        val clockH = clock.textSize * 0.75f // лише цифри: під часом немає виносних
        val h = clockH + gap + barH + gap + station.textSize + (if (songLine == null) 0f else dp(10f) + song.textSize)
        val margin = width * 0.08f
        val at = drift(SystemClock.elapsedRealtime() / DRIFT_MS)
        val cx = margin + w / 2 + at[0] * max(0f, width - 2 * margin - w)
        var y = margin + at[1] * max(0f, height - 2 * margin - h)
        c.drawText(time, cx, y + clockH, clock)
        y += clockH + gap
        // Смужки гойдаються, лише поки грає; на паузі лежать низько.
        val t = SystemClock.uptimeMillis()
        val left = cx - (BARS * barW + (BARS - 1) * barGap) / 2
        for (i in 0 until BARS) {
            val k = if (playing) bar(i, t) else 0.15f
            val x = left + i * (barW + barGap)
            r.set(x, y + barH * (1 - k), x + barW, y + barH)
            c.drawRoundRect(r, barW / 2, barW / 2, bars)
        }
        y += barH + gap
        c.text(name, cx, y + station.textSize, maxW, station)
        y += station.textSize + dp(10f)
        c.text(songLine, cx, y + song.textSize, maxW, song)
        // ~10 кадрів на секунду для смужок — досить, щоб гойдались, і легко для слабкої приставки;
        // без звуку — раз на 2 с для годинника, пісні й переїзду.
        postInvalidateDelayed(if (playing) 100 else 2000)
    }

    companion object {
        const val DRIFT_MS = 90_000L
        const val BARS = 5

        /** Де стоять слова на кроці [step], частки вільного місця. Кроки золотого перетину: місця не повторюються. */
        fun drift(step: Long): FloatArray {
            val x = step * 0.6180339887
            val y = step * 0.7548776662
            return floatArrayOf((x - floor(x)).toFloat(), (y - floor(y)).toFloat())
        }

        /** Смужка [i] у мить [t], 0.15..1 висоти: не сам звук (це мікрофон), а гойдання, поки грає. */
        fun bar(i: Int, t: Long): Float {
            val a = t / 1000.0 * (2.1 + i * 0.83) + i * 1.7
            val b = t / 1000.0 * (3.4 - i * 0.37) + i * 0.9
            return (0.15 + 0.85 * abs(sin(a) * 0.6 + sin(b) * 0.4)).toFloat()
        }
    }
}
