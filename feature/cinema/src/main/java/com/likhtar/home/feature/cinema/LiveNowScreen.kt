package com.likhtar.home.feature.cinema

import com.likhtar.home.core.tv.channelLabel
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import com.likhtar.home.core.designsystem.LocalReduceMotion
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.TitleKind
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.designsystem.LanternLoader
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarRail
import com.likhtar.home.core.designsystem.LikhtarScreenScaffold
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.ProtoButton
import com.likhtar.home.core.model.LikhtarSection
import kotlinx.coroutines.delay

/**
 * ТВ Ефір — навігатор каналів ([LiveGuide]): групи, список, прев'ю. Відкривається на «Моїх каналах»;
 * без каналів — що можна зробити (свій плейлист, безкоштовні застосунки).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiveNowScreen(
    onSelectSection: (LikhtarSection) -> Unit,
    /** «Картка в Кінозалі» під кадром сцени 2: сторінка тайтла, Back — назад у ТБ Ефір. */
    onOpenTitle: (com.likhtar.home.core.catalog.CatalogItem) -> Unit = {},
    viewModel: LiveNowViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val menuFocus = remember { FocusRequester() }
    val rowsFocus = remember { FocusRequester() }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(30_000)
            now = System.currentTimeMillis()
        }
    }
    // ТВ Ефір — одна сцена, навігатор (групи, список, прев'ю). Вітрину «Зараз в ефірі» з рядом
    // «Мої канали» прибрано: вона повторювала прев'ю й додавала крок до списку. «Мої канали» —
    // перша група навігатора. Верхнє меню — як у Кінозалі: у списку ховається, ↑ з першого
    // каналу чи Back повертають його, і навігатор з'їжджає під нього.
    var noSourcesFocus by remember { mutableStateOf(false) }
    var guideHasFocus by remember { mutableStateOf(false) }
    LaunchedEffect(state.loading) {
        if (state.loading || !state.noSources) return@LaunchedEffect
        repeat(FocusAttempts) {
            withFrameNanos { }
            if (noSourcesFocus) return@LaunchedEffect
            runCatching { rowsFocus.requestFocus() }
        }
    }
    BackHandler(enabled = noSourcesFocus) { runCatching { menuFocus.requestFocus() } }
    // Saveable: зі сторінки тайтла («Картка в Кінозалі») Back вертає в ту саму групу.
    var guideGroup by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(state.loading, state.mine.isEmpty()) {
        if (!state.loading && guideGroup == null && state.channels.isNotEmpty()) guideGroup = if (state.mine.isNotEmpty()) GuideMine else GuideAll
    }
    // Довге OK: меню каналу (обрані / приховати); refocus — повернути фокус у список після меню.
    var menuCard by remember { mutableStateOf<LiveCard?>(null) }
    var scheduleCard by remember { mutableStateOf<LiveCard?>(null) }
    /** QR редактора каналів; "" — приставка не в домашній мережі. */
    var editUrl by remember { mutableStateOf<String?>(null) }
    var refocus by remember { mutableIntStateOf(0) }
    val showGuide = guideGroup != null && state.channels.isNotEmpty() && !state.loading

    Box(Modifier.fillMaxSize()) {
        // Меню сховане (HiddenMenu, як у Ліхтарику й Кінозалі): ↑ з першого каналу чи Back — показують, і
        // навігатор з'їжджає під нього.
        LikhtarScreenScaffold(
            section = LikhtarSection.LIVE_TV,
            onSelectSection = onSelectSection,
            menuFocusRequester = menuFocus,
            contentFocusRequester = rowsFocus,
            loading = state.loading,
            hiddenMenu = com.likhtar.home.core.designsystem.HiddenMenu(shift = GuideUnderMenu),
        ) {
        Box(Modifier.fillMaxSize()) {
        if (showGuide) {
            Box(
                Modifier
                    .fillMaxSize()
                    .onFocusChanged { guideHasFocus = it.hasFocus },
            ) {
                LiveGuide(
                    channels = state.channels,
                    groups = state.groups,
                    schedules = state.schedules,
                    now = now,
                    group = guideGroup!!,
                    onGroup = { guideGroup = it },
                    onOpen = viewModel::open,
                    onLong = { menuCard = it },
                    onSchedule = { scheduleCard = it },
                    onOpenTitle = onOpenTitle,
                    onGroupMove = viewModel::moveGroup,
                    onGroupHide = viewModel::hideGroup,
                    onGroupRename = viewModel::renameGroup,
                    hiddenGroups = viewModel.hiddenGroups,
                    onShowHiddenGroups = viewModel::showHiddenGroups,
                    originalGroup = viewModel::originalGroup,
                    refocus = refocus,
                    mine = state.mine,
                    listFocus = rowsFocus,
                    backEnabled = guideHasFocus,
                    onClose = { runCatching { menuFocus.requestFocus() } },
                )
            }
        }

        if (!state.loading) {
            // Жодного джерела каналів: не порожній екран, а що можна зробити — свій плейлист
            // або законні безкоштовні застосунки (список дає сервер).
            if (state.noSources) {
                Column(
                    Modifier
                        .offset(x = ProtoPad, y = 120.dp)
                        .width(760.dp)
                        .onFocusChanged { noSourcesFocus = it.hasFocus },
                ) {
                    Text(
                        stringResource(R.string.cinema_live_empty_title),
                        style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 31.sp, lineHeight = 31.6.sp, letterSpacing = (-0.62).sp),
                        color = Color.White,
                    )
                    // Плейлист вказано, але він не дав каналів — кажемо чому, а не «додайте плейлист».
                    state.playlistFailure?.let { f ->
                        Text(
                            stringResource(
                                R.string.cinema_live_playlist_failed,
                                when (f) {
                                    is com.likhtar.home.core.tv.PlaylistFailure.Http -> stringResource(R.string.cinema_live_playlist_http, f.code)
                                    com.likhtar.home.core.tv.PlaylistFailure.NotM3u -> stringResource(R.string.cinema_live_playlist_not_m3u)
                                    com.likhtar.home.core.tv.PlaylistFailure.Empty -> stringResource(R.string.cinema_live_playlist_empty)
                                    com.likhtar.home.core.tv.PlaylistFailure.Network -> stringResource(R.string.cinema_live_playlist_network)
                                },
                            ),
                            style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp),
                            color = LikhtarColors.Glow,
                            modifier = Modifier.padding(top = 7.dp),
                        )
                    }
                    Text(
                        stringResource(if (state.free.isEmpty()) R.string.cinema_live_empty_hint_playlist else R.string.cinema_live_empty_hint),
                        style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Medium, fontSize = 12.5.sp),
                        color = LikhtarColors.TextPrimary,
                        modifier = Modifier.padding(top = 7.dp, bottom = 20.dp),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                        state.free.forEachIndexed { i, f ->
                            ProtoButton(
                                label = if (f.installed) stringResource(R.string.cinema_live_free_open, f.name) else stringResource(R.string.cinema_live_free_install, f.name),
                                onClick = { viewModel.openFree(f) },
                                icon = null,
                                modifier = if (i == 0) Modifier.focusRequester(rowsFocus) else Modifier,
                            )
                        }
                    }
                    ProtoButton(
                        label = stringResource(R.string.cinema_live_add_playlist),
                        onClick = {
                            com.likhtar.home.core.model.SettingsTarget.section = "TV"
                            onSelectSection(LikhtarSection.SETTINGS)
                        },
                        icon = null,
                        modifier = if (state.free.isEmpty()) Modifier.focusRequester(rowsFocus) else Modifier,
                    )
                }
            }
            // Та сама панель, що в Кінозалі й Реаліті, коли сервер не відповів.
            if (!showGuide && !state.noSources) state.message?.let { message ->
                ServerDownPanel(
                    onRetry = viewModel::retry,
                    title = message,
                    hint = stringResource(R.string.cinema_server_down_hint),
                    modifier = Modifier.padding(start = ProtoPad, top = 120.dp),
                )
            }
        }

        if (state.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LanternLoader(title = stringResource(R.string.cinema_live_loader_title), subtitle = stringResource(R.string.cinema_live_loader_subtitle))
            }
        }
        }
        }

        if (state.updateTvFor != null) {
            UpdateTvPlayerDialog(
                onUpdate = viewModel::updateTvPlayer,
                onLater = viewModel::skipTvUpdate,
            )
        }

        if (state.offerTvFor != null) {
            OfferTvPlayerDialog(
                onInstall = viewModel::acceptTvOffer,
                onDecline = viewModel::declineTvOffer,
            )
        }

        if (state.needPlayer) {
            NeedPlayerDialog(
                onInstallTv = viewModel::installTvPlayer,
                onInstall = { viewModel.openFree(FreeSource(PlayerOnPlay.first, PlayerOnPlay.second, installed = false)) },
                onDismiss = viewModel::dismissNeedPlayer,
            )
        }

        val reminderKeys by viewModel.reminderKeys.collectAsState()
        menuCard?.let { card ->
            LiveChannelMenu(
                card = card,
                pinned = card.link.url in state.pinned,

                onFavourite = { viewModel.toggleFavourite(card) },
                onHide = { viewModel.hide(card) },
                onEdit = { editUrl = viewModel.startEditor() ?: "" },
                onDismiss = {
                    menuCard = null
                    refocus++
                },
                next = nextProgramme(state.schedules[card.link.url], now),
                reminded = nextProgramme(state.schedules[card.link.url], now)?.let { reminderKey(card, it) in reminderKeys } == true,
                onRemind = { nextProgramme(state.schedules[card.link.url], now)?.let { viewModel.toggleReminder(card, it) } },
                onSchedule = { scheduleCard = card },
                onInstallTv = if (remember(card) { viewModel.tvPlayerMissing() }) viewModel::installTvPlayer else null,
            )
        }

        scheduleCard?.let { card ->
            ChannelScheduleDialog(
                card = card,
                schedule = state.schedules[card.link.url],
                now = now,
                reminded = { reminderKey(card, it) in reminderKeys },
                onRemind = { viewModel.toggleReminder(card, it) },
                onWatch = { viewModel.open(card) },
                onDismiss = {
                    scheduleCard = null
                    refocus++
                },
            )
        }

        editUrl?.let { url ->
            val status by viewModel.editorStatus.collectAsState()
            com.likhtar.home.core.designsystem.PhoneQrDialog(
                title = stringResource(R.string.cinema_live_edit_title),
                url = url.ifBlank { null },
                lines = listOf(
                    stringResource(R.string.cinema_live_edit_step1),
                    stringResource(R.string.cinema_live_edit_step2),
                    stringResource(R.string.cinema_live_edit_step3),
                ),
                status = when (status) {
                    com.likhtar.home.core.tv.ChannelsPhoneLink.Status.Opened -> stringResource(R.string.cinema_live_edit_opened)
                    com.likhtar.home.core.tv.ChannelsPhoneLink.Status.Saved -> stringResource(R.string.cinema_live_edit_saved)
                    else -> null
                },
                statusOk = status == com.likhtar.home.core.tv.ChannelsPhoneLink.Status.Saved,
                onDismiss = {
                    editUrl = null
                    refocus++
                },
            )
        }
    }
}

