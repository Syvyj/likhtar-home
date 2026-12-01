package com.likhtar.home.feature.cinema

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import com.likhtar.home.core.designsystem.rememberAmbientLights
import com.likhtar.home.core.designsystem.LikhtarMotion
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.OutlineBadge
import com.likhtar.home.core.designsystem.PosterHeight
import com.likhtar.home.core.designsystem.PosterWidth
import com.likhtar.home.core.designsystem.ProtoCardCorner
import com.likhtar.home.core.designsystem.VoiceBadge
import com.likhtar.home.core.designsystem.cardSlot
import com.likhtar.home.core.designsystem.amberFocusFrame
import com.likhtar.home.core.designsystem.R as DsR

/**
 * Ряд-вітрина: на першому місці стала широка рамка, праворуч — стрічка постерів. Фокус живе в
 * рамці, стрілки міняють, хто в ній: наступний кадр в'їжджає з боку стрічки, попередній виїжджає
 * ліворуч, стрічка зсувається на одне місце. Ширина нічого не міняє — ряд не розтягується й не
 * перекомпоновується (так виглядає вітрина Netflix:
 * перша картка завжди велика, інші заїжджають у неї).
 *
 * [index] — хто в рамці; `items.size` — «Відкрити всі». Зберігається: після сторінки тайтла рамка
 * показує той самий тайтл.
 */
