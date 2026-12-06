package com.likhtar.home.feature.cinema

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.drawscope.clipRect

import androidx.compose.foundation.focusGroup
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.wrapContentHeight
import com.likhtar.home.core.catalog.qualityLabel

import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import com.likhtar.home.core.designsystem.ChipKind
import com.likhtar.home.core.designsystem.PageHeader
import com.likhtar.home.core.designsystem.LikhtarButton
import com.likhtar.home.core.designsystem.cardSlot
import com.likhtar.home.core.designsystem.MetaChip
import androidx.compose.foundation.layout.FlowRow
import com.likhtar.home.core.designsystem.MinimalBringIntoView
import com.likhtar.home.core.designsystem.NoBringIntoView
import com.likhtar.home.core.designsystem.centerItem
import com.likhtar.home.core.designsystem.pinTop
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import com.likhtar.home.core.designsystem.VoiceBadge
import com.likhtar.home.core.catalog.opensListing
import com.likhtar.home.core.catalog.RowLayout
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.BoxWithConstraints
import com.likhtar.home.core.designsystem.PosterWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.CatalogListing
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import com.likhtar.home.core.catalog.TitleKind
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.runtime.Composable
import com.likhtar.home.core.designsystem.requestWithRetry
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.likhtar.home.core.catalog.CatalogListingKind
import kotlin.math.abs
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.CatalogRow
import com.likhtar.home.core.catalog.TmdbImages
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.likhtar.home.core.designsystem.CatalogPosterCard
import com.likhtar.home.core.designsystem.cachedScrim
import com.likhtar.home.core.designsystem.HeroBackdrop
import com.likhtar.home.core.designsystem.LanternLoader
import com.likhtar.home.core.designsystem.LanternLoaderScreen
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarRail
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.ProtoButton
import com.likhtar.home.core.designsystem.SectionTitle
import com.likhtar.home.core.designsystem.rememberInitialFocusRequester
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.Key
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.size

/**
 * Сторінка добірки: уся курація сервісу, хронологія всесвіту або частини франшизи.
 *
 * Верхнього меню тут немає — як і на сторінці фільму: це підсторінка Кінозалу, і Back веде
 * назад у каталог, а не на Головну. Тому й ↑ із першого рядка нікуди не веде.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CatalogListScreen(
    onOpenTitle: (CatalogItem) -> Unit,
    onOpenListing: (CatalogListingKind, String) -> Unit,
    onOpenShow: (String) -> Unit = {},
    viewModel: CatalogListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listing = state.listing
    // Картка ряду «Франшизи й всесвіти» веде на сторінку, а не на тайтл.
    val open: (CatalogItem) -> Unit = open@{ item ->
        if (viewModel.openTrailer(item)) return@open
        if (item.showId.isNotBlank()) {
            onOpenShow(item.showId)
            return@open
        }
        item.opensListing?.let { (kind, key) -> onOpenListing(kind, key) } ?: onOpenTitle(item)
    }

    val inList by viewModel.inList.collectAsStateWithLifecycle()
    val kinograGame = viewModel.kinogra
    val kinograUi = kinograGame?.state?.collectAsStateWithLifecycle()?.value
    val kinograFocus = remember { androidx.compose.ui.focus.FocusRequester() }
    val kinograSlot: (@Composable (Modifier) -> Unit)? = kinograUi?.shown?.let { question ->
        { modifier: Modifier ->
            LaunchedEffect(question) { kinograGame.seen(question) }
            Kinogra(
                statement = question,
                answered = kinograUi.answered,
                onAnswer = { kinograGame.answer(it) },
                onNext = { kinograGame.next() },
                onOpen = { onOpenTitle(question.item) },
                firstFocus = kinograFocus,
                place = KinograPlace.Inline,
                modifier = modifier,
            )
        }
    }
    val showcaseItems by viewModel.showcase.collectAsStateWithLifecycle()
    ListingPage(
        showcase = viewModel.service?.takeIf { showcaseItems.isNotEmpty() }?.let { svc ->
            Showcase(
                name = svc.title,
                service = svc,
                items = showcaseItems,
                onOpen = open,
                inList = inList,
                onOpenService = viewModel::openService,
                onToggleList = viewModel::toggleList,
            )
        },
        progressHead = viewModel.progressHead,
        sagaKind = viewModel.sagaKind,
        kinogra = kinograSlot,
        kinograAfter = viewModel.kinograAfter,
        listing = listing,
        loading = state.loading,
        hideWatched = state.hideWatched,
        watched = state.watched,
        uaAudio = state.uaAudio,
        onItemFocused = viewModel::onItemFocused,
        open = open,
        marks = viewModel.rowMarks,
        // «Відкрити всі» в кінці кожного ряду сторінки — сітка саме цього ряду.
        onOpenAll = { row -> onOpenListing(CatalogListingKind.COLLECTION, viewModel.rowKey(row)) },
        headerAction = listing.studio?.let {
            {
                ProtoButton(
                    label = stringResource(if (state.subscribed) R.string.cinema_studio_unsubscribe else R.string.cinema_studio_subscribe),
                    onClick = viewModel::toggleSubscription,
                    icon = null,
                    modifier = Modifier.padding(top = 10.dp),
                )
            }
        },
    )
}

/**
 * Сторінка добірки чи стрімінга — голова з кадром і ряди в міксі форм. Окремо від
 * [CatalogListScreen], бо так само малюється й сторінка мовника в Реаліті:
 * ті самі ряди, лише свої дороги з картки.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun ListingPage(
    listing: CatalogListing,
    loading: Boolean,
    hideWatched: Boolean,
    watched: Set<String>,
    uaAudio: Set<Int>,
    onItemFocused: (CatalogItem) -> Unit,
    open: (CatalogItem) -> Unit,
    /** Довге OK на картці — «Позначити»: у кожної сторінки з рядами, без винятків. */
    marks: RowMarks,
    /** Сітка одного ряду; null — сторінка без «Відкрити всі». */
    onOpenAll: ((CatalogRow) -> Unit)? = null,
    /** Кнопка під заголовком (підписка на студію). */
    headerAction: (@Composable () -> Unit)? = null,
    /** Сторінка стрімінгу: шапка-вітрина замість кадру з назвою. */
    showcase: Showcase? = null,
    /** Франшиза чи хронологія — у шапці «Переглянуто X з N» і «Далі». */
    progressHead: Boolean = false,
    /** Сторінка з кадром у подачі Likhtar Saga (франшиза, всесвіт, колекція); `null` — стара голова. */
    sagaKind: SagaKind? = null,
    /** Кіногра між рядами (стрімінги й студії): одна на сторінку, після ряду [kinograAfter]. */
    kinogra: (@Composable (Modifier) -> Unit)? = null,
    kinograAfter: Int = 0,
) {
    CompositionLocalProvider(LocalLongOpen provides marks::open) {
        ListingPageBody(listing, loading, hideWatched, watched, uaAudio, onItemFocused, open, onOpenAll, headerAction, showcase, progressHead, kinogra, kinograAfter, sagaKind)
    }
    RowMarkPanel(marks, onOpen = open)
}

