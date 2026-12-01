package com.likhtar.home.feature.cinema

import com.likhtar.home.core.catalog.qualityLabel

import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow

import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.text.style.TextOverflow

import com.likhtar.home.core.designsystem.RailRestore
import com.likhtar.home.core.designsystem.leave
import com.likhtar.home.core.designsystem.returnPoint
import com.likhtar.home.core.designsystem.ScrollRailTo

import androidx.compose.ui.res.stringResource
import com.likhtar.home.core.designsystem.CatalogPosterCard
import com.likhtar.home.core.designsystem.cardSlot
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import com.likhtar.home.core.designsystem.PosterHeight
import com.likhtar.home.core.designsystem.PosterWidth
import com.likhtar.home.core.designsystem.ProtoCardCorner
import com.likhtar.home.core.designsystem.focusGlow
import com.likhtar.home.core.designsystem.R as DsR
import androidx.tv.material3.Text
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarRail
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.SectionTitle
import com.likhtar.home.core.designsystem.LikhtarMotion
import kotlinx.coroutines.launch

/**
 * Типова добірка: десять карток і «Відкрити всі» в кінці ряду.
 *
 * Десять — це рівно стільки, скільки можна пройти пультом без відчуття нескінченного ряду;
 * усе інше живе в сітці за останньою карткою.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CollectionRail(
    title: String,
    items: List<CatalogItem>,
    /** [CatalogItem.id] переглянутого — галочка в кутку картки. */
    modifier: Modifier = Modifier,
    watched: Set<String> = emptySet(),
    /**
     * Позиції з підтвердженою українською доріжкою; `null` — цей ряд про озвучку не
     * питали взагалі.
     *
     * Саме `null` відрізняє «не питали» від «питали й не знайшли»: «Закладки» — власний
     * список людини, і приглушувати в ньому все лише тому, що ми туди не ходили, було б
     * брехнею про її ж вибір.
     */
    uaConfirmed: Set<Int>? = null,
    /**
     * Позиції, чия мітка має казати `RU`: української доріжки ми в них не знайшли, а
     * російську прочитали. Порожньо — у ряду чужих доріжок немає.
     */
    russianAudio: Set<Int> = emptySet(),
    /** Підпис у кутку картки: `null` — звичайний ряд. */
    note: ((CatalogItem) -> String?)? = null,
    /** Великі картки між рядами (анонси, як «Family Business» в Apple TV). */
    tall: Boolean = false,
    /** Тайтл, з якого пішли на сторінку матеріалу: його ряд і треба відновити. */
    restoreId: String? = null,
    /**
     * Повернення після Back: з тайтла — на першу картку ряду, з «Відкрити всі» — на неї
     * ([returnPoint]). [rowIndex] — номер ряду в колонці розділу.
     */
    restore: RailRestore? = null,
    rowIndex: Int = 0,
    /**
     * Якір для ↓ з меню: чіпляється до першої картки ряду незалежно від відновлення.
     *
     * Окремо від [restore], бо це різні питання. Відновлення веде туди, звідки пішли
     * на сторінку матеріалу, а якір — туди, куди меню віддає фокус зараз. Один requester
     * на два питання давав у «Реаліті» рівно проблему: фокус осідав на
     * картці за нижнім краєм екрана.
     */
    anchor: FocusRequester? = null,
    onOpen: (CatalogItem) -> Unit,
    onFocused: (CatalogItem) -> Unit,
    /** Довге OK на картці — «Позначити» (MarkPanel); `null` — без нього. Сторінки добірок дають його через [LocalLongOpen]. */
    onLongOpen: ((CatalogItem) -> Unit)? = LocalLongOpen.current,
    /** `null` — ряд не має «Відкрити всі»: за ним немає добірки, лише ці картки. */
    onOpenAll: (() -> Unit)?,
    onExitUp: (() -> Unit)? = null,
    onAnyFocus: () -> Unit = {},
    /** Вертикальні постери замість горизонтальних карток із лого. */
    posters: Boolean = false,
    /** Номер у кутку картки — «Топ-10», хронології. */
    numbered: Boolean = false,
    /** Номери двома цифрами («01») — хронологія Likhtar Saga. */
    padOrder: Boolean = false,
    /** Ширина горизонтальної картки; `null` — типова [CatalogBannerWidth]. Сторінка всесвіту рахує її від ширини екрана. */
    cardWidth: Dp? = null,
    gap: Dp = LikhtarDimens.RailGap,
    /** Персональне пояснення Ліхтарика до тайтлу ([PersonalNote] в інфоблоці під карткою у фокусі). */
    why: ((CatalogItem) -> String?)? = null,
    /** Статус і прогрес на картці вітрини ([CardStatus]) — полиця «Мої серіали». */
    status: ((CatalogItem) -> CardStatus?)? = null,
    /** Рядків опису в інфоблоці (висота під них стала); персональний рядок «Моїх серіалів» — один. */
    descriptionLines: Int = 3,
) {
    // Без «Відкрити всі» за рядом нічого немає — показуємо все, що є (сторінки добірок).
    val shown = if (onOpenAll != null) items.take(RAIL_ITEMS) else items
    val exitUp = if (onExitUp == null) {
        Modifier
    } else {
        Modifier.onKeyEvent { event ->
            if (event.type == KeyEventType.KeyDown && event.key == Key.DirectionUp) {
                onExitUp()
                true
            } else {
                false
            }
        }
    }
    // Вхід у ряд на першу картку робить сам LikhtarRail — однаково для всіх рядів.
    val railState = rememberLazyListState()
    val allKey = "all:$title"
    // «Відкрити всі» — остання в ряду і поза вікном: без прокрутки її вузла немає, і
    // запит фокуса гинув — Back кидав на початок розділу.
    val restoreFocus = restore?.focus?.takeIf { restore.index == rowIndex && restore.tile != allKey }
    // З тайтла — на першу картку, а ряд пам'ятає прокрутку: картка, з якої пішли, далеко
    // праворуч, першої немає у вікні, і фокус падав на початок розділу.
    restore?.ScrollRailTo(railState) { key ->
        when {
            key == allKey -> shown.size
            key == null && restoreFocus != null && items.any { it.id == restoreId } -> 0
            else -> -1
        }
    }
    // Опис під рядом — стан самого ряду, а не екрана: на кожну стрілку перемальовується лише
    // цей текст, а не Кінозал з усіма рядами. Із затримкою: поки тримають
    // стрілку, опис не мигає на кожній картці.
    var rowFocused by remember { mutableStateOf(false) }
    // Ряд тайтлів — вітрина з рамкою (ShowcaseRow): постери, колишні банери, топи й хронології (номер — у кутку
    // рамки й постерів). Анонси (tall) і стоси колекцій — звичайний ряд.
    val showcase = !tall && shown.none { it.opens.isNotBlank() }
    var showIndex by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    // Смуга й опис — у будь-якому ряду тайтлів (постери, банери, анонси); стоси колекцій описати нічим.
    val describable = shown.any { it.opens.isBlank() }
    // Тайтл у фокусі ряду. Тіло ряду його не читає (лише інфоблок і прогрів кадрів): інакше весь ряд разом
    // із рамкою перекомпоновувався б на кожне натискання.
    var pending by remember { mutableStateOf<CatalogItem?>(null) }
    // Кадри широкої картки — наперед, на картку у фокусі й три наступні: інакше кадр
    // довантажувався вже на очах і підмінявся за секунду.
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(posters, shown) {
        if (!posters) return@LaunchedEffect
        androidx.compose.runtime.snapshotFlow { pending to rowFocused }.collect { (p, focusedNow) ->
            val at = p?.let { item -> shown.indexOfFirst { it.id == item.id } } ?: if (focusedNow) 0 else -1
            if (at < 0) return@collect
            val loader = coil3.SingletonImageLoader.get(context)
            shown.drop(at).take(PrefetchAhead).mapNotNull(::wideCardUrl).forEach { url ->
                loader.enqueue(coil3.request.ImageRequest.Builder(context).data(url).build())
            }
        }
    }
    // Світло ряду з фокусом — ambient довкола рамки вітрини (ShowcaseRow): радіальне, гасне в усі боки,
    // без прямокутної заливки й горизонтальних меж між рядами.
    Column(
        // Власний шар ряду: коли колонка рухається (згортання банера, ↑/↓), ряд лише зсувається шаром, а не
        // перезаписує весь свій вміст щокадру (Compose-траси: запис малювання ~10 мс/кадр на згортанні).
        modifier = modifier.graphicsLayer().onFocusChanged { rowFocused = it.hasFocus },
    ) {
        // Поверх ряду: розкрите віяло стосу колекцій у фокусі налазить на заголовок.
        // Простір під назвою: картка у фокусі росте вгору й інакше підпирала заголовок.
        SectionTitle(text = title, active = rowFocused, modifier = Modifier.zIndex(1f).padding(bottom = TitleGap))
        if (showcase) {
            ShowcaseRow(
                items = shown,
                watched = watched,
                uaConfirmed = uaConfirmed,
                russianAudio = russianAudio,
                rowKey = title,
                startAtOpenAll = restore?.tile == allKey,
                frameModifier = Modifier
                    .then(if (restoreFocus != null && items.any { it.id == restoreId }) Modifier.focusRequester(restoreFocus) else Modifier)
                    .then(if (anchor != null) Modifier.focusRequester(anchor) else Modifier)
                    .then(if (restore != null && restore.tile == allKey) Modifier.returnPoint(restore, allKey, rowIndex, onAnyFocus) else Modifier)
                    .then(exitUp)
                    .onFocusChanged {
                        if (!it.isFocused) return@onFocusChanged
                        if (restoreFocus != null) restore.landed = true
                        shown.getOrNull(showIndex)?.let(onFocused) ?: onAnyFocus()
                    },
                onIndex = { i ->
                    showIndex = i
                    val item = shown.getOrNull(i)
                    pending = item
                    if (rowFocused) item?.let(onFocused) ?: onAnyFocus()
                },
                onOpen = onOpen,
                onLongOpen = onLongOpen,
                onOpenAll = onOpenAll?.let { f -> { restore?.leave(allKey); f() } },
                gap = gap,
                numbered = numbered,
                padOrder = padOrder,
                status = status,
            )
        } else LikhtarRail(state = railState, gap = gap, pinFocus = true) {
            itemsIndexed(shown, key = { _, item -> item.id }) { index, item ->
                // Запас під збільшення з УСІХ боків: картка росте на 10%, і без цього
                // поля вона не тільки налазила на сусідні, а й вилазила за межі свого
                // ряду — Compose підкручував список, щоб її показати, і разом із нею
                // повертався попередній ряд.
                val cardModifier = Modifier
                        .cardSlot()
                        // Повертаємось на ПЕРШУ картку ряду, а не на ту, яку відкривали:
                        // щоб стати на конкретну, довелося б перенаправляти вхід у ряд, а
                        // це ламало рух вгору-вниз — фокус стрибав на запамʼятану картку
                        // замість першої.
                        .then(
                            if (index == 0 && restoreFocus != null && items.any { it.id == restoreId }) {
                                Modifier.focusRequester(restoreFocus)
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (index == 0 && anchor != null) Modifier.focusRequester(anchor) else Modifier,
                        )
                        .then(exitUp)
                        // Пам'ять фокуса сторінки добірки; у розділах її немає — модифікатор порожній.
                        .remembered("i:${item.id}")
                        .onFocusChanged {
                            if (!it.isFocused) return@onFocusChanged
                            pending = item
                            onFocused(item)
                            if (index == 0 && restoreFocus != null) restore.landed = true
                        }
                if (item.opens.isNotBlank()) {
                    // Колекція (стос) замість тайтла — сторінки стрімінгів і всесвітів.
                    CollectionCard(item = item, onClick = { onOpen(item) }, modifier = cardModifier)
                } else if (posters) {
                    CatalogPosterCard(
                        title = item.title,
                        year = item.year,
                        posterUrl = TmdbImages.poster(item.posterPath),
                        rating = item.rating,
                        onClick = { onOpen(item) },
                        onLongClick = onLongOpen?.takeIf { item.markable() }?.let { f -> { f(item) } },
                        order = if (numbered) index + 1 else null,
                        orderPadded = padOrder,
                        watched = item.id in watched,
                        uaAudio = uaConfirmed?.contains(item.tmdbId),
                        audioLabel = if (item.tmdbId in russianAudio) "RU" else "UA",
                        overlayTitle = item.logoPath == null && !hasRealPoster(item),
                        modifier = cardModifier,
                    )
                } else if (tall) {
                    CatalogTallCard(
                        item = item,
                        onClick = { onOpen(item) },
                        uaAudio = uaConfirmed?.contains(item.tmdbId),
                        note = note?.invoke(item),
                        onLongClick = onLongOpen?.takeIf { item.markable() }?.let { f -> { f(item) } },
                        modifier = cardModifier,
                    )
                } else {
                    CatalogBannerCard(
                        item = item,
                        onClick = { onOpen(item) },
                        width = cardWidth ?: CatalogBannerWidth,
                        order = if (numbered) index + 1 else null,
                        watched = item.id in watched,
                        uaAudio = uaConfirmed?.contains(item.tmdbId),
                        audioLabel = if (item.tmdbId in russianAudio) "RU" else "UA",
                        note = note?.invoke(item),
                        onLongClick = onLongOpen?.takeIf { item.markable() }?.let { f -> { f(item) } },
                        modifier = cardModifier,
                    )
                }
            }
            if (onOpenAll != null) {
                item(key = "$title-all") {
                    OpenAllCard(
                        poster = posters,
                        tall = tall,
                        width = cardWidth,
                        onClick = {
                            restore?.leave(allKey)
                            onOpenAll()
                        },
                        modifier = (if (restore != null) {
                            Modifier.returnPoint(restore, allKey, rowIndex, onAnyFocus)
                        } else {
                            Modifier.onFocusChanged { if (it.isFocused) onAnyFocus() }
                        }).onFocusChanged { if (it.isFocused) pending = null }.remembered(allKey),
                    )
                }
            }
        }
        // Лише в рядах постерів (там картка розгортається в кадр) і лише в ряду з фокусом:
        // смуга з'являється на ↑/↓, коли колонка й так перебудовується, а на ←/→ міняється текст.
        if (describable && rowFocused) {
            RowDescription(
                target = { pending },
                rail = railState.takeUnless { showcase },
                // Ряд без описів (стрічки сервісів) — блок без місця під опис, без порожнечі під ним.
                height = if (shown.any { it.overview.isNotBlank() }) DescriptionMetaHeight + 9.dp + DescriptionLine * descriptionLines else DescriptionMetaHeight,
                ua = { d -> d.tmdbId !in russianAudio && uaConfirmed?.contains(d.tmdbId) == true },
                // Російська доріжка — словом у рядку мети: глядач має знати, що вмикає, ще до OK.
                extra = { d -> listOfNotNull("RU".takeIf { d.tmdbId in russianAudio }, note?.invoke(d)).joinToString(" · ") },
                why = { d -> why?.invoke(d) },
                lines = descriptionLines,
            )
        }
    }
}

/**
 * Інфоблок під карткою у фокусі: назва в стилі Signature Accent, компактна Editorial-мета й до трьох
 * рядків опису. Висота стала (ряди нижче не стрибають), ширина — ~58 % екрана.
 */
@Composable
internal fun RowDescription(
    target: () -> CatalogItem?,
    rail: androidx.compose.foundation.lazy.LazyListState?,
    height: Dp,
    ua: (CatalogItem) -> Boolean,
    extra: (CatalogItem) -> String,
    why: (CatalogItem) -> String? = { null },
    /** Рядків опису; з поясненням [why] — на рядок менше. */
    lines: Int = 3,
) {
    val target = target()
    // Перехід без «привидів»: одночасно видно лише один текст. Старий гасне з поточної прозорості
    // (LikhtarMotion.InfoOutMs), потім підставляється новий і з'являється (InfoInMs). Новий крок посеред
    // переходу просто перенаправляє його — без черги й без накладання двох описів.
    var item by remember { mutableStateOf(target) }
    val alpha = remember { androidx.compose.animation.core.Animatable(1f) }
    LaunchedEffect(target?.id) {
        if (target?.id != item?.id) {
            // Гасне одразу, а підставляється, лише коли крок осів: при 6 натисканнях на секунду опис не
            // перекомпоновується й не розкладається наново на кожному з них.
            kotlinx.coroutines.coroutineScope {
                launch { alpha.animateTo(0f, androidx.compose.animation.core.tween((LikhtarMotion.InfoOutMs * alpha.value).toInt(), easing = LikhtarMotion.StepEasing)) }
                kotlinx.coroutines.delay(LikhtarMotion.InfoSwapMs.toLong())
            }
            item = target
        }
        alpha.animateTo(1f, androidx.compose.animation.core.tween(LikhtarMotion.InfoInMs, easing = LikhtarMotion.StepEasing))
    }
    // Та сама позиція, але свіжі дані (мітки озвучки, підпис ряду), коли тайтл не змінився.
    if (target?.id == item?.id) item = target
    Column(
        modifier = Modifier
            // Під карткою, де б вона не стояла: наприкінці ряду фокус іде вправо, і опис — за ним.
            // Зсув читається на етапі розкладки — на прокрутку текст не перекомпоновується.
            .offset {
                val x = rail?.layoutInfo?.visibleItemsInfo?.firstOrNull { it.key == item?.id }?.offset ?: 0
                androidx.compose.ui.unit.IntOffset(x.coerceAtLeast(0), 0)
            }
            .padding(top = 12.dp)
            .width(DescriptionWidth)
            .height(height)
            .graphicsLayer { this.alpha = alpha.value },
    ) {
        val item = item ?: return@Column
        SignatureTitle(item.title, fontSize = 22.sp)
        EditorialMeta(item = item, kindLabel = null, ua = ua(item), compact = true, extra = extra(item), modifier = Modifier.padding(top = 8.dp))
        // Чому Ліхтарик радить — одним рядком між метою й описом; опис тоді на рядок коротший, висота та сама.
        val note = why(item)?.takeIf { it.isNotBlank() }
        if (note != null) PersonalNote(note, Modifier.padding(top = 9.dp))
        if (item.overview.isNotBlank()) {
            Text(
                text = item.overview,
                style = DescriptionText,
                color = LikhtarColors.TextPrimary.copy(alpha = 0.86f),
                maxLines = if (note != null) (lines - 1).coerceAtLeast(1) else lines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 9.dp),
            )
        }
    }
}

