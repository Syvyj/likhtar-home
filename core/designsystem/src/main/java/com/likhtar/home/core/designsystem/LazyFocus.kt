package com.likhtar.home.core.designsystem

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.gestures.scrollBy
import kotlin.math.abs
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Прокрутка колонок рядів на ТВ — спільна для Кінозалу, Реаліті, Пошуку й Застосунків.
 *
 * Колонка сама не доганяє фокус ([NoBringIntoView]), а ряд у фокусі ставить [centerItem]:
 * з обома разом перехід між рядами йшов двома ривками — «тряска».
 */
const val PIN_TOLERANCE_PX = 2

/**
 * Поставити елемент колонки по центру вікна. Перший ряд — разом із головою сторінки.
 *
 * Лише коли він не на місці: прокрутка під пошуком фокуса дає каскад переходів.
 */
suspend fun LazyListState.centerItem(index: Int, topUntil: Int = 1) {
    if (focusedByPointer()) return
    if (index <= topUntil) {
        if (firstVisibleItemIndex == 0) {
            if (firstVisibleItemScrollOffset > PIN_TOLERANCE_PX) glideBy(-firstVisibleItemScrollOffset.toFloat())
        } else {
            scrollToItem(0)
        }
        return
    }
    var info = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
    if (info == null) {
        // Ряд за краєм (стрілку тримали): стрибок до нього, далі — уже плавно.
        scrollToItem(index)
        info = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    }
    val viewport = layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset
    var delta = info.offset - (viewport - info.size) / 2
    // Кінець колонки по центр не тягнемо: останній ряд піднімався до середини, і під ним
    // зяяла порожнеча. Низ останнього елемента — біля низу вікна, з третиною
    // нижнього запасу колонки.
    val last = layoutInfo.visibleItemsInfo.lastOrNull()
    if (last != null && last.index == layoutInfo.totalItemsCount - 1) {
        val edge = last.offset + last.size - (layoutInfo.viewportEndOffset - layoutInfo.afterContentPadding / 3)
        delta = minOf(delta, maxOf(edge, 0))
    }
    if (abs(delta) > PIN_TOLERANCE_PX) glideBy(delta.toFloat())
}

/**
 * Сітка: крутимо, лише коли картка не влазить, і рівно на стільки. Типова поведінка ТВ
 * тримає фокус на третині екрана — і перша ж картка зсувала голову франшизи з лого.
 */
@OptIn(ExperimentalFoundationApi::class)
val MinimalBringIntoView = object : BringIntoViewSpec {
    @Suppress("DEPRECATION")
    override val scrollAnimationSpec get() = LikhtarGlide
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float = when {
        offset < 0f -> offset
        offset + size > containerSize -> offset + size - containerSize
        else -> 0f
    }
}

/**
 * Список налаштувань: фокус не підходить до краю ближче за [marginPx] — рамка фокуса не
 * зрізається, а з того боку, куди йдемо, визирає сусідній пункт.
 */
@OptIn(ExperimentalFoundationApi::class)
fun edgeMarginBringIntoView(marginPx: Float) = object : BringIntoViewSpec {
    @Suppress("DEPRECATION")
    override val scrollAnimationSpec get() = LikhtarGlide
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float {
        val margin = marginPx.coerceAtMost(((containerSize - size) / 2f).coerceAtLeast(0f))
        return when {
            offset < margin -> offset - margin
            offset + size > containerSize - margin -> offset + size + margin - containerSize
            else -> 0f
        }
    }
}

/** Колонка сама не доганяє фокус — це робить пришпилення ряду. */
@OptIn(ExperimentalFoundationApi::class)
val NoBringIntoView = object : BringIntoViewSpec {
    override fun calculateScrollDistance(offset: Float, size: Float, containerSize: Float): Float = 0f
}

/**
 * Поставити ряд угорі колонки ([topPx] під верхом — повітря над назвою, коли колонка без верхнього відступу), якщо він ще не там (Кінозал, Реаліті, каталог хмарних ігор).
 * Видимий — спільним рухом [glideBy] (перебиває попередній і переймає швидкість); за краєм —
 * animateScrollToItem. Ряд уже на місці — нічого: зайва прокрутка під пошуком фокуса дає каскад.
 */
suspend fun LazyListState.pinTop(index: Int, topPx: Int = 0) {
    if (focusedByPointer()) return
    val info = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
    if (info != null && abs(info.offset - topPx) <= PIN_TOLERANCE_PX) return
    if (index == 0 && firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset <= PIN_TOLERANCE_PX) return
    if (info != null) glideBy((info.offset - topPx).toFloat()) else animateScrollToItem(index, -topPx)
}

/**
 * Затухання верху й низу прокручуваної колонки — лише з того боку, де є куди гортати: пункт,
 * що заїхав під край, тане, а не зрізається ножем. Ставити перед `verticalScroll`.
 */
fun androidx.compose.ui.Modifier.fadingEdges(
    state: androidx.compose.foundation.ScrollState,
    length: androidx.compose.ui.unit.Dp = 32.dp,
): androidx.compose.ui.Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val px = length.toPx().coerceAtMost(size.height / 2f)
        if (px <= 0f) return@drawWithContent
        val top = state.value > 0
        val bottom = state.value < state.maxValue
        if (!top && !bottom) return@drawWithContent
        val f = px / size.height
        drawRect(
            androidx.compose.ui.graphics.Brush.verticalGradient(
                0f to (if (top) androidx.compose.ui.graphics.Color.Transparent else androidx.compose.ui.graphics.Color.Black),
                f to androidx.compose.ui.graphics.Color.Black,
                1f - f to androidx.compose.ui.graphics.Color.Black,
                1f to (if (bottom) androidx.compose.ui.graphics.Color.Transparent else androidx.compose.ui.graphics.Color.Black),
            ),
            blendMode = androidx.compose.ui.graphics.BlendMode.DstIn,
        )
    }