@OptIn(ExperimentalFoundationApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun ListingPageBody(
    listing: CatalogListing,
    loading: Boolean,
    hideWatched: Boolean,
    watched: Set<String>,
    uaAudio: Set<Int>,
    onItemFocused: (CatalogItem) -> Unit,
    open: (CatalogItem) -> Unit,
    onOpenAll: ((CatalogRow) -> Unit)?,
    headerAction: (@Composable () -> Unit)?,
    showcase: Showcase? = null,
    progressHead: Boolean = false,
    kinogra: (@Composable (Modifier) -> Unit)? = null,
    kinograAfter: Int = 0,
    sagaKind: SagaKind? = null,
) {
    // Пам'ять фокуса: Back з тайтла чи з «Відкрити всі» повертає на ту саму картку. Досі
    // сторінка просила першу картку, а список уже стояв прокручений — фокус губився.
    val lastFocus = rememberSaveable { mutableStateOf<String?>(null) }
    val restoreFocus = remember { FocusRequester() }
    val firstCardFocus = remember { FocusRequester() }
    val returning = remember { Snapshot.withoutReadObservation { lastFocus.value } != null }
    // Вітрина стрімінгу: перший фокус — на «Дивитись у …», як на сторінці фільму.
    val showcaseFocus = remember { FocusRequester() }
    val hasShowcase = showcase != null && showcase.items.isNotEmpty()
    // Likhtar Saga: вкладки й ряди кожної — з наявних рядів сторінки (Saga.kt).
    val saga = if (listing.backdropPath != null && !hasShowcase) sagaKind else null
    val tabTitles = SagaTab.entries.associateWith { stringResource(it.title) }
    val moreTitle = stringResource(R.string.saga_more)
    val plan = remember(listing, saga) { saga?.let { sagaPlan(listing, it, { t -> tabTitles.getValue(t) }, moreTitle) } }
    var sagaTab by rememberSaveable { mutableStateOf(SagaTab.OVERVIEW) }
    val pageRows = plan?.rows(sagaTab.takeIf { it in plan.tabs } ?: SagaTab.OVERVIEW) ?: listing.rows
    val sagaTabs = plan?.tabs?.takeIf { it.size > 1 }
    // Підпис дати ряду: «15.11» — «Додано 15.11», «до 20.11» — «Доступно до 20.11» (Channels).
    val addedFmt = stringResource(R.string.channels_added)
    val untilFmt = stringResource(R.string.channels_until)
    val sagaAction = remember { FocusRequester() }
    val sagaFocusable = saga != null && (
        sagaTabs != null ||
            (progressHead && listing.rows.flatMap { it.items }.count { it.opens.isBlank() } > 1 && listing.rows.flatMap { it.items }.any { it.opens.isBlank() && it.id !in watched })
        )
    LaunchedEffect(listing.rows.isNotEmpty()) {
        if (listing.rows.isEmpty()) return@LaunchedEffect
        if (returning && restoreFocus.requestWithRetry()) return@LaunchedEffect
        if (hasShowcase && showcaseFocus.requestWithRetry()) return@LaunchedEffect
        // Saga: перший фокус — на «Далі», як головна дія сторінки тайтла; немає її — на ряд.
        if (saga != null && sagaAction.requestWithRetry()) return@LaunchedEffect
        firstCardFocus.requestWithRetry()
    }
    val memory = remember { FocusMemory(lastFocus, restoreFocus) }
    // Ряд сторінки — 10 карток і «Відкрити всі», як у Кінозалі. Сітка
    // одного ряду сама й є «всі», тож там кнопки немає.
    val openAllOf: (CatalogRow) -> (() -> Unit)? = { row ->
        onOpenAll?.takeIf { pageRows.size > 1 && row.items.size > RAIL_ITEMS }?.let { f -> { f(row) } }
    }
    // Сторінка з рядами прокручується лише пришпиленням: сфокусований ряд — під верх екрана, як у Кінозалі.
    // Звичайний bringIntoView смикав сторінку на кожен рух ліворуч-праворуч: збільшена
    // фокусом картка виходила за межі ряду, і колонка доганяла її на кілька пікселів.
    val listState = rememberLazyListState()
    val hero = listing.backdropPath != null
    // Сітка одного ряду («Відкрити всі») — теж рядами по центру: інакше картка впиралась у
    // низ без запасу, а шапка сторінки не поверталась на першому ряду.
    val gridRows = !hero && listing.rows.size == 1
    val pinRows = hero || gridRows || listing.sectioned || (listing.rows.size > 1 && listing.rows.none { it.numbered })
    // «Відкрити всі» — сітка картками Кінозалу на StageBase, а над нею назва сторінки й опис тайтла у фокусі.
    val kinoGrid = (listing.sectioned || gridRows) && !hasShowcase && saga == null
    var gridFocus by remember { mutableStateOf<CatalogItem?>(null) }
    val onGridFocus: (CatalogItem) -> Unit = { item ->
        gridFocus = item
        onItemFocused(item)
    }
    // Індекс елемента колонки, у якому фокус: 0 — голова сторінки.
    var focusedItem by remember { mutableIntStateOf(-1) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    LaunchedEffect(focusedItem, pinRows) {
        // Saga: верх — лише шапка; уже перший ряд стає по центру, і шапка поступається йому.
        // Шапка без дій (колекція без марафону й вкладок) лишається на місці: на неї вже не повернешся фокусом.
        // Далі ряд стає під верх екрана, як у Кінозалі: по центру зверху й знизу висіли половинки сусідніх рядів.
        if (pinRows && focusedItem >= 0) {
            val headUntil = if (sagaFocusable) 0 else 1
            if (focusedItem <= headUntil) listState.centerItem(focusedItem, topUntil = headUntil)
            else listState.pinTop(focusedItem, topPx = with(density) { RailsTopPadding.roundToPx() })
        }
    }
    // ↓ з вітрини в перший ряд — вітрина їде вгору цілком, ряд стає на екран («у рядах»).
    LaunchedEffect(focusedItem, hasShowcase) {
        if (hasShowcase && focusedItem == 1) listState.animateScrollToItem(1)
    }
    // Back з рядів стрімінгу — нагору, до вітрини (як ряди Кінозалу → герой); з вітрини — назад.
    val backScope = rememberCoroutineScope()
    androidx.activity.compose.BackHandler(enabled = hasShowcase && focusedItem > 0) {
        backScope.launch {
            listState.scrollToItem(0)
            showcaseFocus.requestWithRetry()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Фон статичний: кадр, що міняється від кожного руху по картках, смикає всю
        // сторінку — на рядах постерів арт і так несе колір.
        // Сторінка франшизи — кадром на весь екран (подача Disney+). Теж статичний.
        // Тло рівне завжди: кадр франшизи — лише в голові сторінки й прокручується разом
        // із нею, як на сторінці фільму. Під рядами кадр заважав читати.
        // Saga й стрімінги (Channels) — на чистій StageBase, яку малює тло застосунку: своєї заливки тут немає.
        if (saga == null && !hasShowcase && !kinoGrid) Box(
            modifier = Modifier
                .fillMaxSize()
                .cachedScrim(dim = Color.Transparent, hero) {
                    listOf(if (hero) UniverseBackground else ListingBackground)
                },
        )

        // Channel Ambient — світло платформи з лівого верхнього кута над усією сторінкою стрімінгу (Channels.kt).
        val channel = remember(showcase?.name) { showcase?.name?.let { channelIdentity(it) } }
        CompositionLocalProvider(
            LocalBringIntoViewSpec provides if (pinRows) NoBringIntoView else MinimalBringIntoView,
            LocalFocusMemory provides memory,
        ) {
        Column(Modifier.fillMaxSize()) {
        if (kinoGrid) GridHead(
            title = listing.title.ifBlank { stringResource(R.string.cinema_collection) },
            target = { gridFocus },
            ua = { it.tmdbId in uaAudio },
            extra = { channelNote(it.note, addedFmt, untilFmt).orEmpty() },
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(LikhtarDimens.SectionGap),
            // Бічні поля — у contentPadding, не в modifier: колонка обрізає вміст за своїми
            // межами (+30 dp), і кадр голови (fullBleed) не діставав країв — смуги по 18 dp
            // з боків. Запас унизу: інакше останній ряд не стає по центру.
            contentPadding = PaddingValues(
                start = LikhtarDimens.ScreenPadding,
                end = LikhtarDimens.ScreenPadding,
                bottom = 120.dp,
            ),
        ) {
            if (hasShowcase && showcase != null) item(key = "head") {
                StreamingShowcase(
                    showcase = showcase,
                    firstFocus = showcaseFocus,
                    downFocus = firstCardFocus,
                    uaAudio = uaAudio,
                    modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = 0 },
                )
            } else if (saga != null) {
                item(key = "head") {
                    SagaHead(
                        listing = listing,
                        kind = saga,
                        watched = watched,
                        progress = progressHead,
                        onOpen = open,
                        actionFocus = sagaAction,
                        modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = 0 },
                    )
                }
                if (sagaTabs != null) item(key = "saga-tabs") {
                    val tabsScope = rememberCoroutineScope()
                    // Вхід у ряд вкладок — на активну, а не на найближчу до «Далі»: інакше ↓ сам перемикав вкладку.
                    val tabFocus = remember(sagaTabs) { sagaTabs.associateWith { FocusRequester() } }
                    LikhtarTabsRow(
                        tabs = sagaTabs,
                        active = sagaTab,
                        label = { stringResource(it.title) },
                        tabModifier = { tab -> Modifier.focusRequester(tabFocus.getValue(tab)) },
                        onClick = { sagaTab = it },
                        onExitUp = {
                            if (runCatching { sagaAction.requestFocus() }.isFailure) tabsScope.launch { listState.animateScrollToItem(0) }
                        },
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .offset(x = (-11).dp)
                            .focusProperties { enter = { tabFocus[sagaTab] ?: FocusRequester.Default } }
                            .focusGroup()
                            .onFocusChanged { if (it.hasFocus) focusedItem = 0 },
                    )
                }
            } else if (listing.backdropPath != null) item(key = "head") {
                FranchiseHead(
                    listing = listing,
                    watched = watched,
                    onOpen = open,
                    progress = progressHead,
                    modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = 0 },
                )
            }
            // Поки назви ще немає — жодного заголовка: лише ліхтар по центру.
            else if (listing.title.isNotBlank() || !loading) item(key = "head") {
                Column(Modifier.onFocusChanged { if (it.hasFocus) focusedItem = 0 }) {
                    // Сторінка з кількох рядів — без заголовка: ряди підписані самі, а голова
                    // («Серіали / Кінозал») лише з'їдала висоту. Сітка одного ряду — з ним, інакше вона безіменна.
                    if (listing.rows.size <= 1 && !kinoGrid) {
                        PageHeader(title = listing.title.ifBlank { stringResource(R.string.cinema_collection) }, subtitle = listing.subtitle)
                    }
                    headerAction?.invoke()
                    listing.message?.let {
                        Text(
                            text = it,
                            style = LikhtarType.MonoSmall,
                            color = LikhtarColors.TextMuted,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }

            // Порожнє тіло під час завантаження: заголовок уже стоїть, а рядів ще немає —
            // саме тут очікування й видно.
            if (loading && listing.rows.isEmpty()) {
                item(key = "loader") {
                    LanternLoaderScreen(
                        modifier = Modifier.fillParentMaxHeight(0.85f),
                        phrases = collectionPhrases(),
                    )
                }
            }

            // Номер елемента колонки для кожного ряду: пришпилення знає, що центрувати.
            var lazyIndex = if (sagaTabs != null) 2 else 1
            var kinograDone = false
            var afterBanner = false
            pageRows.forEachIndexed { index, row ->
                // Прибирання переглянутого — тут, а не в репозиторії: галочка потрібна й
                // тоді, коли прапорець вимкнений, тож набір усе одно мусить доїхати сюди.
                val shown = if (hideWatched) {
                    row.copy(items = row.items.filterNot { it.id in watched })
                } else {
                    row
                }
                val spotlight = shown.spotlight
                if (listing.sectioned) {
                    // «Відкрити всі» частинами: великі горизонтальні, постери й горизонтальні по
                    // черзі, банер після першої (CatalogRepository.openAllSections).
                    if (shown.layout == RowLayout.SPOTLIGHT) {
                        shown.items.firstOrNull()?.let { item ->
                            val at = lazyIndex++
                            item(key = row.id) {
                                TitleSpotlight(
                                    item = item,
                                    ua = item.tmdbId in uaAudio,
                                    onClick = { open(item) },
                                    onLongClick = LocalLongOpen.current?.takeIf { item.markable() }?.let { f -> { f(item) } },
                                    // Банер між рядами — сам слайдер Кінозалу ([BillboardSpot]), як у Кінозалі.
                                    bleed = LikhtarDimens.ScreenPadding,
                                    modifier = Modifier.onFocusChanged {
                                        if (it.hasFocus) {
                                            focusedItem = at
                                            gridFocus = null
                                        }
                                    },
                                )
                            }
                        }
                        return@forEachIndexed
                    }
                    val posters = shown.layout == RowLayout.POSTERS
                    val columns = when (shown.layout) {
                        RowLayout.POSTERS -> GRID_COLUMNS
                        RowLayout.FEATURED -> FEATURED_COLUMNS
                        else -> BANNER_COLUMNS
                    }
                    shown.items.chunked(columns).forEachIndexed { chunkIndex, chunk ->
                        val at = lazyIndex++
                        item(key = "${row.id}#$chunkIndex") {
                            Column(
                                modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (chunkIndex == 0) SectionTitle(text = shown.title)
                                if (posters) {
                                    GridChunk(
                                        items = chunk, startPosition = chunkIndex * columns, numbered = false,
                                        watched = watched, uaConfirmed = uaAudio,
                                        firstFocus = if (at == 1) firstCardFocus else null,
                                        onFocused = onGridFocus, onClick = open,
                                    )
                                } else {
                                    BannerGridRow(
                                        items = chunk, startPosition = chunkIndex * columns, numbered = false,
                                        watched = watched, uaConfirmed = uaAudio,
                                        firstFocus = if (at == 1) firstCardFocus else null,
                                        onFocused = onGridFocus, onClick = open, columns = columns,
                                    )
                                }
                            }
                        }
                    }
                    return@forEachIndexed
                }
                if ((saga != null || hero) && spotlight == null && pageRows.size == 1) {
                    // Saga з одним рядом (франшиза, вкладка всесвіту) — вітрина Кінозалу; хронологія — з номерами 01, 02…
                    val at = lazyIndex++
                    item(key = "${row.id}#saga") {
                        CollectionRail(
                            posters = true,
                            title = shown.title,
                            items = shown.items,
                            watched = watched,
                            uaConfirmed = uaAudio,
                            numbered = shown.numbered,
                            padOrder = shown.numbered,
                            anchor = firstCardFocus,
                            onOpen = open,
                            onFocused = onItemFocused,
                            onOpenAll = null,
                            modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                        )
                    }
                    return@forEachIndexed
                }
                if (gridRows && spotlight == null && shown.items.count(::hasRealPoster) * 2 < shown.items.size) {
                    // Постерів у більшості немає (портали, Реаліті) — широкими кадрами: кадр, обрізаний у постер, різав написи.
                    shown.items.chunked(BANNER_COLUMNS).forEachIndexed { chunkIndex, chunk ->
                        val at = lazyIndex++
                        item(key = "${row.id}#$chunkIndex") {
                            BannerGridRow(
                                items = chunk,
                                startPosition = chunkIndex * BANNER_COLUMNS,
                                numbered = shown.numbered,
                                watched = watched,
                                uaConfirmed = uaAudio,
                                firstFocus = if (at == 1) firstCardFocus else null,
                                onFocused = onGridFocus,
                                onClick = open,
                                modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                            )
                        }
                    }
                    return@forEachIndexed
                }
                if (gridRows && spotlight == null) {
                    shown.items.chunked(GRID_COLUMNS).forEachIndexed { chunkIndex, chunk ->
                        val at = lazyIndex++
                        item(key = "${row.id}#$chunkIndex") {
                            GridChunk(
                                items = chunk,
                                startPosition = chunkIndex * GRID_COLUMNS,
                                numbered = shown.numbered,
                                watched = watched,
                                uaConfirmed = uaAudio,
                                firstFocus = if (at == 1) firstCardFocus else null,
                                onFocused = onGridFocus,
                                onClick = open,
                                modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                            )
                        }
                    }
                    return@forEachIndexed
                }
                // Кіногра — після 3–6-го ряду, не впритул до банера ні згори, ні знизу.
                val banner = spotlight != null || shown.layout == RowLayout.SPOTLIGHT
                if (kinogra != null && !kinograDone && index >= kinograAfter && !banner && !afterBanner) {
                    kinograDone = true
                    val kinograAt = lazyIndex++
                    item(key = "kinogra", contentType = "kinogra") {
                        kinogra(Modifier.onFocusChanged { if (it.hasFocus) focusedItem = kinograAt })
                    }
                }
                afterBanner = banner
                val at = lazyIndex++
                item(key = row.id) {
                    // Нумерований список — сітка, а не рядок: у хронології MCU 34 позиції, і
                    // дійти до останньої горизонтальним рядком означає 33 натискання «праворуч».
                    // Сітка й тоді, коли добірка одна («Відкрити всі» з ряду).
                    //
                    // Кілька добірок (сторінка стрімінга) лишаються рядами: там сенс саме в
                    // тому, щоб побачити заголовки всіх підбірок одразу, не гортаючи вниз.
                    val pageRow = shown.items.isNotEmpty() && shown.items.all { it.opens.isNotBlank() }
                    if (shown.layout == RowLayout.GENRES) {
                        // Жанри сервісу: плитка веде в жанр усередині цього сервісу.
                        GenreRail(
                            genres = shown.genres,
                            onOpen = { genre ->
                                open(CatalogItem(0, TitleKind.MOVIE, "", year = "", opens = "studio:${genre.key}"))
                            },
                            onFocused = {},
                            // Плитка у фокусі росте вниз (1.06 від верхнього краю) — запас до назви наступного ряду,
                            // як проміжок між рядами Кінозалу (24 dp замість 14 dp сторінки).
                            modifier = Modifier.padding(bottom = 14.dp).onFocusChanged { if (it.hasFocus) focusedItem = at },
                            // Back зі сторінки жанру — на ту саму плитку (досі — на картку перед нею).
                            tileModifier = { genre -> Modifier.remembered("g:${genre.key}") },
                        )
                    } else if (hero && shown.layout == RowLayout.SPOTLIGHT) {
                        shown.items.firstOrNull()?.let { item ->
                            TitleSpotlight(
                                item = item,
                                ua = item.tmdbId in uaAudio,
                                onClick = { open(item) },
                                onLongClick = LocalLongOpen.current?.takeIf { item.markable() }?.let { f -> { f(item) } },
                                // Банер між рядами — сам слайдер Кінозалу ([BillboardSpot]), як у Кінозалі.
                                bleed = LikhtarDimens.ScreenPadding,
                                modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                            )
                        }
                    } else if (hero && shown.layout == RowLayout.POSTERS) {
                        CollectionRail(
                            posters = true,
                            title = shown.title,
                            items = shown.items,
                            watched = watched,
                            uaConfirmed = uaAudio,
                            numbered = shown.numbered,
                            anchor = if (index == 0) firstCardFocus else null,
                            onOpen = open,
                            onFocused = onItemFocused,
                            onOpenAll = openAllOf(shown).takeIf { !pageRow },
                            modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                        )
                    } else if (hero && spotlight == null && !pageRow) {
                        // Сторінка всесвіту — ряди, як Marvel у Disney+: горизонтальні картки
                        // рейкою. Три на екран і край четвертої, як «Нове й популярне»: чотири
                        // з краєм п'ятої виходили дрібними — лого й жанр не читались з дивана.
                        BoxWithConstraints(modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at }) {
                            CollectionRail(
                                title = shown.title,
                                items = shown.items,
                                watched = watched,
                                uaConfirmed = uaAudio,
                                numbered = shown.numbered || shown.layout == RowLayout.TOP,
                                note = { channelNote(it.note, addedFmt, untilFmt) },
                                // Анонси («вийде 25 грудня») — великими картками, як «Анонси» Кінозалу; решта — вітрина.
                                tall = shown.items.isNotEmpty() && shown.items.count { it.note.startsWith("вийде") } * 2 > shown.items.size,
                                cardWidth = (maxWidth - LikhtarDimens.CardGap * RAIL_COLUMNS) / (RAIL_COLUMNS + 0.3f),
                                gap = LikhtarDimens.CardGap - LikhtarDimens.CardSlotX * 2,
                                anchor = if (index == 0) firstCardFocus else null,
                                onOpen = open,
                                onFocused = onItemFocused,
                                onOpenAll = openAllOf(shown),
                            )
                        }
                    } else if (spotlight != null) {
                        SpotlightBand(
                            row = shown,
                            uaConfirmed = uaAudio,
                            onDetails = { open(CatalogItem(0, TitleKind.MOVIE, "", year = "", opens = spotlight.opens)) },
                            onFocused = onItemFocused,
                            onClick = open,
                            modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                        )
                    } else if (shown.numbered || pageRows.size == 1) {
                        ListingGrid(
                            row = shown,
                            watched = watched,
                            uaConfirmed = uaAudio,
                            firstFocus = if (index == 0) firstCardFocus else null,
                            onFocused = onItemFocused,
                            onClick = open,
                        )
                    } else {
                        CollectionRail(
                            posters = true,
                            title = shown.title,
                            items = shown.items,
                            watched = watched,
                            uaConfirmed = uaAudio,
                            numbered = shown.numbered,
                            anchor = if (index == 0) firstCardFocus else null,
                            onOpen = open,
                            onFocused = onItemFocused,
                            onOpenAll = openAllOf(shown).takeIf { !pageRow },
                            modifier = Modifier.onFocusChanged { if (it.hasFocus) focusedItem = at },
                        )
                    }
                }
            }
        }
        }
        }
        // Поверх сторінки, але без фокуса й дотику: лише світло вздовж верхнього краю, і в шапці, і в рядах.
        channel?.let { Box(Modifier.fillMaxSize().channelAmbient(it.glow)) }
    }
}

/** Сітка: постер 150dp — [GRID_COLUMNS] стовпців уміщує канва 960dp із полями. */
@Composable
private fun ListingGrid(
    row: CatalogRow,
    watched: Set<String>,
    /** Позиції з підтвердженою доріжкою. У нумерованих рядах порожня — ми їх не питали. */
    uaConfirmed: Set<Int>,
    firstFocus: FocusRequester?,
    onFocused: (CatalogItem) -> Unit,
    onClick: (CatalogItem) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle(text = row.title)
        row.items.chunked(GRID_COLUMNS).forEachIndexed { rowIndex, chunk ->
            GridChunk(
                items = chunk,
                startPosition = rowIndex * GRID_COLUMNS,
                numbered = row.numbered,
                watched = watched,
                uaConfirmed = uaConfirmed,
                firstFocus = firstFocus,
                onFocused = onFocused,
                onClick = onClick,
            )
        }
    }
}

/** Пам'ять фокуса сторінки: ключ картки в фокусі й запит, яким на неї повернутись. */
internal class FocusMemory(val key: MutableState<String?>, val requester: FocusRequester)

internal val LocalFocusMemory = staticCompositionLocalOf<FocusMemory?> { null }

/**
 * Картка, на яку можна повернутись після Back. Ключ читається без підписки: інакше кожен
 * рух фокуса перекомпоновував би всю сторінку.
 */
@Composable
internal fun Modifier.remembered(key: String): Modifier {
    val memory = LocalFocusMemory.current ?: return this
    val mine = remember(key) { Snapshot.withoutReadObservation { memory.key.value } == key }
    return (if (mine) focusRequester(memory.requester) else this)
        .onFocusChanged { if (it.isFocused) memory.key.value = key }
}

/** Ряд сітки однієї добірки — окремий елемент колонки, щоб центрувався сам. */
@Composable
private fun GridChunk(
    items: List<CatalogItem>,
    startPosition: Int,
    numbered: Boolean,
    watched: Set<String>,
    uaConfirmed: Set<Int>,
    firstFocus: FocusRequester?,
    onFocused: (CatalogItem) -> Unit,
    onClick: (CatalogItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier) {
        val gap = (maxWidth - (PosterWidth + LikhtarDimens.CardSlotX * 2) * GRID_COLUMNS) / (GRID_COLUMNS - 1)
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            items.forEachIndexed { column, item ->
                val position = startPosition + column
                KinoGridCard(
                    item = item,
                    wide = false,
                    width = PosterWidth,
                    watched = item.id in watched,
                    ua = item.tmdbId in uaConfirmed,
                    order = if (numbered) "${position + 1}" else null,
                    onClick = { onClick(item) },
                    onLongClick = LocalLongOpen.current?.takeIf { item.markable() }?.let { f -> { f(item) } },
                    modifier = Modifier
                        .onFocusChanged { if (it.isFocused) onFocused(item) }
                        .remembered("i:${item.id}")
                        .then(if (position == 0 && firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier),
                )
            }
        }
    }
}

/** Довге OK картки сторінки — без протягування крізь кожен ряд (див. [ListingPage]). */
internal val LocalLongOpen = staticCompositionLocalOf<((CatalogItem) -> Unit)?> { null }

/** Голова сітки «Відкрити всі»: назва сторінки й опис тайтла у фокусі — інфоблок рядів Кінозалу ([RowDescription]). */
@Composable
private fun GridHead(
    title: String,
    target: () -> CatalogItem?,
    ua: (CatalogItem) -> Boolean,
    extra: (CatalogItem) -> String,
) {
    Column(Modifier.padding(start = LikhtarDimens.ScreenPadding, end = LikhtarDimens.ScreenPadding, top = 26.dp)) {
        SectionTitle(text = title)
        RowDescription(target = target, rail = null, height = GridDescriptionHeight, ua = ua, extra = extra, lines = 2)
    }
}

/** Назва, мета й два рядки опису — сітці лишається місце на ряд карток і край наступного. */
private val GridDescriptionHeight = 132.dp

/** П'ять, а не шість: шоста картка 150dp не влазила в канву й обрізалась. */
private const val GRID_COLUMNS = 5


/**
 * Тло сторінок добірок — база Кінозалу StageBase (раніше теплий графіт всесвітів). Майже чорне тло каталогу
 * (#0A0D0F) з'їдало темні постери: межі карток зникали.
 */
internal val ListingBackground = Brush.verticalGradient(0f to LikhtarColors.StageBase, 1f to LikhtarColors.StageBase)

/**
 * Голова сторінки франшизи чи всесвіту: кадр на всю ширину з лого по центру, як у Disney+.
 * Кадр прокручується разом із головою, а знизу тане в рівне тло сторінки.
 */
@Composable
private fun FranchiseHead(
    listing: CatalogListing,
    watched: Set<String> = emptySet(),
    onOpen: (CatalogItem) -> Unit = {},
    /** Франшиза чи хронологія: «Переглянуто X з N» і «Далі». Жанр, мовник — лише назва. */
    progress: Boolean = false,
    modifier: Modifier = Modifier,
) {
    // Частини — по всіх рядах сторінки (всесвіт має кілька рядів), без повторів.
    val parts = listing.rows.flatMap { it.items }.distinctBy { it.id }
        .takeIf { progress && listing.backdropPath != CatalogListing.NEUTRAL_BACKDROP && it.size > 1 }
        .orEmpty()
    val seen = parts.count { it.id in watched }
    val next = parts.firstOrNull { it.id !in watched }
    // Знак першого фільму на кадрі всього всесвіту — неправда (Поттер на кадрі «Фантастичних звірів»):
    // для сторінки з кількома рядами — назва текстом.
    val logo = listing.logoPath?.takeIf { listing.rows.size <= 1 }
    val brand = StreamingBrand.fromTitle(listing.title)
    Box(modifier = modifier.fullBleed().height(FranchiseHeadHeight)) {
        if (listing.backdropPath == CatalogListing.NEUTRAL_BACKDROP) {
            // Спільно-кіношний кадр — зал із кріслами, без жодного тайтлу (Commons, Author0612,
            // CC BY-SA 4.0; атрибуція в NOTICE.md).
            Image(
                painter = painterResource(R.drawable.ua_feed_hero),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AsyncImage(
                model = TmdbImages.backdrop(listing.backdropPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                // Від верху кадру: по центру шапка зрізала героям голови.
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Box(modifier = Modifier.fillMaxSize().background(HeadFade))
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to UniverseTone.copy(alpha = 0.85f), 0.45f to UniverseTone.copy(alpha = 0.35f), 0.7f to Color.Transparent)))
        // Усе — однією колонкою ліворуч унизу, як у тайтлу й стрімінгу.
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = LikhtarDimens.ScreenPadding, bottom = 24.dp).width(520.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            when {
                logo != null -> AsyncImage(
                    model = TmdbImages.logo(logo),
                    contentDescription = listing.title,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterStart,
                    modifier = Modifier.height(110.dp).fillMaxWidth(0.9f),
                )
                brand != null -> Text(
                    text = brand.wordmark,
                    style = TextStyle(fontFamily = LikhtarType.DisplayFamily, fontWeight = FontWeight.Bold, fontSize = (brand.fontSize * 3).sp),
                    color = brand.color,
                )
                else -> Text(
                    text = listing.title.uppercase(),
                    style = TextStyle(fontFamily = LikhtarType.Poster, fontSize = 48.sp, letterSpacing = 1.sp),
                    color = LikhtarColors.TextPrimary,
                    maxLines = 2,
                )
            }
            if (parts.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.cinema_franchise_kicker, parts.size),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, letterSpacing = 1.5.sp),
                    color = LikhtarColors.Glow,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Доріжка видна й при нулі — не темне на темному.
                    Box(Modifier.width(180.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(LikhtarColors.BorderMuted)) {
                        Box(Modifier.fillMaxWidth(seen.toFloat() / parts.size).fillMaxSize().background(LikhtarColors.Glow))
                    }
                    Text(
                        text = stringResource(R.string.cinema_franchise_seen, seen, parts.size),
                        style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.5.sp),
                        color = LikhtarColors.TextPrimary,
                    )
                }
                next?.let { item ->
                    ProtoButton(
                        // Коротко: повна назва робила кнопку на пів екрана.
                        label = stringResource(R.string.cinema_franchise_next, shortTitle(item.title)),
                        onClick = { onOpen(item) },
                        height = 42.dp,
                        padding = 20.dp,
                        fontSize = 15.sp,
                        bold = true,
                    )
                }
            } else if (listing.subtitle.isNotBlank()) {
                Text(listing.subtitle, style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.5.sp), color = LikhtarColors.TextPrimary, maxLines = 1)
            }
        }
    }
}

