package com.likhtar.home.feature.cinema

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.platform.LocalContext
import coil3.request.ImageRequest
import coil3.request.transformations
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.designsystem.AmbientLights
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.catalog.TriviaStatement
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarMotion
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.rememberAmbientLights
import com.likhtar.home.core.designsystem.requestAfterFrame

/** Де стоїть Кіногра: Likhtar Play Hero (слайдер Кінозалу) чи Likhtar Play Inline (між рядами). */
internal enum class KinograPlace { Slider, Inline }

/**
 * Висота Inline-секції. На приставці 1 dp = 2 px (екран 960×540 dp): 350 dp — це ~65 % висоти,
 * ряди над і під секцією ще видно. Світло й кадр згасають до нуля ще до її меж.
 */
internal val KinograInlineHeight = 350.dp

/**
 * «Кіногра Ліхтарика» — Likhtar Play, підстиль кіновікторин (Magic Spotlight), правила —
 * docs/internal/likhtar-play-design.md. По центру постер під світлом сцени: позаду м'яко розмитий
 * кадр фільму, ореол кольорами арту, промінь згори, дуги й відблиски. Ліворуч «КІНОГРА», праворуч
 * «✦ ЛІХТАРИК», знизу назва, питання й дві рівні кнопки.
 *
 * Після відповіді висота не міняється: зона питання стає реакцією (смарагд — вгадали, корал — ні),
 * кнопки — «Далі» і «Відкрити», фокус переходить на «Далі». У простої сцена не перемальовується:
 * хвиля світла — одна, на відповідь. Світло — `drawWithCache`, розмиття — білінійне розтягування
 * кадру 160×90, без `blur`.
 *
 * Hero (у слайдері) малює лише світло: розмитий кадр на весь екран — [KinograBackdrop] під
 * слайдером. Inline несе кадр і світло у власній секції й гасить їх до її верхньої й нижньої меж.
 *
 * ← з першої кнопки й → з останньої — [onEdgeLeft]/[onEdgeRight] (слайдер гортає слайди); між
 * рядами краї просто тримають фокус, ↑ ↓ ведуть у сусідні ряди.
 */
