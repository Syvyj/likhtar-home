package com.likhtar.home.feature.cinema

import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
import com.likhtar.home.core.designsystem.QualityBadge
import com.likhtar.home.core.designsystem.LikhtarButton
import com.likhtar.home.core.designsystem.LikhtarChip
import com.likhtar.home.core.designsystem.VoiceBadge
import androidx.compose.ui.focus.focusProperties
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.likhtar.home.core.catalog.TitleKind
import com.likhtar.home.core.catalog.opensListing
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.foundation.layout.size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.qualityLabel
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.cachedScrim
import com.likhtar.home.core.designsystem.ProtoButton
import com.likhtar.home.core.designsystem.rememberProgrammeTint
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.layout
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.sp

/**
 * Тло слайдера: кадр поточного слайда на весь екран і затемнення під текст.
 *
 * Кадр слайда — сцена, а не картинка в рамці: він іде під меню й під перший ряд, тому й
 * малюється поза скафолдом. Новий кадр заїжджає поверх старого збоку, а не перетікає: так
 * видно напрямок руху, і гортання читається як гортання.
 */
@Composable
fun SlideBackdrop(
    slide: CatalogItem?,
    forward: Boolean,
    art: String? = null,
    /** `false` — рух кадру стоїть (банер без фокуса згортається); знову `true` — рух іде далі з того ж місця. */
    moving: Boolean = true,
    /** Слайд Кіногри: замість кадру — розмитий кадр сцени [KinograBackdrop], без руху. */
    bare: (CatalogItem) -> Boolean = { false },
) {
    // Глибока темна база, а не сіре тло: чорні костюми й тіні на кадрі лишаються чорними. Колір той самий,
    // що й тло Кінозалу, але заливку лишаємо: без неї рух кадру на приставці (Mali) дорожчав — 44 к/с
    // замість 51, RenderThread +1,2 мс на кадр.
    val lights = com.likhtar.home.core.designsystem.rememberAmbientLights(slide?.let { art ?: TmdbImages.backdropThumb(it.backdropPath) })
    Box(modifier = Modifier.fillMaxSize().background(LikhtarColors.StageBase))
    slide ?: return
    AnimatedContent(
        targetState = slide,
        transitionSpec = {
            val from = if (forward) 1 else -1
            slideInHorizontally(tween(HeroSlideMs, easing = FastOutSlowInEasing)) {
                it * from
            } togetherWith fadeOut(tween(HeroSlideMs))
        },
        label = "heroArt",
    ) { shown ->
        if (bare(shown)) {
            KinograBackdrop(shown)
            return@AnimatedContent
        }
        // Рух кадру повільний (+5 % масштабу й 2 % зсуву за 12 с — кілька пікселів за секунду), тож оновлюємо
        // його раз на ~33 мс, а не щокадру: крок 0,1–0,3 px оку не видно, а рендер і CPU героя в простої —
        // удвічі менші (заміри: 46 к/с, ~60 % CPU). Без оновлення кадр не перемальовується зовсім.
        val drift = remember(shown) { androidx.compose.runtime.mutableFloatStateOf(0f) }
        LaunchedEffect(shown, moving) {
            if (!moving) return@LaunchedEffect
            // Решта шляху з тією ж швидкістю: після паузи рух не прискорюється й не починається спочатку.
            val from = drift.floatValue
            var start = -1L
            var last = -1L
            while (drift.floatValue < 1f) {
                withFrameNanos { now ->
                    if (start < 0) start = now
                    if (last < 0 || now - last >= SlideDriftStepNs) {
                        last = now
                        drift.floatValue = (from + (now - start) / 1_000_000f / SlideDriftMs).coerceAtMost(1f)
                    }
                }
            }
        }
        AsyncImage(
            // Порадник приходить із сервера й віддає лише постер: бекдропа в його
            // відповіді немає, і без фолбеку картка кандидата була порожньою плямою.
            // `art` — готова адреса найбільшого кадру, коли екран уже знає її сам
            // («Реаліті» добирає обкладинку проєкту). Інакше беремо кадр картки.
            model = art ?: TmdbImages.backdrop(shown.backdropPath) ?: TmdbImages.poster(shown.posterPath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            // Кадр слайдера — по центру вшир і ВЕРХОМ до верху: на весь екран 16:9 обрізка
            // йде по висоті, і навіть зсув -0.3 різав голови в кадрах сервісів.
            alignment = Alignment.TopCenter,
            // Кадр слайда повільно наближається й пливе вбік назустріч гортанню — жива глибина,
            // як у живих кадрів сторінки тайтла. Лише шар, без перемальовування. Кадр — на повну
            // непрозорість, без пелени поверх.
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val d = drift.floatValue
                val s = 1.04f + 0.05f * d
                scaleX = s
                scaleY = s
                translationX = size.width * 0.02f * (if (forward) -1f else 1f) * d
                transformOrigin = TransformOrigin(0.5f, 0.3f)
            },
        )
    }
    // Лише локальні затемнення: зліва — під текстовою колонкою (до ~48 % ширини), знизу — кадр
    // розчиняється в базу. Центр і права частина кадру не затемнені.
    Box(
        modifier = Modifier.fillMaxSize().drawWithCache {
            // Радіально з-під текстової колонки: темніє лише там, де текст, а не вся ліва смуга
            // від меню до рядів. Пензель — раз на розмір, а не на кожен кадр.
            val center = androidx.compose.ui.geometry.Offset(size.width * 0.14f, size.height * 0.6f)
            val radius = size.width * 0.5f
            val curtain = Brush.radialGradient(
                0.00f to LikhtarColors.StageBase.copy(alpha = 0.78f),
                0.55f to LikhtarColors.StageBase.copy(alpha = 0.45f),
                1.00f to LikhtarColors.StageBase.copy(alpha = 0f),
                center = center,
                radius = radius,
            )
            onDrawBehind { drawRect(curtain) }
        },
    )
    Box(modifier = Modifier.fillMaxSize().background(HeroBottomFade))
    // Живе кіношне світло кадру: великі м'які плями його кольорів у нижній частині сцени — під
    // назвою першого ряду й верхівками карток. Лише радіальні градієнти, без blur.
    // Власний шар: 700-мс перехід кольору перемальовує лише плями, а не кадр і завіси.
    Box(modifier = Modifier.fillMaxSize().graphicsLayer().ambientSpots(lights, top = { it.height * 0.7f }, height = { it.height * 0.5f }))
}

