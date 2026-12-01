package com.likhtar.home.feature.cinema

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.CalendarEvent
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.EventKind
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.catalog.nearestEventDay
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LanternLoader
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.ProtoCardCorner
import com.likhtar.home.core.designsystem.amberFocusFrame
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Календар релізів (Likhtar Calendar Edition) — архітектура навігатора ТВ Ефіру: ліворуч шкала дат місяця
 * (← відкриває шухляду місяців, як групи ТВ Ефіру), по центру — релізи вибраного дня, праворуч — сцена релізу
 * у фокусі героєм Кінозалу ([CinemaHero]) зі світлом від його кадру. Дата й реліз ідуть за фокусом;
 * Back крокує назад: шухляда → дата; сцена → реліз → дата → вихід.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CalendarScreen(
    onOpen: (CatalogItem) -> Unit,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val bookmarked by viewModel.bookmarked.collectAsStateWithLifecycle()
    val days = state.days
    // Дата: поки людина не обрала сама — сьогодні чи найближчий день із релізами (як у «Цього тижня»).
    var chosen by rememberSaveable(state.month) { mutableStateOf<String?>(null) }
    val selected = chosen ?: nearestEventDay(state.today, days, state.events.keys)
    val list = state.events[selected].orEmpty()
    val releaseAt = rememberSaveable(selected) { mutableIntStateOf(0) }
    val active = list.getOrNull(releaseAt.intValue.coerceAtMost(list.lastIndex))

    var monthsOpen by remember { mutableStateOf(false) }
    val dayFocus = remember { FocusRequester() }
    val releaseFocus = remember { FocusRequester() }
    val sceneFocus = remember { FocusRequester() }
    val monthFocus = remember { FocusRequester() }
    var inScene by remember { mutableStateOf(false) }
    var inReleases by remember { mutableStateOf(false) }
    // Куди стати: ask++ і ціль; запит — після кадру (вузол має бути розмічений).
    var ask by remember { mutableIntStateOf(0) }
    var target by remember { mutableStateOf(dayFocus) }
    LaunchedEffect(ask) {
        if (ask == 0) return@LaunchedEffect
        repeat(12) {
            withFrameNanos { }
            if (runCatching { target.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }
    val focus: (FocusRequester) -> Unit = { target = it; ask++ }
    // Перший вхід — на вибраний день, коли дні вже є.
    LaunchedEffect(state.loading) { if (!state.loading) focus(dayFocus) }

    BackHandler(enabled = monthsOpen || inScene || inReleases) {
        when {
            monthsOpen -> { monthsOpen = false; focus(dayFocus) }
            inScene -> focus(releaseFocus)
            else -> focus(dayFocus)
        }
    }

    val shift by animateDpAsState(if (monthsOpen) 144.dp else 0.dp, tween(250), label = "monthsShift")
    val railWidth by animateDpAsState(if (monthsOpen) 200.dp else 56.dp, tween(250), label = "monthsRail")

    Box(Modifier.fillMaxSize().background(LikhtarColors.StageBase)) {
        // Права сцена: кадр релізу й світло від нього — лише за сценою, не на весь екран.
        Scene(
            event = active,
            today = state.today,
            bookmarked = active?.item?.id in bookmarked,
            full = viewModel::full,
            focus = sceneFocus,
            onWatch = { active?.let { onOpen(it.item) } },
            onBookmark = { active?.let { viewModel.toggleBookmark(it.item) } },
            onFocusIn = { inScene = it },
            backTo = releaseFocus,
            // Шухляда відкрита — список з'їхав на сцену: текст сцени гасне, як «Далі в ефірі» ТВ Ефіру.
            textAlpha = { 1f - shift.value / 144f },
        )

        // Шапка: назва, підпис і фільтр «Мої / Усі прем'єри» (наявні категорії календаря).
        Column(Modifier.offset(x = 80.dp + shift, y = 26.dp)) {
            Text(stringResource(R.string.cal_title), style = LikhtarType.HeroTitle.copy(fontSize = 24.sp), color = Color.White)
            Text(stringResource(R.string.cal_sub), style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp), color = LikhtarColors.TextDim, modifier = Modifier.padding(top = 2.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 10.dp)) {
                TabChip(stringResource(R.string.tracker_tab_mine), state.tab == CalendarViewModel.Tab.MINE) { viewModel.select(CalendarViewModel.Tab.MINE) }
                TabChip(stringResource(R.string.tracker_tab_all), state.tab == CalendarViewModel.Tab.ALL) { viewModel.select(CalendarViewModel.Tab.ALL) }
            }
        }

        // Шкала дат місяця.
        val daysState = rememberLazyListState()
        LaunchedEffect(state.month, days.size) {
            val i = days.indexOf(selected)
            if (i >= 0) daysState.scrollToItem((i - 3).coerceAtLeast(0))
        }
        LazyColumn(
            state = daysState,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp, horizontal = 6.dp),
            modifier = Modifier
                .offset(x = 74.dp + shift, y = 118.dp)
                .width(124.dp)
                .height(414.dp)
                .focusProperties {
                    enter = { dayFocus }
                    exit = { d -> if (d == FocusDirection.Left || d == FocusDirection.Right) FocusRequester.Cancel else FocusRequester.Default }
                }
                .focusGroup(),
        ) {
            itemsIndexed(days, key = { _, d -> d }) { _, day ->
                DateItem(
                    day = day,
                    isToday = day == state.today,
                    isSelected = day == selected,
                    hasEvents = state.events[day].orEmpty().isNotEmpty(),
                    isPast = day < state.today,
                    onFocused = { chosen = day },
                    onLeft = { monthsOpen = true; focus(monthFocus) },
                    onRight = { if (list.isNotEmpty()) focus(releaseFocus) },
                    modifier = if (day == selected) Modifier.focusRequester(dayFocus) else Modifier,
                )
            }
        }

        // Релізи вибраного дня.
        Column(
            Modifier
                .offset(x = 204.dp + shift, y = 118.dp)
                .width(284.dp)
                .height(414.dp),
        ) {
            Text(
                dayTitle(selected),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                color = LikhtarColors.TextPrimary,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp, bottom = 8.dp),
            )
            when {
                state.loading -> LanternLoader(title = stringResource(R.string.tracker_calendar_loading), modifier = Modifier.fillMaxWidth().padding(top = 40.dp))
                list.isEmpty() -> Text(
                    stringResource(if (state.events.isEmpty()) R.string.cal_month_empty else R.string.cal_day_empty),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp),
                    color = LikhtarColors.TextDim,
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp),
                )
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(6.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .onFocusChanged { inReleases = it.hasFocus }
                        .focusProperties {
                            enter = { releaseFocus }
                            exit = { d -> if (d == FocusDirection.Left || d == FocusDirection.Right) FocusRequester.Cancel else FocusRequester.Default }
                        }
                        .focusGroup(),
                ) {
                    itemsIndexed(list, key = { _, e -> "${e.item.id}:${e.season}:${e.episode}:${e.kind}" }) { i, event ->
                        ReleaseCard(
                            event = event,
                            full = viewModel::full,
                            released = event.date <= state.today,
                            onClick = { onOpen(event.item) },
                            onFocused = { releaseAt.intValue = i },
                            onLeft = { focus(dayFocus) },
                            onRight = { focus(sceneFocus) },
                            modifier = if (i == releaseAt.intValue.coerceAtMost(list.lastIndex)) Modifier.focusRequester(releaseFocus) else Modifier,
                        )
                    }
                }
            }
        }

        // Місяці — шухляда ТВ Ефіру: згорнута смуга, ← зі шкали дат розкриває її над сценою.
        MonthsDrawer(
            open = monthsOpen,
            width = railWidth,
            month = state.month,
            todayMonth = state.today.take(7),
            focus = monthFocus,
            onPick = { m ->
                monthsOpen = false
                chosen = null
                viewModel.month(m)
                focus(dayFocus)
            },
            onToday = {
                monthsOpen = false
                chosen = null
                viewModel.toToday()
                focus(dayFocus)
            },
            onClose = { monthsOpen = false; focus(dayFocus) },
        )
    }
}

