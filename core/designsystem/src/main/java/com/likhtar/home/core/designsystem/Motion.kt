package com.likhtar.home.core.designsystem

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween

/**
 * Likhtar Motion System: єдині таймінги й криві руху для всього застосунку.
 *
 * Один крок навігації — один рух: кадр вітрини, стрічка постерів і інфоблок рухаються в тому самому
 * темпі ([StepMs], [StepEasing]) і стартують в одному кадрі. Кожен рух переривається новим кроком і
 * продовжується з поточного стану — без черги анімацій при швидких натисканнях.
 */
object LikhtarMotion {
    /** Основний крок: кадр вітрини й стрічка постерів (зібраний, без довгого хвоста пружини ~640 мс). */
    const val StepMs = 280

    /** Прозорість у кроці: кадр вітрини, що в'їжджає й виїжджає. */
    const val FadeMs = 200

    /** Інфоблок: старий текст гасне з поточної прозорості… */
    const val InfoOutMs = 80

    /** …і новий з'являється (разом ≈ 200 мс, в межах кроку). Одночасно видно лише один текст. */
    const val InfoInMs = 130

    /**
     * Новий текст інфоблоку підставляється, коли крок «осів» стільки часу (поява закінчується разом із
     * рухом кадру). При швидкому гортанні блок лишається приглушеним і не перераховується на кожному кроці.
     */
    const val InfoSwapMs = 120

    /** Перехід кольору ambient-світла кадру. */
    const val AmbientMs = 450

    /** Перехід між сценами сторінки тайтла: знак і вкладки переїжджають, решта гасне/з'являється. */
    const val SceneMs = 420

    /** Фокус картки й заголовка ряду (ріст, кільце). */
    const val FocusMs = 200

    /** Крива кроку: швидкий старт і м'яке гальмування без розтягнутого хвоста. */
    val StepEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Крива фокуса (як була в FocusableSurface). */
    val FocusEasing: Easing = CubicBezierEasing(0.2f, 0.7f, 0.2f, 1f)

    fun <T> step(): FiniteAnimationSpec<T> = tween(StepMs, easing = StepEasing)

    fun <T> fade(): FiniteAnimationSpec<T> = tween(FadeMs, easing = StepEasing)

    fun <T> ambient(): FiniteAnimationSpec<T> = tween(AmbientMs, easing = StepEasing)

    fun <T> focus(): FiniteAnimationSpec<T> = tween(FocusMs, easing = FocusEasing)

    fun <T> scene(delayMs: Int = 0): FiniteAnimationSpec<T> = tween(SceneMs, delayMillis = delayMs, easing = StepEasing)
}