/** «ще 1 год 33 хв» — коротке «лишилось» прототипу (shortLeft). */
internal fun shortLeft(res: android.content.res.Resources, endMillis: Long, now: Long): String {
    val minutes = ((endMillis - now) / 60_000L).toInt()
    if (minutes <= 0) return res.getString(R.string.cinema_live_ending)
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> res.getString(R.string.cinema_live_more_m, m)
        m == 0 -> res.getString(R.string.cinema_live_more_h, h)
        else -> res.getString(R.string.cinema_live_more_hm, h, m)
    }
}

/** clean() прототипу: без «Х/ф», лапок і крапки наприкінці; «Сезон 3» — з назвою каналу. */
internal fun cleanProgramme(link: com.likhtar.home.core.tv.ChannelLink, raw: String): String =
    programmeName(link, raw.replace(ProgrammePrefix, "").replace(QuotedLead, "$1").trim().removeSuffix(".").trim())

private val ProgrammePrefix = Regex("""^(Х/ф|Т/с|М/с|М/ф|Д/с|Д/ф)\s*""")
private val QuotedLead = Regex("""^"([^"]+)"[.,]?""")

private val ProtoPad = 48.dp

/** На стільки навігатор з'їжджає вниз, коли видно верхнє меню. */
private val GuideUnderMenu = 64.dp


