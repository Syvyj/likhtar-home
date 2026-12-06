package com.likhtar.home.feature.cinema

import com.likhtar.home.core.designsystem.MarkIcon
import com.likhtar.home.core.designsystem.MarkOption
import com.likhtar.home.core.designsystem.MarkOptionSpec
import com.likhtar.home.core.tv.channelLabel
import com.likhtar.home.core.designsystem.LikhtarDimens
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.R as DsR
import com.likhtar.home.core.designsystem.clockTime
import com.likhtar.home.core.designsystem.focusGlow
import com.likhtar.home.core.designsystem.amberFocusFrame
import com.likhtar.home.core.tv.ChannelLink
import com.likhtar.home.core.tv.ChannelSchedule
import com.likhtar.home.core.tv.rolledTo

/*
 * ТБ Ефір — одна сцена (site/livetv/variants/flow.html; px прототипу ÷ 2 = dp): список каналів
 * ліворуч і прев'ю праворуч, групи — ще лівіше, розкриваються на ←. Вітрину з рядами прибрано.
 * Знак каналу — на світлій плашці: логотипи мовників різнокольорові й часто темні, і на графіті
 * половина губилась, а кольорові плашки з хеша назви вибивались із палітри.
 */

/** Знак каналу: логотип на світлій плашці, без логотипа — назва на ній же. */
@Composable
internal fun ChannelMark(link: ChannelLink, width: Dp, height: Dp, modifier: Modifier = Modifier) {
    // Прозорий знак — на нейтральній StageBase (на сцені її не видно, на кремовому фокусі тримає контраст;
    // теплий графіт давав коричневі плашки), кольоровий логотип — на світлій плашці.
    val mark = link.mark.isNotBlank()
    // Світлий прозорий логотип провайдера (білий «Інтер+») — теж на графіті: на світлій
    // плашці він зникав.
    val lightLogo = !mark && link.logo.isNotBlank() && com.likhtar.home.core.designsystem.rememberLogoIsLight(link.logo)
    Box(
        modifier.size(width, height).clip(RoundedCornerShape(5.dp)).background(if (mark || lightLogo) LikhtarColors.StageBase else LikhtarColors.Paper),
        contentAlignment = Alignment.Center,
    ) {
        if (mark) {
            AsyncImage(model = link.mark, contentDescription = link.name, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(2.dp))
        } else if (link.logo.isNotBlank()) {
            // Fit, а не Crop: логотипи провайдерів широкі, і Crop різав їх по краях.
            AsyncImage(model = link.logo, contentDescription = link.name, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(3.dp))
        } else {
            Text(
                channelLabel(link.name),
                // Три рядки дрібніше: назви провайдерів довгі («Joker: Південний Парк»), і у
                // два великі рядки вони обривались на середині слова.
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = (height.value * 0.22f).sp, lineHeight = (height.value * 0.26f).sp),
                color = LikhtarColors.StageBase,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 3.dp),
            )
        }
    }
}

@Composable
private fun ProgressLine(card: LiveCard, now: Long, modifier: Modifier, focused: Boolean = true) {
    // Без справжньої телепрограми (і на заглушці провайдера) — без смужки.
    if (!hasEpg(card)) return
    val span = (card.endMillis - card.startMillis).coerceAtLeast(1)
    val done = ((now - card.startMillis).toFloat() / span).coerceIn(0f, 1f)
    Box(modifier.height(2.5.dp).clip(RoundedCornerShape(2.dp)).background(Color.White.copy(alpha = 0.16f))) {
        Box(Modifier.fillMaxWidth(done).fillMaxHeight().background(if (focused) LikhtarColors.Amber else LikhtarColors.Amber.copy(alpha = 0.8f)))
    }
}

/** Група «усі канали» сцени 2 — не назва з сервера, тож своїм ключем. */
internal const val GuideAll = ""

/** «Мої канали» — обрані й нещодавні; перша група навігатора, з неї розділ і відкривається. */
internal const val GuideMine = "\u0000mine"

/** Не група, а результати пошуку каналу за назвою. */
internal const val GuideSearch = "\u0000search"

/** Канали, у назві яких є [query]; регістр і зайві пробіли не важать. */
internal fun searchChannels(channels: List<LiveCard>, query: String): List<LiveCard> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return channels.filter { it.link.name.lowercase().contains(q) }
}