@Composable
internal fun ShowcaseRow(
    items: List<CatalogItem>,
    watched: Set<String>,
    uaConfirmed: Set<Int>?,
    russianAudio: Set<Int>,
    rowKey: String,
    startAtOpenAll: Boolean,
    frameModifier: Modifier,
    onIndex: (Int) -> Unit,
    onOpen: (CatalogItem) -> Unit,
    onLongOpen: ((CatalogItem) -> Unit)?,
    onOpenAll: (() -> Unit)?,
    gap: androidx.compose.ui.unit.Dp,
    /** Номер позиції в кутку рамки й постерів — топи («1») і хронології («01», [padOrder]). */
    numbered: Boolean = false,
    padOrder: Boolean = false,
    /** Статус у верхньому правому куті й прогрес по нижньому краю (полиця «Мої серіали»); `null` — без них. */
    status: ((CatalogItem) -> CardStatus?)? = null,
) {
    val orderOf: (Int) -> String? = { i -> if (!numbered) null else if (padOrder) "${i + 1}".padStart(2, '0') else "${i + 1}" }
    val last = if (onOpenAll != null) items.size else items.size - 1
    var index by rememberSaveable(rowKey) { mutableIntStateOf(if (startAtOpenAll) items.size else 0) }
    // Позначка сховала картку — рамка лишається в межах ряду.
    val at = index.coerceIn(0, last.coerceAtLeast(0))
    val report by rememberUpdatedState(onIndex)
    LaunchedEffect(at) { report(at) }
    // Поточний індекс — станом: клік, клавіші й вміст рамки читають його в момент дії, а не захоплюють
    // числом. Тоді лямбди й модифікатор рамки ті самі між кроками, і FocusableSurface не перекомпоновується
    // на кожне натискання (Compose-траси: ~7 мс на крок).
    val atState = rememberUpdatedState(at)

    val strip = rememberLazyListState(initialFirstVisibleItemIndex = (at + 1).coerceAtMost(items.size))
    // Стрічка — тим самим рухом, що й кадр у рамці (LikhtarMotion.step: однакові тривалість і крива,
    // старт в одному кадрі), а не власною пружиною animateScrollToItem. Новий крок перебиває попередній
    // (LaunchedEffect перезапускається) і веде стрічку з поточного місця — без черги.
    LaunchedEffect(at) {
        val target = (at + 1).coerceAtMost(items.size)
        val info = strip.layoutInfo
        val itemPx = info.visibleItemsInfo.firstOrNull()?.let { it.size + info.mainAxisItemSpacing }
        val steps = target - strip.firstVisibleItemIndex
        if (itemPx == null || kotlin.math.abs(steps) > StripGlideMaxSteps) {
            strip.scrollToItem(target)
        } else {
            strip.animateScrollBy((steps * itemPx - strip.firstVisibleItemScrollOffset).toFloat(), LikhtarMotion.step())
        }
    }

    // Ambient довкола рамки у фокусі: кольори кадру (ambientColors, як у слайдера), сірий кадр —
    // нейтральна база, без бурштину. Рахується лише для ряду з фокусом і з debounce на утримання.
    var focused by remember { mutableStateOf(false) }
    val lights = rememberAmbientLights(items.getOrNull(at)?.takeIf { focused }?.let(::wideCardUrl), settleMs = AmbientDebounceMs)
    val lit by androidx.compose.animation.core.animateFloatAsState(if (focused) 1f else 0f, tween(FadeMs), label = "showcaseAmbient")
    Box {
    // Ambient — окремий шар під рядом: перехід кольору (700 мс) і поява (220 мс) перемальовують лише його,
    // а не список рядів. Поява — прозорістю шару (ModulateAlpha: один градієнт, без offscreen-буфера);
    // пензель — у drawWithCache, перебудовується лише зі зміною кольорів чи розміру.
    Box(
        modifier = Modifier
            .matchParentSize()
            .graphicsLayer {
                alpha = lit
                compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
            }
            .drawWithCache {
                val first = lights.first
                val second = lights.second
                val center = Offset(FrameWidth.toPx() / 2f, size.height / 2f)
                val radius = FrameWidth.toPx() * AmbientReach
                val brush = Brush.radialGradient(
                    // Середина — під непрозорою карткою; видно те, що від її краю (~0,5) і далі.
                    0f to first.copy(alpha = 0.55f),
                    0.5f to first.copy(alpha = 0.4f),
                    0.74f to second.copy(alpha = 0.15f),
                    1f to Color.Transparent,
                    center = center,
                    radius = radius,
                )
                onDrawBehind {
                    // Еліпс: ширше, ніж вище — світло лягає довкола картки, а не на сусідні ряди.
                    scale(scaleX = 1f, scaleY = AmbientSquash, pivot = center) {
                        drawCircle(brush = brush, radius = radius, center = center)
                    }
                }
            },
    )
    // Рамка у фокусі трохи росте — між нею й стрічкою більше повітря, ніж між постерами.
    Row(
        horizontalArrangement = Arrangement.spacedBy(gap + FrameGapExtra),
        modifier = Modifier.onFocusChanged { focused = it.hasFocus },
    ) {
        val onFrameClick = remember(items, onOpen, onOpenAll) { { items.getOrNull(atState.value)?.let(onOpen) ?: onOpenAll?.invoke(); Unit } }
        val onFrameLongClick = remember(items, onLongOpen, onFrameClick) {
            // Довге OK на тайтлі, який не позначається (чи на «Відкрити всі»), — звичайне натискання, як і було.
            onLongOpen?.let { f -> { items.getOrNull(atState.value)?.takeIf { it.markable() }?.let(f) ?: onFrameClick() } }
        }
        FocusableSurface(
            onClick = onFrameClick,
            onLongClick = onFrameLongClick,
            modifier = frameModifier
                .cardSlot()
                .size(FrameWidth, PosterHeight)
                // Одна бурштинова обводка з м'яким світінням — замість кільця з кантом і розмитої тіні.
                .amberFocusFrame(ProtoCardCorner, LikhtarDimens.CardFocusScale)
                .onPreviewKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val now = atState.value
                    when (e.key) {
                        Key.DirectionRight -> { if (now < last) index = now + 1; true }
                        Key.DirectionLeft -> { if (now > 0) index = now - 1; true }
                        else -> false
                    }
                },
            shape = RoundedCornerShape(ProtoCardCorner),
            background = LikhtarColors.CardBlack,
            focusedBackground = LikhtarColors.CardBlack,
            borderColor = androidx.compose.ui.graphics.Color.Transparent,
            focusRingColor = androidx.compose.ui.graphics.Color.Transparent,
            focusShadow = false,
            focusLighten = 0f,
            focusedScale = LikhtarDimens.CardFocusScale,
        ) { _ ->
            AnimatedContent(
                targetState = atState.value,
                transitionSpec = {
                    val forward = targetState > initialState
                    val move = LikhtarMotion.step<IntOffset>()
                    // Прозорість кадру — не fadeIn/fadeOut (шар Auto з alpha < 1 малюється в offscreen-буфер),
                    // а той самий tween(FadeMs) нижче, у шарі з ModulateAlpha: кадр — одне зображення.
                    slideInHorizontally(move) { w -> if (forward) w else -w }
                        .togetherWith(slideOutHorizontally(move) { w -> if (forward) -w / 3 else w / 3 })
                        .using(SizeTransform(clip = true))
                },
                label = "showcaseFrame",
                modifier = Modifier.fillMaxSize(),
            ) { shownAt ->
                val fade = transition.animateFloat(transitionSpec = { tween(FadeMs) }, label = "frameFade") { state ->
                    if (state == androidx.compose.animation.EnterExitState.Visible) 1f else 0f
                }
                Box(
                    modifier = Modifier.fillMaxSize().graphicsLayer {
                        alpha = fade.value
                        compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.ModulateAlpha
                    },
                ) {
                    val item = items.getOrNull(shownAt)
                    if (item == null) {
                        OpenAllFace()
                    } else {
                        FrameFace(item, watched = item.id in watched, order = orderOf(shownAt), status = status?.invoke(item))
                    }
                }
            }
        }
        // У рамці «Відкрити всі» — стрічка порожня: за нею нічого немає, а краєчок плитки визирав.
        val stripAlpha by androidx.compose.animation.core.animateFloatAsState(if (at >= items.size) 0f else 1f, tween(FadeMs), label = "stripAlpha")
        LazyRow(
            state = strip,
            userScrollEnabled = false,
            modifier = Modifier.graphicsLayer { alpha = stripAlpha },
            horizontalArrangement = Arrangement.spacedBy(gap),
            // Стрічку видно й за останнім постером: рамка доходить до кінця, стрічка порожніє.
            contentPadding = androidx.compose.foundation.layout.PaddingValues(end = FrameWidth),
        ) {
            itemsIndexed(items, key = { _, item -> item.id }) { i, item ->
                StripPoster(
                    item = item,
                    order = orderOf(i),
                    ua = uaConfirmed?.contains(item.tmdbId) == true,
                    audioLabel = if (item.tmdbId in russianAudio) "RU" else "UA",
                    watched = item.id in watched,
                    status = status?.invoke(item),
                )
            }
            if (onOpenAll != null) item(key = "$rowKey-all") { StripOpenAll() }
        }
    }
    }
}

