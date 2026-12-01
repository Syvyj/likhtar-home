package com.likhtar.home.feature.cinema

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.likhtar.home.core.designsystem.BrandColors
import com.likhtar.home.core.designsystem.LikhtarType

/**
 * Channel Identity (Likhtar Channels, docs/internal/likhtar-channels-design.md): знак платформи й її світло —
 * одна конфігурація на сервіс. Знак — локальний ресурс [logo]; поки його немає — охайний текстовий знак
 * фірмовим кольором. Світло — [glow] для Channel Ambient угорі сторінки.
 */
internal class ChannelIdentity(
    val name: String,
    val wordmark: String,
    val markColor: Color,
    val glow: Color,
    @DrawableRes val logo: Int? = null,
    /** Тон монохромного знака на StageBase: чорні оригінали (Apple TV+, HBO) і темно-синій Disney+ — білим. */
    val logoTint: Color? = null,
    /** Висота знака відносно зони: Disney+ з дугою над написом вищий за пропорціями — інакше вийшов би дрібним. */
    val logoScale: Float = 1f,
)

internal fun channelIdentity(title: String): ChannelIdentity {
    val brand = StreamingBrand.fromTitle(title)
    val glow = when (brand) {
        StreamingBrand.NETFLIX -> BrandColors.ChannelNetflix
        StreamingBrand.DISNEY -> BrandColors.ChannelDisney
        StreamingBrand.HBO -> BrandColors.ChannelHbo
        StreamingBrand.APPLE_TV -> BrandColors.ChannelApple
        null -> BrandColors.ChannelGraphite
        // Решта — тон із конфігурації марки; білий знак — нейтральний графіт, а не біла пляма.
        else -> brand.color.takeUnless { it == Color.White } ?: BrandColors.ChannelGraphite
    }
    // Офіційні знаки (Wikimedia Commons, торговельні марки власників; NOTICE.md). Чорний чи сірий текст знаків
    // National Geographic, Nat Geo Wild, Animal Planet і MEGOGO перефарбовано в білий — для темної плитки.
    val logo = when (brand) {
        StreamingBrand.NETFLIX -> R.drawable.channel_netflix
        StreamingBrand.DISNEY -> R.drawable.channel_disney
        StreamingBrand.HBO -> R.drawable.channel_hbo
        StreamingBrand.APPLE_TV -> R.drawable.channel_apple_tv
        StreamingBrand.PRIME -> R.drawable.channel_prime
        StreamingBrand.PARAMOUNT -> R.drawable.channel_paramount
        StreamingBrand.MEGOGO -> R.drawable.channel_megogo
        StreamingBrand.SWEET -> R.drawable.channel_sweet
        StreamingBrand.YOUTUBE -> R.drawable.channel_youtube
        StreamingBrand.PLUS1 -> R.drawable.channel_plus1
        StreamingBrand.STB -> R.drawable.channel_stb
        StreamingBrand.NOVYY -> R.drawable.channel_novyy
        StreamingBrand.DISCOVERY -> R.drawable.channel_discovery
        StreamingBrand.NATGEO -> R.drawable.channel_natgeo
        StreamingBrand.NATGEO_WILD -> R.drawable.channel_natgeo_wild
        StreamingBrand.ANIMAL -> R.drawable.channel_animal_planet
        StreamingBrand.BBC -> R.drawable.channel_bbc
        StreamingBrand.HISTORY -> R.drawable.channel_history
        StreamingBrand.TLC -> R.drawable.channel_tlc
        StreamingBrand.SUSPILNE -> R.drawable.channel_suspilne
        null -> null
    }
    // Одноколірні темні оригінали — білим; кольорові знаки — як є.
    val mono = brand in setOf(StreamingBrand.DISNEY, StreamingBrand.HBO, StreamingBrand.APPLE_TV, StreamingBrand.DISCOVERY, StreamingBrand.BBC)
    return ChannelIdentity(
        name = brand?.title ?: title,
        wordmark = brand?.wordmark ?: title,
        markColor = brand?.color ?: Color.White,
        glow = glow,
        logo = logo,
        logoTint = if (logo != null && mono) Color.White else null,
        // Високі й квадратні знаки (слон Animal Planet, «H» History, MEGOGO, «С», «Н») у тій самій висоті виходили
        // дрібними поряд із широкими — їм більше висоти.
        logoScale = when (brand) {
            StreamingBrand.DISNEY -> 1.6f
            StreamingBrand.ANIMAL, StreamingBrand.MEGOGO -> 1.7f
            StreamingBrand.HISTORY -> 1.9f
            StreamingBrand.STB, StreamingBrand.NOVYY -> 1.5f
            else -> 1f
        },
    )
}

/** Знак платформи у верхній брендовій зоні: ресурс, а без нього — текстовий знак тієї ж висоти. */
@Composable
internal fun ChannelMark(
    identity: ChannelIdentity,
    height: Dp,
    modifier: Modifier = Modifier,
    /** Тон знака; плитка у фокусі (кремова заливка) — темний замість білого. */
    tint: Color? = identity.logoTint,
    alignment: androidx.compose.ui.Alignment = androidx.compose.ui.Alignment.CenterStart,
) {
    val logo = identity.logo
    if (logo != null) {
        Image(
            painterResource(logo),
            contentDescription = identity.name,
            contentScale = ContentScale.Fit,
            alignment = alignment,
            colorFilter = tint?.let { androidx.compose.ui.graphics.ColorFilter.tint(it) },
            modifier = modifier.height(height * identity.logoScale),
        )
    } else {
        Text(
            text = identity.wordmark,
            style = TextStyle(fontFamily = LikhtarType.DisplayFamily, fontWeight = FontWeight.Bold, fontSize = (height.value * 0.82f).sp, letterSpacing = 1.sp),
            color = identity.markColor,
            maxLines = 1,
            modifier = modifier,
        )
    }
}

/**
 * Channel Ambient: стале світло платформи з лівого верхнього кута, тане в StageBase задовго до середини
 * екрана. Шар над сторінкою, а не над шапкою: при гортанні в ряди світло лишається вздовж верхнього краю.
 * Без анімацій — один пензель у кеші.
 */
internal fun Modifier.channelAmbient(glow: Color): Modifier = drawWithCache {
    val c = Offset(size.width * 0.08f, -size.height * 0.08f)
    val rx = size.width * 0.62f
    val brush = Brush.radialGradient(
        0f to glow.copy(alpha = 0.2f),
        0.45f to glow.copy(alpha = 0.08f),
        1f to Color.Transparent,
        center = c,
        radius = rx,
    )
    onDrawBehind {
        scale(1f, 0.55f, pivot = c) {
            drawRect(brush, topLeft = Offset(c.x - rx, c.y - rx), size = Size(rx * 2f, rx * 2f))
        }
    }
}
