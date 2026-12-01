package com.likhtar.home.feature.cinema

import androidx.navigation.toRoute
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.CatalogListing
import com.likhtar.home.core.catalog.CatalogListingKind
import com.likhtar.home.core.catalog.CatalogRepository
import com.likhtar.home.core.catalog.UaAudioRepository
import com.likhtar.home.core.catalog.withQuality
import com.likhtar.home.core.catalog.WatchProgressRepository
import com.likhtar.home.core.data.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class CatalogListUiState(
    val loading: Boolean = true,
    val listing: CatalogListing = CatalogListing(),
    /** Те, на чому фокус: керує фоном сторінки, як і в Кінозалі. */
    val focused: CatalogItem? = null,
    /** [CatalogItem.id] того, що профіль уже додивився. */
    val watched: Set<String> = emptySet(),
    /** Прибирати переглянуте зі сторінки, а не лише позначати. */
    val hideWatched: Boolean = false,
    /** Позиції, у яких ми бачили українську доріжку, — для мітки на картці. */
    val uaAudio: Set<Int> = emptySet(),
    /** Сторінка студії: чи підписані на неї. */
    val subscribed: Boolean = false,
)

/**
 * Сторінка добірки: сервіс, хронологія або франшиза.
 *
 * Один екран на три джерела навмисно — див. `CatalogRepository.listing`. Аргументи маршруту
 * лише тип і ключ, тому сюди можна прийти і з Кінозалу, і зі сторінки фільму.
 */
