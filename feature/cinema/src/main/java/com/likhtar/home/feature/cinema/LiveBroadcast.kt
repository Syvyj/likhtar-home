package com.likhtar.home.feature.cinema

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.clockTime
import com.likhtar.home.core.designsystem.rememberAmbientLights
import com.likhtar.home.core.tv.ChannelLink

/*
 * Likhtar Live · Broadcast Edition (docs/internal/likhtar-live-design.md): спільні частини ТВ Ефіру —
 * заставка каналу без арту, час і прогрес ефіру.
 */

/**
 * Broadcast Identity — канал, у передачі якого немає кадру: темна сцена StageBase, м'яке розсіяне світло
 * фірмового кольору (з палітри логотипа; блідий логотип — нейтральний графіт) і ледь помітні горизонтальні
 * хвилі мовлення, що розчиняються до країв; по центру — знак каналу (прев'ю навігатора). Підписів немає — назва каналу й статус уже стоять поруч.
 * Без анімацій і blur: контури хвиль — у кеші за розміром, колір читається у фазі малювання.
 */
@Composable
internal fun BroadcastIdentity(link: ChannelLink, modifier: Modifier = Modifier) {
    val lights = rememberAmbientLights(link.logo.ifBlank { link.mark }.ifBlank { null })
    Box(
        // Без власного тла: під нею сцена StageBase, і світло розчиняється в ній без меж прямокутника.
        modifier
            .drawWithCache {
                val c = Offset(size.width / 2f, size.height / 2f)
                val glowR = size.height * 0.62f
                // Еліпс, ширший за висоту: світло лягає смугою, як від екрана, а не плямою-прожектором.
                val stretch = (size.width / size.height).coerceIn(1f, 2.4f)
                val stroke = Stroke(1.dp.toPx())
                val waves = listOf(-0.30f, -0.16f, 0.16f, 0.30f).map { dy ->
                    Path().apply {
                        val y0 = c.y + size.height * dy
                        val amp = size.height * 0.018f
                        val steps = 48
                        for (i in 0..steps) {
                            val x = size.width * i / steps
                            val y = y0 + amp * kotlin.math.sin((x / size.width) * 2f * kotlin.math.PI.toFloat() * 1.5f + dy * 9f)
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                }
                onDrawBehind {
                    val tone = vivid(lights.first.takeUnless { it == LikhtarColors.StageBase } ?: LikhtarColors.PlayNeutral)
                    val tone2 = vivid(lights.second.takeUnless { it == LikhtarColors.StageBase } ?: tone)
                    scale(stretch, 1f, pivot = c) {
                        drawCircle(
                            Brush.radialGradient(
                                0f to tone.copy(alpha = 0.26f),
                                0.4f to tone2.copy(alpha = 0.11f),
                                0.75f to tone2.copy(alpha = 0.03f),
                                1f to Color.Transparent,
                                center = c,
                                radius = glowR,
                            ),
                            radius = glowR,
                            center = c,
                        )
                    }
                    // Хвилі тонші й тьмяніші до країв — горизонтальний градієнт, без жорстких кінців.
                    val waveBrush = Brush.horizontalGradient(
                        0f to Color.Transparent,
                        0.3f to tone.copy(alpha = 0.16f),
                        0.5f to LikhtarColors.Paper.copy(alpha = 0.10f),
                        0.7f to tone.copy(alpha = 0.16f),
                        1f to Color.Transparent,
                    )
                    waves.forEachIndexed { i, w -> drawPath(w, waveBrush, alpha = if (i == 0 || i == 3) 0.55f else 1f, style = stroke) }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        ChannelMark(link, 116.dp, 70.dp)
    }
}

/**
 * Колір світла — на повній яскравості: приглушений фірмовий (червоний, помаранчевий) на низькій прозорості
 * над StageBase давав бруд і коричневий; нейтральний (сірий) лишається нейтральним.
 */
private fun vivid(c: Color): Color {
    val max = maxOf(c.red, c.green, c.blue)
    if (max <= 0.01f) return c
    return Color(c.red / max, c.green / max, c.blue / max)
}

/**
 * Заглушка провайдера замість телепрограми («Програма відсутня» погодинно): це не EPG — ні часу, ні
 * прогресу, ні розкладу з неї не показуємо.
 */
internal fun isPlaceholderProgramme(title: String): Boolean = title.trim().trimEnd('.').lowercase() in PlaceholderTitles

private val PlaceholderTitles = setOf("програма відсутня", "программа отсутствует", "нет программы", "немає програми", "brak programu", "brak danych", "no programme", "no program", "no information")

/** Є справжня телепрограма для цієї передачі: не «голий» ефір і не заглушка провайдера. */
internal fun hasEpg(card: LiveCard): Boolean = !card.bare && card.endMillis > card.startMillis && !isPlaceholderProgramme(card.raw)

/** Час ефіру «16:30 — 20:00»; без телепрограми — `null` (нічого не вигадуємо). */
internal fun airSpan(card: LiveCard): String? =
    if (!hasEpg(card)) null else "${clockTime(card.startMillis)} — ${clockTime(card.endMillis)}"

/** Частка, що минула; лише коли передача справді йде за телепрограмою — інакше `null`, без смужки. */
internal fun airShare(card: LiveCard, now: Long): Float? {
    if (!hasEpg(card) || now !in card.startMillis..card.endMillis) return null
    return ((now - card.startMillis).toFloat() / (card.endMillis - card.startMillis)).coerceIn(0.02f, 1f)
}

/** Смужка прогресу ефіру — одна на всі місця: тонка доріжка й золото того, що минуло. */
@Composable
internal fun AirProgress(share: Float, modifier: Modifier = Modifier, height: Dp = 3.dp) {
    Box(modifier.height(height).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.14f))) {
        Box(Modifier.fillMaxWidth(share).fillMaxHeight().background(LikhtarColors.LanternAmber))
    }
}

/** Signature Accent ефіру: золота риска й назва передачі. */
@Composable
internal fun AirTitle(text: String, fontSize: androidx.compose.ui.unit.TextUnit, modifier: Modifier = Modifier, maxLines: Int = 2, minLines: Int = 1) {
    Row(modifier) {
        Box(
            Modifier
                .padding(top = (fontSize.value * 0.22f).dp, end = 12.dp)
                .width(3.dp)
                .height((fontSize.value * 0.95f).dp)
                .clip(RoundedCornerShape(50))
                .background(LikhtarColors.Accent),
        )
        Text(
            text,
            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = fontSize, lineHeight = fontSize * 1.08f, letterSpacing = (-0.3).sp),
            color = Color.White,
            maxLines = maxLines,
            minLines = minLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
