package com.likhtar.home.feature.search

import androidx.annotation.DrawableRes
import com.likhtar.home.core.designsystem.LikhtarColors
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.key.onPreviewKeyEvent
import com.likhtar.home.core.designsystem.tryFocus
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.Candidate
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.ResumeCard
import com.likhtar.home.core.catalog.TitleKind
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.catalog.WatchMood
import com.likhtar.home.core.catalog.WatchFormat
import com.likhtar.home.core.designsystem.CatalogPosterCard
import com.likhtar.home.core.designsystem.PosterHeight
import com.likhtar.home.core.designsystem.PosterWidth
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarIcons
import com.likhtar.home.core.designsystem.LikhtarVoice
import com.likhtar.home.core.designsystem.LikhtarRail
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.NoBringIntoView
import com.likhtar.home.core.designsystem.ProtoButton
import com.likhtar.home.core.designsystem.R as DsR
import com.likhtar.home.core.designsystem.ResumeTile
import com.likhtar.home.core.designsystem.SectionTitle
import com.likhtar.home.core.designsystem.cardSlot
import com.likhtar.home.core.designsystem.focusDirections
import kotlinx.coroutines.launch

/**
 * Ліхтарик за прототипом (site/search): пошук і радник «Що подивитись» на одному
 * екрані. Згори — запит і кнопки, під ними недавні пошуки або два питання радника; ліворуч —
 * голос Ліхтарика (думка, що друкується, і знак, що розгоряється, поки він думає); праворуч —
 * банер найкращого збігу чи поради у фокусі; знизу — ряд порад із поясненням «чому».
 * Нижче згину — історія, закладки й добірки за смаком; сторінка їде вгору цілою.
 * Розміри — з прототипу (1920×1080 px, 1 dp = 2 px), відраховані від верху екрана.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LikhtarikPage(
    state: SearchUiState,
    advisor: AdvisorUiState,
    shelves: Shelves,
    voiceOnTv: Boolean,
    canAsk: Boolean,
    queryFocus: FocusRequester,
    menuFocus: FocusRequester,
    voiceFocus: FocusRequester,
    phoneFocus: FocusRequester,
    /** Куди стати на вході: у раднику — вибраний настрій, у пошуку — найкращий збіг. */
    startFocus: FocusRequester,
    bookmarksFocus: FocusRequester,
    onType: (String) -> Unit,
    onSubmit: () -> Unit,
    onVoice: () -> Unit,
    onPhone: () -> Unit,
    onAdvisor: () -> Unit,
    onPickRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onFormat: (WatchFormat) -> Unit,
    onMood: (WatchMood) -> Unit,
    open: (CatalogItem) -> Unit,
    playCard: (ResumeCard) -> Unit,
    onForget: (ResumeCard) -> Unit,
    onBookmark: (CatalogItem) -> Unit,
    shows: List<com.likhtar.home.core.catalog.TrackedShow> = emptyList(),
    week: List<com.likhtar.home.core.catalog.CalendarEvent> = emptyList(),
    today: String = "",
    hero: HeroPick? = null,
    onHeroPlay: (HeroPick) -> Unit = {},
    onShow: (com.likhtar.home.core.catalog.TrackedShow) -> Unit = {},
    onShowLong: (com.likhtar.home.core.catalog.TrackedShow) -> Unit = {},
    onEvent: (com.likhtar.home.core.catalog.CalendarEvent) -> Unit = {},
    onCalendar: () -> Unit = {},
    /** Знак назви для героя, якого немає в самому тайтлі (розклад TMDB, порада). */
    /** Тайтл героя з описом, оцінкою й знаком — як у героя Кінозалу. */
    heroOf: suspend (CatalogItem) -> CatalogItem = { it },
    game: com.likhtar.home.feature.cinema.TriviaUi = com.likhtar.home.feature.cinema.TriviaUi(),
    onGameAnswer: (Boolean) -> Unit = {},
    onGameNext: () -> Unit = {},
) {
    val searching = state.query.isNotBlank()
    // Радник — бічною панеллю (макет «Новий Ліхтарик», екран 4), а не пігулками на пів сторінки.
    var advisorOpen by remember { mutableStateOf(false) }
    if (advisorOpen) AdvisorPanel(advisor, onFormat = onFormat, onMood = onMood, onDismiss = { advisorOpen = false })
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    // Ряд у фокусі стає під рядок пошуку (меню сховане), як ряди Кінозалу під його меню.
    val anchor = with(density) { 40.dp.toPx() }
    var down by remember { mutableStateOf(false) }
    val picks = advisor.picks
    // Банер — перша порада, ряд — решта: та сама картка двічі поруч не стоїть.
    val spotCandidate = if (!searching) picks.firstOrNull() else null
    // Без запиту й без поради радника — герой «нове для вас» (екран 1); інакше — банер і ряд, як були.
    val heroMode = !searching && picks.isEmpty() && !advisor.loading
    val heroPick = hero.takeIf { heroMode }
    // Герой доїжджає пізніше за кнопки (трекер і полиці вантажаться) — курсор уже стояв на
    // «Що подивитись». Поки людина нічого не натиснула, переводимо його на головну дію героя.
    var touched by remember { mutableStateOf(false) }
    LaunchedEffect(heroPick != null) {
        if (heroPick == null || touched) return@LaunchedEffect
        repeat(com.likhtar.home.core.designsystem.FOCUS_FRAMES) {
            androidx.compose.runtime.withFrameNanos { }
            if (!touched && startFocus.tryFocus()) return@LaunchedEffect
        }
    }
    val thinking = if (searching) state.aiPending || state.status == SearchStatus.LOADING else advisor.loading
    // Поле й недавні запити гаснуть, поки сторінка їде до рядів: не лізуть під верхнє меню.
    val railLift = with(density) { (HeroBlock - 75.dp).toPx() }
    val screenHeight = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp
    val topFocus: Modifier = Modifier.onFocusChanged {
        if (it.hasFocus && scroll.value != 0) {
            down = false
            scope.launch { scroll.animateScrollTo(0, tween(350)) }
        }
    }

    // Шпалери під Ліхтариком немає (LikhtarApp) — тло StageBase, як у Кінозалі; світло — лише з кадру героя.
    Box(
        Modifier
            .fillMaxSize()
            .background(LikhtarColors.StageBase)
            .onPreviewKeyEvent { touched = true; false },
    ) {
        CompositionLocalProvider(LocalBringIntoViewSpec provides NoBringIntoView) {
            Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                // Герой — у пропорціях слайдера Кінозалу: колонка до низу блоку, кадр і світло на висоту екрана;
                // перший ряд під ним видно частково.
                val spotItem = if (searching) state.best else spotCandidate?.item
                Box(Modifier.fillMaxWidth().height(HeroBlock).then(topFocus)) {
                    if (heroPick != null) {
                        val heroItem = when (heroPick) {
                            is HeroPick.NewEpisode -> heroPick.show.item
                            is HeroPick.Continue -> heroPick.item.asCatalogItem()
                            is HeroPick.Advice -> heroPick.item
                        }
                        LikhtarikStage(
                            stage = heroStage(heroPick),
                            onPlay = { onHeroPlay(heroPick) },
                            onSecondary = { open(heroItem) },
                            playFocus = startFocus,
                            heroOf = heroOf,
                            blockHeight = HeroBlock,
                            screenHeight = screenHeight,
                        )
                    }
                    // Найкращий збіг пошуку й порада радника — тим самим героєм.
                    if (!heroMode && spotItem != null) {
                        val dim by animateFloatAsState(if (thinking) 0.45f else 1f, tween(500), label = "spotDim")
                        val worth = spotCandidate?.worth?.takeIf { it.isNotBlank() }?.let { stringResource(R.string.search_worth, it) }
                        LikhtarikStage(
                            stage = HeroStage(
                                // Порада радника: опис — «Чи варто» радника, а не синопсис.
                                item = if (!searching && worth != null) spotItem.copy(overview = worth) else spotItem,
                                pill = when {
                                    !searching -> stringResource(R.string.search_likhtarik_pick)
                                    spotItem in state.ai && state.descriptive -> stringResource(R.string.search_likhtarik_pick)
                                    else -> stringResource(R.string.search_section_best)
                                },
                                playLabel = stringResource(R.string.search_open),
                                // Голос Ліхтарика — поки він думає; у раднику — чому саме це.
                                note = if (searching) (if (thinking) state.aiRefined.ifBlank { searchStatus(state) } else null) else spotCandidate?.why,
                            ),
                            onPlay = { open(spotItem) },
                            onLongPlay = { onBookmark(spotItem) },
                            playFocus = startFocus,
                            heroOf = heroOf,
                            blockHeight = HeroBlock,
                            screenHeight = screenHeight,
                            dim = { dim },
                        )
                    }
                    // .ask: з 140 px (під новою шапкою 56 dp), поле й три кнопки.
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            // На місці верхнього меню (воно сховане, з'являється на ↑).
                            .offset(y = SearchRowTop)
                            .padding(horizontal = LikhtarDimens.ScreenPadding)
                            .fillMaxWidth()
                            // Ряд порад піднімає сторінку — поле зникає, а не лізе під верхнє меню.
                            .graphicsLayer { alpha = (1f - scroll.value / railLift).coerceIn(0f, 1f) }
                            .then(topFocus),
                    ) {
                        QueryField(
                            query = state.draft,
                            placeholder = stringResource(if (canAsk) R.string.search_query_placeholder else R.string.search_query_placeholder_plain),
                            onQueryChange = onType,
                            onSubmit = onSubmit,
                            onClear = {},
                            queryFocusRequester = queryFocus,
                            menuFocusRequester = menuFocus,
                            // ↓ з поля — на головну дію героя чи збігу, а не на найближчу за геометрією
                            // кнопку: колонка героя тепер ліворуч під полем, і ↓ падав на «Усі серії».
                            contentFocusRequester = startFocus.takeIf { heroPick != null || (!heroMode && spotItem != null) },
                            modifier = Modifier.weight(1f),
                        )
                        val up = Modifier.focusDirections { this.up = menuFocus }
                        if (voiceOnTv) ProtoButton(
                            label = stringResource(R.string.search_voice),
                            onClick = onVoice,
                            icon = DsR.drawable.ic_solar_mic,
                            height = 42.dp,
                            background = LikhtarColors.GlassOnArt,
                            modifier = up.focusRequester(voiceFocus),
                        )
                        ProtoButton(
                            label = stringResource(R.string.search_from_phone),
                            onClick = onPhone,
                            icon = DsR.drawable.ic_solar_phone,
                            height = 42.dp,
                            background = LikhtarColors.GlassOnArt,
                            modifier = up.focusRequester(phoneFocus),
                        )
                        // Без власної бурштинової рамки: поверх фокусу вона давала подвійну обвідку.
                        ProtoButton(
                            label = stringResource(R.string.search_what_to_watch),
                            onClick = {
                                onAdvisor()
                                advisorOpen = true
                            },
                            icon = DsR.drawable.ic_solar_magic,
                            height = 42.dp,
                            background = LikhtarColors.GlassOnArt,
                            // Ні героя, ні поради — вхід сюди: це єдине, що на сторінці робить щось.
                            modifier = if (heroMode && heroPick == null) up.focusRequester(startFocus) else up,
                        )
                    }

                    // Недавні запити — внизу праворуч, на рівні кнопки героя (там, де в Кінозалі «↓ Більше добірок»),
                    // а не над героєм: герой має ту саму висоту в усіх режимах, і високий знак не лізе на пігулки.
                    val line2 = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = LikhtarDimens.ScreenPadding, bottom = HeroBottom + 3.dp)
                        .height(32.dp)
                        // Ряд у фокусі піднімає сторінку — пігулки гаснуть разом із полем, а банер
                        // займає їхню смугу.
                        .graphicsLayer { alpha = (1f - scroll.value / railLift).coerceIn(0f, 1f) }
                        .then(topFocus)
                    if (searching) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = line2,
                        ) {
                            if (state.recent.isNotEmpty()) {
                                state.recent.take(3).forEach { q ->
                                    PillChip(q, on = q == state.query, icon = DsR.drawable.ic_solar_history_line, onClick = { onPickRecent(q) })
                                }
                                PillChip(stringResource(R.string.search_recent_clear), muted = true, onClick = onClearRecent)
                            } else {
                                Label(stringResource(if (canAsk) R.string.search_hint else R.string.search_hint_plain))
                            }
                        }
                    }

                    // .voice: з 352 px, 500×340 px.
                    if (heroPick == null && (heroMode || spotItem == null)) LikhtarVoice(
                        name = stringResource(R.string.search_likhtarik),
                        status = if (searching) searchStatus(state) else advisorStatus(advisor),
                        text = when {
                            searching -> state.aiRefined
                            heroMode -> stringResource(R.string.search_hero_empty)
                            else -> advisorThought(advisor)
                        },
                        thinking = thinking,
                        modifier = Modifier.offset(x = LikhtarDimens.ScreenPadding, y = if (heroMode) 80.dp else 120.dp).width(if (heroMode) 420.dp else 232.dp),
                    )

                }

                val below: @Composable (Modifier, () -> Float) -> Modifier = { m, top ->
                    m.onFocusChanged {
                        if (it.hasFocus) {
                            down = true
                            scope.launch {
                                // Позицію — після того, як розкладка осіла: ряд, з якого пішли, ховає свій інфоблок
                                // (~160 dp), і все нижче піднімається. Стара позиція заводила рамку під меню.
                                androidx.compose.runtime.withFrameNanos { }
                                androidx.compose.runtime.withFrameNanos { }
                                scroll.animateScrollTo((top() - anchor).toInt().coerceAtLeast(0), tween(350))
                            }
                        }
                    }
                }
                // Результати пошуку й поради радника — рядами Кінозалу; «чому» Ліхтарика — в інфоблоці під карткою.
                val groups: List<Pair<String?, List<CatalogItem>>> = if (searching) {
                    listOf(
                        null to state.aiRest,
                        stringResource(R.string.search_section_shows) to state.showItems,
                        stringResource(R.string.search_section_movies) to state.movies,
                        stringResource(R.string.search_section_series) to state.series,
                    ).filter { it.second.isNotEmpty() }
                } else {
                    listOf(null to picks.drop(1).map { it.item }).filter { it.second.isNotEmpty() }
                }
                val why: Map<String, String> = if (searching) state.aiWhy else picks.associate { it.item.id to it.why }
                val mainTitle = if (searching) {
                    if (state.aiRest.isNotEmpty()) stringResource(R.string.search_section_ai_for_query) else stringResource(R.string.search_section_best)
                } else {
                    stringResource(R.string.search_advisor_rail)
                }
                groups.forEach { (title, items) ->
                    var top by remember(title) { mutableFloatStateOf(0f) }
                    LikhtarikRail(
                        title = title ?: mainTitle,
                        items = items,
                        open = open,
                        onBookmark = onBookmark,
                        why = { why[it.id] },
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top },
                    )
                }

                // Нижче згину: ряд у фокусі стає під верхнє меню (150 px).
                var historyTop by remember { mutableFloatStateOf(0f) }
                var bookmarksTop by remember { mutableFloatStateOf(0f) }
                if (!searching && shows.any { it.state != com.likhtar.home.core.catalog.ShowState.DROPPED }) {
                    var top by remember { mutableFloatStateOf(0f) }
                    // «Мої серіали» — вітрина Кінозалу: статус у куті, прогрес по краю, під карткою — де ти в серіалі.
                    MyShowsShelf(
                        shows = shows,
                        onShow = onShow,
                        onShowLong = onShowLong,
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top }
                            .padding(start = LikhtarDimens.ScreenPadding, end = LikhtarDimens.ScreenPadding, bottom = 24.dp),
                    )
                }
                // «Кинуті» — згорнуто: є куди подивитись і звідки повернути, але не заважає.
                val dropped = shows.count { it.state == com.likhtar.home.core.catalog.ShowState.DROPPED }
                // Повернули останнього кинутого — розділ зник разом із фокусом; не в меню, а на героя.
                var hadDropped by remember { mutableStateOf(false) }
                LaunchedEffect(dropped) {
                    if (hadDropped && dropped == 0) {
                        androidx.compose.runtime.withFrameNanos { }
                        startFocus.tryFocus()
                    }
                    hadDropped = dropped > 0
                }
                if (!searching && dropped > 0) {
                    var droppedOpen by remember { mutableStateOf(false) }
                    var top by remember { mutableFloatStateOf(0f) }
                    FoldSection(
                        title = stringResource(com.likhtar.home.feature.cinema.R.string.tracker_dropped_section) + " · $dropped",
                        hint = stringResource(com.likhtar.home.feature.cinema.R.string.tracker_dropped_hint),
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top },
                    ) {
                        Column {
                            ProtoButton(
                                label = stringResource(if (droppedOpen) com.likhtar.home.feature.cinema.R.string.tracker_dropped_hide else com.likhtar.home.feature.cinema.R.string.tracker_dropped_show),
                                onClick = { droppedOpen = !droppedOpen },
                                icon = null,
                                height = 32.dp,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                            if (droppedOpen) com.likhtar.home.feature.cinema.MyShowsRail(shows, onOpen = onShow, onLongClick = onShowLong, onlyDropped = true)
                        }
                    }
                }
                if (!searching && (week.isNotEmpty() || shows.isNotEmpty())) {
                    var top by remember { mutableFloatStateOf(0f) }
                    // Компактний тиждень: назва всередині блоку, висота стала.
                    WeekCompact(
                        today = today,
                        events = week,
                        onOpen = onEvent,
                        onCalendar = onCalendar,
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top }
                            .padding(start = LikhtarDimens.ScreenPadding, end = LikhtarDimens.ScreenPadding, bottom = 18.dp),
                    )
                }
                game.shown?.takeIf { !searching }?.let { statement ->
                    var top by remember { mutableFloatStateOf(0f) }
                    FoldSection(
                        title = stringResource(com.likhtar.home.feature.cinema.R.string.trivia_kicker),
                        hint = stringResource(com.likhtar.home.feature.cinema.R.string.trivia_hint),
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top },
                    ) {
                        GameCard(game, statement, onAnswer = onGameAnswer, onNext = onGameNext, onOpen = { open(statement.item) })
                    }
                }
                // Закладки — рядом Кінозалу, як і решта тайтлів сторінки.
                if (shelves.bookmarks.isNotEmpty()) {
                    LikhtarikRail(
                        title = stringResource(R.string.search_section_bookmarks),
                        items = shelves.bookmarks,
                        open = open,
                        onBookmark = onBookmark,
                        anchor = bookmarksFocus,
                        modifier = below(Modifier.onGloballyPositioned { bookmarksTop = it.positionInParent().y }) { bookmarksTop },
                    )
                }
                // Ряди рекомендацій — рядами Кінозалу. «Бо вам сподобалась…» пояснює сама назва ряду; думка
                // Ліхтарика про смак — його «чому» під карткою у фокусі.
                shelves.personal.forEach { shelf ->
                    var top by remember(shelf.title) { mutableFloatStateOf(0f) }
                    LikhtarikRail(
                        title = shelf.title,
                        items = shelf.items,
                        open = open,
                        onBookmark = onBookmark,
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top },
                    )
                }
                shelves.advice?.takeIf { it.items.isNotEmpty() }?.let { advice ->
                    var top by remember { mutableFloatStateOf(0f) }
                    LikhtarikRail(
                        title = stringResource(R.string.search_section_advice),
                        items = advice.items,
                        open = open,
                        onBookmark = onBookmark,
                        why = { advice.thought.ifBlank { null } },
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top },
                    )
                }
                state.starters.forEach { shelf ->
                    var top by remember(shelf.title) { mutableFloatStateOf(0f) }
                    LikhtarikRail(
                        title = shelf.title,
                        items = shelf.items,
                        open = open,
                        onBookmark = onBookmark,
                        modifier = below(Modifier.onGloballyPositioned { top = it.positionInParent().y }) { top },
                    )
                }
                // Історія — як «Продовжити перегляд» Кінозалу: заголовок ряду й плитки ResumeTile завширшки картки ряду.
                if (shelves.history.isNotEmpty()) {
                    Column(
                        below(Modifier.onGloballyPositioned { historyTop = it.positionInParent().y }) { historyTop }
                            .padding(start = LikhtarDimens.ScreenPadding, end = LikhtarDimens.ScreenPadding, bottom = 24.dp),
                    ) {
                        SectionTitle(text = stringResource(R.string.search_history_title))
                        LikhtarRail {
                            itemsIndexed(shelves.history, key = { _, card -> card.id }) { _, card ->
                                ResumeTile(
                                    title = card.title,
                                    subtitle = cardNote(card, androidx.compose.ui.platform.LocalResources.current),
                                    imageUrl = card.imageUrl,
                                    logoUrl = card.logoUrl,
                                    progress = card.continueItem?.takeIf { !it.finished }?.progress,
                                    onClick = { playCard(card) },
                                    onLongClick = card.continueItem?.let { { onForget(card) } },
                                    modifier = Modifier.width(com.likhtar.home.feature.cinema.CatalogBannerWidth).cardSlot(),
                                )
                            }
                        }
                    }
                }
                // Лише поле внизу: останній ряд стає до низу екрана, а не під меню з порожнечею під ним
                // (560 dp запасу були під постери 80×120).
                Spacer(Modifier.height(24.dp))
            }
        }
        // .topshade: під меню — тло, щоб ряди під ним не читались крізь нього.
        // Щойно сторінка зрушила — тінь: інакше постери проїжджали під пігулками меню (меню тепер вище, 72 dp).
        val shade by animateFloatAsState(if (down || scroll.value > 0) 1f else 0f, tween(300), label = "shade")
        Box(
            Modifier
                .fillMaxWidth()
                // Меню сховане — лише м'який край угорі; заголовок ряду у фокусі (40 dp) не накриває.
                .height(36.dp)
                .graphicsLayer { alpha = shade }
                .background(Brush.verticalGradient(0.3f to LikhtarColors.StageBase, 1f to LikhtarColors.StageBase.copy(alpha = 0f))),
        )
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text,
        style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp),
        color = LikhtarColors.TextDim,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(end = 3.dp),
    )
}

