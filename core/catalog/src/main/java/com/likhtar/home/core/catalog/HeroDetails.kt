package com.likhtar.home.core.catalog

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Тайтл з усім, що показує герой Кінозалу: опис, оцінка, рік, кадр, знак назви. Серії з трекера й події календаря
 * приходять без них. Кеш — на життя процесу (Ліхтарик і календар просять ті самі тайтли).
 */
@Singleton
class HeroDetails @Inject constructor(
    private val tmdb: TmdbClient,
    private val catalog: CatalogRepository,
) {
    private val cache = java.util.concurrent.ConcurrentHashMap<String, CatalogItem>()

    suspend fun full(item: CatalogItem): CatalogItem {
        cache[item.id]?.let { return it }
        if (item.overview.isNotBlank() && item.rating > 0 && item.logoPath != null) return item
        val details = runCatching { tmdb.details(item) }.getOrNull()
        val full = item.copy(
            overview = item.overview.ifBlank { details?.item?.overview.orEmpty() },
            rating = item.rating.takeIf { it > 0 } ?: details?.item?.rating ?: 0.0,
            year = item.year.ifBlank { details?.item?.year.orEmpty() },
            backdropPath = item.backdropPath ?: details?.item?.backdropPath,
            logoPath = item.logoPath ?: details?.logoPath ?: details?.item?.logoPath
                ?: runCatching { catalog.attachLogos(listOf(item)).firstOrNull()?.logoPath }.getOrNull(),
        )
        cache[item.id] = full
        return full
    }
}