@Composable
internal fun Kinogra(
    statement: TriviaStatement,
    /** Що людина відповіла: `null` — ще не відповіла. */
    answered: Boolean?,
    onAnswer: (Boolean) -> Unit,
    onNext: () -> Unit,
    onOpen: () -> Unit,
    firstFocus: FocusRequester,
    place: KinograPlace,
    modifier: Modifier = Modifier,
    menuFocus: FocusRequester? = null,
    onEdgeLeft: (() -> Unit)? = null,
    onEdgeRight: (() -> Unit)? = null,
) {
    val item = statement.item
    val inline = place == KinograPlace.Inline
    // Світло — з постера: у постерах чистіші фірмові кольори фільму, ніж у кадрі (той часто бурий).
    val lights = rememberAmbientLights(TmdbImages.poster(item.posterPath) ?: TmdbImages.backdropThumb(item.backdropPath))

    // Хвиля світла — лише на відповідь, побачену тут: повернення до вже відповіданої секції її не повторює.
    var armed by remember(statement.id) { mutableStateOf(answered == null) }
    val wave = remember(statement.id) { Animatable(0f) }
    val right = answered != null && answered == statement.truth
    LaunchedEffect(statement.id, answered) {
        if (answered == null) {
            armed = true
            return@LaunchedEffect
        }
        runCatching { firstFocus.requestAfterFrame() }
        if (armed && right) {
            armed = false
            wave.snapTo(0f)
            wave.animateTo(1f, androidx.compose.animation.core.tween(KinograWaveMs, easing = LikhtarMotion.StepEasing))
        }
    }

    BoxWithConstraints(
        modifier.then(if (inline) Modifier.bleed(LikhtarDimens.ScreenPadding).height(KinograInlineHeight) else Modifier.fillMaxSize()),
    ) {
        // Постер — найбільший, що вміщується над незмінною рештою (назва, питання, кнопки): Hero
        // ~175 dp у слайдері, Inline 160 dp. Колонка стоїть по центру з точними розмірами, тож центр
        // постера відомий і світло сцени цілиться в нього без вимірів.
        val poster = if (inline) {
            (maxHeight - KinoColumnRest - 30.dp).coerceIn(120.dp, 160.dp)
        } else {
            (maxHeight - KinoColumnRest).coerceIn(120.dp, 180.dp)
        }
        val top = ((maxHeight - KinoColumnRest - poster) / 2).coerceAtLeast(0.dp)
        // Верхня лінія композиції — `top`: по ній верх риски «КІНОГРА», ліхтар «ЛІХТАРИК» і найвищий кут
        // нахиленого постера (постер опущено на [KinoTiltLift], щоб правий кут не виступав над лінією).
        val spot = KinoSpot(top + KinoTiltLift + poster / 2, poster)
        if (inline) {
            // Кадр і світло — один шар, що згасає до нуля біля верхньої й нижньої меж секції: без
            // прямокутного зрізу на тлі сторінки. Локальна пляма StageBase гасить тонування сторінки.
            Box(Modifier.matchParentSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithCache {
                val mask = Brush.verticalGradient(0f to Color.Transparent, 0.2f to Color.Black, 0.8f to Color.Black, 1f to Color.Transparent)
                onDrawWithContent {
                    drawContent()
                    drawRect(mask, blendMode = BlendMode.DstIn)
                }
            }) {
                Spacer(Modifier.matchParentSize().drawWithCache {
                    val c = Offset(size.width / 2f, spot.y.toPx())
                    val rx = size.width * 0.5f
                    val pool = Brush.radialGradient(
                        0f to LikhtarColors.StageBase.copy(alpha = 0.9f),
                        0.45f to LikhtarColors.StageBase.copy(alpha = 0.6f),
                        1f to Color.Transparent,
                        center = c,
                        radius = rx,
                    )
                    onDrawBehind { ellipse(pool, c, rx, size.height * 0.62f) }
                })
                KinograSoftFrame(item, alpha = 0.26f, centerY = { spot.y.toPx() }, rx = 0.4f, ry = 0.62f, modifier = Modifier.matchParentSize())
                KinograLight(spot, lights, wave = { wave.value }, hero = false, modifier = Modifier.matchParentSize())
            }
        } else {
            KinograLight(spot, lights, wave = { wave.value }, hero = true, modifier = Modifier.matchParentSize())
        }

        KinograBrand(Modifier.align(Alignment.TopStart).padding(start = if (inline) LikhtarDimens.ScreenPadding else 0.dp, top = top))
        KinograMark(Modifier.align(Alignment.TopEnd).padding(end = if (inline) LikhtarDimens.ScreenPadding else 0.dp, top = top))

        Column(
            Modifier.align(Alignment.TopCenter).padding(top = top).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(KinoTiltLift))
            KinograPoster(statement, poster)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.height(16.dp), contentAlignment = Alignment.Center) {
                Text(
                    listOf(item.title, item.year).filter { it.isNotBlank() }.joinToString(" · "),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 12.sp, letterSpacing = 0.4.sp),
                    color = LikhtarColors.Paper.copy(alpha = 0.62f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(4.dp))
            // Питання — до ~65 % ширини екрана (620 із 960 dp).
            Box(Modifier.height(KinoZoneHeight).widthIn(max = 620.dp), contentAlignment = Alignment.Center) {
                Crossfade(targetState = answered, animationSpec = LikhtarMotion.fade(), label = "kinogra") { a ->
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        if (a == null) KinograQuestion(statement.text, hero = !inline) else KinograReaction(statement, a == statement.truth)
                    }
                }
            }
            // Більше дихання між текстом і кнопками; зона тексту стала — у питанні й реакції сітка та сама.
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                val up = menuFocus?.let { m -> Modifier.focusProperties { this.up = m } } ?: Modifier
                KinograButton(
                    label = stringResource(if (answered == null) R.string.trivia_true else R.string.trivia_next),
                    mark = if (answered == null) KinoMark.Check else KinoMark.Arrow,
                    cream = answered != null,
                    onClick = { if (answered == null) onAnswer(true) else onNext() },
                    modifier = Modifier.focusRequester(firstFocus).then(up).edge(Key.DirectionLeft, onEdgeLeft),
                )
                KinograButton(
                    label = stringResource(if (answered == null) R.string.trivia_false else R.string.trivia_open),
                    mark = if (answered == null) KinoMark.Cross else null,
                    onClick = { if (answered == null) onAnswer(false) else onOpen() },
                    modifier = up.edge(Key.DirectionRight, onEdgeRight),
                )
            }
        }
    }
}