/** .chip прототипу: 58 px, поле 26 px, 23 px / 600; вибрана — світліша з бурштиновою цяткою. */
@Composable
internal fun PillChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    on: Boolean = false,
    muted: Boolean = false,
    @DrawableRes icon: Int? = null,
) {
    FocusableSurface(
        onClick = onClick,
        modifier = modifier.height(29.dp),
        shape = RoundedCornerShape(LikhtarDimens.CornerPill),
        background = when {
            muted -> Color.Transparent
            on -> LikhtarColors.Paper.copy(alpha = 0.16f)
            else -> LikhtarColors.GlassOnArt
        },
        focusedBackground = LikhtarColors.Paper,
        borderColor = Color.Transparent,
        focusedScale = 1.05f,
        instantFill = true,
    ) { focused ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier.align(Alignment.Center).padding(horizontal = 13.dp),
        ) {
            if (on) {
                Box(
                    Modifier
                        .size(4.5.dp)
                        .drawBehind {
                            if (!focused) drawCircle(LikhtarColors.Amber.copy(alpha = 0.4f), radius = size.minDimension)
                            drawCircle(if (focused) LikhtarColors.AmberOnPaper else LikhtarColors.Glow)
                        },
                )
            }
            if (icon != null) Icon(painterResource(icon), null, tint = if (focused) LikhtarColors.InkOnPaper else LikhtarColors.TextDim, modifier = Modifier.size(12.dp))
            Text(
                text,
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
                color = when {
                    focused -> LikhtarColors.Background
                    muted -> LikhtarColors.TextDim
                    else -> LikhtarColors.TextPrimary
                },
                maxLines = 1,
            )
        }
    }
}


