package com.likhtar.home.feature.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.feature.cinema.CinemaHero
import com.likhtar.home.feature.cinema.PickPill
import com.likhtar.home.feature.cinema.SlideBackdrop

/** Що показує герой Ліхтарика: нова серія, «Продовжити» чи порада дня ([pickHero]). */
internal data class HeroStage(
    val item: CatalogItem,
    /** Статус у плашці ([PickPill]) у куті, як «Вибір Ліхтарика» на банерах Кінозалу. */
    val pill: String,
    val playLabel: String,
    val note: String? = null,
    val metaExtra: String? = null,
    val secondaryLabel: String? = null,
)

@Composable
internal fun heroStage(pick: HeroPick): HeroStage = when (pick) {
    is HeroPick.NewEpisode -> HeroStage(
        item = pick.show.item,
        pill = stringResource(R.string.search_hero_new),
        playLabel = stringResource(R.string.search_hero_play, pick.show.season, pick.show.episode),
        note = stringResource(R.string.search_hero_new_line),
        metaExtra = stringResource(R.string.search_hero_episode, pick.show.season, pick.show.episode),
        secondaryLabel = stringResource(R.string.search_hero_all_episodes),
    )
    is HeroPick.Continue -> HeroStage(
        item = pick.item.asCatalogItem(),
        pill = stringResource(R.string.search_hero_continue),
        playLabel = stringResource(R.string.search_hero_resume),
        note = stringResource(R.string.search_hero_continue_line),
        metaExtra = if (pick.item.season > 0) stringResource(R.string.search_hero_episode, pick.item.season, pick.item.nextEpisode) else null,
        secondaryLabel = stringResource(R.string.search_hero_all_episodes),
    )
    is HeroPick.Advice -> HeroStage(
        item = pick.item,
        pill = stringResource(R.string.search_hero_advice),
        playLabel = stringResource(R.string.search_open),
        note = pick.why,
    )
}

/**
 * Герой Ліхтарика — герой Кінозалу без змін: кадр і світло [SlideBackdrop] на висоту екрана (ряди нижче лягають
 * на його низ), колонка [CinemaHero] у пропорціях слайдера й статус плашкою [PickPill] у куті. Нею малюються і
 * «нове для вас», і найкращий збіг пошуку, і порада радника.
 */
@Composable
internal fun BoxScope.LikhtarikStage(
    stage: HeroStage,
    onPlay: () -> Unit,
    playFocus: FocusRequester,
    /** Тайтл з описом, оцінкою й знаком ([CompanionViewModel.heroItem]). */
    heroOf: suspend (CatalogItem) -> CatalogItem,
    /** Висота блоку героя на сторінці; кадр — на весь екран, колонка — до низу блоку. */
    blockHeight: Dp,
    screenHeight: Dp,
    onSecondary: () -> Unit = {},
    onLongPlay: (() -> Unit)? = null,
    dim: () -> Float = { 1f },
) {
    val item = stage.item
    // Опис, оцінка й знак — догружаємо, як для заставки й Кінозалу: усі типи героя мають ті самі поля.
    // Стан — на тайтл: інакше при зміні героя лишався знак попереднього.
    var full by androidx.compose.runtime.remember(item) { androidx.compose.runtime.mutableStateOf(item) }
    androidx.compose.runtime.LaunchedEffect(item) {
        full = runCatching { heroOf(item) }.getOrDefault(item)
    }
    // Порада радника: опис — «Чи варто» радника, а не синопсис TMDB.
    val shown = if (item.overview.isNotBlank()) full.copy(overview = item.overview) else full
    Box(
        Modifier
            .fillMaxWidth()
            .height(blockHeight)
            .wrapContentHeight(Alignment.Top, unbounded = true)
            .height(screenHeight)
            .graphicsLayer { alpha = dim() },
    ) {
        SlideBackdrop(slide = shown, forward = true)
    }
    Box(
        Modifier
            .padding(start = LikhtarDimens.ScreenPadding, end = LikhtarDimens.ScreenPadding, top = HeroTop, bottom = HeroBottomGap)
            .graphicsLayer { alpha = dim() },
    ) {
        CinemaHero(
            item = shown,
            pool = emptyList(),
            watchFocus = playFocus,
            onWatch = { onPlay() },
            onNext = {},
            onPrev = {},
            watchLabel = { stage.playLabel },
            onLongWatch = onLongPlay,
            heightFraction = 1f,
            note = stage.note,
            metaExtra = stage.metaExtra,
            secondaryLabel = stage.secondaryLabel,
            onSecondary = onSecondary,
            // Слайдів немає — → з кнопки веде на недавні запити праворуч, а не гортає.
            arrowsBrowse = false,
        )
    }
    PickPill(
        text = stage.pill,
        modifier = Modifier.align(Alignment.TopEnd).padding(top = HeroTop + 10.dp, end = LikhtarDimens.ScreenPadding).graphicsLayer { alpha = dim() },
    )
}

/**
 * Верх зони героя — низ рядка пошуку (28 + 42 dp; верхнє меню сховане), однаковий у всіх режимах: місця стільки ж,
 * скільки в героя Кінозалу. Колонка прив'язана до низу й росте вгору лише досюди; недавні запити — внизу праворуч.
 */
private val HeroTop = SearchRowTop + 42.dp

/** Низ зони героя від низу блоку — як у Кінозалі; на цьому ж рівні праворуч стоять недавні запити. */
internal val HeroBottom = 18.dp

private val HeroBottomGap = HeroBottom