/** Назва для кнопки «Далі: …» — до трьох слів, далі «…». */
private fun shortTitle(title: String): String {
    val words = title.split(' ').filter { it.isNotBlank() }
    return if (words.size <= 3) title else words.take(3).joinToString(" ") + "…"
}

/**
 * Банер одного тайтлу посеред сторінки всесвіту (Disney+ з «Війною нескінченності»): кадр на
 * всю ширину, ліворуч лого, рік і жанри, опис і кнопка.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TitleSpotlight(
    item: CatalogItem,
    ua: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Мітка над плашками («ФРАНШИЗА», «✦ Вибір Ліхтарика»); `null` — без неї. */
    kicker: String? = null,
    /** Замість «Фільм»/«Серіал» — наприклад, «Шоу». */
    kindLabel: String? = null,
    buttonLabel: String = stringResource(R.string.cinema_open_play),
    buttonModifier: Modifier = Modifier,
    /** Довге OK на кнопці — «Позначити», як на картках ряду. */
    onLongClick: (() -> Unit)? = null,
    /** Подача Реаліті (.spot прототипу reality): кадр праворуч, текст по центру ліворуч. */
    reality: Boolean = false,
    /** Сам слайдер Кінозалу ([BillboardSpot]) за поля сторінки на [bleed]; `null` — панель у полях сторінки. */
    bleed: androidx.compose.ui.unit.Dp? = null,
) {
    if (reality) {
        RealitySpot(item, kindLabel, buttonLabel, buttonModifier, onClick, onLongClick, modifier)
        return
    }
    if (bleed != null) {
        BillboardSpot(item, ua, kicker, kindLabel, buttonLabel, buttonModifier, onClick, onLongClick, bleed, modifier)
        return
    }
    // .spot прототипу: панель 1728×460 px у полях сторінки, скруглення 24 px; кадр
    // center 22 % / cover, у фокусі ледь наближається (1.03 за .6s); ліворуч — завіса й текст.
    var focused by remember { mutableStateOf(false) }
    val zoom by androidx.compose.animation.core.animateFloatAsState(if (focused) 1.03f else 1f, tween(600), label = "spot")
    Box(
        modifier = modifier
            .fillMaxWidth()
            // Не нижче за макет, але й не обрізає: логотип із назвою плашкою, мета, опис і кнопка
            // з шрифтами 11,5 sp не вміщались у 230 dp, і кнопку зрізало навпіл.
            .heightIn(min = TitleSpotlightHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(LikhtarColors.Surface)
            .onFocusChanged { focused = it.hasFocus },
    ) {
        AsyncImage(
            model = TmdbImages.hero(item.backdropPath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = BiasAlignment(0f, -0.56f),
            modifier = Modifier.matchParentSize().graphicsLayer {
                scaleX = zoom
                scaleY = zoom
            },
        )
        Box(modifier = Modifier.matchParentSize().background(SpotlightScrim))
        // .in: 64 px від лівого краю, 52 px від низу, 760 px завширшки.
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 32.dp, top = 22.dp, bottom = 26.dp)
                .width(380.dp),
        ) {
            // .mark img: до 520×110 px; чужий знак — з назвою плашкою.
            TitleLogoArea(
                logoPath = item.logoPath,
                title = item.title,
                height = 55.dp,
                widthFraction = 0.68f,
                localTitle = true,
                fallbackStyle = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 30.sp, letterSpacing = (-0.6).sp),
            )
            // .meta: «★ 6.3 · 2025 · серіал · Драма · Детектив», UA, бурштиновий підпис (.soon).
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 13.dp),
            ) {
                val series = item.kind == TitleKind.TV
                val meta = listOfNotNull(
                    item.rating.takeIf { it > 0 }?.let { String.format(java.util.Locale.US, "★ %.1f", it) },
                    item.year.takeIf { it.isNotBlank() },
                    kindLabel?.lowercase() ?: stringResource(if (series) R.string.cinema_kind_series_lower else R.string.cinema_kind_movie_lower),
                ) + item.genres.take(2)
                Text(
                    meta.joinToString(" · "),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 12.sp),
                    color = LikhtarColors.TextDim,
                    maxLines = 1,
                )
                if (ua) VoiceBadge()
                kicker?.let { Text(it, style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 12.sp), color = LikhtarColors.Glow, maxLines = 1) }
            }
            // p: 23 px / 1.42, .88, 2 рядки, margin 14 px / 26 px.
            Text(
                text = item.overview,
                style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp, lineHeight = 16.3.sp),
                color = LikhtarColors.TextPrimary.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 7.dp, bottom = 13.dp),
            )
            ProtoButton(
                label = buttonLabel,
                onClick = onClick,
                onLongClick = onLongClick,
                // Кнопка одна на всю ширину: ← → з неї вистрибували у верхнє меню.
                modifier = buttonModifier.focusProperties {
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                },
            )
        }
    }
}