/**
 * Сцена 2: групи (112 px згорнуті / 400 px розкриті), список 640 px, прев'ю — решта ширини.
 *
 * Пульт: ↑↓ — канали, прев'ю за фокусом; ← — розкрити групи, ↑↓ у них одразу фільтрують
 * список; → чи OK — назад у список; OK на каналі — дивитись; Back — згорнути групи, далі —
 * у верхнє меню ([onClose]), як і ↑ з першого каналу.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun LiveGuide(
    channels: List<LiveCard>,
    groups: List<String>,
    schedules: Map<String, ChannelSchedule>,
    now: Long,
    group: String,
    onGroup: (String) -> Unit,
    onOpen: (LiveCard) -> Unit,
    onLong: (LiveCard) -> Unit,
    onClose: () -> Unit,
    /** Канали групи [GuideMine]; порожньо — групи немає. */
    mine: List<LiveCard> = emptyList(),
    /** Список каналів — ззовні: ↓ із верхнього меню веде сюди. */
    listFocus: FocusRequester = remember { FocusRequester() },
    /** Back перехоплюємо, лише поки фокус у навігаторі: з меню Back — далі, на Головну. */
    backEnabled: Boolean = true,
    /** «Вся програма» під кадром — уся програма каналу з нагадуваннями. */
    onSchedule: (LiveCard) -> Unit = {},
    /** «Картка в Кінозалі» під кадром — коли передачу впізнано як твір TMDB. */
    onOpenTitle: (com.likhtar.home.core.catalog.CatalogItem) -> Unit = {},
    /** Довге OK на групі: порядок, назва, сховати; на «Усі канали» — повернути сховані. */
    onGroupMove: (String, Int) -> Unit = { _, _ -> },
    onGroupHide: (String) -> Unit = {},
    onGroupRename: (String, String) -> Unit = { _, _ -> },
    hiddenGroups: Int = 0,
    onShowHiddenGroups: () -> Unit = {},
    /** Перейменована група → її первісна назва (значок і «Повернути назву»); інакше `null`. */
    originalGroup: (String) -> String? = { null },
    /** Росте, коли закрилось меню каналу: фокус — назад у список. */
    refocus: Int = 0,
) {
    val res = androidx.compose.ui.platform.LocalResources.current
    var groupsOpen by remember { mutableStateOf(false) }
    // Пошук каналу: назва вводиться системною клавіатурою, результати — як ще одна «група».
    var query by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var searchOpen by remember { mutableStateOf(false) }
    var searchMiss by remember { mutableStateOf(false) }
    var groupMenu by remember { mutableStateOf<String?>(null) }
    var renaming by remember { mutableStateOf<String?>(null) }
    // Після меню групи фокус — на саму групу: «Нижче» зсуває її, а фокус лишався на старому місці.
    var refocusGroup by remember { mutableIntStateOf(0) }
    val list = remember(channels, mine, group, query) {
        when (group) {
            GuideAll -> channels
            GuideMine -> mine
            GuideSearch -> searchChannels(channels, query)
            else -> channels.filter { liveGroup(it) == group }
        }
    }
    // Читають лише рядок-якір і прев'ю — не тіло сцени: інакше кожен рух фокуса перебудовував
    // усю сцену й усі видимі рядки (половина кадрів довша за 16,7 мс).
    // Saveable — разом зі станом списку: після сторінки тайтла фокус на тому самому каналі.
    val focusedIndex = androidx.compose.runtime.saveable.rememberSaveable(group, query) { mutableIntStateOf(0) }
    val buttonsFocus = remember { FocusRequester() }
    val groupFocus = remember { FocusRequester() }
    val listState = rememberLazyListState()
    // І коли канали поміняли склад (сховали чи повернули групу) — список на початок, разом із фокусом.
    // Повернення зі сторінки тайтла — той самий ключ: прокрутку не скидаємо.
    var scrolledFor by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    LaunchedEffect(group, query, channels.size) {
        val key = "$group|$query|${channels.size}"
        if (scrolledFor.isNotEmpty() && scrolledFor != key) listState.scrollToItem(0)
        scrolledFor = key
    }

    var listHasFocus by remember { mutableStateOf(false) }
    var groupsHaveFocus by remember { mutableStateOf(false) }
    BackHandler(enabled = backEnabled) { if (groupsOpen) groupsOpen = false else onClose() }
    groupMenu?.let { g ->
        GroupMenu(
            group = g,
            title = if (g == GuideAll) res.getString(R.string.cinema_live_group_all) else liveGroupTitle(res, g),
            first = groups.firstOrNull() == g,
            last = groups.lastOrNull() == g,
            hiddenGroups = hiddenGroups,
            original = originalGroup(g),
            onRestoreName = { o -> groupMenu = null; onGroupRename(g, o); if (g == group) onGroup(o); refocusGroup++ },
            onMove = { onGroupMove(g, it) },
            onRename = { groupMenu = null; renaming = g },
            onHide = { groupMenu = null; onGroupHide(g); onGroup(GuideAll); refocusGroup++ },
            onShowHidden = { groupMenu = null; onShowHiddenGroups() },
            onDismiss = { groupMenu = null; refocusGroup++ },
        )
    }
    LaunchedEffect(refocusGroup) {
        if (refocusGroup == 0) return@LaunchedEffect
        withFrameNanos { }
        runCatching { groupFocus.requestFocus() }
    }
    renaming?.let { g ->
        com.likhtar.home.core.designsystem.TextInputDialog(
            title = res.getString(R.string.cinema_live_group_rename),
            initialValue = liveGroupTitle(res, g),
            onSubmit = { name ->
                renaming = null
                if (name.isNotBlank()) { onGroupRename(g, name); if (g == group) onGroup(name.trim()) }
                refocusGroup++
            },
            onDismiss = { renaming = null; refocusGroup++ },
        )
    }
    if (searchOpen) {
        com.likhtar.home.core.designsystem.TextInputDialog(
            title = res.getString(R.string.cinema_live_search_title),
            initialValue = query,
            // Нічого не знайшлось — вікно лишається відкритим із підказкою: порожній список не має куди взяти фокус.
            description = if (searchMiss) res.getString(R.string.cinema_live_search_none) else null,
            onSubmit = { text ->
                if (searchChannels(channels, text).isEmpty()) {
                    searchMiss = true
                } else {
                    query = text
                    searchOpen = false
                    groupsOpen = false
                    onGroup(GuideSearch)
                }
            },
            onDismiss = { searchOpen = false },
        )
    }
    // Фокус — туди, де людина: у групи, коли вони відкриті, інакше в список. Перевіряємо, чи
    // фокус справді там: requestFocus мовчить, коли вузол ще не фокусабельний (групи стають
    // фокусабельними лише після перекомпонування), і перша «вдала» спроба нічого не значила.
    var focusStarted by remember { mutableStateOf(false) }
    var lastRefocus by remember { mutableIntStateOf(refocus) }
    LaunchedEffect(groupsOpen, list, refocus) {
        // Список оновився («Мої канали» доїхали після відкриття), а людина вже в меню — фокус не забираємо.
        val listOnly = focusStarted && refocus == lastRefocus && !backEnabled
        focusStarted = true
        lastRefocus = refocus
        if (listOnly) return@LaunchedEffect
        // За часом, а не за 30 кадрами: з двома тисячами каналів (портал) головний потік зайнятий
        // перебудовою списку, кадри йдуть повільно, і 30 спроб скінчувались раніше, ніж рядок
        // ставав фокусабельним, — фокус лишався поза списком, пульт «нічого не робив».
        val until = android.os.SystemClock.uptimeMillis() + FOCUS_WAIT_MS
        var attempt = 0
        while (android.os.SystemClock.uptimeMillis() < until) {
            withFrameNanos { }
            if ((refocus == 0 || attempt >= 3) && (if (groupsOpen) groupsHaveFocus else listHasFocus)) return@LaunchedEffect
            runCatching { (if (groupsOpen) groupFocus else listFocus).requestFocus() }
            attempt++
        }
    }

    val move = tween<Dp>(250)
    // Лічильники груп — раз на список: тіло перескладається на кожному кадрі анімації груп, і
    // count по 20 тис. каналів на кожну з 15 груп ішов щокадру.
    val groupCounts = remember(channels) { channels.groupingBy { liveGroup(it) }.eachCount() }
    val railWidth by animateDpAsState(if (groupsOpen) 200.dp else 56.dp, move, label = "groups")
    val shift by animateDpAsState(if (groupsOpen) 144.dp else 0.dp, move, label = "shift")
    val listAlpha by animateFloatAsState(if (groupsOpen) 0.8f else 1f, tween(250), label = "dim")

    Box(
        Modifier
            .fillMaxSize()
            // Своя непрозора StageBase; світло — від прев'ю (GuidePreview).
            .background(LikhtarColors.StageBase),
    ) {
        // Список і заголовок.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.offset { androidx.compose.ui.unit.IntOffset((89.dp + shift).roundToPx(), 44.dp.roundToPx()) }) {
            Text(
                when (group) {
                    GuideAll -> res.getString(R.string.cinema_live_all_channels)
                    GuideMine -> res.getString(R.string.cinema_live_row_mine)
                    GuideSearch -> res.getString(R.string.cinema_live_search_results, query.trim())
                    else -> liveGroupTitle(res, group)
                },
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                color = Color.White,
                modifier = Modifier.alignByBaseline(),
            )
            Text("${list.size}", style = TextStyle(fontFamily = LikhtarType.Mono, fontSize = 11.5.sp), color = LikhtarColors.TextDim, modifier = Modifier.alignByBaseline())
        }
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(5.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 4.dp, bottom = 200.dp),
            modifier = Modifier
                .offset { androidx.compose.ui.unit.IntOffset((80.dp + shift).roundToPx(), 71.dp.roundToPx()) }
                .width(320.dp)
                .fillMaxHeight()
                .graphicsLayer { alpha = listAlpha }
                .onFocusChanged { listHasFocus = it.hasFocus }
                .focusGroup()
                // Стрілками зі списку платформа фокус не виносить: ← відкриває групи сам рядок,
                // решта — нікуди. Лише стрілки: Cancel на будь-який вихід глушив і наш запит фокуса.
                .focusProperties { exit = { d -> if (d.isArrow()) FocusRequester.Cancel else FocusRequester.Default } },
        ) {
            itemsIndexed(list, key = { _, c -> c.link.url }) { i, c ->
                val anchor by remember(i, list) { derivedStateOf { i == focusedIndex.intValue.coerceAtMost(list.lastIndex) } }
                GuideRow(
                    card = c,
                    now = now,
                    onFocused = { focusedIndex.intValue = i },
                    onClick = { onOpen(c) },
                    onLongClick = { onLong(c) },
                    onLeft = { groupsOpen = true },
                    // → — на кнопки під кадром (той самий канал лишається в прев'ю).
                    onRight = { runCatching { buttonsFocus.requestFocus() } },
                    // ↑ з першого каналу — у верхнє меню.
                    onUp = if (i == 0) onClose else null,
                    modifier = if (anchor) Modifier.focusRequester(listFocus) else Modifier,
                )
            }
        }

        // Прев'ю каналу у фокусі.
        GuidePreview(
            list, focusedIndex, schedules, now, shift,
            buttonsFocus = buttonsFocus,
            onBack = { runCatching { listFocus.requestFocus() } },
            onSchedule = onSchedule,
            onOpenTitle = onOpenTitle,
        )

        // Групи — поверх списку, як шухляда.
        Column(
            Modifier
                .width(railWidth)
                .fillMaxHeight()
                // Шухляда — ледь світліша за сцену, без рамок; кути з боку списку заокруглені: під
                // верхнім меню навігатор з'їжджає вниз, і прямий кут шухляди стирчав під меню.
                .clip(RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp))
                .background(LikhtarColors.StageBase)
                .background(LikhtarColors.Paper.copy(alpha = 0.035f))
                .padding(top = 75.dp)
                .onFocusChanged { groupsHaveFocus = it.hasFocus }
                .onPreviewKeyEvent { e ->
                    // → із груп — назад у список (OK на групі робить те саме).
                    if (groupsOpen && e.type == KeyEventType.KeyDown && e.key == Key.DirectionRight) { groupsOpen = false; true } else false
                }
                // Властивості — ДО focusGroup: після нього вони не діяли, і ↑ з «Усі» виводило фокус
                // у сховане під сценою 2 верхнє меню, а OK відкривало Головну.
                .focusProperties { exit = { d -> if (d.isArrow()) FocusRequester.Cancel else FocusRequester.Default } }
                .focusGroup(),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            // Групи — у прокрутці: у плейлиста провайдера їх 15, і нижні були за краєм екрана,
            // фокус до них доходив, а показати їх не було як.
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
            // Пошук — першим пунктом: OK відкриває клавіатуру, фокус самий групи не міняє.
            GroupItem(
                title = res.getString(R.string.cinema_live_search),
                icon = DsR.drawable.ic_solar_magnifer,
                count = if (group == GuideSearch) list.size else null,
                open = groupsOpen,
                selected = group == GuideSearch,
                focusable = groupsOpen,
                onFocused = {},
                onClick = { searchMiss = false; searchOpen = true },
                modifier = if (group == GuideSearch) Modifier.focusRequester(groupFocus) else Modifier,
            )
            (listOfNotNull(GuideMine.takeIf { mine.isNotEmpty() }, GuideAll) + groups).forEach { g ->
                val count = when (g) { GuideAll -> channels.size; GuideMine -> mine.size; else -> groupCounts[g] ?: 0 }
                GroupItem(
                    title = when (g) { GuideAll -> res.getString(R.string.cinema_live_group_all); GuideMine -> res.getString(R.string.cinema_live_row_mine); else -> liveGroupTitle(res, g) },
                    icon = groupIcon(originalGroup(g) ?: g),
                    count = count,
                    open = groupsOpen,
                    selected = g == group,
                    focusable = groupsOpen,
                    onFocused = { if (g != group) onGroup(g) },
                    onClick = { groupsOpen = false },
                    onLongClick = { if (g != GuideMine && (g != GuideAll || hiddenGroups > 0)) groupMenu = g },
                    modifier = if (g == group) Modifier.focusRequester(groupFocus) else Modifier,
                )
            }
            }
            if (!groupsOpen) {
                Spacer(Modifier.weight(1f))
                Text(
                    "← " + res.getString(R.string.cinema_live_groups),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 9.sp),
                    color = LikhtarColors.TextDim,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                )
            }
        }
    }
}

