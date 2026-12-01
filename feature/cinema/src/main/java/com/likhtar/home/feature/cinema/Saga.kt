package com.likhtar.home.feature.cinema

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.CatalogListing
import com.likhtar.home.core.catalog.CatalogRow
import com.likhtar.home.core.catalog.RowLayout
import com.likhtar.home.core.catalog.TitleKind
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.ProtoButton
import com.likhtar.home.core.designsystem.rememberAmbientLights

/**
 * Likhtar Saga — сторінки франшиз, кіновсесвітів і колекцій (правила — docs/internal/likhtar-saga-design.md).
 * Тип сторінки — з того, звідки вона: колекція TMDB — франшиза, хронологія з курації — кіновсесвіт,
 * решта сторінок із кадром (жанр сервісу, «Суто українське») — колекція.
 */
internal enum class SagaKind(@StringRes val label: Int) {
    FRANCHISE(R.string.saga_kind_franchise),
    UNIVERSE(R.string.saga_kind_universe),
    COLLECTION(R.string.saga_kind_collection),
}

/** Вкладки великого всесвіту; на екрані — лише ті, у яких є свій зміст. */
internal enum class SagaTab(@StringRes val title: Int) {
    OVERVIEW(R.string.saga_tab_overview),
    MOVIES(R.string.saga_tab_movies),
    SERIES(R.string.saga_tab_series),
    CHRONOLOGY(R.string.saga_tab_chronology),
}

/**
 * Що показати на сторінці: вкладки й ряди кожної. Лише з наявних рядів — без вигаданих груп:
 * хронологія (нумерований ряд) іде у свою вкладку, «Фільми» й «Серіали» — наскрізні вибірки за типом,
 * коли є обидва, поодинокі тайтли з дрібних рядів збираються в один ряд «Ще».
 */
internal class SagaPlan(val tabs: List<SagaTab>, private val byTab: Map<SagaTab, List<CatalogRow>>) {
    fun rows(tab: SagaTab): List<CatalogRow> = byTab[tab].orEmpty()
}

internal fun sagaPlan(listing: CatalogListing, kind: SagaKind, titles: (SagaTab) -> String, more: String): SagaPlan {
    val rows = listing.rows
    // Франшиза — один ряд частин: одразу вітрина, без номерів і вкладок.
    if (kind != SagaKind.UNIVERSE) {
        val plain = if (kind == SagaKind.FRANCHISE && rows.size == 1) rows.map { it.copy(numbered = false) } else rows
        return SagaPlan(listOf(SagaTab.OVERVIEW), mapOf(SagaTab.OVERVIEW to plain))
    }
    val timeline = rows.firstOrNull { it.numbered && it.items.size > 1 }
    val titled = rows.filter { it.layout != RowLayout.SPOTLIGHT && it.items.none { item -> item.opens.isNotBlank() } }
    val pool = (listOfNotNull(timeline) + titled).flatMap { it.items }.distinctBy { it.id }
    val movies = pool.filter { it.kind == TitleKind.MOVIE }
    val series = pool.filter { it.kind == TitleKind.TV }
    val both = movies.isNotEmpty() && series.isNotEmpty()
    val tabs = buildList {
        add(SagaTab.OVERVIEW)
        if (both) add(SagaTab.MOVIES)
        if (both) add(SagaTab.SERIES)
        if (timeline != null) add(SagaTab.CHRONOLOGY)
    }
    fun row(tab: SagaTab, items: List<CatalogItem>) = CatalogRow(
        id = "saga-${tab.name.lowercase()}", title = titles(tab), source = "", path = "", params = emptyMap(),
        items = items, keepOrder = true, layout = RowLayout.POSTERS,
    )
    val overview = mergeSingles(if (tabs.size > 1 && timeline != null) rows - timeline else rows, more)
    return SagaPlan(
        tabs = tabs.takeIf { it.size > 1 } ?: listOf(SagaTab.OVERVIEW),
        byTab = mapOf(
            SagaTab.OVERVIEW to overview,
            SagaTab.MOVIES to listOf(row(SagaTab.MOVIES, movies)),
            SagaTab.SERIES to listOf(row(SagaTab.SERIES, series)),
            SagaTab.CHRONOLOGY to listOfNotNull(timeline?.copy(layout = RowLayout.POSTERS)),
        ),
    )
}

