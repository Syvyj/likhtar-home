package com.likhtar.home.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import com.likhtar.home.core.model.LikhtarSection

/**
 * Сховане верхнє меню: лежить поверх вмісту прозорим і з'являється, лише коли в ньому фокус — ↑ з верху
 * сторінки чи Back із вмісту. Однаково в Ліхтарику, Кінозалі, ТВ Ефірі й Іграх.
 *
 * [reserve] — місце під меню лишається за ним (Кінозал, Ігри: верх кадру порожній, вміст не рухається);
 * інакше вміст починається від самого верху, а коли меню видно, з'їжджає під нього на [shift]
 * і верх розчиняється в [fade] (Ліхтарик, ТВ Ефір).
 */
data class HiddenMenu(
    val reserve: Boolean = false,
    val shift: Dp = 0.dp,
    val fade: Color? = null,
)

/**
 * Каркас екрана з верхнім меню. Використовують усі розділи, крім Головної
 * (у неї власна ambient-композиція без меню).
 */
@Composable
fun LikhtarScreenScaffold(
    section: LikhtarSection,
    onSelectSection: (LikhtarSection) -> Unit,
    menuFocusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    contentFocusRequester: FocusRequester? = null,
    /**
     * Екран вантажиться і фокусу взяти нічим: фокус — на поточному розділі в меню.
     * Інакше система віддавала його першому пункту, «Головна», і OK під час завантаження
     * кидав на Головну (ТВ Ефір, Реаліті, Кінозал).
     */
    loading: Boolean = false,
    /**
     * Показувати верхню шапку. Коли користувач спустився в ряди (`inRails`), шапка плавно
     * ховається (як tab bar у tvOS), а ↑ / Back повертають її на екран.
     */
    showTopBar: Boolean = true,
    /**
     * Модифікатор САМОГО вмісту, без меню. Сюди — `onFocusChanged` для «фокус у
     * вмісті»: повішений на [modifier], він бачив і меню, і BACK з меню знову просив
     * фокус у меню — з розділу не можна було вийти на Головну.
     */
    contentModifier: Modifier = Modifier,
    /** Меню сховане до фокуса ([HiddenMenu]); [showTopBar] тоді — чи воно взагалі доступне. */
    hiddenMenu: HiddenMenu? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val reduceMotion = LocalReduceMotion.current
    // Лише перше завантаження: «оновити» після повернення з тайтла теж вмикає loading, і
    // фокус вистрибував у меню, гублячи повернення на картку.
    var firstLoad by remember { mutableStateOf(true) }
    LaunchedEffect(loading, showTopBar) {
        if (loading && firstLoad && showTopBar) menuFocusRequester.requestWithRetry()
        if (!loading) firstLoad = false
    }
    // Власного фону немає навмисно: під усіма розділами лежать спільні шпалери
    // (`WallpaperBackground` у навігації), і суцільна заливка тут їх би сховала.
    // Back як у tvOS: з вмісту — спершу на вкладку розділу в меню, а вже з меню — далі (на Головну).
    // Екрани зі своїми рівнями (ряди Кінозалу → герой) оголошують BackHandler у вмісті — він
    // пізніший і має перевагу.
    var contentHasFocus by remember { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = contentHasFocus && showTopBar) {
        runCatching { menuFocusRequester.requestFocus() }
    }
    if (hiddenMenu != null) {
        HiddenMenuLayout(hiddenMenu, section, onSelectSection, menuFocusRequester, modifier, contentFocusRequester, showTopBar, contentModifier.onFocusChanged { contentHasFocus = it.hasFocus }, reduceMotion, content)
        return
    }
    Column(modifier = modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = showTopBar,
            enter = if (reduceMotion) EnterTransition.None
            else fadeIn(tween(220, easing = FastOutSlowInEasing)) + expandVertically(tween(260, easing = FastOutSlowInEasing)),
            exit = if (reduceMotion) ExitTransition.None
            else fadeOut(tween(160, easing = FastOutSlowInEasing)) + shrinkVertically(tween(220, easing = FastOutSlowInEasing)),
        ) {
            LikhtarTopMenu(
                current = section,
                onSelect = onSelectSection,
                menuFocusRequester = menuFocusRequester,
                contentFocusRequester = contentFocusRequester,
            )
        }
        Column(
            modifier = contentModifier.onFocusChanged { contentHasFocus = it.hasFocus }.fillMaxWidth().weight(1f),
            content = content,
        )
    }
}

@Composable
private fun HiddenMenuLayout(
    hidden: HiddenMenu,
    section: LikhtarSection,
    onSelectSection: (LikhtarSection) -> Unit,
    menuFocusRequester: FocusRequester,
    modifier: Modifier,
    contentFocusRequester: FocusRequester?,
    available: Boolean,
    contentModifier: Modifier,
    reduceMotion: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    var menuHasFocus by remember { mutableStateOf(false) }
    val shown by animateFloatAsState(
        if (menuHasFocus && available) 1f else 0f,
        if (reduceMotion) tween(0) else tween(260, easing = FastOutSlowInEasing),
        label = "hiddenMenu",
    )
    val reserved by animateDpAsState(
        if (hidden.reserve && available) LikhtarDimens.TopMenuHeight else 0.dp,
        if (reduceMotion) tween(0) else tween(320, easing = FastOutSlowInEasing),
        label = "hiddenMenuSpace",
    )
    Box(modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = shown * hidden.shift.toPx() },
        ) {
            Spacer(Modifier.height(reserved))
            Column(modifier = contentModifier.fillMaxWidth().weight(1f), content = content)
        }
        // Вміст з'їхав під меню — верх розчиняється в тлі, без різкої межі під меню.
        hidden.fade?.let { fade ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(LikhtarDimens.TopMenuHeight)
                    .graphicsLayer { alpha = shown }
                    .background(Brush.verticalGradient(0f to fade, 1f to fade.copy(alpha = 0f))),
            )
        }
        // Прозоре, але в композиції: ↑ з верху сторінки стає в нього без обхідних запитів фокуса.
        if (available) {
            Box(
                Modifier
                    .graphicsLayer {
                        alpha = shown
                        translationY = -(1f - shown) * 24.dp.toPx()
                    }
                    .onFocusChanged { menuHasFocus = it.hasFocus },
            ) {
                LikhtarTopMenu(
                    current = section,
                    onSelect = onSelectSection,
                    menuFocusRequester = menuFocusRequester,
                    contentFocusRequester = contentFocusRequester,
                )
            }
        }
    }
}