/** Прев'ю каналу у фокусі: кадр 280 dp, «зараз на X · ще N хв», назва, далі — дві наступні. */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun GuidePreview(
    list: List<LiveCard>,
    focused: androidx.compose.runtime.IntState,
    schedules: Map<String, ChannelSchedule>,
    now: Long,
    shift: Dp,
    buttonsFocus: FocusRequester,
    onBack: () -> Unit,
    onSchedule: (LiveCard) -> Unit,
    onOpenTitle: (com.likhtar.home.core.catalog.CatalogItem) -> Unit,
) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val c = list.getOrNull(focused.intValue) ?: list.firstOrNull() ?: return
    val image = cardImage(c)
    // Світло передачі (кадр, без нього — знак каналу) — локально за прев'ю, не на всю сцену.
    val lights = com.likhtar.home.core.designsystem.rememberAmbientLights(image ?: c.link.logo.ifBlank { null })
    Column(
        Modifier
            .offset(x = 425.dp + shift, y = 50.dp)
            .width(463.dp - shift)
            .ambientSpots(lights, top = { 0f }, height = { it.width * 9f / 16f }, strength = { 0.45f }),
    ) {
        // Прев'ю — 16:9, без тексту поверх кадру: назва й час — під ним.
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(11.dp))) {
            FrameOrMark(image, c.link)
        }
        // Статус під кадром: «● ЗАРАЗ В ЕФІРІ · канал», праворуч — час ефіру (лише з телепрограми).
        val span = airSpan(c)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp).fillMaxWidth()) {
            Box(Modifier.size(5.dp).background(LikhtarColors.LanternAmber, androidx.compose.foundation.shape.CircleShape))
            Text(
                res.getString(R.string.cinema_live_eyebrow),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 9.sp, letterSpacing = 1.4.sp),
                color = LikhtarColors.LanternAmber,
                maxLines = 1,
            )
            Text(
                "· " + channelLabel(c.link.name),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                color = LikhtarColors.TextPrimary.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            // Ще не почалась (пауза в ефірі) — «о 03:40»; без телепрограми — нічого.
            val time = if (c.startMillis > now) res.getString(R.string.cinema_live_at, clockTime(c.startMillis)) else span
            if (time != null) Text(
                time,
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 11.sp, fontFeatureSettings = "tnum"),
                color = LikhtarColors.TextPrimary.copy(alpha = 0.8f),
                maxLines = 1,
            )
        }
        // Назва — до двох рядків; висота двох рядків зарезервована, щоб розклад не стрибав.
        AirTitle(programmeTitle(res, c), fontSize = 19.sp, maxLines = 2, minLines = 2, modifier = Modifier.padding(top = 5.dp))
        // Рядок прогресу — сталої висоти й без телепрограми (тоді порожній).
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 3.dp).fillMaxWidth().height(14.dp)) {
            airShare(c, now)?.let { share ->
                AirProgress(share, Modifier.weight(1f))
                Text(
                    shortLeft(res, c.endMillis, now),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                    color = LikhtarColors.Glow,
                    maxLines = 1,
                )
            }
        }
        // Далі в ефірі — компактний вертикальний розклад: час і назва в рядок, перша — золотим часом.
        val next = if (!hasEpg(c)) emptyList() else schedules[c.link.url]?.upcoming.orEmpty().filter { it.startMillis >= c.endMillis - 60_000 && !isPlaceholderProgramme(it.title) }.take(3)
        // Місце під розклад — завжди: без телепрограми кнопки не підскакують при перемиканні каналів.
        Box(Modifier.padding(top = 8.dp).fillMaxWidth().height(UpNextHeight)) {
        if (next.isNotEmpty()) {
            Column(Modifier.fillMaxWidth().graphicsLayer { alpha = 1f - (shift.value / 144f) }) {
                Text(
                    res.getString(R.string.live_up_next).uppercase(),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 9.sp, letterSpacing = 1.4.sp),
                    color = LikhtarColors.TextDim,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
                next.forEachIndexed { i, p ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.5.dp)) {
                        Text(
                            clockTime(p.startMillis),
                            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp, fontFeatureSettings = "tnum"),
                            color = if (i == 0) LikhtarColors.Glow else LikhtarColors.TextDim,
                            modifier = Modifier.width(44.dp),
                        )
                        Text(
                            cleanProgramme(c.link, p.title),
                            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 11.5.sp),
                            color = LikhtarColors.TextPrimary.copy(alpha = if (i == 0) 0.92f else 0.66f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        }
        // Кнопки під кадром: → зі списку стає на першу, ← з першої — назад у список.
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .padding(top = 8.dp)
                .graphicsLayer { alpha = 1f - (shift.value / 144f) }
                .focusProperties { exit = { d -> if (d.isArrow()) FocusRequester.Cancel else FocusRequester.Default } }
                .focusGroup(),
        ) {
            PreviewButton(res.getString(R.string.cinema_live_schedule), Modifier.focusRequester(buttonsFocus), onLeft = onBack) { onSchedule(c) }
            c.work?.let { work ->
                PreviewButton(res.getString(R.string.cinema_live_open_title), Modifier, onLeft = null) { onOpenTitle(work) }
            }
        }
    }
}