/**
 * Розмитий кадр Hero під слайдером Кінозалу — на весь екран, замість звичайного кадру слайда: світиться
 * навколо постера й згасає до StageBase до країв і рядів унизу. Не hero-банер, а світло сцени.
 */
@Composable
internal fun KinograBackdrop(item: CatalogItem) {
    KinograSoftFrame(item, alpha = 0.3f, centerY = { size -> size.height * 0.42f }, rx = 0.56f, ry = 0.6f, modifier = Modifier.fillMaxSize())
}

/**
 * Розмиття за 0 мс на кадр: кадр декодується в 160×90 (власний ключ пам'яті — не підміняє повний кадр
 * тієї ж адреси), один раз розмивається поза UI-потоком ([SoftBlur]) і розтягується білінійно; без
 * розмиття розтягнуті 160×90 давали квадрати. М'яка еліптична віньєтка гасить кадр до нуля по краях.
 */
@Composable
private fun KinograSoftFrame(
    item: CatalogItem,
    alpha: Float,
    centerY: androidx.compose.ui.unit.Density.(Size) -> Float,
    rx: Float,
    ry: Float,
    modifier: Modifier,
) {
    val url = TmdbImages.backdropThumb(item.backdropPath) ?: TmdbImages.posterThumb(item.posterPath) ?: return
    val context = LocalContext.current
    val request = remember(url) {
        ImageRequest.Builder(context).data(url).memoryCacheKey("$url#soft").size(160, 90).transformations(SoftBlur).build()
    }
    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        filterQuality = FilterQuality.Low,
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .drawWithCache {
                val c = Offset(size.width / 2f, centerY(size))
                val r = size.width * rx
                val mask = Brush.radialGradient(0f to Color.Black, 0.45f to Color.Black.copy(alpha = 0.75f), 1f to Color.Transparent, center = c, radius = r)
                onDrawWithContent {
                    drawContent()
                    ellipse(mask, c, r, size.height * ry, BlendMode.DstIn)
                }
            },
    )
}

/** Центр постера від верху сцени й висота постера: сюди цілиться світло. */
private class KinoSpot(val y: Dp, val poster: Dp)

/**
 * Magic Spotlight: постер сам світить у простір. Згори — розсіяне світло проєктора (еліпс, без меж),
 * за контуром постера — щільне кольорове сяйво, далі — широкий м'який шлейф кольорами арту, під
 * постером — тінь, над ним — пласкький анаморфний відблиск; ледь помітні золоті дуги й іскри.
 * Жодної фігури з рівним краєм: усе — радіальні градієнти, що тануть у нуль. Кольори — [playGlow]:
 * соковиті кольори постера або холодний графіт для блідих артів. Золото — лише акценти.
 */