/**
 * Великий банер між рядами — білборд, як у Netflix: у фокусі майже на весь екран, кадр яскравий від
 * краю до краю, угорі ліворуч причина й знак назви, кнопка посередині внизу, низ кадру переходить у
 * його ж колір, а наступний ряд визирає знизу. Без фокуса схований — його немає, як слайдера в рядах
 * ([BannerBeforeRow] показує його лише дорогою вниз). Тло — [SlideBackdrop]
 * слайдера, знак — [TitleLogoArea], кнопка — [ProtoButton].
 */
@Suppress("ModifierParameter")
@Composable
private fun BillboardSpot(
    item: CatalogItem,
    ua: Boolean,
    kicker: String?,
    kindLabel: String?,
    buttonLabel: String,
    buttonModifier: Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    bleed: androidx.compose.ui.unit.Dp,
    modifier: Modifier,
) {
    var focused by remember { mutableStateOf(false) }
    // Схований (нульової висоти), доки на ньому немає фокуса; розкривається на білборд і згортається
    // назад, щойно фокус пішов — тим самим рухом, що й прокрутка рядів.
    val open by androidx.compose.animation.core.animateFloatAsState(if (focused) 1f else 0f, com.likhtar.home.core.designsystem.LikhtarGlide, label = "billboardOpen")
    val topPad = RailsTopPadding
    val full = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * BillboardScreenShare
    // Та сама база й те саме світло кадру, що в слайдера: під рядом нижче вони заходять м'яко й
    // переходять у тло сторінки — між банером і рядом немає межі.
    // Схований банер (висота 0, без фокуса) не компонує кадру з 12-секундним рухом і світла — інакше
    // невидимий банер видавав 60 кадрів/с у статичному каталозі. Кнопка (якір фокуса
    // для ↓ і повернення з тайтла) лишається в [CinemaHero]. Кадр (у власному розмірі, як його й так декодує слайдер)
    // і кольори світла прогріваються в кеш наперед: розкритий банер показує їх одразу, як і раніше.
    // derivedStateOf: композиція бачить лише перемикання «схований ↔ живий», а не кожен кадр `open`.
    val wanted by remember { androidx.compose.runtime.derivedStateOf { focused || open > 0f } }
    // Вихід кадру з композиції — із затримкою після згортання: інакше disposal важкого піддерева припадав
    // на прокрутку колонки, і ↑ з банера гальмував (63 → 96 мс). Вхід — одразу: рух кадру
    // стартує в момент розкриття.
    var live by remember { mutableStateOf(false) }
    LaunchedEffect(wanted) {
        if (wanted) live = true else { kotlinx.coroutines.delay(BillboardDisposeDelayMs); live = false }
    }
    val thumb = TmdbImages.backdropThumb(item.backdropPath)
    val lights = if (live) com.likhtar.home.core.designsystem.rememberAmbientLights(thumb) else null
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(item.id) {
        val loader = coil3.SingletonImageLoader.get(context)
        TmdbImages.backdrop(item.backdropPath)?.let { url ->
            loader.enqueue(coil3.request.ImageRequest.Builder(context).data(url).size(coil3.size.Size.ORIGINAL).build())
        }
        thumb?.let { com.likhtar.home.core.designsystem.prefetchAmbientLights(context, it) }
    }
    val watchFocus = remember { FocusRequester() }
    Box(
        // Власний шар банера: його розкриття й згортання не перезаписують сусідні ряди колонки.
        modifier = modifier
            .graphicsLayer()
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val extra = bleed.roundToPx()
                val height = (full * open).roundToPx()
                val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(constraints.maxWidth + extra * 2, height))
                layout(constraints.maxWidth, height) { placeable.place(-extra, 0) }
            }
            .drawWithCache {
                val k = open
                val blend = BillboardRowBlend.toPx()
                val fade = Brush.verticalGradient(listOf(LikhtarColors.StageBase.copy(alpha = k), LikhtarColors.StageBase.copy(alpha = 0f)), startY = size.height, endY = size.height + blend)
                onDrawBehind {
                    if (k <= 0f) return@onDrawBehind
                    drawRect(
                        brush = fade,
                        topLeft = androidx.compose.ui.geometry.Offset(0f, size.height),
                        size = androidx.compose.ui.geometry.Size(size.width, blend),
                    )
                }
            }
            // Ті самі плями, що в кадрі слайдера (його висота — банер + відступ угорі), лише продовжені
            // нижче краю: світло тече під ряд без шва.
            .then(
                if (lights == null) Modifier else Modifier.ambientSpots(
                    lights,
                    top = { (full.toPx() + topPad.toPx()) * 0.7f - topPad.toPx() },
                    height = { (full.toPx() + topPad.toPx()) * 0.5f },
                    strength = { open },
                ),
            )
            // Кадр у фокусі — до самого верху екрана, через відступ над першим рядом.
            .drawWithContent {
                clipRect(top = -topPad.toPx() * if (focused) 1f else 0f) { this@drawWithContent.drawContent() }
            }
            .onFocusChanged { focused = it.hasFocus },
    ) {
        // Кадр завжди на повну висоту білборда (і на відступ вище); без фокуса з нього не видно нічого.
        Box(modifier = Modifier.fillMaxWidth().wrapContentHeight(Alignment.Top, unbounded = true).height(full)) {
            Box(
                modifier = Modifier.layout { measurable, constraints ->
                    val up = topPad.roundToPx()
                    val placeable = measurable.measure(constraints.copy(minHeight = constraints.maxHeight + up, maxHeight = constraints.maxHeight + up))
                    layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, -up) }
                },
            ) {
                // Без фокуса рух кадру зупиняється одразу: згортання й прокрутка колонки не ділять конвеєр
                // з повноекранним рухом.
                if (live) SlideBackdrop(slide = item, forward = true, moving = focused)
            }
        }
        // Текст і кнопка — сам слайдер ([CinemaHero]) у межах видимої частини: згорнутий банер тримає
        // кнопку на нульовій висоті вгорі, а не невидимо під рядом (↓ з ряду знаходило її).
        // Слайдер міряється один раз — у розмір розкритого банера — і під час розкриття/згортання лише
        // зсувається низом за краєм (колонка тексту прив'язана до низу, тож картинка та сама). Раніше він
        // перемірювався щокадру під змінну висоту: розкладка до ~30 мс на кадр згортання.
        Box(
            modifier = Modifier.matchParentSize().padding(start = bleed, end = bleed).layout { measurable, constraints ->
                // Повністю згорнутий — як і раніше, у нульову висоту: кнопка лежить на верхньому краї банера,
                // і ↓ з ряду над ним її знаходить. Перемір — лише на перемиканні «згорнутий ↔ розкривається».
                if (open <= 0f) {
                    val placeable = measurable.measure(constraints)
                    return@layout layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(0, 0) }
                }
                val heroHeight = (full - BillboardTextBottom).roundToPx().coerceAtLeast(0)
                val placeable = measurable.measure(androidx.compose.ui.unit.Constraints.fixed(constraints.maxWidth, heroHeight))
                layout(constraints.maxWidth, constraints.maxHeight) {
                    val bottom = (BillboardTextBottom * open).roundToPx()
                    placeable.place(0, constraints.maxHeight - bottom - heroHeight)
                }
            },
        ) {
            CinemaHero(
                item = item,
                pool = emptyList(),
                watchFocus = watchFocus,
                onWatch = { onClick() },
                onNext = {},
                onPrev = {},
                kindLabel = kindLabel,
                uaAudio = ua,
                watchLabel = { buttonLabel },
                onLongWatch = onLongClick,
                watchModifier = buttonModifier,
                showOverview = false,
                heightFraction = 1f,
            )
        }
        // Плашка рекомендації — окремий знак у верхньому правому куті, на рівні верхньої навігації
        // (поза безпечною зоною екрана), а не частина тексту про фільм.
        kicker?.let {
            PickPill(
                text = it,
                modifier = Modifier.align(Alignment.TopEnd).padding(top = BillboardPillTop, end = bleed)
                    .graphicsLayer { alpha = open },
            )
        }
    }
}