/** Секція під згином (.more section): заголовок 28 px, підказка 21 px, ряд. */
@Composable
private fun FoldSection(title: String, hint: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.padding(start = LikhtarDimens.ScreenPadding, bottom = 18.dp)) {
        SectionTitle(title, modifier = Modifier.padding(bottom = 0.dp))
        if (hint.isNotBlank()) {
            Text(
                hint,
                style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp),
                color = LikhtarColors.TextDim,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
        content()
    }
}

@Composable
internal fun formatLabel(f: WatchFormat): String = stringResource(
    when (f) {
        WatchFormat.MOVIE -> R.string.search_format_movie
        WatchFormat.TV -> R.string.search_format_tv
        WatchFormat.ANIME -> R.string.search_format_anime
        WatchFormat.CARTOON -> R.string.search_format_cartoon
        WatchFormat.DOC -> R.string.search_format_doc
        WatchFormat.REALITY -> R.string.search_format_reality
    },
)

@Composable
internal fun moodLabel(m: WatchMood): String = stringResource(
    when (m) {
        WatchMood.LIGHT -> R.string.search_mood_light
        WatchMood.TENSE -> R.string.search_mood_tense
        WatchMood.SMART -> R.string.search_mood_smart
        WatchMood.FUNNY -> R.string.search_mood_funny
        WatchMood.ROMANTIC -> R.string.search_mood_romantic
        WatchMood.MYSTERY -> R.string.search_mood_mystery
        WatchMood.ADVENTURE -> R.string.search_mood_adventure
    },
)

