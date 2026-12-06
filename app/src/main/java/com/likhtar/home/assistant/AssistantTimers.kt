package com.likhtar.home.assistant

import android.content.Context
import android.media.AudioManager
import android.util.Log
import com.likhtar.home.HomeKeyService
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Таймер сну й нагадування асистента. Живуть у процесі лаунчера — домашній екран тримається
 * завжди.
 *
 * ponytail: таймери не переживають перезапуску процесу (оновлення APK, ребут); знадобиться —
 * AlarmManager із приймачем.
 */
object AssistantTimers {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var sleepJob: Job? = null
    /** Коли приспати (`elapsedRealtime`); 0 — таймера немає. */
    private var sleepAt = 0L

    /** Вимкнути (приспати) приставку через [minutes]; 0 — зараз. Новий таймер заміняє старий. */
    fun sleepIn(minutes: Int) = sleepAtMs(android.os.SystemClock.elapsedRealtime() + minutes.coerceAtLeast(0) * 60_000L)

    /** Кнопка пульта: таймера немає — [minutes] від зараз, є — ще [minutes] до нього. Повертає хвилини, що лишились. */
    fun addSleep(minutes: Int): Int {
        val now = android.os.SystemClock.elapsedRealtime()
        sleepAtMs(maxOf(sleepAt, now) + minutes * 60_000L)
        return sleepLeftMinutes()
    }

    /** Скасувати; `false` — і так не було. */
    fun cancelSleep(): Boolean {
        val had = sleepAt != 0L
        sleepJob?.cancel()
        sleepAt = 0L
        return had
    }

    /** Хвилин до сну, з округленням угору (19:30 → 20). */
    private fun sleepLeftMinutes(): Int = ((sleepAt - android.os.SystemClock.elapsedRealtime() + 59_999) / 60_000).toInt()

    private fun sleepAtMs(at: Long) {
        sleepJob?.cancel()
        sleepAt = at
        sleepJob = scope.launch {
            delay((at - android.os.SystemClock.elapsedRealtime()).coerceAtLeast(0))
            sleepAt = 0L
            Log.i(TAG, "таймер сну")
            HomeKeyService.sleepNow()
        }
    }

    /**
     * Нагадати [text] о [at]: «21:00» — найближчі 21:00 (сьогодні чи завтра), «+30» — через
     * 30 хвилин. Не розібрали час — `false`.
     */
    fun remind(at: String, text: String): Boolean {
        val delayMs = delayUntil(at) ?: return false
        scope.launch {
            delay(delayMs)
            Log.i(TAG, "нагадування: $text")
            HomeKeyService.showReminder(text)
        }
        return true
    }

    internal fun delayUntil(at: String, now: ZonedDateTime = ZonedDateTime.now()): Long? {
        val s = at.trim()
        if (s.startsWith("+")) return s.drop(1).trim().toLongOrNull()?.times(60_000)
        val m = Regex("""(\d{1,2})(?:[:.](\d{2}))?""").find(s) ?: return null
        val hour = m.groupValues[1].toInt()
        val minute = m.groupValues[2].ifEmpty { "0" }.toInt()
        if (hour > 23 || minute > 59) return null
        var target = now.with(LocalTime.of(hour, minute)).withSecond(0).withNano(0)
        if (!target.isAfter(now)) target = target.plusDays(1)
        return java.time.Duration.between(now, target).toMillis()
    }

    /** Гучність приставки: up | down | mute. Через HDMI-CEC система передає її телевізору. */
    fun volume(context: Context, how: String) {
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        val direction = when (how) {
            "up" -> AudioManager.ADJUST_RAISE
            "down" -> AudioManager.ADJUST_LOWER
            "mute" -> AudioManager.ADJUST_TOGGLE_MUTE
            else -> return
        }
        // Крок системи дрібний: на «гучніше» — два кроки.
        repeat(if (direction == AudioManager.ADJUST_TOGGLE_MUTE) 1 else 2) {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, direction, AudioManager.FLAG_SHOW_UI)
        }
    }

    private const val TAG = "LikhtarAssistant"
}