/** Висота блоку «Далі в ефірі»: підпис і три рядки. */
private val UpNextHeight = 80.dp

/** Рядок списку (.it): 92 px, знак 96×56 px, назва каналу 19 px, передача 24 px, смужка 4 px. */
@Composable
private fun GuideRow(card: LiveCard, now: Long, onFocused: () -> Unit, onClick: () -> Unit, onLongClick: () -> Unit, onLeft: () -> Unit, onRight: () -> Unit, onUp: (() -> Unit)?, modifier: Modifier = Modifier) {
    val res = androidx.compose.ui.platform.LocalResources.current
    FocusableSurface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .onPreviewKeyEvent { e ->
                when {
                    e.type != KeyEventType.KeyDown -> false
                    e.key == Key.DirectionLeft -> { onLeft(); true }
                    e.key == Key.DirectionRight -> { onRight(); true }
                    e.key == Key.DirectionUp && onUp != null -> { onUp(); true }
                    else -> false
                }
            },
        shape = RoundedCornerShape(8.dp),
        background = Color.Transparent,
        focusedBackground = LikhtarColors.Paper,
        borderColor = Color.Transparent,
        // Активний — лише кремова заливка, без рамки й тіні поверх неї.
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusedScale = LikhtarDimens.PanelFocusScale,
        instantFill = true,
    ) { focused ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(horizontal = 9.dp).fillMaxSize()) {
            ChannelMark(card.link, 48.dp, 28.dp)
            Column(Modifier.weight(1f)) {
                Text(channelLabel(card.link.name), style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 9.5.sp), color = if (focused) LikhtarColors.Background.copy(alpha = 0.7f) else LikhtarColors.TextPrimary.copy(alpha = 0.6f), maxLines = 1)
                Text(programmeTitle(res, card), style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 12.sp), color = if (focused) LikhtarColors.Background else Color.White.copy(alpha = 0.9f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                ProgressLine(card, now, Modifier.padding(top = 4.dp).fillMaxWidth())
            }
        }
    }
}