/** Кадр тайтлу в рамці — чистий, без знака назви: назва й опис — в інфоблоці під рядом. Кадру немає — постер на темному. */
@Composable
private fun FrameFace(item: CatalogItem, watched: Boolean, order: String?, status: CardStatus? = null) {
    Box(modifier = Modifier.fillMaxSize()) {
        val wide = wideCardUrl(item)
        if (wide != null) {
            AsyncImage(
                model = wide,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                alignment = wideCardAlignment(item),
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            // Кадру немає — постер у справжніх пропорціях по центру, а поля — розмите продовження його ж фону
            // (одноразовий blur Кіногри, свій ключ пам'яті), не чорні половини.
            AsyncImage(
                model = rememberSoftArt(TmdbImages.posterThumb(item.posterPath)),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 0.7f },
            )
            AsyncImage(
                model = TmdbImages.poster(item.posterPath),
                contentDescription = item.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (order != null) EditorialNumber(order, big = true, modifier = Modifier.align(Alignment.BottomStart))
        if (watched) OutlineBadge(text = "✓", filled = true, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
        status?.let { StatusOverlay(it, big = true) }
    }
}

/**
 * Редакційний номер топу чи хронології: велика цифра Display внизу ліворуч на темному спаді картки — читається
 * з дивана, без рамок і плашок; золотий фокус рамки лишається єдиним акцентом.
 */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.EditorialNumber(order: String, big: Boolean, modifier: Modifier) {
    Box(Modifier.matchParentSize().background(NumberScrim))
    Text(
        text = order,
        style = TextStyle(
            fontFamily = LikhtarType.Poster,
            fontSize = if (big) 64.sp else 44.sp,
            lineHeight = if (big) 64.sp else 44.sp,
            letterSpacing = (-1).sp,
            shadow = androidx.compose.ui.graphics.Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 2f), 10f),
        ),
        color = Color.White.copy(alpha = 0.96f),
        modifier = modifier.padding(start = if (big) 14.dp else 9.dp, bottom = if (big) 6.dp else 4.dp),
    )
}

@Composable
private fun OpenAllFace() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize(),
    ) {
        Icon(painterResource(DsR.drawable.ic_solar_widget), contentDescription = null, tint = LikhtarColors.Glow, modifier = Modifier.size(24.dp))
        Text(
            text = stringResource(R.string.cinema_open_all),
            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            color = LikhtarColors.TextPrimary,
        )
    }
}

/** Постер стрічки — без фокуса: фокус лише в рамці. */
@Composable
private fun StripPoster(
    item: CatalogItem,
    ua: Boolean,
    audioLabel: String,
    watched: Boolean,
    order: String? = null,
    modifier: Modifier = Modifier.cardSlot().size(PosterWidth, PosterHeight),
    status: CardStatus? = null,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(ProtoCardCorner))
            .background(LikhtarColors.CardBlack),
    ) {
        // Немає справжнього постера (портали, кадри) — кадр, обрізаний у постер, і назва на ньому.
        val real = hasRealPoster(item)
        AsyncImage(
            model = if (real) TmdbImages.poster(item.posterPath) else wideCardUrl(item) ?: TmdbImages.poster(item.posterPath),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            alignment = if (real) Alignment.Center else wideCardAlignment(item),
            modifier = Modifier.fillMaxSize(),
        )
        if (!real) {
            Box(
                modifier = Modifier.fillMaxSize().background(
                    StripTitleScrim,
                ),
            )
            Text(
                text = item.title,
                style = LikhtarType.Label,
                color = LikhtarColors.TextPrimary,
                maxLines = 3,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
            )
        }
        if (order != null) EditorialNumber(order, big = false, modifier = Modifier.align(Alignment.BottomStart))
        if (ua) VoiceBadge(label = audioLabel, onCard = true, modifier = Modifier.align(Alignment.TopStart).padding(6.dp))
        if (watched) OutlineBadge(text = "✓", filled = true, modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp))
        status?.let { StatusOverlay(it, big = false) }
    }
}

