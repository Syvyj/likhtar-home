package com.likhtar.home.feature.cinema

import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.CatalogListing
import com.likhtar.home.core.catalog.CatalogRow
import com.likhtar.home.core.catalog.RowLayout
import com.likhtar.home.core.catalog.TitleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SagaPlanTest {
    private fun item(id: Int, kind: TitleKind = TitleKind.MOVIE) = CatalogItem(tmdbId = id, kind = kind, title = "t$id", year = "20$id")
    private fun row(id: String, vararg items: CatalogItem, numbered: Boolean = false, layout: RowLayout = RowLayout.DEFAULT) =
        CatalogRow(id = id, title = id, source = "", path = "", params = emptyMap(), items = items.toList(), numbered = numbered, layout = layout)
    private fun plan(kind: SagaKind, vararg rows: CatalogRow) =
        sagaPlan(CatalogListing(title = "x", rows = rows.toList(), backdropPath = "/b"), kind, { it.name }, "more")

    @Test
    fun franchiseIsOnePlainRowWithoutTabs() {
        val p = plan(SagaKind.FRANCHISE, row("parts", item(1), item(2), item(3), numbered = true))
        assertEquals(listOf(SagaTab.OVERVIEW), p.tabs)
        assertFalse(p.rows(SagaTab.OVERVIEW).single().numbered)
    }

    @Test
    fun universeGetsOnlyTabsWithContent() {
        val p = plan(
            SagaKind.UNIVERSE,
            row("timeline", item(1), item(2), numbered = true),
            row("tv", item(10, TitleKind.TV), item(11, TitleKind.TV)),
        )
        assertEquals(listOf(SagaTab.OVERVIEW, SagaTab.MOVIES, SagaTab.SERIES, SagaTab.CHRONOLOGY), p.tabs)
        assertEquals(listOf("tv"), p.rows(SagaTab.OVERVIEW).map { it.id })
        assertEquals(2, p.rows(SagaTab.SERIES).single().items.size)
        assertEquals(listOf("timeline"), p.rows(SagaTab.CHRONOLOGY).map { it.id })
    }

    @Test
    fun moviesOnlyUniverseHasNoMovieOrSeriesTabs() {
        val p = plan(SagaKind.UNIVERSE, row("timeline", item(1), item(2), numbered = true), row("heroes", item(3), item(4)))
        assertEquals(listOf(SagaTab.OVERVIEW, SagaTab.CHRONOLOGY), p.tabs)
    }

    @Test
    fun singleTitleRowsMergeIntoOne() {
        val rows = mergeSingles(listOf(row("a", item(1), item(2)), row("b", item(3)), row("c", item(4)), row("s", item(5), layout = RowLayout.SPOTLIGHT)), "more")
        assertEquals(listOf("a", "saga-more", "s"), rows.map { it.id })
        assertEquals(2, rows[1].items.size)
        // Один поодинокий ряд лишається як є.
        assertEquals(listOf("a", "b"), mergeSingles(listOf(row("a", item(1), item(2)), row("b", item(3))), "more").map { it.id })
    }
}