@Composable
private fun KinograLight(spot: KinoSpot, lights: AmbientLights, wave: () -> Float, hero: Boolean, modifier: Modifier) {
    Spacer(
        modifier.drawWithCache {
            val h = spot.poster.toPx()
            val w = h * 2f / 3f
            val c = Offset(size.width / 2f, spot.y.toPx())
            // Hero ширше й соковитіше, але тане в StageBase ще до рядів; Inline — компактне сяйво.
            val k = if (hero) 1f else 0.8f
            val projectorAt = Offset(c.x, c.y - h * 0.85f)
            val projectorRx = w * 1.5f * k
            val projector = Brush.radialGradient(
                0f to LikhtarColors.Paper.copy(alpha = if (hero) 0.07f else 0.05f),
                0.5f to LikhtarColors.Paper.copy(alpha = 0.025f),
                1f to Color.Transparent,
                center = projectorAt,
                radius = projectorRx,
            )
            val shadowAt = Offset(c.x, c.y + h * 0.12f)
            val shadowR = h * 0.72f
            val shadow = Brush.radialGradient(
                0f to LikhtarColors.StageBase.copy(alpha = 0.75f),
                0.55f to LikhtarColors.StageBase.copy(alpha = 0.4f),
                1f to Color.Transparent,
                center = shadowAt,
                radius = shadowR,
            )
            val flareY = c.y - h * 0.56f
            val flareRx = w * 1.6f
            val flare = Brush.radialGradient(
                0f to LikhtarColors.Paper.copy(alpha = 0.3f),
                0.4f to LikhtarColors.Paper.copy(alpha = 0.08f),
                1f to Color.Transparent,
                center = Offset(c.x, flareY),
                radius = flareRx,
            )
            val rimRx = w * 0.95f
            val rimRy = h * 0.74f
            val plumeRx = w * 2.6f * k
            val plumeRy = h * (if (hero) 1.25f else 1.05f)
            val arcStroke = Stroke(1.dp.toPx(), cap = StrokeCap.Round)
            val arcs = KinoArcs.map { (r0, start, sweep) ->
                val r = h * r0
                val a0 = start / 360f
                val a1 = (start + sweep) / 360f
                Triple(
                    r,
                    start to sweep,
                    Brush.sweepGradient(
                        0f to Color.Transparent,
                        a0 to Color.Transparent,
                        (a0 + a1) / 2f to LikhtarColors.Glow.copy(alpha = 0.18f),
                        a1 to Color.Transparent,
                        1f to Color.Transparent,
                        center = c,
                    ),
                )
            }
            val sparks = KinoSparks.map { (dx, dy, r) -> Triple(Offset(c.x + dx * h, c.y + dy * h), r.dp.toPx(), 0.3f + r / 18f) }
            onDrawBehind {
                val first = playGlow(lights.first)
                val second = playGlow(lights.second)
                ellipse(projector, projectorAt, projectorRx, h * 0.9f)
                // Широкий шлейф: світло арту розходиться в простір і тане до нуля. Далі від постера колір
                // наполовину холодніє до графіту: тепле світло з малою прозорістю на темному читалось бурим.
                val plume = androidx.compose.ui.graphics.lerp(second, LikhtarColors.PlayNeutral, 0.5f)
                ellipse(
                    Brush.radialGradient(
                        0f to first.copy(alpha = if (hero) 0.42f else 0.34f),
                        0.4f to plume.copy(alpha = if (hero) 0.16f else 0.12f),
                        1f to Color.Transparent,
                        center = c,
                        radius = plumeRx,
                    ),
                    c, plumeRx, plumeRy,
                )
                // Щільне сяйво одразу за контуром постера.
                ellipse(
                    Brush.radialGradient(
                        0f to first.copy(alpha = 0.9f),
                        0.55f to first.copy(alpha = 0.75f),
                        0.75f to second.copy(alpha = 0.28f),
                        1f to Color.Transparent,
                        center = c,
                        radius = rimRx,
                    ),
                    c, rimRx, rimRy,
                )
                drawCircle(shadow, radius = shadowR, center = shadowAt)
                ellipse(flare, Offset(c.x, flareY), flareRx, 3.dp.toPx())
                arcs.forEach { (r, angles, brush) ->
                    drawArc(brush, angles.first, angles.second, useCenter = false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2f, r * 2f), style = arcStroke)
                }
                sparks.forEach { (at, r, a) -> drawSpark(at, r, LikhtarColors.Glow.copy(alpha = a)) }
                val p = wave()
                if (p > 0f && p < 1f) {
                    val r = h * (0.6f + 1.3f * p)
                    drawCircle(
                        Brush.radialGradient(
                            0.55f to Color.Transparent,
                            0.9f to LikhtarColors.PlayRight.copy(alpha = 0.32f * (1f - p)),
                            1f to Color.Transparent,
                            center = c,
                            radius = r,
                        ),
                        radius = r,
                        center = c,
                    )
                }
            }
        },
    )
}

/**
 * Колір світла Play з кольору арту: насиченість 0,65–0,75 і яскравість світла, щоб синій, бірюза,
 * фіолет чи червоний звучали чисто, а не вицвітали в бурий. Арт без виразного кольору (ambient
 * повернув базу) чи майже сірий — холодний графіт [LikhtarColors.PlayNeutral], не золото.
 */