/** Група (.g): 64 px, значок 30 px; розкрита — назва 22 px і кількість моно 18 px. */
@Composable
internal fun GroupItem(
    title: String,
    /** `null` — без значка (місяці календаря). */
    icon: Int?,
    /** `null` — без числа (пункт пошуку, доки нічого не шукали). */
    count: Int?,
    open: Boolean,
    selected: Boolean,
    focusable: Boolean,
    onFocused: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    FocusableSurface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
            .height(32.dp)
            .focusProperties { canFocus = focusable }
            .onFocusChanged { if (it.isFocused) onFocused() },
        shape = RoundedCornerShape(8.dp),
        background = if (selected) LikhtarColors.Paper.copy(alpha = 0.08f) else Color.Transparent,
        focusedBackground = LikhtarColors.Paper,
        borderColor = Color.Transparent,
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusedScale = 1f,
        instantFill = true,
    ) { focused ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(horizontal = 8.dp).fillMaxSize()) {
            if (icon != null) Icon(
                painterResource(icon),
                null,
                tint = when {
                    focused -> LikhtarColors.Background
                    selected -> LikhtarColors.Glow
                    else -> LikhtarColors.TextDim
                },
                modifier = Modifier.size(15.dp),
            )
            if (open) {
                Text(title, style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp), color = if (focused) LikhtarColors.Background else if (selected) Color.White else LikhtarColors.TextDim, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (count != null) Text("$count", style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 10.sp, fontFeatureSettings = "tnum"), color = if (focused) LikhtarColors.Background.copy(alpha = 0.7f) else LikhtarColors.TextDim)
            }
        }
    }
}

