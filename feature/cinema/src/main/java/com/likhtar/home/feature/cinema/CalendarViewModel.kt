package com.likhtar.home.feature.cinema

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.likhtar.home.core.catalog.CalendarEvent
import com.likhtar.home.core.catalog.CatalogItem
import com.likhtar.home.core.catalog.HeroDetails
import com.likhtar.home.core.catalog.TrackerRepository
import com.likhtar.home.core.catalog.WatchlistRepository
import com.likhtar.home.core.catalog.byDay
import com.likhtar.home.core.catalog.monthDays
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalendarUiState(
    val tab: CalendarViewModel.Tab = CalendarViewModel.Tab.MINE,
    val today: String = "",
    /** Місяць шкали дат, «yyyy-MM». */
    val month: String = "",
    /** Усі дні місяця — і порожні: шкала дат не має дірок. */
    val days: List<String> = emptyList(),
    val events: Map<String, List<CalendarEvent>> = emptyMap(),
    val loading: Boolean = true,
)

/**
 * Календар релізів (Calendar Edition): місяць за місяцем; «Мої» — серії моїх серіалів і фільми із закладок,
 * «Усі прем'єри» — TMDB. Поточний місяць іде з вікна трекера, решта — тим самим розрахунком на свої дати.
 */
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val tracker: TrackerRepository,
    private val details: HeroDetails,
    private val watchlist: WatchlistRepository,
) : ViewModel() {
    enum class Tab { MINE, ALL }

    private val state = MutableStateFlow(CalendarUiState(today = today(), month = today().take(7)))
    val uiState: StateFlow<CalendarUiState> = state.asStateFlow()

    /** Ідентифікатори закладок — для кнопки «У закладки» правої сцени. */
    val bookmarked: StateFlow<Set<String>> = watchlist.items.map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private var job: Job? = null

    init { load() }

    fun select(tab: Tab) {
        if (tab == state.value.tab) return
        state.update { it.copy(tab = tab) }
        load()
    }

    fun month(month: String) {
        if (month == state.value.month) return
        state.update { it.copy(month = month) }
        load()
    }

    fun toToday() = month(state.value.today.take(7))

    /** Опис, оцінка, кадр і знак для правої сцени. */
    suspend fun full(item: CatalogItem): CatalogItem = details.full(item)

    fun toggleBookmark(item: CatalogItem) {
        viewModelScope.launch { watchlist.toggle(item) }
    }

    private fun load() {
        val (tab, month) = state.value.let { it.tab to it.month }
        val days = monthDays(month)
        state.update { it.copy(days = days, events = emptyMap(), loading = true) }
        job?.cancel()
        job = viewModelScope.launch {
            val from = days.first()
            val to = days.last()
            val events = runCatching {
                if (tab == Tab.MINE) tracker.eventsIn(from, to) else tracker.premieres(from, to)
            }.getOrDefault(emptyList())
            state.update { it.copy(events = byDay(events).toMap(), loading = false) }
        }
    }

    private companion object {
        fun today(): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
    }
}