/**
 * 2–3 м'які плями світла кольорами кадру ([lights]) у смузі від [top] заввишки [height]: зліва, в
 * центрі й справа, прозорість 0,22–0,38. Спільне для слайдера й для світла банера під наступним рядом.
 * Пензлі будуються в `drawWithCache` і перебудовуються лише тоді, коли міняються кольори, сила чи розмір;
 * кольори й [strength] читаються тут же, у фазі малювання, — без перекомпонування викликача.
 */
internal fun Modifier.ambientSpots(
    lights: com.likhtar.home.core.designsystem.AmbientLights,
    top: androidx.compose.ui.unit.Density.(androidx.compose.ui.geometry.Size) -> Float,
    height: androidx.compose.ui.unit.Density.(androidx.compose.ui.geometry.Size) -> Float,
    strength: () -> Float = { 1f },
): Modifier = drawWithCache {
    val k = strength()
    val first = lights.first
    val second = lights.second
    val t = top(size)
    val h = height(size)
    val spots = if (k <= 0f) emptyList() else AmbientSpots.map { s ->
        val color = if (s.second) second else first
        val center = androidx.compose.ui.geometry.Offset(size.width * s.x, t + h * s.y)
        val radius = size.width * s.radius
        Triple(
            Brush.radialGradient(
                0f to color.copy(alpha = s.alpha * k),
                0.45f to color.copy(alpha = s.alpha * k * 0.55f),
                1f to color.copy(alpha = 0f),
                center = center,
                radius = radius,
            ),
            center,
            radius,
        )
    }
    onDrawBehind { spots.forEach { (brush, center, radius) -> drawCircle(brush = brush, radius = radius, center = center) } }
}