/** Затримка виходу кадру схованого банера з композиції — після того, як прокрутка колонки осіла. */
private const val BillboardDisposeDelayMs = 300L

/** Скільки екрана займає білборд у фокусі: решта — назва й верхівки карток наступного ряду. */
private const val BillboardScreenShare = 0.82f

/** Плашка «Вибір Ліхтарика» від верху банера: рядок верхньої навігації, у межах безпечної зони. */
private val BillboardPillTop = 24.dp

/** Від кнопки до низу кадру — повітря перед назвою наступного ряду. */
private val BillboardTextBottom = 36.dp

/** Як далі під ряд колір кадру переходить у тло сторінки. */
private val BillboardRowBlend = 220.dp

/**
 * Елемент колонки «схований банер + ряд»: банер нульової висоти над рядом. Хто приходить згори (↓),
 * стає на кнопку банера, і той розкривається на весь екран, а ряд визирає під ним; ще ↓ — на ряд,
 * банер згортається. Одним елементом, а не двома: інакше схований банер лишав подвійний проміжок
 * між рядами.
 */
@Composable
internal fun BannerBeforeRow(
    banner: (@Composable (buttonModifier: Modifier) -> Unit)?,
    row: @Composable () -> Unit,
) {
    if (banner == null) {
        row()
        return
    }
    val button = remember { FocusRequester() }
    Column(
        modifier = Modifier
            .focusProperties {
                onEnter = {
                    if (requestedFocusDirection == androidx.compose.ui.focus.FocusDirection.Down) button.requestFocus()
                }
            }
            .focusGroup(),
    ) {
        banner(Modifier.focusRequester(button))
        row()
    }
}

