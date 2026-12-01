package com.likhtar.home.feature.cinema

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.likhtar.home.core.designsystem.LikhtarMotion

/**
 * Дві сцени сторінки тайтла — один простір: знак назви й вкладки переїжджають між сценами спільними
 * елементами (знак зменшується й іде від лівої колонки до центру, вкладки піднімаються), решта гасне
 * й з'являється. Таймінг — [LikhtarMotion.SceneMs], без окремої системи анімацій.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
internal class TitleSceneScope(val shared: SharedTransitionScope, val visibility: AnimatedVisibilityScope)

internal val LocalTitleScene = compositionLocalOf<TitleSceneScope?> { null }

/** Спільний елемент двох сцен за [key]; поза переходом сцен (Реаліті, без обгортки) — нічого. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun Modifier.titleSceneShared(key: String): Modifier {
    val scene = LocalTitleScene.current ?: return this
    return with(scene.shared) {
        this@titleSceneShared.sharedBounds(
            sharedContentState = rememberSharedContentState(key),
            animatedVisibilityScope = scene.visibility,
            enter = fadeIn(LikhtarMotion.scene()),
            exit = fadeOut(LikhtarMotion.scene()),
            boundsTransform = { _, _ -> LikhtarMotion.scene() },
            // Знак тримає пропорції: масштабується вписуванням, а не тягнеться під чужий прямокутник.
            resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(ContentScale.Fit),
        )
    }
}
