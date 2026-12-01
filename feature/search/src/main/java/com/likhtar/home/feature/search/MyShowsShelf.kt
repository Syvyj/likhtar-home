package com.likhtar.home.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.likhtar.home.core.catalog.ShowState
import com.likhtar.home.core.catalog.TrackedShow
import com.likhtar.home.feature.cinema.CardStatus
import com.likhtar.home.feature.cinema.CollectionRail
import java.text.SimpleDateFormat
import java.util.Locale
import com.likhtar.home.feature.cinema.R as CinemaR

/**
 * «Мої серіали» — ряд-вітрина Кінозалу ([CollectionRail]): порядок і дії трекера ті самі (OK — серіал, довге OK —
 * «Кинути» / «Переглянуто до»), статус — плашкою в куті, прогрес — лінією по краю, а під карткою замість синопсису —
 * де людина в серіалі. Кинуті тут не малюються (вони в розділі «Кинуті»).
 */
@Composable
internal fun MyShowsShelf(
    shows: List<TrackedShow>,
    onShow: (TrackedShow) -> Unit,
    onShowLong: (TrackedShow) -> Unit,
    modifier: Modifier = Modifier,
) {
    val active = shows.filter { it.state != ShowState.DROPPED }
    val byId = active.associateBy { it.item.id }
    val statuses = active.associate { it.item.id to cardStatus(it) }
    // Опис під карткою — персональний рядок; висота інфоблоку стала, бо рядок є в кожного серіалу.
    val items = active.map { it.item.copy(overview = personalLine(it)) }
    CollectionRail(
        title = stringResource(CinemaR.string.tracker_my_shows),
        items = items,
        posters = true,
        onOpen = { item -> byId[item.id]?.let(onShow) },
        onFocused = {},
        onLongOpen = { item -> byId[item.id]?.let(onShowLong) },
        onOpenAll = null,
        status = { item -> statuses[item.id] },
        // Персональний рядок — один: інфоблок на нього, без порожнечі перед «Цього тижня».
        descriptionLines = 1,
        modifier = modifier,
    )
}

@Composable
private fun cardStatus(show: TrackedShow): CardStatus? {
    val progress = if (show.total > 0 && (show.state == ShowState.WATCHING || show.state == ShowState.NEW)) show.watched.toFloat() / show.total else null
    return when (show.state) {
        ShowState.NEW -> CardStatus(stringResource(CinemaR.string.tracker_new, show.season, show.episode), accent = true, progress = progress)
        ShowState.WATCHING -> CardStatus(stringResource(CinemaR.string.tracker_state_watching), progress = progress)
        ShowState.WAITING_EPISODE -> CardStatus(stringResource(CinemaR.string.tracker_waiting_episode, format(show.date, "EE").lowercase().trimEnd('.')))
        ShowState.WAITING_SEASON -> CardStatus(stringResource(CinemaR.string.tracker_waiting_season))
        ShowState.DONE -> CardStatus(stringResource(CinemaR.string.tracker_done))
        ShowState.DROPPED, ShowState.NONE -> null
    }
}

@Composable
private fun personalLine(show: TrackedShow): String = when (show.state) {
    // «Переглянуто 0 з 10» нічого не каже — лише коли вже є що рахувати.
    ShowState.NEW -> stringResource(R.string.search_show_new, show.season, show.episode) +
        if (show.total > 0 && show.watched > 0) " · " + stringResource(R.string.search_show_seen, show.watched, show.total) else ""
    ShowState.WATCHING -> if (show.watched > 0 && show.total > 0) {
        stringResource(R.string.search_show_seen, show.watched, show.total) + " · " + stringResource(R.string.search_show_next, show.season, show.episode)
    } else {
        stringResource(R.string.search_show_start, show.season, show.episode)
    }
    ShowState.WAITING_EPISODE -> stringResource(R.string.search_show_waiting, show.season, show.episode, format(show.date, "EEEE, d MMMM"))
    ShowState.WAITING_SEASON -> if (show.lastSeason > 0) stringResource(R.string.search_show_season_done, show.lastSeason) else stringResource(R.string.search_show_season_wait)
    ShowState.DONE -> stringResource(R.string.search_show_done)
    ShowState.DROPPED, ShowState.NONE -> stringResource(R.string.search_show_none)
}

private fun format(iso: String, pattern: String): String = runCatching {
    SimpleDateFormat(pattern, Locale.getDefault()).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)!!)
}.getOrDefault(iso)
