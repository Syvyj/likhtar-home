package com.likhtar.home.core.designsystem

import android.graphics.BlurMaskFilter
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Теплий ореол під карткою у фокусі — тінь прототипів `0 26px 60px -16px` бурштином:
 * прямокутник картки, звужений на 8 dp, зсунутий на 13 dp униз і розмитий на 30 dp.
 * Малюється лише під однією карткою (тією, що у фокусі), тож розмиття тут копійчане.
 * Кільце фокуса — у самій картці, щоб росло разом із нею.
 */
@Composable
fun Modifier.focusGlow(corner: Dp): Modifier {
    var focused by remember { mutableStateOf(false) }
    val glow by animateFloatAsState(if (focused) 1f else 0f, tween(180), label = "glow")
    val paint = remember { android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG) }
    // Фільтр розмиття — один на щільність екрана, а не новий у кожному draw.
    val density = androidx.compose.ui.platform.LocalDensity.current
    val blurFilter = remember(density) { with(density) { BlurMaskFilter(30.dp.toPx(), BlurMaskFilter.Blur.NORMAL) } }
    return this
        .onFocusChanged { focused = it.hasFocus }
        .drawBehind {
            if (glow <= 0f) return@drawBehind
            // До API 28 апаратне полотно BlurMaskFilter ігнорує — тоді ореолу просто немає.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return@drawBehind
            paint.color = LikhtarColors.Amber.copy(alpha = 0.55f * glow).toArgb()
            paint.maskFilter = blurFilter
            val inset = 8.dp.toPx()
            val dy = 13.dp.toPx()
            val r = corner.toPx()
            drawIntoCanvas {
                it.nativeCanvas.drawRoundRect(inset, inset + dy, size.width - inset, size.height - inset + dy, r, r, paint)
            }
        }
}


/**
 * Фокус картки вітрини: одна тонка бурштинова обводка й м'яке світіння довкола, без розмиття.
 * Світіння — кілька концентричних обводок зі спадною прозорістю (дешево на приставці, на відміну
 * від BlurMaskFilter). Малюється поза шаром картки, тож масштабується разом з нею вручну ([scale]).
 * Самій [FocusableSurface] тоді — прозоре кільце й без канта.
 */
@Composable
fun Modifier.amberFocusFrame(
    corner: Dp,
    scale: Float,
    width: Dp = AmberFrameWidth,
    glowAlpha: Float = AmberGlowAlpha,
): Modifier {
    var focused by remember { mutableStateOf(false) }
    val p by animateFloatAsState(if (focused) 1f else 0f, tween(180), label = "amberFrame")
    return this
        .onFocusChanged { focused = it.hasFocus }
        .drawWithContent {
            drawContent()
            if (p <= 0f) return@drawWithContent
            val s = 1f + (scale - 1f) * p
            val r = corner.toPx()
            scale(s) {
                val step = AmberGlowStep.toPx()
                for (i in AmberGlowRings downTo 1) {
                    val out = i * step
                    val fade = 1f - i / (AmberGlowRings + 1f)
                    drawRoundRect(
                        color = LikhtarColors.Accent.copy(alpha = glowAlpha * fade * fade * p),
                        topLeft = androidx.compose.ui.geometry.Offset(-out, -out),
                        size = androidx.compose.ui.geometry.Size(size.width + 2 * out, size.height + 2 * out),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(r + out),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = step),
                    )
                }
                val w = width.toPx()
                drawRoundRect(
                    color = LikhtarColors.Accent.copy(alpha = p),
                    topLeft = androidx.compose.ui.geometry.Offset(w / 2, w / 2),
                    size = androidx.compose.ui.geometry.Size(size.width - w, size.height - w),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(r - w / 2),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = w),
                )
            }
        }
}

private val AmberFrameWidth = 1.75.dp
private val AmberGlowStep = 1.5.dp
private const val AmberGlowRings = 10
private const val AmberGlowAlpha = 0.08f

/**
 * Єдине зовнішнє кільце фокуса тепер малює сам [FocusableSurface] (як на Головній) —
 * лишаємо функцію порожньою, щоб не було подвійних рамок на картках.
 */
@Composable
fun androidx.compose.foundation.layout.BoxScope.FocusRing(@Suppress("UNUSED_PARAMETER") focused: Boolean, @Suppress("UNUSED_PARAMETER") corner: Dp) = Unit

/** Скруглення карток сучасного прототипу: 12 dp. */
val ProtoCardCorner = 12.dp