/**
 * Широка секція Реаліті (.spot прототипу reality): панель 1728×440 px, кадр 1150 px праворуч
 * тане в --deep, ліворуч «Шоу · канал · рік», назва 60 px, опис у 3 рядки й «Відкрити».
 */
@Suppress("ModifierParameter") // buttonModifier — модифікатор кнопки (фокус), не кореня
@Composable
private fun RealitySpot(
    item: CatalogItem,
    kindLabel: String?,
    buttonLabel: String,
    buttonModifier: Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
    modifier: Modifier,
) {
    val deep = LikhtarColors.BackgroundDeep
    Box(
        modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(deep),
    ) {
        Box(Modifier.align(Alignment.CenterEnd).width(575.dp).fillMaxHeight()) {
            AsyncImage(
                model = TmdbImages.hero(item.backdropPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to deep, 0.3f to deep.copy(alpha = 0.6f), 0.62f to deep.copy(alpha = 0f))))
        }
        Column(
            Modifier
                .align(Alignment.CenterStart)
                .padding(start = 28.dp)
                .width(380.dp),
        ) {
            val kind = kindLabel ?: stringResource(R.string.cinema_kind_documentary)
            Text(
                listOf(kind, item.channel, item.year).filter(String::isNotBlank).joinToString(" · "),
                style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp),
                color = LikhtarColors.TextDim,
                maxLines = 1,
            )
            Text(
                item.title,
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 30.sp, letterSpacing = (-0.9).sp),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                item.overview,
                style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp, lineHeight = 16.3.sp),
                color = LikhtarColors.TextPrimary.copy(alpha = 0.78f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp, bottom = 14.dp),
            )
            ProtoButton(
                label = buttonLabel,
                onClick = onClick,
                onLongClick = onLongClick,
                modifier = buttonModifier.focusProperties {
                    left = FocusRequester.Cancel
                    right = FocusRequester.Cancel
                },
            )
        }
    }
}