/**
 * Ряди з одного тайтлу (не банери) — разом в один ряд «Ще» на місці першого з них. Один такий ряд
 * лишається як є: збирати нема з чим.
 */
internal fun mergeSingles(rows: List<CatalogRow>, more: String): List<CatalogRow> {
    val singles = rows.filter { it.items.size == 1 && it.layout != RowLayout.SPOTLIGHT && it.items.none { item -> item.opens.isNotBlank() } }
    if (singles.size < 2) return rows
    val merged = singles.first().copy(id = "saga-more", title = more, items = singles.flatMap { it.items }.distinctBy { it.id })
    return rows.mapNotNull { row -> if (row == singles.first()) merged else row.takeUnless { it in singles } }
}

/** Мета сторінки: «4 фільми · 2 серіали · 1999–2021» — лише з того, що є в частинах. */
@Composable
private fun sagaMeta(parts: List<CatalogItem>): String {
    val movies = parts.count { it.kind == TitleKind.MOVIE }
    val series = parts.count { it.kind == TitleKind.TV }
    val years = parts.mapNotNull { it.year.take(4).toIntOrNull() }
    return listOfNotNull(
        movies.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.saga_movies, it, it) },
        series.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.saga_series, it, it) },
        years.takeIf { it.isNotEmpty() }?.let { y -> if (y.min() == y.max()) "${y.min()}" else "${y.min()}–${y.max()}" },
    ).joinToString(" · ")
}

/**
 * Шапка Likhtar Saga (16:9 TV Hero): кадр на всю ширину у верхніх ~58 % екрана, тане в StageBase.
 * Затемнення — лише локальне, під лівою колонкою; світло арту ([rememberAmbientLights]) розходиться під
 * кадром у ряди. Ліворуч: тип, лого чи назва, мета, золотий прогрес марафону й кремова «Далі».
 */