internal fun androidx.compose.ui.focus.FocusDirection.isArrow(): Boolean =
    this == androidx.compose.ui.focus.FocusDirection.Up || this == androidx.compose.ui.focus.FocusDirection.Down ||
        this == androidx.compose.ui.focus.FocusDirection.Left || this == androidx.compose.ui.focus.FocusDirection.Right

/** Значок групи: те, що є в дизайн-системі; решта — тека. */
private fun groupIcon(group: String): Int = when {
    group == GuideAll -> DsR.drawable.ic_solar_tv
    group == GuideMine -> DsR.drawable.ic_solar_heart
    group.contains("Україн") -> DsR.drawable.ic_solar_star
    group.contains("Кіно", ignoreCase = true) || group.contains("Film", ignoreCase = true) -> DsR.drawable.ic_solar_clapper
    group.contains("Серіал") || group.contains("Serial", ignoreCase = true) -> DsR.drawable.ic_solar_play_circle
    group.contains("Розваг") || group.contains("шоу") || group.contains("Rozryw", ignoreCase = true) -> DsR.drawable.ic_solar_magic
    group.contains("Природ") || group.contains("наук") -> DsR.drawable.ic_solar_bulb
    group.contains("Новин") || group.contains("Inform", ignoreCase = true) -> DsR.drawable.ic_solar_bell
    else -> DsR.drawable.ic_solar_folder
}

/** Назва групи: службові ряди — перекладом, жанри сервера — як прийшли. */
internal fun liveGroupTitle(res: android.content.res.Resources, group: String): String =
    if (group == LiveRowOther) res.getString(R.string.cinema_live_row_other) else group

/**
 * Довге OK на каналі (обидві сцени): бічна панель у стилі «Позначити» Кінозалу. Відкрита
 * утриманням — перше OK лише «відпустили кнопку» (armed = false).
 */
@Composable
internal fun LiveChannelMenu(
    card: LiveCard,
    pinned: Boolean,
    onFavourite: () -> Unit,
    onHide: () -> Unit,
    onEdit: () -> Unit,
    onDismiss: () -> Unit,
    /** Найближча передача, що ще не почалась; `null` — нагадувати нема про що. */
    next: com.likhtar.home.core.tv.EpgProgramme? = null,
    reminded: Boolean = false,
    onRemind: () -> Unit = {},
    onSchedule: () -> Unit = {},
    /** «Ліхтар ТБ» не стоїть — пункт «Встановити»; `null` — стоїть. */
    onInstallTv: (() -> Unit)? = null,
) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { first.requestFocus() }
    }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onDismiss, width = 460.dp, side = true, armed = false) {
        Text(channelLabel(card.link.name), style = LikhtarType.SectionTitle, color = LikhtarColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(programmeTitle(res, card), style = LikhtarType.Body1, color = LikhtarColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MarkOption(
                if (pinned) {
                    MarkOptionSpec(MarkIcon.CLEAR, res.getString(R.string.cinema_live_menu_unfav), res.getString(R.string.cinema_live_menu_unfav_hint)) { onFavourite(); onDismiss() }
                } else {
                    MarkOptionSpec(MarkIcon.BOOKMARK, res.getString(R.string.cinema_live_menu_fav), res.getString(R.string.cinema_live_menu_fav_hint)) { onFavourite(); onDismiss() }
                },
                Modifier.focusRequester(first),
            )
            next?.let { p ->
                val at = clockTime(p.startMillis)
                MarkOption(
                    if (reminded) {
                        MarkOptionSpec(MarkIcon.CLEAR, res.getString(R.string.cinema_live_menu_unremind, p.title), res.getString(R.string.cinema_live_menu_unremind_hint, at)) { onRemind(); onDismiss() }
                    } else {
                        MarkOptionSpec(MarkIcon.BELL, res.getString(R.string.cinema_live_menu_remind, p.title), res.getString(R.string.cinema_live_menu_remind_hint, at)) { onRemind(); onDismiss() }
                    },
                    Modifier,
                )
            }
            MarkOption(MarkOptionSpec(MarkIcon.BELL, res.getString(R.string.cinema_live_schedule), res.getString(R.string.cinema_live_schedule_menu_hint)) { onDismiss(); onSchedule() }, Modifier)
            MarkOption(MarkOptionSpec(MarkIcon.HIDE, res.getString(R.string.cinema_live_menu_hide), res.getString(R.string.cinema_live_menu_hide_hint)) { onHide(); onDismiss() }, Modifier)
            MarkOption(MarkOptionSpec(MarkIcon.PHONE, res.getString(R.string.cinema_live_menu_edit), res.getString(R.string.cinema_live_menu_edit_hint)) { onDismiss(); onEdit() }, Modifier)
            onInstallTv?.let { install ->
                MarkOption(MarkOptionSpec(MarkIcon.DOWNLOAD, res.getString(R.string.cinema_live_install_tv), res.getString(R.string.cinema_live_install_tv_why)) { onDismiss(); install() }, Modifier)
            }
        }
    }
}