/** Шухляда місяців: «Сьогодні», рік ‹ › і дванадцять місяців; поточний місяць — бурштином. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun MonthsDrawer(
    open: Boolean,
    width: androidx.compose.ui.unit.Dp,
    month: String,
    todayMonth: String,
    focus: FocusRequester,
    onPick: (String) -> Unit,
    onToday: () -> Unit,
    onClose: () -> Unit,
) {
    var year by remember(month) { mutableIntStateOf(month.take(4).toInt()) }
    var yearFocused by remember { mutableStateOf(false) }
    Column(
        Modifier
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
            .background(LikhtarColors.StageBase)
            .background(LikhtarColors.Paper.copy(alpha = 0.035f))
            .padding(top = 26.dp)
            .onPreviewKeyEvent { e ->
                // → із шухляди — назад на дати (рік гортається стрілками сам).
                if (open && !yearFocused && e.type == KeyEventType.KeyDown && e.key == Key.DirectionRight) { onClose(); true } else false
            }
            .focusProperties { exit = { d -> if (d.isArrow()) FocusRequester.Cancel else FocusRequester.Default } }
            .focusGroup(),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (open) {
            Text(
                stringResource(R.string.cal_month),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                color = Color.White,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
            )
        }
        if (open) GroupItem(
            title = stringResource(R.string.cal_today),
            icon = com.likhtar.home.core.designsystem.R.drawable.ic_solar_star,
            count = null,
            open = open,
            selected = false,
            focusable = open,
            onFocused = {},
            onClick = onToday,
        )
        // Рік: ←/→ на ньому гортають рік.
        if (open) GroupItem(
            title = "‹  $year  ›",
            icon = null,
            count = null,
            open = open,
            selected = false,
            focusable = open,
            onFocused = {},
            onClick = {},
            modifier = Modifier
                .onFocusChanged { yearFocused = it.hasFocus }
                .onPreviewKeyEvent { e ->
                    if (e.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (e.key) {
                        Key.DirectionLeft -> { year -= 1; true }
                        Key.DirectionRight -> { year += 1; true }
                        else -> false
                    }
                },
        )
        if (open) Spacer(Modifier.height(4.dp))
        // Місяці — у прокрутці: дванадцять із «Сьогодні» й роком не вміщались, «Грудень» різало краєм.
        if (open) Column(
            Modifier.weight(1f, fill = false).verticalScroll(androidx.compose.foundation.rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) { (1..12).forEach { m ->
            val key = "$year-" + m.toString().padStart(2, '0')
            GroupItem(
                title = monthName(key),
                // Поточний місяць (сьогоднішній) — бурштинова позначка; вибраний — підсвічене тло.
                icon = if (key == todayMonth) com.likhtar.home.core.designsystem.R.drawable.ic_solar_star else null,
                count = null,
                open = open,
                selected = key == month,
                focusable = open,
                onFocused = {},
                onClick = { onPick(key) },
                modifier = if (key == month || (month.take(4).toInt() != year && m == 1)) Modifier.focusRequester(focus) else Modifier,
            )
        } }
        if (!open) {
            Spacer(Modifier.weight(1f))
            Text(
                "← " + monthName(month),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 9.sp),
                color = LikhtarColors.TextDim,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            )
        }
    }
}

/** День шкали: «Чт» і «3 груд.»; сьогодні — бурштином, дні з релізами — крапкою; вибраний — тонкою рамкою. */
@Composable
private fun DateItem(
    day: String,
    isToday: Boolean,
    isSelected: Boolean,
    hasEvents: Boolean,
    isPast: Boolean,
    onFocused: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(10.dp)
    FocusableSurface(
        onClick = onRight,
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .then(if (isSelected) Modifier.border(1.dp, LikhtarColors.Accent.copy(alpha = 0.7f), shape) else Modifier)
            .amberFocusFrame(10.dp, 1.04f)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .onPreviewKeyEvent { e ->
                when {
                    e.type != KeyEventType.KeyDown -> false
                    e.key == Key.DirectionLeft -> { onLeft(); true }
                    e.key == Key.DirectionRight -> { onRight(); true }
                    else -> false
                }
            },
        shape = shape,
        background = if (isSelected) LikhtarColors.Accent.copy(alpha = 0.06f) else Color.Transparent,
        focusedBackground = Color.White.copy(alpha = 0.06f),
        borderColor = Color.Transparent,
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusLighten = 0f,
        focusedScale = 1.04f,
    ) { _ ->
        Row(Modifier.fillMaxSize().padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            // Згори — число й місяць повністю («1 грудня»), знизу — день тижня повністю («Вівторок»), без скорочень.
            Column(Modifier.weight(1f)) {
                Text(
                    format(day, "d MMMM"),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 12.sp),
                    color = when {
                        isToday -> LikhtarColors.Accent
                        isPast -> LikhtarColors.TextDim
                        else -> LikhtarColors.TextPrimary
                    },
                    maxLines = 1,
                    softWrap = false,
                )
                Text(
                    format(day, "EEEE").replaceFirstChar { it.uppercase() },
                    style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 10.5.sp),
                    color = if (isToday) LikhtarColors.Accent else LikhtarColors.TextDim,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            if (hasEvents) Box(Modifier.size(5.dp).clip(CircleShape).background(LikhtarColors.Accent))
        }
    }
}