private fun playGlow(color: Color): Color {
    if (color == LikhtarColors.StageBase) return LikhtarColors.PlayNeutral
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    if (hsv[1] < 0.15f) return LikhtarColors.PlayNeutral
    hsv[1] = hsv[1].coerceIn(0.65f, 0.75f)
    hsv[2] = hsv[2].coerceAtLeast(0.8f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

/**
 * Еліптична пляма: коло [brush] радіуса [rx], стиснуте по висоті до [ry]. Звичайне світло — лише в
 * межах еліпса (без зайвої заливки), маска ([BlendMode.DstIn]) — на весь вузол.
 */
private fun DrawScope.ellipse(brush: Brush, c: Offset, rx: Float, ry: Float, blend: BlendMode = BlendMode.SrcOver) {
    val k = ry / rx
    scale(1f, k, pivot = c) {
        if (blend == BlendMode.SrcOver) {
            drawRect(brush, topLeft = Offset(c.x - rx, c.y - rx), size = Size(rx * 2f, rx * 2f))
        } else {
            drawRect(brush, topLeft = Offset(0f, c.y - c.y / k), size = Size(size.width, size.height / k), blendMode = blend)
        }
    }
}

/** Ліворуч, як Signature Accent: тонка золота риска, «КІНОГРА» і тип гри приглушеним білим. */
@Composable
private fun KinograBrand(modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.Top) {
        Box(Modifier.width(2.dp).height(34.dp).clip(RoundedCornerShape(1.dp)).background(LikhtarColors.Glow))
        Column(Modifier.padding(start = 10.dp)) {
            Text(
                stringResource(R.string.kinogra_brand),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 15.sp, letterSpacing = 3.sp),
                color = LikhtarColors.Glow,
            )
            Text(
                stringResource(R.string.kinogra_kind),
                style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp),
                color = LikhtarColors.Paper.copy(alpha = 0.7f),
            )
        }
    }
}

/** Праворуч — ліхтар і «ЛІХТАРИК» золотим. */
@Composable
private fun KinograMark(modifier: Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        // Наш знак — ліхтар, як у картці «Ліхтарик» і в меню, а не абстрактна іскра.
        com.likhtar.home.core.designsystem.LikhtarIcons.Lantern(20.dp)
        Text(
            stringResource(R.string.kinogra_mark),
            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 1.2.sp),
            color = LikhtarColors.Glow,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

/** Постер 2:3 з нахилом −2,5° і тонким золотим контуром. */
@Composable
private fun KinograPoster(statement: TriviaStatement, height: Dp) {
    Box(Modifier.size(height * 2f / 3f, height)) {
        // Без підкладеної картки: глибину дають тінь і світло з-під постера.
        val shape = RoundedCornerShape(10.dp)
        val item = statement.item
        AsyncImage(
            // Постер; немає — кроп кадру.
            model = TmdbImages.poster(item.posterPath) ?: TmdbImages.backdrop(item.backdropPath),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = -2.5f }
                .clip(shape)
                .background(LikhtarColors.StageBase)
                .border(1.dp, LikhtarColors.Glow.copy(alpha = 0.35f), shape),
        )
    }
}