@Composable
private fun formatPhrase(f: WatchFormat?): String = f?.let { formatLabel(it) } ?: stringResource(R.string.search_format_any)

@Composable
private fun moodWord(m: WatchMood): String = stringResource(
    when (m) {
        WatchMood.LIGHT -> R.string.search_mood_word_light
        WatchMood.TENSE -> R.string.search_mood_word_tense
        WatchMood.SMART -> R.string.search_mood_word_smart
        WatchMood.FUNNY -> R.string.search_mood_word_funny
        WatchMood.ROMANTIC -> R.string.search_mood_word_romantic
        WatchMood.MYSTERY -> R.string.search_mood_word_mystery
        WatchMood.ADVENTURE -> R.string.search_mood_word_adventure
    },
)

@Composable
private fun advisorStatus(a: AdvisorUiState): String = when {
    a.loading -> stringResource(R.string.search_advisor_picking)
    a.format == null && a.mood == null -> stringResource(R.string.search_advisor_ask)
    a.mood == null -> formatPhrase(a.format)
    else -> stringResource(R.string.search_advisor_status, formatPhrase(a.format), moodWord(a.mood))
}

/** «На одну серію — те, що триматиме до кінця. Ось чотири поради, з першої я б і почав.» */
@Composable
private fun advisorThought(a: AdvisorUiState): String {
    if (a.loading) return ""
    if (a.format == null && a.mood == null) return stringResource(R.string.search_advisor_ask_text)
    val time = formatPhrase(a.format)
    val lead = stringResource(
        when (a.mood) {
            null -> R.string.search_lead_any
            WatchMood.LIGHT -> R.string.search_lead_light
            WatchMood.TENSE -> R.string.search_lead_tense
            WatchMood.SMART -> R.string.search_lead_smart
            WatchMood.FUNNY -> R.string.search_lead_funny
            WatchMood.ROMANTIC -> R.string.search_lead_romantic
            WatchMood.MYSTERY -> R.string.search_lead_mystery
            WatchMood.ADVENTURE -> R.string.search_lead_adventure
        },
    )
    if (a.picks.isEmpty() && a.offline) return stringResource(R.string.search_advisor_offline)
    if (a.picks.isEmpty()) return stringResource(R.string.search_advisor_none, time, lead)
    return stringResource(R.string.search_advisor_thought, time, lead, pluralStringResource(R.plurals.search_advice_count, a.picks.size, a.picks.size))
}