/** Розтягнути елемент колонки на всю ширину екрана поверх її бічних полів. */
internal fun Modifier.fullBleed(): Modifier = layout { measurable, constraints ->
    val extra = (LikhtarDimens.ScreenPadding * 2).roundToPx()
    val width = constraints.maxWidth + extra
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
}

private val TitleSpotlightHeight = 230.dp

// Голова всесвіту тане в базу Кінозалу, як і вся сторінка.
private val UniverseTone = LikhtarColors.StageBase

/**
 * Кадр голови тане в тло сторінки знизу — довгим спадом у ТОЙ САМИЙ колір, що й тло.
 * Тло рівне, а не градієнт: голова прокручується, і під градієнтом її нижній край ставав
 * то світлішим, то темнішим за тло — виходив шов.
 */
private val HeadFade = Brush.verticalGradient(
    0.00f to UniverseTone.copy(alpha = 0f),
    0.35f to UniverseTone.copy(alpha = 0.15f),
    0.70f to UniverseTone.copy(alpha = 0.65f),
    1.00f to UniverseTone,
)

private val UniverseBackground = Brush.verticalGradient(0f to UniverseTone, 1f to UniverseTone)


/**
 * Банер франшизи дня (подача Disney+): кадр франшизи, ліворуч назва й «Детальніше»,
 * праворуч частини рядом. Лого — від фільму з назвою франшизи; немає — назва Oswald.
 */
@Composable
private fun SpotlightBand(
    row: CatalogRow,
    uaConfirmed: Set<Int>,
    onDetails: () -> Unit,
    onFocused: (CatalogItem) -> Unit,
    onClick: (CatalogItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SpotlightHeight)
            .clip(RoundedCornerShape(LikhtarDimens.CornerXLarge)),
    ) {
        AsyncImage(
            model = TmdbImages.backdrop(row.spotlight?.backdropPath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(modifier = Modifier.fillMaxSize().background(SpotlightScrim))
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.width(280.dp).padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val logo = row.spotlight?.logoPath
                if (logo != null) {
                    AsyncImage(
                        model = TmdbImages.logo(logo),
                        contentDescription = row.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(90.dp).fillMaxWidth(),
                    )
                } else {
                    Text(
                        text = row.title.uppercase(),
                        style = TextStyle(fontFamily = LikhtarType.Poster, fontSize = 38.sp, lineHeight = 40.sp),
                        color = LikhtarColors.TextPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                    )
                }
                Text(
                    text = stringResource(R.string.cinema_collection_kicker),
                    style = LikhtarType.Label.copy(letterSpacing = 6.sp),
                    color = LikhtarColors.TextSecondary,
                    modifier = Modifier.padding(top = 6.dp, bottom = 16.dp),
                )
                LikhtarButton(label = stringResource(R.string.cinema_details_button), onClick = onDetails, primary = true)
            }
            LikhtarRail(modifier = Modifier.weight(1f)) {
                itemsIndexed(row.items, key = { _, item -> item.id }) { index, item ->
                    // Картки Кінозалу ([KinoGridCard]), як у сітках сторінки.
                    KinoGridCard(
                        item = item,
                        wide = false,
                        width = PosterWidth,
                        watched = false,
                        ua = item.tmdbId in uaConfirmed,
                        order = null,
                        onClick = { onClick(item) },
                        onLongClick = LocalLongOpen.current?.takeIf { item.markable() }?.let { f -> { f(item) } },
                        modifier = Modifier
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .onFocusChanged { if (it.isFocused) onFocused(item) }
                            .remembered("i:${item.id}"),
                    )
                }
            }
        }
    }
}

/**
 * Ряд сітки горизонтальних карток: [BANNER_COLUMNS] на всю ширину. Службового заголовка
 * («Знайдено 34 із 34») немає — голова сторінки вже сказала, що це; номер несе картка.
 */
@Composable
private fun BannerGridRow(
    items: List<CatalogItem>,
    startPosition: Int,
    numbered: Boolean,
    watched: Set<String>,
    uaConfirmed: Set<Int>,
    firstFocus: FocusRequester?,
    onFocused: (CatalogItem) -> Unit,
    onClick: (CatalogItem) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = BANNER_COLUMNS,
) {
    BoxWithConstraints(modifier = modifier) {
        val cardWidth = (maxWidth - LikhtarDimens.CardGap * (columns - 1)) / columns
        Row(horizontalArrangement = Arrangement.spacedBy(LikhtarDimens.CardGap)) {
            items.forEachIndexed { column, item ->
                val position = startPosition + column
                KinoGridCard(
                        item = item,
                        wide = true,
                        width = cardWidth - LikhtarDimens.CardSlotX * 2,
                        watched = item.id in watched,
                        ua = item.tmdbId in uaConfirmed,
                        order = if (numbered) "${position + 1}" else null,
                        onClick = { onClick(item) },
                        onLongClick = LocalLongOpen.current?.takeIf { item.markable() }?.let { f -> { f(item) } },
                        modifier = Modifier
                            .onFocusChanged { if (it.isFocused) onFocused(item) }
                            .remembered("i:${item.id}")
                            .then(if (position == 0 && firstFocus != null) Modifier.focusRequester(firstFocus) else Modifier),
                    )
            }
        }
    }
}

/** Горизонтальних карток на екран у рядах сторінки всесвіту (плюс край наступної). */
private const val RAIL_COLUMNS = 3

/** Чотири в ряд — як у Disney+: картка ширша, лого читається з дивана. */
private const val BANNER_COLUMNS = 4

/** Перша частина «Відкрити всі» — три великі горизонтальні в ряд. */
private const val FEATURED_COLUMNS = 3

private val FranchiseHeadHeight = 300.dp
private val SpotlightHeight = 280.dp

/** Ліва частина банера темна під текст, права — кадр майже на повну яскравість. */
// .spot .veil прототипу: 90deg .92 → .6 на 38 % → 0 на 68 %.
private val SpotlightScrim = Brush.horizontalGradient(
    0.00f to LikhtarColors.Background.copy(alpha = 0.92f),
    0.38f to LikhtarColors.Background.copy(alpha = 0.6f),
    0.68f to LikhtarColors.Background.copy(alpha = 0f),
)

/** Фрази очікування добірки: що справді відбувається, без «завантажую». */
@Composable
internal fun collectionPhrases(): List<String> = stringArrayResource(R.array.cinema_collection_phrases).toList()


