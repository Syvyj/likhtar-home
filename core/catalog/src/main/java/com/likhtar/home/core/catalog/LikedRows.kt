package com.likhtar.home.core.catalog

/** Скільки вподобаного пам'ятаємо на приставці — для рядів вистачає найсвіжішого. */
const val LIKED_MAX = 20

/** Менше схожого — ряду немає: два-три постери виглядають як помилка, а не добірка. */
private const val LIKED_ROW_MIN = 4
private const val LIKED_ROW_MAX = 20

/**
 * Список вподобаного (like у «Позначити»): найсвіжіше — першим, без повторів (фільм і серіал з
 * одним id — різні), не довший за [LIKED_MAX]. Сервер списку позначок не віддає (лише одну за
 * тайтлом), тож список — на приставці, як «Кинуті» ([TitleMarksRepository.droppedShows]).
 */
fun updateLiked(list: List<CatalogItem>, item: CatalogItem, liked: Boolean): List<CatalogItem> {
    val rest = list.filterNot { it.tmdbId == item.tmdbId && it.kind == item.kind }
    return (if (liked) listOf(item) + rest else rest).take(LIKED_MAX)
}

/**
 * Один ряд «Схоже на те, що вам сподобалось» за всім вподобаним: [recsBySeed] — рекомендації TMDB
 * до кожного like. Вище те, що радять кілька, далі по черзі від кожного; без уже вподобаного й
 * без повторів; замало — порожньо (Nottilo).
 */
fun likedRowItems(recsBySeed: List<List<CatalogItem>>, liked: List<CatalogItem>): List<CatalogItem> {
    val seen = liked.map { it.kind to it.tmdbId }.toSet()
    val votes = LinkedHashMap<Pair<TitleKind, Int>, Pair<CatalogItem, Int>>()
    val depth = recsBySeed.maxOfOrNull { it.size } ?: 0
    for (i in 0 until depth) for (recs in recsBySeed) {
        val item = recs.getOrNull(i) ?: continue
        val key = item.kind to item.tmdbId
        if (key in seen) continue
        votes[key] = (votes[key]?.first ?: item) to ((votes[key]?.second ?: 0) + 1)
    }
    val items = votes.values.sortedByDescending { it.second }.map { it.first }.take(LIKED_ROW_MAX)
    return if (items.size < LIKED_ROW_MIN) emptyList() else items
}