/** Неоднорідно: різні розмір, висота й сила — живе світло, а не рівна кольорова заливка. */
private val AmbientSpots = listOf(
    AmbientSpot(0.12f, 0.40f, 0.30f, false, 0.42f),
    AmbientSpot(0.43f, 0.62f, 0.20f, true, 0.34f),
    AmbientSpot(0.70f, 0.30f, 0.26f, false, 0.28f),
    AmbientSpot(0.93f, 0.70f, 0.18f, true, 0.32f),
)

/**
 * Персональне пояснення Ліхтарика — чому це людині («Ви стежите за серіалом», «Як «Dark»: кримінал»): значок
 * ліхтаря й текст бурштином, до двох рядків, без підкладки. Спільне для героя ([CinemaHero]) й інфоблоку під
 * карткою у фокусі ([CollectionRail]).
 */
@Composable
fun PersonalNote(text: String, modifier: Modifier = Modifier, fontSize: androidx.compose.ui.unit.TextUnit = 14.sp) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        com.likhtar.home.core.designsystem.LikhtarIcons.Lantern(size = 14.dp, modifier = Modifier.padding(top = 2.dp))
        Text(
            text = text,
            style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, fontSize = fontSize, lineHeight = fontSize * 1.35f, shadow = OverviewShadow),
            color = LikhtarColors.Glow,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Фірмова плашка рекомендації («Вибір Ліхтарика», «Франшиза»): бурштинова, темний текст. Стоїть
 * окремо від тексту про фільм — у верхньому правому куті банера.
 */
@Composable
fun PickPill(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, fontSize = 13.sp),
        color = LikhtarColors.BackgroundDeep,
        modifier = modifier
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
            .background(LikhtarColors.Glow)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

private class AmbientSpot(val x: Float, val y: Float, val radius: Float, val second: Boolean, val alpha: Float)

/** Низ кадру розчиняється в базу без межі — м'якше й нижче, ніж раніше: більше деталей кадру. */
private val HeroBottomFade = Brush.verticalGradient(
    0.62f to LikhtarColors.StageBase.copy(alpha = 0f),
    0.86f to LikhtarColors.StageBase.copy(alpha = 0.68f),
    1.00f to LikhtarColors.StageBase,
)

/** Скільки пливе кадр слайда: трохи довше за показ слайда, щоб рух не зупинявся на очах. */
private const val SlideDriftMs = 12_000

/** Крок оновлення руху кадру: ~30 разів на секунду (кожен другий vsync при 60 Гц). */
private const val SlideDriftStepNs = 32_000_000L

internal val OverviewShadow = androidx.compose.ui.graphics.Shadow(
    color = Color.Black.copy(alpha = 0.8f),
    blurRadius = 6f,
)

/**
 * Відповідь-пігулка.
 *
 * Обрана відповідь залита матовим білим — тим самим, що обраний канал у ТБ Ефірі. Обраність
 * і фокус тут різні речі: людина бачить свою відповідь навіть коли пішла пультом далі.
 */
@Composable
internal fun AnswerPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) = LikhtarChip(text = text, onClick = onClick, modifier = modifier, selected = selected)

internal const val HeroSlideMs = 420

/** Текст приходить після кадру, а не разом із ним — інакше він їде разом із картинкою. */
private const val HeroTextDelayMs = 160

/** Логотип героя: він і є назва, тому місця йому дається як назві, а не як підпису. */
internal val HeroLogoHeight = 100.dp

/** Ширина текстової колонки слайдера й банерів — частка ширини сторінки. */
private const val HeroColumnShare = 0.4f

/** Скільки екрана віддано героєві: решта лишається під перший ряд, який має визирати. */
const val HeroFraction = 0.74f

/**
 * Верх Кінозалу: один слайд на весь кадр.
 *
 * Тут немає ані рамки, ані сусідніх блоків — кадр уже намальований на весь екран вище,
 * а це лише текст поверх нього. Саме тому герой не «картка з описом», а сцена: око має
 * одну зупинку, а не три.
 *
 * Гортання живе на кнопці, а не окремим елементом: ← з неї гортає назад, → вперед. Кнопка
 * тут одна, тож обидва краї на ній і сходяться. Крапки під нею показують, де ми в пулі.
 */