/** Статус картки: [accent] — бурштиновий (нова серія), інакше нейтральний; [progress] 0…1 — лінія по нижньому краю. */
data class CardStatus(val text: String, val accent: Boolean = false, val progress: Float? = null)

/** Статус — компактна плашка у верхньому правому куті; прогрес — тонка бурштинова лінія вздовж нижнього краю. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.StatusOverlay(status: CardStatus, big: Boolean) {
    Text(
        text = status.text,
        style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = if (big) 11.5.sp else 10.sp),
        color = if (status.accent) LikhtarColors.OnGlassActive else LikhtarColors.TextPrimary,
        maxLines = 1,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(if (big) 8.dp else 6.dp)
            .clip(RoundedCornerShape(LikhtarDimens.CornerPill))
            .background(if (status.accent) LikhtarColors.Accent else LikhtarColors.GlassOnArt)
            .padding(horizontal = if (big) 8.dp else 6.dp, vertical = 2.dp),
    )
    status.progress?.let { p ->
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth().height(3.dp).background(Color.White.copy(alpha = 0.18f))) {
            Box(Modifier.fillMaxWidth(p.coerceIn(0f, 1f)).fillMaxHeight().background(LikhtarColors.Accent))
        }
    }
}

/**
 * Картка сітки «Відкрити всі» — обличчя вітрини Кінозалу: широка — кадр рамки ([FrameFace]), вузька — постер
 * стрічки ([StripPoster]), фокус — та сама бурштинова рамка. Назва й опис — в інфоблоці над сіткою.
 */
@Composable
internal fun KinoGridCard(
    item: CatalogItem,
    wide: Boolean,
    width: androidx.compose.ui.unit.Dp,
    watched: Boolean,
    ua: Boolean,
    order: String?,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    FocusableSurface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .cardSlot()
            .size(width, if (wide) width * 9f / 16f else width * (PosterHeight / PosterWidth))
            .amberFocusFrame(ProtoCardCorner, LikhtarDimens.CardFocusScale),
        shape = RoundedCornerShape(ProtoCardCorner),
        background = LikhtarColors.CardBlack,
        focusedBackground = LikhtarColors.CardBlack,
        borderColor = Color.Transparent,
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusLighten = 0f,
        focusedScale = LikhtarDimens.CardFocusScale,
    ) { _ ->
        if (wide) FrameFace(item, watched = watched, order = order)
        else StripPoster(item, ua = ua, audioLabel = "UA", watched = watched, order = order, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun StripOpenAll() {
    Box(
        modifier = Modifier
            .cardSlot()
            .size(PosterWidth, PosterHeight)
            .clip(RoundedCornerShape(ProtoCardCorner))
            .background(LikhtarColors.BackgroundDeep),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(DsR.drawable.ic_solar_widget), contentDescription = null, tint = LikhtarColors.Glow, modifier = Modifier.size(20.dp))
    }
}

/** Спад під редакційним номером: лише нижня третина картки темнішає. */
private val NumberScrim = Brush.verticalGradient(0.6f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f))

/** Рамка — 16:9 на всю висоту постера. */
private val FrameWidth = PosterHeight * 16f / 9f

/** Прозорість кадру й появи світла — токен системи руху. */
private const val FadeMs = LikhtarMotion.FadeMs

/** Далі, ніж на стільки кроків (Back зі сторінки тайтла, «Відкрити всі»), стрічка стає на місце без руху. */
private const val StripGlideMaxSteps = 3
private val FrameGapExtra = 14.dp

/** Затемнення під назвою на постері без справжнього постера — один пензель, а не новий на кожну рекомпозицію. */
private val StripTitleScrim = Brush.verticalGradient(0.55f to Color.Transparent, 0.8f to LikhtarColors.Background.copy(alpha = 0.38f), 1f to LikhtarColors.Background.copy(alpha = 0.72f))

/** Радіус ambient — частка ширини рамки; сплюснення по висоті. */
private const val AmbientReach = 1.05f
private const val AmbientSquash = 0.62f

/** Debounce кольору при утриманні стрілки. */
private const val AmbientDebounceMs = 140L