@Composable
private fun KinograQuestion(text: String, hero: Boolean) {
    // Довге твердження дрібніше, щоб влізти у два рядки й не обрізатись.
    val long = text.length > 80
    Text(
        text,
        style = TextStyle(
            fontFamily = LikhtarType.Body,
            fontWeight = FontWeight.SemiBold,
            fontSize = when { long -> 19.sp; hero -> 24.sp; else -> 23.sp },
            lineHeight = when { long -> 24.sp; hero -> 30.sp; else -> 29.sp },
            letterSpacing = (-0.2).sp,
            textAlign = TextAlign.Center,
            shadow = OverviewShadow,
        ),
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun KinograReaction(statement: TriviaStatement, right: Boolean) {
    val accent = if (right) LikhtarColors.PlayRight else LikhtarColors.PlayWrong
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(28.dp).clip(CircleShape).background(accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(12.dp)) { drawMark(if (right) KinoMark.Check else KinoMark.Cross, accent, 2.dp.toPx()) }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(if (right) R.string.kinogra_right else R.string.kinogra_wrong),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 21.sp),
                color = androidx.compose.ui.graphics.lerp(LikhtarColors.Paper, accent, 0.35f),
            )
        }
        Text(
            statement.why.ifBlank { stringResource(if (right) R.string.kinogra_right_sub else R.string.kinogra_wrong_sub) },
            // З дивана: 14,5 sp і майже білий.
            style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 14.5.sp, lineHeight = 19.sp, textAlign = TextAlign.Center, shadow = OverviewShadow),
            color = Color.White.copy(alpha = 0.86f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

private enum class KinoMark { Check, Cross, Arrow }

/**
 * Широка симетрична капсула відповіді: темне скло з ледь помітним контуром, у фокусі — кремова
 * заливка з темним текстом і легким ростом ([LikhtarMotion.FocusMs] — у FocusableSurface).
 */
@Composable
private fun KinograButton(label: String, mark: KinoMark?, onClick: () -> Unit, modifier: Modifier, cream: Boolean = false) {
    FocusableSurface(
        onClick = onClick,
        modifier = modifier.size(KinoButtonWidth, KinoButtonHeight),
        // Фірмова капсула Likhtar, як ProtoButton у всьому лаунчері.
        shape = RoundedCornerShape(50),
        background = if (cream) LikhtarColors.Paper.copy(alpha = 0.92f) else LikhtarColors.StageBase.copy(alpha = 0.42f),
        focusedBackground = LikhtarColors.Paper,
        borderColor = if (cream) Color.Transparent else LikhtarColors.Paper.copy(alpha = 0.16f),
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusedScale = 1.04f,
        focusLighten = 0f,
        instantFill = true,
    ) { focused ->
        val color = if (focused || cream) LikhtarColors.BackgroundDeep else LikhtarColors.Paper
        Row(Modifier.align(Alignment.Center), verticalAlignment = Alignment.CenterVertically) {
            if (mark == KinoMark.Arrow) {
                Text(label, style = KinoButtonText, color = color)
                Icon(painterResource(com.likhtar.home.core.designsystem.R.drawable.ic_solar_arrow_right), null, tint = color, modifier = Modifier.padding(start = 8.dp).size(16.dp))
            } else {
                if (mark != null) Canvas(Modifier.padding(end = 9.dp).size(13.dp)) { drawMark(mark, color, 2.dp.toPx()) }
                Text(label, style = KinoButtonText, color = color)
            }
        }
    }
}

private fun DrawScope.drawMark(mark: KinoMark, color: Color, stroke: Float) {
    val w = size.width
    val h = size.height
    when (mark) {
        KinoMark.Check -> {
            drawLine(color, Offset(w * 0.08f, h * 0.55f), Offset(w * 0.38f, h * 0.85f), stroke, StrokeCap.Round)
            drawLine(color, Offset(w * 0.38f, h * 0.85f), Offset(w * 0.94f, h * 0.18f), stroke, StrokeCap.Round)
        }
        KinoMark.Cross -> {
            drawLine(color, Offset(w * 0.15f, h * 0.15f), Offset(w * 0.85f, h * 0.85f), stroke, StrokeCap.Round)
            drawLine(color, Offset(w * 0.85f, h * 0.15f), Offset(w * 0.15f, h * 0.85f), stroke, StrokeCap.Round)
        }
        KinoMark.Arrow -> Unit
    }
}

/** Крихітна 4-променева іскра світла. */
private fun DrawScope.drawSpark(at: Offset, r: Float, color: Color) {
    val k = r * 0.24f
    val path = Path().apply {
        moveTo(at.x, at.y - r)
        lineTo(at.x + k, at.y - k)
        lineTo(at.x + r, at.y)
        lineTo(at.x + k, at.y + k)
        lineTo(at.x, at.y + r)
        lineTo(at.x - k, at.y + k)
        lineTo(at.x - r, at.y)
        lineTo(at.x - k, at.y - k)
        close()
    }
    drawPath(path, color)
}

/** Секція між рядами — від краю до краю екрана, крізь поля колонки. */
private fun Modifier.bleed(edge: Dp): Modifier = layout { measurable, constraints ->
    val extra = (edge * 2).roundToPx()
    val placeable = measurable.measure(constraints.copy(minWidth = constraints.maxWidth + extra, maxWidth = constraints.maxWidth + extra))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

private fun Modifier.edge(key: Key, action: (() -> Unit)?): Modifier = onKeyEvent { e ->
    if (e.type == KeyEventType.KeyDown && e.key == key) {
        action?.invoke()
        // Між рядами край просто тримає фокус: ні пастки, ні стрибка вбік у сусідній вузол.
        true
    } else {
        false
    }
}

private val KinoButtonWidth = 180.dp
private val KinoButtonHeight = 41.dp
private val KinoButtonText = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)

/** Хвиля світла на правильну відповідь — одноразова. */
private const val KinograWaveMs = 420

/** Незмінна частина колонки: підйом нахилу 3 + 6 + назва 16 + 4 + зона 70 + 20 + кнопки 41. */
private val KinoColumnRest = 160.dp

/** −2,5° піднімають правий кут постера на ~2,6 dp: стільки (з запасом) постер опущено під верхню лінію. */
private val KinoTiltLift = 3.dp
private val KinoZoneHeight = 70.dp

/** Світлові дуги: радіус у висотах постера, початковий кут і розмах, градуси (0° — праворуч). */
private val KinoArcs = listOf(
    Triple(0.84f, 196f, 58f),
    Triple(0.96f, 292f, 46f),
    Triple(0.9f, 18f, 38f),
)

/** Іскри: зсув від центру постера в його висотах і радіус, dp. */
private val KinoSparks = listOf(
    Triple(-0.86f, -0.52f, 4.5f),
    Triple(0.8f, -0.6f, 3.5f),
    Triple(1.02f, 0.18f, 5f),
    Triple(-0.98f, 0.4f, 3f),
)

/**
 * Розмиття мініатюри 160×90 перед розтягуванням: три проходи box-blur радіуса 4 (≈ гаусове), поза
 * UI-потоком у конвеєрі Coil, ~1 мс один раз на кадр і кеш. Малювання — звичайний bitmap, без `blur`.
 */
internal object SoftBlur : coil3.transform.Transformation() {
    override val cacheKey = "kinogra-soft-blur-4x3"

    override suspend fun transform(input: android.graphics.Bitmap, size: coil3.size.Size): android.graphics.Bitmap {
        val w = input.width
        val h = input.height
        val a = IntArray(w * h)
        input.getPixels(a, 0, w, 0, 0, w, h)
        val b = IntArray(w * h)
        repeat(3) {
            boxBlur(a, b, w, h, 4, horizontal = true)
            boxBlur(b, a, w, h, 4, horizontal = false)
        }
        return android.graphics.Bitmap.createBitmap(a, w, h, android.graphics.Bitmap.Config.ARGB_8888)
    }
}

/** Ковзне середнє вздовж рядка чи стовпця, краї — повтором крайнього пікселя. */
private fun boxBlur(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) {
    val lines = if (horizontal) h else w
    val len = if (horizontal) w else h
    val n = 2 * r + 1
    for (line in 0 until lines) {
        fun at(i: Int): Int {
            val k = i.coerceIn(0, len - 1)
            return src[if (horizontal) line * w + k else k * w + line]
        }
        var sr = 0
        var sg = 0
        var sb = 0
        for (i in -r..r) {
            val p = at(i)
            sr += (p shr 16) and 0xFF
            sg += (p shr 8) and 0xFF
            sb += p and 0xFF
        }
        for (i in 0 until len) {
            dst[if (horizontal) line * w + i else i * w + line] = (0xFF shl 24) or ((sr / n) shl 16) or ((sg / n) shl 8) or (sb / n)
            val add = at(i + r + 1)
            val sub = at(i - r)
            sr += ((add shr 16) and 0xFF) - ((sub shr 16) and 0xFF)
            sg += ((add shr 8) and 0xFF) - ((sub shr 8) and 0xFF)
            sb += (add and 0xFF) - (sub and 0xFF)
        }
    }
}

/**
 * Той самий одноразовий розмитий фон (160×90, [SoftBlur], свій ключ пам'яті) для будь-якого арту:
 * запасна рамка вітрини тягне ним продовження постера замість чорних полів.
 */
@Composable
internal fun rememberSoftArt(url: String?): ImageRequest? {
    val context = LocalContext.current
    return remember(url) {
        url?.let { ImageRequest.Builder(context).data(it).memoryCacheKey("$it#soft").size(160, 90).transformations(SoftBlur).build() }
    }
}