@Composable
private fun searchStatus(state: SearchUiState): String {
    val best = state.best?.takeIf { it in state.ai && state.descriptive } ?: state.best?.takeIf { !state.aiPending }
    return when {
        state.aiPending || state.status == SearchStatus.LOADING -> stringResource(R.string.search_thought_pending, state.query.trim()) + "…"
        best != null -> stringResource(R.string.search_thought_best, best.title)
        state.status == SearchStatus.EMPTY -> stringResource(R.string.search_empty, state.query.trim())
        else -> ""
    }
}

/**
 * Блок героя від верху екрана (екран 960×540 dp) — як слайдер Кінозалу, виміряно на приставці: кнопка героя
 * закінчується на ~405 dp, заголовок першого ряду — на ~450, картки визирають знизу.
 */
private val HeroBlock = 436.dp

/** Рядок пошуку — на місці верхнього меню. */
internal val SearchRowTop = 28.dp

/** Ряд Ліхтарика — ряд Кінозалу ([CollectionRail]) з полями й інтервалом колонки рядів Кінозалу. */
@Composable
private fun LikhtarikRail(
    title: String,
    items: List<CatalogItem>,
    open: (CatalogItem) -> Unit,
    onBookmark: (CatalogItem) -> Unit,
    modifier: Modifier = Modifier,
    why: ((CatalogItem) -> String?)? = null,
    /** Перша картка ряду — для фокуса ззовні (вхід на закладки). */
    anchor: FocusRequester? = null,
) {
    com.likhtar.home.feature.cinema.CollectionRail(
        title = title,
        items = items,
        onOpen = open,
        onFocused = {},
        onLongOpen = onBookmark,
        onOpenAll = null,
        why = why,
        anchor = anchor,
        modifier = modifier.padding(start = LikhtarDimens.ScreenPadding, end = LikhtarDimens.ScreenPadding, bottom = 24.dp),
    )
}