/** Реліз дня: кадр 16:9, назва, оцінка, серія й статус (бурштин — вийшло, приглушено — чекаємо). */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ReleaseCard(
    event: CalendarEvent,
    /** Оцінка й кадр — у подій трекера їх немає; кеш спільний зі сценою. */
    full: suspend (CatalogItem) -> CatalogItem,
    released: Boolean,
    onClick: () -> Unit,
    onFocused: () -> Unit,
    onLeft: () -> Unit,
    onRight: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FocusableSurface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .amberFocusFrame(ProtoCardCorner, 1.03f)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .onPreviewKeyEvent { e ->
                when {
                    e.type != KeyEventType.KeyDown -> false
                    e.key == Key.DirectionLeft -> { onLeft(); true }
                    e.key == Key.DirectionRight -> { onRight(); true }
                    else -> false
                }
            },
        shape = RoundedCornerShape(ProtoCardCorner),
        background = Color.White.copy(alpha = 0.05f),
        focusedBackground = Color.White.copy(alpha = 0.08f),
        borderColor = Color.Transparent,
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusLighten = 0f,
        focusedScale = 1.03f,
    ) { _ ->
        var item by remember(event.item.id) { mutableStateOf(event.item) }
        LaunchedEffect(event.item.id) { item = runCatching { full(event.item) }.getOrDefault(event.item) }
        Row(Modifier.fillMaxSize().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = wideCardUrl(item) ?: TmdbImages.poster(item.posterPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(96.dp).height(54.dp).clip(RoundedCornerShape(8.dp)).background(LikhtarColors.CardBlack),
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        event.item.title,
                        style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                        color = LikhtarColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (item.rating > 0) Text(
                        "★ " + String.format(Locale.US, "%.1f", item.rating),
                        style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp),
                        color = LikhtarColors.Accent,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
                Text(
                    listOfNotNull(
                        stringResource(R.string.tracker_episode, event.season, event.episode).takeIf { event.kind == EventKind.EPISODE },
                        releaseStatus(event, released),
                    ).joinToString(" · "),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                    color = if (released) LikhtarColors.Accent else LikhtarColors.TextDim,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Сцена релізу у фокусі: кадр праворуч, що тане в StageBase, і світло від нього; поверх — герой Кінозалу (знак,
 * мета, статус, опис, лише доступні дії: того, що не вийшло, дивитись не пропонуємо).
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Scene(
    event: CalendarEvent?,
    today: String,
    bookmarked: Boolean,
    full: suspend (CatalogItem) -> CatalogItem,
    focus: FocusRequester,
    onWatch: () -> Unit,
    onBookmark: () -> Unit,
    onFocusIn: (Boolean) -> Unit,
    backTo: FocusRequester,
    textAlpha: () -> Float = { 1f },
) {
    val item = event?.item ?: return
    var shown by remember(item.id) { mutableStateOf(item) }
    LaunchedEffect(item.id) { shown = runCatching { full(item) }.getOrDefault(item) }
    val image = TmdbImages.hero(shown.backdropPath)
    val lights = com.likhtar.home.core.designsystem.rememberAmbientLights(TmdbImages.backdropThumb(shown.backdropPath))
    Box(
        Modifier
            .fillMaxSize()
            .ambientSpots(lights, top = { 0f }, height = { it.height }, strength = { 0.4f }),
    ) {
        // Кадр розчиняється маскою (DstIn), а не накривається заливкою: інакше край кадру різав світло сцени смугою.
        if (image != null) AsyncImage(
            model = image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .width(500.dp)
                .fillMaxHeight()
                .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.horizontalGradient(0f to Color.Transparent, 0.5f to Color.Black.copy(alpha = 0.6f), 1f to Color.Black), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                    drawRect(Brush.verticalGradient(0.45f to Color.Black, 1f to Color.Transparent), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                },
        )
    }
    val released = event.date <= today
    val watchable = released && event.kind != EventKind.CINEMA
    val watch = when {
        !watchable -> stringResource(R.string.cal_details)
        event.kind == EventKind.EPISODE -> stringResource(R.string.cal_watch_ep, event.season, event.episode)
        else -> stringResource(R.string.cal_watch)
    }
    val status = releaseStatus(event, released)
    val note = if (released) "$status · ${format(event.date, "d MMMM")}" else stringResource(R.string.cal_note_waiting, format(event.date, "EEEE, d MMMM"))
    Box(
        Modifier
            .padding(start = 506.dp, end = 32.dp, top = 96.dp, bottom = 30.dp)
            .graphicsLayer { alpha = textAlpha() }
            .onFocusChanged { onFocusIn(it.hasFocus) }
            .focusProperties { exit = { d -> if (d == FocusDirection.Left) backTo else if (d.isArrow()) FocusRequester.Cancel else FocusRequester.Default } },
    ) {
        CinemaHero(
            item = shown,
            pool = emptyList(),
            watchFocus = focus,
            onWatch = { onWatch() },
            onNext = {},
            onPrev = {},
            watchLabel = { watch },
            heightFraction = 1f,
            note = note,
            metaExtra = if (event.kind == EventKind.EPISODE) stringResource(R.string.cal_meta_ep, event.season, event.episode) else null,
            secondaryLabel = stringResource(if (bookmarked) R.string.cal_bookmarked else R.string.cal_bookmark),
            onSecondary = onBookmark,
            arrowsBrowse = false,
            columnShare = 1f,
        )
    }
}

@Composable
private fun TabChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FocusableSurface(
        onClick = onClick,
        shape = RoundedCornerShape(LikhtarDimens.CornerPill),
        background = if (selected) LikhtarColors.Paper.copy(alpha = 0.14f) else Color.Transparent,
        focusedBackground = LikhtarColors.Paper,
        borderColor = Color.Transparent,
        focusedScale = 1f,
        instantFill = true,
    ) { focused ->
        Text(
            label,
            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
            color = when {
                focused -> LikhtarColors.Background
                selected -> Color.White
                else -> LikhtarColors.TextDim
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
        )
    }
}

/** Нова серія, прем'єра, повернення сезону, у кіно — коли вийшло; інакше «Очікується». */
@Composable
private fun releaseStatus(event: CalendarEvent, released: Boolean): String = stringResource(
    when {
        !released -> R.string.cal_status_waiting
        event.kind == EventKind.CINEMA -> R.string.cal_status_cinema
        event.kind == EventKind.ONLINE -> R.string.cal_status_premiere
        event.episode == 1 && event.season > 1 -> R.string.cal_status_return
        event.episode == 1 -> R.string.cal_status_premiere
        else -> R.string.cal_status_new
    },
)

private fun format(iso: String, pattern: String): String = runCatching {
    SimpleDateFormat(pattern, Locale.getDefault()).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)!!)
}.getOrDefault(iso)

private fun dayTitle(iso: String): String = format(iso, "EEEE, d MMMM").replaceFirstChar { it.uppercase() }

/** «Грудень» — назва місяця «yyyy-MM» у називному відмінку. */
private fun monthName(month: String): String = format("$month-01", "LLLL").replaceFirstChar { it.uppercase() }