// Назва 22 sp (~29) + 8 + мета (~34) + 9 + три рядки по 22 + поле 12, із запасом на виносні елементи.
private val DescriptionLine = 22.dp
private val TitleGap = 8.dp
private val DescriptionMetaHeight = 86.dp

/** ~58 % ширини екрана (960 dp): довгий опис не тягнеться через увесь ряд. */
private val DescriptionWidth = 560.dp

/** Опис читають з дивана: крупніше за підписи карток (11,5 sp), як у Netflix; інтервал вільний. */
private val DescriptionText = LikhtarType.Body1.copy(fontSize = 15.sp, lineHeight = 22.sp)
private const val PrefetchAhead = 4

/**
 * «Відкрити всі» (.more прототипу): розміром картки свого ряду, значок widget-4 бурштином і
 * підпис 24 px; фокус — тепла біла заливка, 1.07 і тепла тінь.
 */
@Composable
internal fun OpenAllCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.cinema_open_all),
    /** У ряду постерів — форма постера. */
    poster: Boolean = false,
    tall: Boolean = false,
    /** Ширина горизонтальної картки ряду, коли вона не типова. */
    width: Dp? = null,
) {
    FocusableSurface(
        onClick = onClick,
        // Розмір і поля рівно як у картки ряду: інакше остання плитка випадала з рядка
        // і вужчим прямокутником, і своєю висотою.
        modifier = modifier
            .cardSlot()
            .then(
                if (tall) Modifier.width(TallCardWidth).height(TallCardHeight)
                else if (poster) Modifier.width(PosterWidth).height(PosterHeight)
                else Modifier.width(width ?: CatalogBannerWidth).aspectRatio(16f / 9f),
            )
            .focusGlow(ProtoCardCorner),
        shape = RoundedCornerShape(ProtoCardCorner),
        background = LikhtarColors.BackgroundDeep,
        focusedBackground = LikhtarColors.Paper,
        borderColor = LikhtarColors.Faint,
        focusedScale = LikhtarDimens.CardFocusScale,
        instantFill = true,
    ) { focused ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp),
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 8.dp),
        ) {
            Icon(
                painterResource(DsR.drawable.ic_solar_widget),
                contentDescription = null,
                tint = if (focused) LikhtarColors.AmberOnPaper else LikhtarColors.Glow,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                color = if (focused) LikhtarColors.Background else LikhtarColors.TextPrimary,
                maxLines = 2,
                textAlign = TextAlign.Center,
            )
        }
    }
}