/** Під назвою секції гри: де ти в раунді дня або чим він скінчився. */
@Composable
private fun gameHint(game: com.likhtar.home.feature.cinema.TriviaUi): String {
    val d = game.day
    return when {
        game.inRound -> stringResource(com.likhtar.home.feature.cinema.R.string.trivia_round, (d.answers.size + if (game.answered != null) 0 else 1).coerceAtMost(d.round.size), d.round.size)
        d.done -> listOf(
            stringResource(com.likhtar.home.feature.cinema.R.string.trivia_done, d.score, d.round.size),
            stringResource(com.likhtar.home.feature.cinema.R.string.trivia_streak, d.streak),
            stringResource(com.likhtar.home.feature.cinema.R.string.trivia_done_line),
        ).joinToString(" · ")
        else -> ""
    }
}

/** Гра дня: твердження зліва, кадр тайтла справа — як герой, але карткою в стрічці. */
@Composable
private fun GameCard(
    game: com.likhtar.home.feature.cinema.TriviaUi,
    statement: com.likhtar.home.core.catalog.TriviaStatement,
    onAnswer: (Boolean) -> Unit,
    onNext: () -> Unit,
    onOpen: () -> Unit,
) {
    val focus = remember { FocusRequester() }
    Box(
        Modifier.padding(top = 10.dp, end = LikhtarDimens.ScreenPadding).fillMaxWidth().height(250.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(LikhtarColors.Surface)
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp)),
    ) {
        coil3.compose.AsyncImage(
            model = com.likhtar.home.core.catalog.TmdbImages.hero(statement.item.backdropPath),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight().fillMaxWidth(0.62f),
        )
        Box(
            Modifier.matchParentSize().background(
                androidx.compose.ui.graphics.Brush.horizontalGradient(
                    // Кадр починається на 38 %: до нього тло суцільне, далі гасне — без шва на краю картинки.
                    0.4f to LikhtarColors.BackgroundDeep,
                    0.6f to LikhtarColors.BackgroundDeep.copy(alpha = 0.6f),
                    0.85f to LikhtarColors.BackgroundDeep.copy(alpha = 0f),
                ),
            ),
        )
        com.likhtar.home.feature.cinema.TriviaPanel(
            statement = statement,
            answered = game.answered,
            kicker = gameHint(game).ifBlank { stringResource(com.likhtar.home.feature.cinema.R.string.trivia_kicker) },
            onAnswer = onAnswer,
            nextLabel = stringResource(
                if (game.inRound && game.day.answers.size < game.day.round.size) com.likhtar.home.feature.cinema.R.string.trivia_next
                else com.likhtar.home.feature.cinema.R.string.trivia_more,
            ),
            onNext = onNext,
            onOpen = onOpen,
            firstFocus = focus,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 26.dp),
        )
    }
}