@HiltViewModel
class CatalogListViewModel @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    private val catalog: CatalogRepository,
    private val uaAudio: UaAudioRepository,
    private val watchProgress: WatchProgressRepository,
    private val settings: SettingsRepository,
    private val apps: com.likhtar.home.core.data.AppsRepository,
    marks: com.likhtar.home.core.catalog.TitleMarksRepository,
    private val subscriptions: com.likhtar.home.core.catalog.StudioSubscriptions,
    private val watchlist: com.likhtar.home.core.catalog.WatchlistRepository,
    trivia: com.likhtar.home.core.catalog.TriviaRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<CatalogListRoute>()
    private val kind = CatalogListingKind.fromRoute(route.kind)
    private val key = route.key

    /** Ключ сітки одного ряду цієї сторінки — для «Відкрити всі» (CatalogRepository.rowListing). */
    fun rowKey(row: com.likhtar.home.core.catalog.CatalogRow): String = "row|${route.kind}|$key|${row.id}"

    /** Позначка з ряду — добірка перезбирається тихо, позначене зникає. */
    val rowMarks = RowMarks(marks, viewModelScope) { _, ok ->
        if (ok) {
            state.update { it.copy(watched = watchProgress.finishedKeys()) }
            kind?.let { load(it) }
        }
    }

    /** Кіногра між рядами — лише на сторінках стрімінгів і студій. */
    val kinogra: TriviaGame? = TriviaGame(trivia, viewModelScope, withRound = false)
        .takeIf { kind == CatalogListingKind.STUDIO || kind == CatalogListingKind.COMPANY }

    /** Після якого ряду (3–6) — стало на весь візит сторінки. */
    val kinograAfter = kotlin.random.Random.nextInt(3, 7)

    private val state = MutableStateFlow(CatalogListUiState())
    val uiState: StateFlow<CatalogListUiState> = state.asStateFlow()

    init {
        kinogra?.load()
        viewModelScope.launch {
            state.update {
                it.copy(
                    watched = watchProgress.finishedKeys(),
                    hideWatched = settings.settings.first().hideWatched,
                )
            }
        }
        if (kind == CatalogListingKind.COMPANY) viewModelScope.launch {
            subscriptions.items.collect { list -> state.update { it.copy(subscribed = list.any { s -> s.key == key }) } }
        }
        if (kind == null || key.isBlank()) {
            state.update {
                it.copy(loading = false, listing = CatalogListing(message = context.getString(R.string.cinema_unknown_collection)))
            }
        } else {
            viewModelScope.launch { load(kind) }
        }
    }

    private suspend fun load(kind: CatalogListingKind) {
        val loaded = applyUaRule(catalog.listing(kind, key))
        loadShowcase(loaded)
        // Тайтли вітрини в першому ряду не повторюємо: інакше та сама картка стоїть і вгорі, і першою під нею.
        val shownIds = showcaseItems.value.map { it.id }.toSet()
        val listing = if (shownIds.isEmpty()) loaded else loaded.copy(
            rows = loaded.rows.mapIndexed { i, row -> if (i == 0) row.copy(items = row.items.filterNot { it.id in shownIds }) else row },
        )
        // Саме `update`, а не присвоєння нового стану.
        //
        // `state.value = CatalogListUiState(...)` будує стан із нуля й затирає
        // все, що вже встигло приїхати паралельно: мітки озвучки, які щойно
        // поклав `applyUaRule`, і `watched`/`hideWatched` із сусідньої корутини.
        // Видно це було на сторінці «Суто українське»: у ряду картки з міткою, а
        // на «Відкрити всі» — ті самі картки без жодної.
        state.update {
            it.copy(
                loading = false,
                listing = listing,
                // Після позначки фокус лишається, де був, а не стрибає на першу картку.
                focused = it.focused ?: listing.rows.firstOrNull()?.items?.firstOrNull(),
            )
        }
    }

    /** Сторінка стрімінгу (Netflix, Disney+…) — шапка-вітрина з «Дивитись у …»; інакше `null`. */
    val service: com.likhtar.home.core.model.StreamingService? by lazy {
        com.likhtar.home.core.model.StreamingService.entries.firstOrNull { it.key != null && it.key == key }
            ?.takeIf { kind == CatalogListingKind.STUDIO }
    }

    /** Франшиза чи хронологія: у шапці прогрес і «Далі». */
    val progressHead: Boolean get() = kind == CatalogListingKind.FRANCHISE || kind == CatalogListingKind.CHRONOLOGY

    /** Подача сторінки з кадром — Likhtar Saga: тип із того, звідки сторінка. */
    internal val sagaKind: SagaKind get() = when (kind) {
        CatalogListingKind.FRANCHISE -> SagaKind.FRANCHISE
        CatalogListingKind.CHRONOLOGY -> SagaKind.UNIVERSE
        else -> SagaKind.COLLECTION
    }

    /** Тайтли вітрини (до п'яти з першого ряду) з описом; у самому ряду їх уже не повторюємо. */
    private val showcaseItems = MutableStateFlow<List<CatalogItem>>(emptyList())
    val showcase: StateFlow<List<CatalogItem>> = showcaseItems.asStateFlow()

    private fun loadShowcase(listing: CatalogListing) {
        if (service == null || showcaseItems.value.isNotEmpty()) return
        val pool = listing.rows.firstOrNull()?.items.orEmpty().filter { it.backdropPath != null }.take(5)
        if (pool.isEmpty()) return
        showcaseItems.value = pool
        viewModelScope.launch {
            val described = runCatching { catalog.withOverview(pool) }.getOrDefault(pool)
            showcaseItems.value = described
            // Кадр без вбудованого лого, коли TMDB такий має: інакше назва стоїть двічі — у кадрі й знаком.
            showcaseItems.value = runCatching { catalog.withTextlessBackdrops(described) }.getOrDefault(described)
        }
    }

    /** Що в «Моєму списку» — для круглої кнопки вітрини. */
    val inList: kotlinx.coroutines.flow.StateFlow<Set<String>> = watchlist.items
        .map { items -> items.map { it.id }.toSet() }
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), emptySet())

    fun toggleList(item: CatalogItem) {
        viewModelScope.launch { watchlist.toggle(item) }
    }

    /** Кругла «Відкрити Netflix»: сам застосунок сервісу, перший встановлений із його пакетів. */
    fun openService() {
        service?.packages?.firstOrNull { apps.launchPackage(it) }
    }

    fun toggleSubscription() {
        val studio = state.value.listing.studio ?: return
        viewModelScope.launch { subscriptions.toggle(studio) }
    }

    fun onItemFocused(item: CatalogItem) {
        state.update { it.copy(focused = item) }
    }

    /**
     * Те саме правило, що в головному Кінозалі: у списку лишається те, що можна
     * ввімкнути. «Відкрити всі» не має бути місцем, де назад повертається все відсіяне,
     * — інакше правило є лише на першому екрані, а один крок убік його скасовує.
     *
     * Хронології та франшизи навмисно не чіпаємо: їхній ручний порядок — сам зміст
     * списку, і випадати з нього частини не можна.
     */
    private suspend fun applyUaRule(listing: CatalogListing): CatalogListing {
        // Ряд франшиз — картки сторінок, а не тайтли: озвучки в них питати нема про що.
        // Нумеровані ряди питаємо теж — без цього хронологія стояла приглушеною вся,
        // хоча переставляти в ній нічого не можна.
        val ids = listing.rows.filterNot { it.isPageRow }
            .flatMap { row -> row.items.map { it.tmdbId } }.distinct()
        if (ids.isEmpty()) return listing
        val audio = runCatching { uaAudio.of(ids) }.getOrDefault(emptyMap())
        val confirmed = audio.filterValues { it.ua }.keys
        state.update { it.copy(uaAudio = confirmed) }
        val fill = settings.settings.first().showWithoutUaAudio
        return listing.copy(
            rows = listing.rows.map { row ->
                if (row.isPageRow) row else row.copy(items = row.items.map { it.withQuality(audio[it.tmdbId]) })
            }.map { row ->
                if (row.numbered || row.keepOrder || row.isPageRow || row.spotlight != null) row else row.copy(
                    items = uaAudioRow(
                        items = row.items,
                        confirmedUaIds = confirmed,
                        freshness = { item ->
                            item.availabilityDate.takeIf { it.length >= 10 }
                                ?: item.releaseDate.takeIf { it.length >= 10 }
                                ?: item.year.takeIf { it.isNotBlank() }?.plus("-00-00") ?: ""
                        },
                        fillWithUnconfirmed = fill,
                    ),
                )
            },
        )
    }

    companion object {
        fun route(kind: CatalogListingKind, key: String): CatalogListRoute = CatalogListRoute(kind.name, key)
    }

    /** Картка ряду «Трейлери» — ролик у YouTube; `false` — не трейлер. */
    fun openTrailer(item: CatalogItem): Boolean = apps.openTrailer(item)

}

private val com.likhtar.home.core.catalog.CatalogRow.isPageRow: Boolean
    get() = items.isNotEmpty() && items.all { it.opens.isNotBlank() }