/** Назва на картці: твір, а для серіалу ще й серія, якщо телепрограма її назвала. */
internal fun programmeTitle(res: android.content.res.Resources, card: LiveCard): String {
    // Ефір YouTube — його власна назва; потік плейлиста без програми — «Прямий ефір».
    if (card.bare) return cleanProgramme(card.link, card.raw).ifBlank { res.getString(R.string.cinema_live_bare) }
    // Заглушка провайдера («Програма відсутня») — не назва передачі: просто прямий ефір каналу.
    if (isPlaceholderProgramme(card.raw)) return res.getString(R.string.cinema_live_bare)
    val m = card.match
    val episode = m?.takeIf { card.item.kind == TitleKind.TV }?.let {
        listOfNotNull(
            it.season.takeIf { s -> s > 0 }?.let { s -> res.getString(R.string.cinema_live_season_short, s) },
            it.episode.takeIf { e -> e > 0 }?.let { e -> res.getString(R.string.cinema_live_episode_n, e) },
        ).joinToString(" ")
    }.orEmpty()
    return listOf(card.item.title, episode).filter(String::isNotBlank).joinToString(" · ")
}

/**
 * Кадр картки: впізнаний твір — кадр TMDB (у телепрограми нерідко замість кадру логотип
 * каналу на заливці), інакше кадр передачі, полегшений до розміру картки.
 */
internal fun cardImage(card: LiveCard): String? =
    TmdbImages.still(card.work?.backdropPath)
        ?: card.image?.replace(Regex("/pt/r\\d+x\\d+$"), "/pt/r600x340")

private const val FocusAttempts = 20


/** Службові ряди — перекладом; тематичні (жанри каталогу) — як прийшли. */

/** Найближча передача каналу, що ще не почалась (у паузі ефіру «поточна» теж буває майбутньою). */
internal fun nextProgramme(schedule: com.likhtar.home.core.tv.ChannelSchedule?, now: Long): com.likhtar.home.core.tv.EpgProgramme? {
    schedule ?: return null
    schedule.live?.takeIf { it.startMillis > now }?.let { return com.likhtar.home.core.tv.EpgProgramme(it.title, it.startMillis, it.endMillis) }
    return schedule.upcoming.firstOrNull { it.startMillis > now }
}

internal fun reminderKey(card: LiveCard, p: com.likhtar.home.core.tv.EpgProgramme) = "${card.link.url}@${p.startMillis}"