@Composable
internal fun SagaHead(
    listing: CatalogListing,
    kind: SagaKind,
    watched: Set<String>,
    progress: Boolean,
    onOpen: (CatalogItem) -> Unit,
    actionFocus: FocusRequester,
    modifier: Modifier = Modifier,
) {
    // Порядок марафону — хронологія (нумерований ряд), далі решта: «Далі» веде за подіями, а не за першим рядом.
    val parts = remember(listing) {
        listing.rows.sortedByDescending { it.numbered }.flatMap { it.items }.filter { it.opens.isBlank() }.distinctBy { it.id }
    }
    val tracked = parts.takeIf { progress && listing.backdropPath != CatalogListing.NEUTRAL_BACKDROP && it.size > 1 }.orEmpty()
    val seen = tracked.count { it.id in watched }
    val next = tracked.firstOrNull { it.id !in watched }
    // Знак першого фільму на кадрі всього всесвіту — неправда: для сторінки з кількома рядами — назва текстом.
    // Знак всесвіту з курації — його власний, його можна.
    val logo = listing.logoPath?.takeIf { listing.rows.size <= 1 || kind == SagaKind.UNIVERSE }
    val brand = StreamingBrand.fromTitle(listing.title)
    val neutral = listing.backdropPath == CatalogListing.NEUTRAL_BACKDROP
    val lights = rememberAmbientLights(if (neutral) null else TmdbImages.backdropThumb(listing.backdropPath))
    Box(
        modifier
            .fullBleed()
            .height(SagaHeadHeight),
    ) {
        if (neutral) {
            Image(painterResource(R.drawable.ua_feed_hero), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            AsyncImage(
                model = TmdbImages.backdrop(listing.backdropPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize(),
            )
        }
        // Затемнення: знизу — у StageBase; ліворуч — лише еліпс під колонкою, кадр праворуч чистий.
        Box(
            Modifier.fillMaxSize().drawWithCache {
                val fade = Brush.verticalGradient(
                    0.45f to LikhtarColors.StageBase.copy(alpha = 0f),
                    0.78f to LikhtarColors.StageBase.copy(alpha = 0.6f),
                    1f to LikhtarColors.StageBase,
                )
                val c = Offset(size.width * 0.18f, size.height * 0.78f)
                val rx = size.width * 0.55f
                val pool = Brush.radialGradient(
                    0f to LikhtarColors.StageBase.copy(alpha = 0.82f),
                    0.5f to LikhtarColors.StageBase.copy(alpha = 0.5f),
                    1f to Color.Transparent,
                    center = c,
                    radius = rx,
                )
                val k = 0.75f
                onDrawBehind {
                    drawRect(fade)
                    scale(1f, k, pivot = c) {
                        drawRect(pool, topLeft = Offset(c.x - rx, c.y - rx), size = Size(rx * 2f, rx * 2f))
                    }
                }
            },
        )
        // Світло кадру — поверх затухання, через нижній край у ряди: без шва між шапкою й тлом сторінки.
        Box(Modifier.matchParentSize().ambientSpots(lights, top = { it.height * 0.8f }, height = { it.height * 0.7f }, strength = { 0.5f }))
        Column(
            modifier = Modifier.align(Alignment.BottomStart).padding(start = LikhtarDimens.ScreenPadding, bottom = 18.dp).width(480.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(kind.label),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, letterSpacing = 1.8.sp),
                color = LikhtarColors.Glow,
            )
            when {
                logo != null -> AsyncImage(
                    model = TmdbImages.logo(logo),
                    contentDescription = listing.title,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.CenterStart,
                    modifier = Modifier.height(92.dp).fillMaxWidth(0.9f),
                )
                brand != null -> Text(
                    text = brand.wordmark,
                    style = TextStyle(fontFamily = LikhtarType.DisplayFamily, fontWeight = FontWeight.Bold, fontSize = (brand.fontSize * 3).sp),
                    color = brand.color,
                )
                else -> Text(
                    text = listing.title.uppercase(),
                    style = TextStyle(fontFamily = LikhtarType.Poster, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = 1.sp),
                    color = LikhtarColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            val meta = sagaMeta(parts)
            if (meta.isNotBlank()) {
                Text(meta, style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 14.sp), color = LikhtarColors.TextPrimary.copy(alpha = 0.86f), maxLines = 1)
            } else if (listing.subtitle.isNotBlank()) {
                Text(listing.subtitle, style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 14.sp), color = LikhtarColors.TextPrimary.copy(alpha = 0.86f), maxLines = 1)
            }
            if (tracked.isNotEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Тонкий золотий марафон; доріжка видна й при нулі.
                    Box(Modifier.width(160.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(LikhtarColors.Paper.copy(alpha = 0.18f))) {
                        Box(Modifier.fillMaxWidth(seen.toFloat() / tracked.size).fillMaxSize().background(LikhtarColors.Glow))
                    }
                    Text(
                        text = stringResource(R.string.cinema_franchise_seen, seen, tracked.size),
                        style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp),
                        color = LikhtarColors.TextPrimary.copy(alpha = 0.8f),
                    )
                }
            }
            next?.let { item ->
                ProtoButton(
                    label = stringResource(R.string.cinema_franchise_next, sagaShortTitle(item.title)),
                    onClick = { onOpen(item) },
                    primary = true,
                    height = 40.dp,
                    padding = 20.dp,
                    fontSize = 15.sp,
                    bold = true,
                    modifier = Modifier.padding(top = 4.dp).focusRequester(actionFocus),
                )
            }
        }
    }
}

/** Назва для кнопки «Далі: …» — до трьох слів, далі «…». */
internal fun sagaShortTitle(title: String): String {
    val words = title.split(' ').filter { it.isNotBlank() }
    return if (words.size <= 3) title else words.take(3).joinToString(" ") + "…"
}

/** ~58 % екрана (540 dp): кадр — головне, ряд під ним уже визирає. */
private val SagaHeadHeight = 312.dp