// Палітра прототипів (shared.css): --deep, --white, --glow, --text, --bg, --faint.

/** Скільки кадрів чекати на картку, поки LazyColumn скомпонує потрібний ряд. */

internal const val RAIL_ITEMS = 10

/** Кадр, а не постер: назви на ньому немає (1+1, Телепортал, реле StarLight, ютуб). */
internal fun isPortalFrame(path: String?): Boolean =
    path != null && ("1plus1" in path || ":8100/" in path || "/api/img?" in path || "ytimg.com" in path)

/** Постер картки — справжній вертикальний, а не широкий кадр, підставлений на його місце. */
internal fun hasRealPoster(item: CatalogItem): Boolean =
    !item.posterPath.isNullOrBlank() && item.posterPath != item.backdropPath && !isPortalFrame(item.posterPath)

/**
 * «Топ-10» (.top прототипу): велика цифра 300 px стоїть за постером — контуром кольору
 * тла, а коли постер у фокусі, «запалюється» бурштином з теплим відсвітом.
 */
@Composable
internal fun TopTenRail(
    title: String,
    items: List<CatalogItem>,
    uaConfirmed: Set<Int>,
    onOpen: (CatalogItem) -> Unit,
    onFocused: (CatalogItem) -> Unit,
    onLongOpen: ((CatalogItem) -> Unit)? = null,
) {
    val railState = rememberLazyListState()
    Column {
        SectionTitle(text = title)
        LikhtarRail(state = railState) {
            itemsIndexed(items.take(10), key = { _, item -> item.id }) { index, item ->
                var lit by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
                val glow by androidx.compose.animation.animateColorAsState(if (lit) LikhtarColors.Glow else LikhtarColors.Background, androidx.compose.animation.core.tween(250), label = "num")
                val stroke by androidx.compose.animation.animateColorAsState(if (lit) LikhtarColors.Glow else LikhtarColors.Paper.copy(alpha = 0.32f), androidx.compose.animation.core.tween(250), label = "stroke")
                // Цифра прив'язана до постера, а не до всієї картки з підписом: низ цифри — урівень із
                // низом постера, і підпис у фокусі її не зсуває й на неї не лягає.
                androidx.compose.foundation.layout.Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.cardSlot(),
                ) {
                    // .num: 700 300 px / .74, −.08em, margin-right −46 px; контур 3 px.
                    val num = TextStyle(
                        fontFamily = LikhtarType.Body,
                        fontWeight = FontWeight.Bold,
                        fontSize = 150.sp,
                        lineHeight = 111.sp,
                        letterSpacing = (-12).sp,
                        platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
                    )
                    // margin-right −46 px: постер заходить на цифру; низ цифри — урівень з низом постера.
                    androidx.compose.foundation.layout.Box(
                        Modifier
                            .layout { measurable, constraints ->
                                val p = measurable.measure(constraints.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
                                val posterH = com.likhtar.home.core.designsystem.PosterHeight.roundToPx()
                                // Висота слота — висота постера; цифра стоїть низом на низ постера (з її нижнім вильотом).
                                // Поруч із постером, без нахлесту: збільшена у фокусі картка закривала цифру («1» — шматком).
                                layout(p.width + 6.dp.roundToPx(), posterH) { p.place(0, posterH - p.height + 30.dp.roundToPx()) }
                            },
                    ) {
                        Text(
                            "${index + 1}",
                            style = num.copy(shadow = if (lit) androidx.compose.ui.graphics.Shadow(LikhtarColors.Amber.copy(alpha = 0.45f), blurRadius = 120f) else null),
                            color = glow,
                        )
                        Text(
                            "${index + 1}",
                            style = num.copy(drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)),
                            color = stroke,
                        )
                    }
                    com.likhtar.home.core.designsystem.CatalogPosterCard(
                        title = item.title,
                        year = item.year,
                        posterUrl = TmdbImages.poster(item.posterPath),
                        onClick = { onOpen(item) },
                        onLongClick = onLongOpen?.takeIf { item.markable() }?.let { f -> { f(item) } },
                        uaAudio = item.tmdbId in uaConfirmed,
                        modifier = Modifier
                            .onFocusChanged {
                                lit = it.hasFocus
                                if (it.isFocused) onFocused(item)
                            },
                    )
                }
            }
        }
    }
}