/** Дії вітрини сторінки стрімінгу. */
internal class Showcase(
    /** Назва каналу — знак і світло (Channel Identity): стрімінг, мовник Реаліті. */
    val name: String,
    /** Стрімінг зі своїм застосунком; `null` — канал без застосунку (бренди Реаліті), кнопки «Відкрити» немає. */
    val service: com.likhtar.home.core.model.StreamingService? = null,
    /** Тайтли вітрини (з описом); у першому ряду їх уже немає. */
    val items: List<CatalogItem>,
    /** Головна кнопка — сторінка тайтлу (там і вибір, де дивитись), а не одразу сервіс. */
    val onOpen: (CatalogItem) -> Unit,
    val inList: Set<String> = emptySet(),
    val onOpenService: (() -> Unit)? = null,
    /** «У список»; `null` — сторінка без закладок, кнопки немає. */
    val onToggleList: ((CatalogItem) -> Unit)? = null,
)

/**
 * Шапка-вітрина сторінки стрімінгу (як канал в Apple TV): кадр тайтлу з «Нового» на весь екран,
 * ліворуч знак сервісу, назва, мета й зачин; «Дивитись у …» відкриває сам тайтл у застосунку,
 * круглі — «У список» і «Відкрити …». ←/→ з крайніх кнопок гортає до п'яти тайтлів.
 */
@Composable
private fun androidx.compose.foundation.lazy.LazyItemScope.StreamingShowcase(
    showcase: Showcase,
    firstFocus: FocusRequester,
    downFocus: FocusRequester,
    uaAudio: Set<Int>,
    modifier: Modifier = Modifier,
) {
    val pool = showcase.items
    var index by rememberSaveable { mutableIntStateOf(0) }
    val item = pool[index.mod(pool.size)]
    var hint by remember { mutableStateOf<String?>(null) }
    // Світло кадру — та сама реалізація, що в Кінозалі й Saga: кольори арту, блідий — без кольору.
    val lights = com.likhtar.home.core.designsystem.rememberAmbientLights(TmdbImages.backdropThumb(item.backdropPath))
    Box(modifier = modifier.fullBleed().height(ShowcaseHeight)) {
        AsyncImage(
            // Кадр без вбудованого тексту, коли TMDB його має (CatalogListViewModel.loadShowcase): назва — знаком нижче.
            model = TmdbImages.backdrop(item.backdropPath),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.fillMaxSize(),
        )
        // Затемнення — у StageBase: знизу спадом у ряди, ліворуч — лише еліпсом під колонкою; кадр праворуч чистий.
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val fade = Brush.verticalGradient(
                    0.5f to LikhtarColors.StageBase.copy(alpha = 0f),
                    0.82f to LikhtarColors.StageBase.copy(alpha = 0.62f),
                    1f to LikhtarColors.StageBase,
                )
                val c = androidx.compose.ui.geometry.Offset(size.width * 0.16f, size.height * 0.72f)
                val rx = size.width * 0.58f
                val pool = Brush.radialGradient(
                    0f to LikhtarColors.StageBase.copy(alpha = 0.85f),
                    0.5f to LikhtarColors.StageBase.copy(alpha = 0.55f),
                    1f to Color.Transparent,
                    center = c,
                    radius = rx,
                )
                onDrawBehind {
                    drawRect(fade)
                    scale(1f, 0.8f, pivot = c) {
                        drawRect(pool, topLeft = androidx.compose.ui.geometry.Offset(c.x - rx, c.y - rx), size = androidx.compose.ui.geometry.Size(rx * 2f, rx * 2f))
                    }
                }
            },
        )
        Box(Modifier.matchParentSize().ambientSpots(lights, top = { it.height * 0.82f }, height = { it.height * 0.6f }, strength = { 0.5f }))
        // Брендова зона — окремо від тайтлу, у лівому верхньому куті: знак платформи стоїть на місці при зміні слайдів.
        ChannelMark(
            identity = remember(showcase.name) { channelIdentity(showcase.name) },
            height = 30.dp,
            modifier = Modifier.align(Alignment.TopStart).padding(start = LikhtarDimens.ScreenPadding, top = 34.dp),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = LikhtarDimens.ScreenPadding, bottom = 22.dp).width(440.dp),
        ) {
            // Далі — точно як слайдер Кінозалу: знак із Signature Accent і локальною назвою, Editorial-мета, опис.
            TitleLogoArea(
                logoPath = item.logoPath,
                title = item.title,
                height = HeroLogoHeight,
                localTitle = true,
                signature = true,
                hiRes = true,
                widthFraction = 0.86f,
                fallbackStyle = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 38.sp, lineHeight = 38.sp, letterSpacing = (-0.76).sp),
            )
            EditorialMeta(item = item, kindLabel = null, ua = item.tmdbId in uaAudio, modifier = Modifier.padding(top = 11.dp))
            if (item.overview.isNotBlank()) Text(
                text = item.overview,
                style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp, lineHeight = 18.5.sp, shadow = OverviewShadow),
                color = LikhtarColors.TextPrimary.copy(alpha = 0.9f),
                // Два рядки, а не три: колонка тайтлу не доростає до брендової зони платформи вгорі.
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
            // «Відкрити застосунок» — лише в стрімінгу; у каналу Реаліті застосунку немає.
            val openService = showcase.onOpenService?.takeIf { showcase.service != null }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 14.dp)) {
                ProtoButton(
                    // «Netflix» уже є знаком над назвою — на кнопці його не повторюємо.
                    label = stringResource(R.string.cinema_watch),
                    onClick = { showcase.onOpen(item) },
                    modifier = Modifier
                        .focusRequester(firstFocus)
                        .focusProperties { down = downFocus }
                        .onPreviewKeyEvent { e ->
                            if (e.type != KeyEventType.KeyDown || pool.size <= 1) return@onPreviewKeyEvent false
                            when {
                                e.key == Key.DirectionLeft -> { index = (index - 1).mod(pool.size); true }
                                // Без інших кнопок (канал Реаліті) → гортає з самої «Дивитись».
                                e.key == Key.DirectionRight && showcase.onToggleList == null && openService == null -> { index = (index + 1).mod(pool.size); true }
                                else -> false
                            }
                        },
                )
                val listed = item.id in showcase.inList
                val toggleList = showcase.onToggleList
                if (toggleList != null) RoundAction(
                    label = stringResource(if (listed) R.string.cinema_in_watchlist else R.string.cinema_add_to_watchlist).removePrefix("✓").removePrefix("＋").trim(),
                    onClick = { toggleList(item) },
                    onHint = { hint = it },
                    modifier = Modifier.focusProperties { down = downFocus }.onPreviewKeyEvent { e ->
                        if (openService == null && e.type == KeyEventType.KeyDown && e.key == Key.DirectionRight && pool.size > 1) {
                            index = (index + 1).mod(pool.size); true
                        } else false
                    },
                ) { focused ->
                    androidx.tv.material3.Icon(
                        painterResource(if (listed) com.likhtar.home.core.designsystem.R.drawable.ic_solar_check_read else com.likhtar.home.core.designsystem.R.drawable.ic_solar_add_circle),
                        null, tint = if (focused) LikhtarColors.AmberOnPaper else LikhtarColors.Paper, modifier = Modifier.size(20.dp),
                    )
                }
                if (openService != null) RoundAction(
                    label = stringResource(R.string.cinema_open_app, showcase.name),
                    onClick = openService,
                    onHint = { hint = it },
                    modifier = Modifier.focusProperties { down = downFocus }.onPreviewKeyEvent { e ->
                        if (e.type == KeyEventType.KeyDown && e.key == Key.DirectionRight && pool.size > 1) {
                            index = (index + 1).mod(pool.size); true
                        } else false
                    },
                ) { focused ->
                    androidx.tv.material3.Icon(
                        painterResource(com.likhtar.home.core.designsystem.R.drawable.ic_solar_play_circle),
                        null, tint = if (focused) LikhtarColors.AmberOnPaper else LikhtarColors.Paper, modifier = Modifier.size(20.dp),
                    )
                }
                Text(hint.orEmpty(), style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp), color = LikhtarColors.WarmStone)
            }
            if (pool.size > 1) HeroDots(count = pool.size, active = index.mod(pool.size))
        }
    }
}

private const val SHOWCASE_SIZE = 5

/** Вітрина — майже весь екран: знизу визирає лише перший ряд. */
private val ShowcaseHeight = 430.dp

/**
 * Дата з сервера в підпис ряду: голе «15.11» — дата додавання («Додано 15.11»), «до 20.11» — коли тайтл
 * зникає («Доступно до 20.11»). Інше («вийде 1 грудня», «S01E02») — як є.
 */
internal fun channelNote(note: String, added: String, until: String): String? {
    val n = note.trim()
    if (n.isEmpty()) return null
    if (Regex("""\d{1,2}\.\d{1,2}(\.\d{2,4})?""").matches(n)) return added.format(n)
    if (n.startsWith("до ")) return until.format(n.removePrefix("до ").trim())
    return n
}
