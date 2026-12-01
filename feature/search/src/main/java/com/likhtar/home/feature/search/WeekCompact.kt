package com.likhtar.home.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.likhtar.home.core.catalog.CalendarEvent
import com.likhtar.home.core.catalog.EventKind
import com.likhtar.home.core.catalog.TmdbImages
import com.likhtar.home.core.catalog.weekDays
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.ProtoButton
import com.likhtar.home.core.designsystem.ProtoCardCorner
import com.likhtar.home.core.designsystem.SectionTitle
import com.likhtar.home.core.designsystem.amberFocusFrame
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * «Цього тижня» — компактний блок сталої висоти: ліворуч назва й сім днів, праворуч за роздільником — релізи
 * вибраного дня, на краю «Календар ›». Вибраний день іде за фокусом (D-pad по днях оновлює праву частину) і
 * лишається позначеним тонкою бурштиновою рамкою, коли фокус пішов на релізи; фокус — рамка Кінозалу.
 * Висота не залежить від дня: сусідні секції не рухаються.
 */
@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
internal fun WeekCompact(
    today: String,
    events: List<CalendarEvent>,
    onOpen: (CalendarEvent) -> Unit,
    onCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val days = weekDays(today)
    val byDate = events.groupBy { it.date }
    // Сьогодні без релізів — найближчий день із подіями (спершу вперед, потім назад).
    // Поки людина не обрала день сама, вибір іде за даними: події приходять після першої композиції.
    val initial = remember(today, events) { com.likhtar.home.core.catalog.nearestEventDay(today, days, byDate.keys) }
    var chosen by rememberSaveable(today) { mutableStateOf<String?>(null) }
    val selected = chosen ?: initial
    val dayFocus = remember(days) { days.associateWith { FocusRequester() } }
    // OK на дні — у його релізи: стрілкою вправо туди не дійти, не перемкнувши день.
    val eventsFocus = remember { FocusRequester() }
    val list = byDate[selected].orEmpty()
    // Вхід у блок згори чи знизу — на вибраний день (сьогодні або найближчий із релізами), а не на найближчу до
    // фокуса кнопку «Календар ›».
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BlockHeight)
            .focusProperties { enter = { dayFocus[selected] ?: FocusRequester.Default } }
            .focusGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Column {
                SectionTitle(stringResource(com.likhtar.home.feature.cinema.R.string.tracker_week))
                Text(
                    stringResource(R.string.search_week_sub),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp),
                    color = LikhtarColors.TextDim,
                    maxLines = 1,
                )
            }
            // Вхід у дні (↑/↓ з сусідніх секцій, ← з релізів) — на вибраний день, а не на найближчий до фокуса.
            Row(
                horizontalArrangement = Arrangement.spacedBy(DayGap),
                modifier = Modifier
                    .focusProperties { enter = { dayFocus[selected] ?: FocusRequester.Default } }
                    .focusGroup(),
            ) {
                days.forEach { day ->
                    DayCard(
                        day = day,
                        isToday = day == today,
                        isSelected = day == selected,
                        count = byDate[day]?.size ?: 0,
                        focus = dayFocus.getValue(day),
                        onFocused = { chosen = day },
                        onClick = { if (byDate[day].orEmpty().isNotEmpty()) runCatching { eventsFocus.requestFocus() } },
                    )
                }
            }
        }
        // Тонкий вертикальний роздільник між днями й релізами.
        Box(Modifier.padding(horizontal = 20.dp).width(1.dp).height(DividerHeight).background(LikhtarColors.Faint))
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    dayTitle(selected),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
                    color = LikhtarColors.TextPrimary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                ProtoButton(
                    label = stringResource(R.string.search_week_calendar),
                    onClick = onCalendar,
                    icon = null,
                    height = 32.dp,
                    padding = 14.dp,
                    fontSize = 12.5.sp,
                    background = LikhtarColors.GlassOnArt,
                )
            }
            Box(Modifier.fillMaxWidth().height(EventsHeight), contentAlignment = Alignment.CenterStart) {
                if (list.isEmpty()) {
                    Text(
                        stringResource(R.string.search_week_empty),
                        style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp),
                        color = LikhtarColors.TextDim,
                    )
                } else {
                    // Більше подій, ніж влазить, — гортаються вбік; висота блоку та сама.
                    // Стрічка обрізає по своїх межах — рамка й світло картки у фокусі (1.04) різались по краях.
                    // Запас [RowBleed] з усіх боків, а розкладка зсунута назад: картки стоять там само.
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(RowBleed),
                        modifier = Modifier.layout { measurable, constraints ->
                            val bleed = RowBleed.roundToPx()
                            val placeable = measurable.measure(
                                constraints.copy(maxWidth = constraints.maxWidth + 2 * bleed, maxHeight = constraints.maxHeight + 2 * bleed),
                            )
                            layout(placeable.width - 2 * bleed, placeable.height - 2 * bleed) { placeable.place(-bleed, -bleed) }
                        },
                    ) {
                        itemsIndexed(list, key = { _, e -> "${e.item.id}-${e.season}-${e.episode}-${e.kind}" }) { i, event ->
                            EventCard(
                                event,
                                released = event.date <= today,
                                onClick = { onOpen(event) },
                                // ← з першого релізу — назад на вибраний день, а не на найближчий.
                                modifier = if (i == 0) Modifier.focusRequester(eventsFocus).focusProperties { left = dayFocus[selected] ?: FocusRequester.Default } else Modifier,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCard(day: String, isToday: Boolean, isSelected: Boolean, count: Int, focus: FocusRequester, onFocused: () -> Unit, onClick: () -> Unit) {
    val shape = RoundedCornerShape(ProtoCardCorner)
    FocusableSurface(
        onClick = onClick,
        modifier = Modifier
            .size(DayWidth, DayHeight)
            // Вибраний день — тонка бурштинова рамка й ледь помітне світло всередині; фокус — рамка Кінозалу поверх.
            .then(
                if (isSelected) Modifier
                    .drawBehind {
                        drawRect(Brush.radialGradient(listOf(LikhtarColors.Accent.copy(alpha = 0.16f), Color.Transparent), center = Offset(size.width / 2, size.height), radius = size.width))
                    }
                    .border(1.dp, LikhtarColors.Accent.copy(alpha = 0.7f), shape)
                else Modifier,
            )
            .amberFocusFrame(ProtoCardCorner, 1.06f)
            .focusRequester(focus)
            .onFocusChanged { if (it.isFocused) onFocused() },
        shape = shape,
        background = Color.White.copy(alpha = 0.05f),
        focusedBackground = Color.White.copy(alpha = 0.08f),
        borderColor = Color.Transparent,
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusLighten = 0f,
        focusedScale = 1.06f,
    ) { _ ->
        Column(
            Modifier.fillMaxWidth().padding(vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                format(day, "EE").uppercase().replace(".", ""),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp, letterSpacing = 0.6.sp),
                color = if (isToday) LikhtarColors.Accent else LikhtarColors.TextDim,
            )
            Text(
                format(day, "d"),
                style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 22.sp),
                color = if (isToday) LikhtarColors.Accent else LikhtarColors.TextPrimary,
            )
            Text(
                format(day, "LLL").lowercase().replace(".", ""),
                style = TextStyle(fontFamily = LikhtarType.Body, fontSize = 10.sp),
                color = LikhtarColors.TextDim,
            )
            Spacer(Modifier.height(5.dp))
            // Крапки релізів (до трьох); сьогодні — коротка бурштинова риска під ними, щоб день читався й без подій.
            Row(Modifier.height(4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(minOf(count, 3)) { Box(Modifier.size(4.dp).clip(CircleShape).background(LikhtarColors.Accent)) }
            }
            Box(
                Modifier.padding(top = 4.dp).size(14.dp, 2.dp).clip(RoundedCornerShape(1.dp))
                    .background(if (isToday) LikhtarColors.Accent else Color.Transparent),
            )
        }
    }
}

@Composable
private fun EventCard(event: CalendarEvent, released: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FocusableSurface(
        onClick = onClick,
        modifier = modifier.width(EventWidth).height(EventsHeight).amberFocusFrame(ProtoCardCorner, 1.04f),
        shape = RoundedCornerShape(ProtoCardCorner),
        background = Color.White.copy(alpha = 0.05f),
        focusedBackground = Color.White.copy(alpha = 0.08f),
        borderColor = Color.Transparent,
        focusRingColor = Color.Transparent,
        focusShadow = false,
        focusLighten = 0f,
        focusedScale = 1.04f,
    ) { _ ->
        Row(Modifier.padding(7.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            // Мініпостер 2:3 у природних кольорах.
            AsyncImage(
                model = TmdbImages.poster(event.item.posterPath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(PosterW, PosterH).clip(RoundedCornerShape(6.dp)).background(LikhtarColors.CardBlack),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    event.item.title,
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                    color = LikhtarColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (event.kind == EventKind.EPISODE) Text(
                    stringResource(com.likhtar.home.feature.cinema.R.string.tracker_episode, event.season, event.episode),
                    style = TextStyle(fontFamily = LikhtarType.Mono, fontSize = 11.sp),
                    color = LikhtarColors.TextDim,
                    maxLines = 1,
                )
                // Бурштин — вийшло (нова серія, прем'єра); приглушено — ще чекаємо.
                Text(
                    statusLabel(event, released),
                    style = TextStyle(fontFamily = LikhtarType.Body, fontWeight = FontWeight.SemiBold, fontSize = 11.sp),
                    color = if (released) LikhtarColors.Accent else LikhtarColors.TextDim,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun statusLabel(event: CalendarEvent, released: Boolean): String = stringResource(
    when {
        !released -> R.string.search_week_soon
        event.kind == EventKind.EPISODE -> R.string.search_week_new
        event.kind == EventKind.CINEMA -> R.string.search_week_cinema
        else -> R.string.search_week_premiere
    },
)

private fun format(iso: String, pattern: String): String = runCatching {
    SimpleDateFormat(pattern, Locale.getDefault()).format(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)!!)
}.getOrDefault(iso)

/** «Вівторок, 2 грудня» мовою інтерфейсу. */
private fun dayTitle(iso: String): String = format(iso, "EEEE, d MMMM").replaceFirstChar { it.uppercase() }

private val BlockHeight = 150.dp
private val DayWidth = 52.dp
private val DayHeight = 86.dp
private val DayGap = 8.dp
private val DividerHeight = 116.dp
private val EventsHeight = 82.dp
private val RowBleed = 14.dp
// Дві картки вміщаються цілком; третя й далі — гортанням.
private val EventWidth = 194.dp
private val PosterW = 44.dp
private val PosterH = 66.dp