/** Плеєр, який пропонуємо, коли на пристрої немає жодного: відкритий, без реклами, є в Google Play. */
internal val PlayerOnPlay = "Just Player" to "com.brouken.player"

/** Канал плейлиста, а відеоплеєра немає: пояснюємо й пропонуємо встановити [PlayerOnPlay]. */
@Composable
internal fun NeedPlayerDialog(onInstallTv: () -> Unit, onInstall: () -> Unit, onDismiss: () -> Unit) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { first.requestFocus() }
    }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onDismiss, width = 460.dp, side = true, armed = true) {
        Text(res.getString(R.string.cinema_live_need_player), style = LikhtarType.SectionTitle, color = LikhtarColors.TextPrimary)
        Text(res.getString(R.string.cinema_live_need_player_hint), style = LikhtarType.Body1, color = LikhtarColors.TextPrimary)
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MarkOption(
                MarkOptionSpec(null, res.getString(R.string.cinema_live_install_tv), res.getString(R.string.cinema_live_install_tv_why)) { onInstallTv(); onDismiss() },
                Modifier.focusRequester(first),
            )
            MarkOption(
                MarkOptionSpec(null, res.getString(R.string.cinema_live_free_install, PlayerOnPlay.first), res.getString(R.string.cinema_live_need_player_why)) { onInstall(); onDismiss() },
                Modifier,
            )
        }
    }
}

/** Стоїть стара збірка «Ліхтар ТБ»: оновити зараз чи дивитись у нинішній. Back — те саме, що «Пізніше». */
@Composable
internal fun UpdateTvPlayerDialog(onUpdate: () -> Unit, onLater: () -> Unit) = TvPlayerDialog(
    R.string.cinema_live_update_tv, R.string.cinema_live_update_tv_hint,
    R.string.cinema_live_update_tv_now, R.string.cinema_live_update_tv_later, R.string.cinema_live_update_tv_later_why,
    onUpdate, onLater,
)

/** Стоїть інший плеєр, а не наш: встановити «Ліхтар ТБ» чи дивитись як є. Back — те саме, що «ні». */
@Composable
internal fun OfferTvPlayerDialog(onInstall: () -> Unit, onDecline: () -> Unit) = TvPlayerDialog(
    R.string.cinema_live_offer_tv, R.string.cinema_live_offer_tv_hint,
    R.string.cinema_live_install_tv, R.string.cinema_live_offer_tv_no, R.string.cinema_live_offer_tv_no_why,
    onInstall, onDecline,
)

@Composable
private fun TvPlayerDialog(title: Int, hint: Int, primary: Int, later: Int, laterWhy: Int, onPrimary: () -> Unit, onLater: () -> Unit) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { first.requestFocus() }
    }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onLater, width = 460.dp, side = true, armed = true) {
        Text(res.getString(title), style = LikhtarType.SectionTitle, color = LikhtarColors.TextPrimary)
        Text(res.getString(hint), style = LikhtarType.Body1, color = LikhtarColors.TextPrimary)
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MarkOption(
                MarkOptionSpec(null, res.getString(primary), res.getString(R.string.cinema_live_install_tv_why)) { onPrimary() },
                Modifier.focusRequester(first),
            )
            MarkOption(MarkOptionSpec(null, res.getString(later), res.getString(laterWhy)) { onLater() }, Modifier)
        }
    }
}

private const val FOCUS_WAIT_MS = 4_000L

/** Що лишилось у програмі каналу: поточна передача й наступні (до доби з гаком). */
internal fun programmesAhead(schedule: ChannelSchedule?, now: Long): List<com.likhtar.home.core.tv.EpgProgramme> {
    val s = schedule?.rolledTo(now) ?: return emptyList()
    val live = s.live?.takeIf { it.endMillis != 0L }?.let { com.likhtar.home.core.tv.EpgProgramme(it.title, it.startMillis, it.endMillis, it.description) }
    return (listOfNotNull(live) + s.upcoming).filter { it.endMillis > now }.distinctBy { it.startMillis }.sortedBy { it.startMillis }
}

/**
 * Уся програма каналу (сцена 2 → чи «Вся програма» в меню каналу). OK на поточній передачі —
 * дивитись, на майбутній — нагадування за хвилину до початку (вдруге — скасувати).
 */