@Composable
fun CinemaHero(
    item: CatalogItem,
    pool: List<CatalogItem>,
    watchFocus: FocusRequester,
    onWatch: (CatalogItem) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    kindLabel: String? = null,
    /** Назва без логотипа — фірмовим знаком; ТВ Ефір вимикає: там назви програм. */
    titleMark: Boolean = true,
    /** Ми САМІ бачили українську доріжку. `false` — або немає, або не питали. */
    uaAudio: Boolean = false,
    /** Куди веде ↑ з головної дії: пункт ПОТОЧНОГО розділу в меню, а не перший-ліпший. */
    menuFocus: FocusRequester? = null,
    /** Рядок під назвою замість «★ рейтинг · рік · тип» — ТВ Ефір 2 пише там канал і час. */
    meta: ((CatalogItem) -> String)? = null,
    watchLabel: ((CatalogItem) -> String)? = null,
    /** Підказка «↓ Більше добірок» праворуч на рівні крапок слайдів. */
    moreHint: String? = null,
    /** Довге OK на кнопці — «Позначити» (банер між рядами); `null` — без нього. */
    onLongWatch: (() -> Unit)? = null,
    /** Додатково на кнопку (банер: колонка стежить, коли на ній фокус). */
    watchModifier: Modifier = Modifier,
    /** Опис під метою; банер між рядами — без нього: мітка, знак, мета й кнопка. */
    showOverview: Boolean = true,
    /** Частка висоти, яку займає блок: слайдер нагорі — [HeroFraction], банер — увесь свій кадр. */
    heightFraction: Float = HeroFraction,
    /** Персональне пояснення Ліхтарика ([PersonalNote]) між метою й описом; `null` — немає. */
    note: String? = null,
    /** Кінець другого рядка мети: серія («Сезон 1 · Серія 7»). */
    metaExtra: String? = null,
    /** Друга кнопка поруч із головною («Усі серії»); тоді → з головної веде на неї, а не гортає слайди. */
    secondaryLabel: String? = null,
    onSecondary: () -> Unit = {},
    /** ←/→ з кнопки гортають слайди; `false` — стрілки йдуть далі по сторінці (герой без слайдів поруч з іншими елементами). */
    arrowsBrowse: Boolean = true,
    /** Частка ширини під колонку тексту; герой у вузькій сцені (календар) бере її всю. */
    columnShare: Float = HeroColumnShare,
) {
    val inPool = pool.indexOf(item)
    // Мітка приходить окремим запитом, пізніше за слайд, а AnimatedContent запам'ятовує
    // вміст слайда в момент появи. Звичайний параметр у нього не доходив, і «UA»
    // з'являлось лише після зміни слайда. Стан, прочитаний усередині, — доходить.
    val ua by rememberUpdatedState(uaAudio)

    // .hero прототипу: текстова колонка 860 px унизу ліворуч.
    Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(heightFraction)) {
        // Колонка — до 40 % ширини: мітка, знак, мета й кнопка разом зліва, знак не налазить на
        // обличчя в центрі кадру, а погляд не розривається між назвою й кнопкою.
        // Банер між рядами (без опису) — просторіше: більші відступи між міткою, знаком, метою й
        // кнопкою, блок сягає центру кадру, а не притиснутий донизу.
        val spread = !showOverview
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 4.dp).fillMaxWidth(columnShare),
        ) {
            // Текст приходить після кадру: якщо пустити разом, він їде з картинкою й
            // читається як зсув сторінки, а не як зміна слайда.
            AnimatedContent(
                targetState = item,
                transitionSpec = {
                    fadeIn(tween(HeroSlideMs, delayMillis = HeroTextDelayMs)) togetherWith
                        fadeOut(tween(HeroTextDelayMs))
                },
                label = "heroText",
                // Кнопка — завжди: високий знак (вузькі логотипи дістають більшу смугу) з підписом і довгим описом
                // не вміщались, і колонка стискала кнопку до нуля — фокусу не було куди стати. Тепер текст бере
                // лише те, що лишилось після кнопки, і коротшає опис.
                modifier = Modifier.weight(1f, fill = false),
            ) { shown ->
                Column {
                    // .mark: до 620×150 px, margin-bottom 26 px; чужий знак — з назвою плашкою.
                    TitleLogoArea(
                        logoPath = shown.logoPath,
                        title = shown.title,
                        height = HeroLogoHeight,
                        localTitle = true,
                        mark = titleMark,
                        widthFraction = 0.86f,
                        signature = true,
                        hiRes = true,
                        fallbackStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = LikhtarType.Body,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                            fontSize = 38.sp,
                            lineHeight = 38.sp,
                            letterSpacing = (-0.76).sp,
                        ),
                    )
                    // Мета в стилі Editorial: велика оцінка із зірками, далі «Рік · Тип» і «Мова · Якість».
                    // Свій рядок (ТВ Ефір: канал і час) — як був, одним текстом.
                    val metaModifier = Modifier.padding(top = if (spread) 18.dp else 11.dp)
                    if (meta != null) {
                        Text(
                            text = meta(shown),
                            style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, fontSize = 12.sp, shadow = OverviewShadow),
                            color = LikhtarColors.TextPrimary.copy(alpha = 0.92f),
                            modifier = metaModifier,
                        )
                    } else {
                        EditorialMeta(item = shown, kindLabel = kindLabel, ua = ua, extra = metaExtra, modifier = metaModifier)
                    }
                    note?.takeIf { it.isNotBlank() }?.let { PersonalNote(it, Modifier.padding(top = 10.dp)) }
                    // p: 26 px / 1.42, .9, 3 рядки, margin 18 px / 30 px.
                    if (!showOverview) {
                        androidx.compose.foundation.layout.Spacer(Modifier.height(30.dp))
                    } else if (shown.overview.isBlank()) {
                        // Опису немає (серія з трекера) — не порожній рядок із полями, лише відступ до кнопки.
                        androidx.compose.foundation.layout.Spacer(Modifier.height(18.dp))
                    } else androidx.compose.foundation.layout.BoxWithConstraints(Modifier.weight(1f, fill = false)) {
                        // Стільки цілих рядків, скільки вміщається над кнопкою (високий знак із підписом забирає місце):
                        // без цього останній рядок різався посередині літер, а не трикрапкою.
                        val lineDp = with(androidx.compose.ui.platform.LocalDensity.current) { 18.5.sp.toDp() }
                        val wanted = if (note.isNullOrBlank()) 3 else 2
                        val fits = if (maxHeight == androidx.compose.ui.unit.Dp.Infinity) wanted else ((maxHeight - 22.dp) / lineDp).toInt()
                        val lines = fits.coerceIn(0, wanted)
                        if (lines > 0) Text(
                            text = shown.overview,
                            style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp, lineHeight = 18.5.sp, shadow = OverviewShadow),
                            color = LikhtarColors.TextPrimary.copy(alpha = 0.9f),
                            // З поясненням Ліхтарика — два рядки: висота колонки та сама.
                            maxLines = lines,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
                        ) else androidx.compose.foundation.layout.Spacer(Modifier.height(14.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProtoButton(
                label = watchLabel?.invoke(item) ?: stringResource(R.string.cinema_watch),
                onClick = { onWatch(item) },
                onLongClick = onLongWatch,
                modifier = watchModifier
                    .focusRequester(watchFocus)
                    // Без цього пошук фокуса брав найближчий угорі пункт — «Головна», — і
                    // ↑ з героя виводило з розділу, замість повернути на його ж пункт.
                    .then(
                        if (menuFocus != null) {
                            Modifier.focusProperties { up = menuFocus }
                        } else {
                            Modifier
                        },
                    )
                    .onKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                        when (event.key) {
                            Key.DirectionRight -> if (secondaryLabel != null || !arrowsBrowse) false else { onNext(); true }
                            Key.DirectionLeft -> if (!arrowsBrowse) false else { onPrev(); true }
                            else -> false
                        }
                    },
            )
            // Друга кнопка на кадрі — скло StageBase, як на сторінці тайтла, а не теплий графіт.
            if (secondaryLabel != null) ProtoButton(label = secondaryLabel, onClick = onSecondary, icon = null, background = LikhtarColors.GlassOnArt)
            }

            // Крапки лише коли ми справді в слайдері: під підбором радника вони показували б
            // позицію, якої немає.
            if (pool.size > 1 && inPool >= 0) HeroDots(count = pool.size, active = inPool)
        }
        // Слайд-двері (франшиза, колекція) — плашкою у верхньому правому куті, як «Вибір Ліхтарика»
        // на банерах. Лише в слайдері: банер свою плашку ставить сам.
        if (pool.isNotEmpty()) HeroCornerPill(item, Modifier.align(Alignment.TopEnd).padding(top = HeroPillTop))
        // «↓ Більше добірок» — на одному рівні з крапками, праворуч.
        if (moreHint != null) {
            Text(
                text = moreHint,
                style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp),
                color = LikhtarColors.TextMuted,
                modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 2.dp),
            )
        }
    }
}

/**
 * Мета слайдера й банерів (Editorial): ліворуч оцінка — велика цифра, 5 зірок із пропорційним заповненням
 * і підпис «Рейтинг»; тонкий роздільник; праворуч «Рік · Тип» і «Мова · Якість · HDR» без рамок.
 * Немає оцінки — лише права частина; немає мови й якості — один рядок, по центру.
 * [compact] — інфоблок під рядом: оцінка дрібніша, без тіні (там рівне тло, а не кадр); [extra] —
 * підпис ряду («Netflix · 15.11», «S01E02») у кінці другого рядка.
 */
@Composable
internal fun EditorialMeta(
    item: CatalogItem,
    kindLabel: String?,
    ua: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    extra: String? = null,
    /** Сторінка тайтла: тривалість і жанри — у кінці першого рядка. */
    firstExtra: List<String> = emptyList(),
    /** Мітка якості сторінки («1080p · HDR10») замість якості з картки каталогу; `null` — з картки. */
    quality: String? = null,
) {
    val shadow = if (compact) null else OverviewShadow
    val franchise = item.opens.isNotBlank()
    val rating = item.rating.takeIf { it > 0 && !franchise }
    // Франшиза й колекція — плашкою в куті ([HeroCornerPill]), а не рядком мети.
    val first = if (franchise) "" else listOfNotNull(
        item.year.takeIf { it.isNotBlank() },
        (kindLabel ?: stringResource(if (item.kind == TitleKind.TV) R.string.cinema_kind_series else R.string.cinema_kind_movie))
            .replaceFirstChar { it.uppercase() },
    ).plus(firstExtra.filter { it.isNotBlank() }).joinToString(" · ")
    val fullHd = stringResource(R.string.cinema_meta_full_hd)
    val hd = stringResource(R.string.cinema_meta_hd)
    val dolbyVision = stringResource(R.string.cinema_meta_dolby_vision)
    val second = if (franchise) "" else listOfNotNull(
        stringResource(R.string.cinema_meta_ukrainian).takeIf { ua },
    ).plus(
        if (quality != null) {
            // Ті самі слова, що з картки: «1080p» → Full HD, «DV…» → Dolby Vision.
            quality.split("·", ",").map { it.trim() }.filter { it.isNotEmpty() }.map { q ->
                when {
                    q.startsWith("2160") || q.equals("4K", ignoreCase = true) || q.equals("UHD", ignoreCase = true) -> "4K"
                    q.startsWith("1080") -> fullHd
                    q.startsWith("720") -> hd
                    q.startsWith("DV", ignoreCase = true) -> dolbyVision
                    else -> q
                }
            }.distinct()
        } else {
            listOfNotNull(
                when {
                    item.quality >= 2160 -> "4K"
                    item.quality >= 1080 -> fullHd
                    item.quality >= 720 -> hd
                    item.quality > 0 -> "${item.quality}p"
                    else -> null
                },
                // «DV», «DV+HDR10+» → «Dolby Vision»: HDR10+ поруч уже не влазить у колонку й нічого не додає.
                com.likhtar.home.core.catalog.cleanStreamLabel(item.hdr).takeIf { it.isNotBlank() }?.let {
                    if (it.startsWith("DV", ignoreCase = true)) dolbyVision else it
                },
            )
        },
    ).plus(listOfNotNull(extra?.takeIf { it.isNotBlank() })).joinToString(" · ")
    val dim = LikhtarColors.TextPrimary
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (rating != null) {
            Text(
                text = String.format(java.util.Locale.US, "%.1f", rating),
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = LikhtarType.Body,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,
                    fontSize = if (compact) 25.sp else 28.sp,
                    lineHeight = if (compact) 25.sp else 28.sp,
                    fontFeatureSettings = "tnum",
                    shadow = shadow,
                ),
                color = LikhtarColors.Accent,
            )
            Column(modifier = Modifier.padding(start = 8.dp)) {
                RatingStars(stars = (rating / 2f).toFloat())
                Text(
                    text = stringResource(R.string.cinema_meta_rating),
                    style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 12.sp, shadow = shadow),
                    color = dim.copy(alpha = 0.76f),
                )
            }
            if (first.isNotBlank() || second.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 15.dp)
                        .size(width = 1.dp, height = 33.dp)
                        .background(dim.copy(alpha = 0.24f)),
                )
            }
        }
        Column {
            if (first.isNotBlank()) {
                Text(
                    text = first,
                    style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium, fontSize = 14.sp, shadow = shadow),
                    color = dim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (second.isNotBlank()) {
                Text(
                    text = second,
                    style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp, shadow = shadow),
                    color = dim.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** П'ять зірок, кожна заповнена своєю часткою: 3,7 → три повні, четверта на 70 %, п'ята порожня. */
@Composable
private fun RatingStars(stars: Float) {
    val style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp, lineHeight = 14.sp)
    Row {
        repeat(5) { i ->
            val fill = (stars - i).coerceIn(0f, 1f)
            Box {
                Text(StarGlyph, style = style, color = LikhtarColors.TextPrimary.copy(alpha = 0.22f))
                if (fill > 0f) {
                    Text(
                        StarGlyph,
                        style = style,
                        color = LikhtarColors.Accent,
                        modifier = Modifier.drawWithContent {
                            clipRect(right = size.width * fill) { this@drawWithContent.drawContent() }
                        },
                    )
                }
            }
        }
    }
}

private const val StarGlyph = "★"

/** «Франшиза» / «Колекція» для слайда, що веде на добірку; звичайний твір — нічого. */
@Composable
private fun HeroCornerPill(item: CatalogItem, modifier: Modifier) {
    val label = when (item.opensListing?.first) {
        com.likhtar.home.core.catalog.CatalogListingKind.FRANCHISE -> stringResource(R.string.cinema_tab_franchise)
        com.likhtar.home.core.catalog.CatalogListingKind.COLLECTION -> stringResource(R.string.cinema_badge_collection)
        null -> null
        else -> if (item.opens.isNotBlank()) stringResource(R.string.cinema_tab_franchise) else null
    }
    androidx.compose.animation.Crossfade(targetState = label, modifier = modifier, label = "heroPill") { text ->
        if (text != null) PickPill(text)
    }
}

/** Плашка слайдера від верху блоку: під рядком верхнього меню з погодою, той самий правий край. */
private val HeroPillTop = 6.dp

/** Де ми в пулі слайдів. Активна крапка ширша, а не яскравіша: це видно з дивана. */
@Composable
internal fun HeroDots(count: Int, active: Int) {
    // .dots: margin-top 30 px, gap 9 px; крапка 7 px, активна — 30 px теплим білим.
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 15.dp),
    ) {
        repeat(count) { index ->
            val on = index == active
            // Ширина читається у фазі розкладки: 300 мс переходу — лише relayout крапки, без перекомпонування.
            val w = androidx.compose.animation.core.animateDpAsState(if (on) 15.dp else 3.5.dp, tween(300), label = "dot")
            Box(
                modifier = Modifier
                    .layout { measurable, _ ->
                        val width = w.value.roundToPx()
                        val height = 3.5.dp.roundToPx()
                        val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(width, height))
                        layout(width, height) { placeable.place(0, 0) }
                    }
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (on) LikhtarColors.Paper else LikhtarColors.TextPrimary.copy(alpha = 0.32f)),
            )
        }
    }
}