@Composable
internal fun ChannelScheduleDialog(
    card: LiveCard,
    schedule: ChannelSchedule?,
    now: Long,
    reminded: (com.likhtar.home.core.tv.EpgProgramme) -> Boolean,
    onRemind: (com.likhtar.home.core.tv.EpgProgramme) -> Unit,
    onWatch: () -> Unit,
    onDismiss: () -> Unit,
) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val first = remember { FocusRequester() }
    val items = remember(schedule, now / 60_000) { programmesAhead(schedule, now) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { first.requestFocus() }
    }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onDismiss, width = 520.dp, side = true, armed = false) {
        Text(channelLabel(card.link.name), style = LikhtarType.SectionTitle, color = LikhtarColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(res.getString(R.string.cinema_live_schedule), style = LikhtarType.Body1, color = LikhtarColors.TextDim)
        Spacer(Modifier.height(20.dp))
        if (items.isEmpty()) {
            Text(res.getString(R.string.cinema_live_schedule_empty), style = LikhtarType.Body1, color = LikhtarColors.TextPrimary)
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            modifier = Modifier.weight(1f, fill = false),
        ) {
            itemsIndexed(items, key = { _, p -> p.startMillis }) { i, p ->
                val live = p.startMillis <= now
                val on = !live && reminded(p)
                MarkOption(
                    MarkOptionSpec(
                        if (on) MarkIcon.BELL else null,
                        clockTime(p.startMillis) + "  " + cleanProgramme(card.link, p.title),
                        when {
                            live -> res.getString(R.string.cinema_live_schedule_now, shortLeft(res, p.endMillis, now))
                            on -> res.getString(R.string.cinema_live_schedule_reminded)
                            else -> res.getString(R.string.cinema_live_schedule_remind)
                        },
                    ) { if (live) { onDismiss(); onWatch() } else onRemind(p) },
                    if (i == 0) Modifier.focusRequester(first) else Modifier,
                )
            }
        }
    }
}

/** Довге OK на групі: «Вище» й «Нижче» (меню лишається — можна тиснути кілька разів), назва, сховати. */
@Composable
private fun GroupMenu(
    group: String,
    title: String,
    first: Boolean,
    last: Boolean,
    hiddenGroups: Int,
    original: String?,
    onRestoreName: (String) -> Unit,
    onMove: (Int) -> Unit,
    onRename: () -> Unit,
    onHide: () -> Unit,
    onShowHidden: () -> Unit,
    onDismiss: () -> Unit,
) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val top = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        runCatching { top.requestFocus() }
    }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onDismiss, width = 460.dp, side = true, armed = false) {
        Text(title, style = LikhtarType.SectionTitle, color = LikhtarColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (group == GuideAll) {
                MarkOption(MarkOptionSpec(MarkIcon.OK, res.getString(R.string.cinema_live_group_show_hidden, hiddenGroups), res.getString(R.string.cinema_live_group_show_hidden_hint)) { onShowHidden() }, Modifier.focusRequester(top))
                return@Column
            }
            // Крайня група нікуди не рухається — пункт лишається (фокус не стрибає), але нічого не робить.
            MarkOption(MarkOptionSpec(null, res.getString(R.string.cinema_live_group_up), res.getString(if (first) R.string.cinema_live_group_first else R.string.cinema_live_group_up_hint)) { if (!first) onMove(-1) }, Modifier.focusRequester(top))
            MarkOption(MarkOptionSpec(null, res.getString(R.string.cinema_live_group_down), res.getString(if (last) R.string.cinema_live_group_last else R.string.cinema_live_group_down_hint)) { if (!last) onMove(1) }, Modifier)
            MarkOption(MarkOptionSpec(null, res.getString(R.string.cinema_live_group_rename), res.getString(R.string.cinema_live_group_rename_hint)) { onRename() }, Modifier)
            original?.let { o ->
                MarkOption(MarkOptionSpec(MarkIcon.CLEAR, res.getString(R.string.cinema_live_group_restore_name, o), res.getString(R.string.cinema_live_group_restore_name_hint)) { onRestoreName(o) }, Modifier)
            }
            MarkOption(MarkOptionSpec(MarkIcon.HIDE, res.getString(R.string.cinema_live_group_hide), res.getString(R.string.cinema_live_group_hide_hint)) { onHide() }, Modifier)
        }
    }
}

/** Кадр прев'ю; немає або сервер його не дав (кадр каналу є не в усіх) — Broadcast Identity. */
@Composable
internal fun androidx.compose.foundation.layout.BoxScope.FrameOrMark(image: String?, link: ChannelLink) {
    var failed by remember(image) { mutableStateOf(false) }
    if (image != null && !failed) {
        AsyncImage(model = image, contentDescription = null, contentScale = ContentScale.Crop, onError = { failed = true }, modifier = Modifier.fillMaxSize())
    } else {
        // Кадру немає чи не завантажився — Broadcast Identity каналу, а не знак на порожньому.
        BroadcastIdentity(link, Modifier.fillMaxSize())
    }
}

/** Кнопка під кадром сцени 2 — пігулка, як «.tabs»; [onLeft] — ← з неї (з першої — назад у список). */
@Composable
private fun PreviewButton(label: String, modifier: Modifier, onLeft: (() -> Unit)?, onClick: () -> Unit) {
    FocusableSurface(
        onClick = onClick,
        modifier = modifier.onPreviewKeyEvent { e ->
            if (onLeft != null && e.type == KeyEventType.KeyDown && e.key == Key.DirectionLeft) { onLeft(); true } else false
        },
        shape = RoundedCornerShape(LikhtarDimens.CornerPill),
        background = LikhtarColors.Paper.copy(alpha = 0.1f),
        focusedBackground = LikhtarColors.Paper,
        borderColor = Color.Transparent,
        focusedScale = 1f,
        instantFill = true,
    ) { focused ->
        Text(
            label,
            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
            color = if (focused) LikhtarColors.Background else LikhtarColors.TextPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}
