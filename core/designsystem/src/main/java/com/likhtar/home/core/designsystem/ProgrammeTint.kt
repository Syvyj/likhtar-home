package com.likhtar.home.core.designsystem

import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.size.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/**
 * Tint передачі з її кадру: середній колір мініатюри, притемнений до діапазону tint'ів
 * прототипу (#1c3b46…#3d3018). Рахується один раз на URL, кеш LRU.
 */
@Composable
fun rememberProgrammeTint(imageUrl: String?): Color {
    val context = LocalContext.current
    var tint by remember { mutableStateOf(GlassTintFallback) }
    LaunchedEffect(imageUrl) {
        if (imageUrl == null) {
            tint = GlassTintFallback
            return@LaunchedEffect
        }
        TintCache[imageUrl]?.let { cached ->
            tint = cached
            return@LaunchedEffect
        }
        delay(BACKDROP_SETTLE_MS)
        val computed = withContext(Dispatchers.IO) {
            runCatching {
                val result = context.imageLoader.execute(
                    ImageRequest.Builder(context).data(imageUrl).memoryCacheKey("$imageUrl#tint").size(Size(32, 32)).allowHardware(false).build(),
                )
                (result.image as? coil3.BitmapImage)?.bitmap?.let(::averageTint)
            }.getOrNull()
        } ?: GlassTintFallback
        TintCache[imageUrl] = computed
        tint = computed
    }
    return tint
}

/** Колір у межах HSL: насиченість [minSaturation]–[maxSaturation], світлота [minLightness]–[maxLightness]; відтінок той самий. */
fun clampHsl(color: Color, minSaturation: Float, maxSaturation: Float, minLightness: Float, maxLightness: Float): Color {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val l = (max + min) / 2f
    val d = max - min
    val s = if (d == 0f) 0f else d / (1f - kotlin.math.abs(2f * l - 1f))
    val h = when {
        d == 0f -> 0f
        max == r -> 60f * (((g - b) / d) % 6f)
        max == g -> 60f * ((b - r) / d + 2f)
        else -> 60f * ((r - g) / d + 4f)
    }.let { if (it < 0f) it + 360f else it }
    return Color.hsl(h, s.coerceIn(minSaturation, maxSaturation), l.coerceIn(minLightness, maxLightness))
}

/**
 * 1–2 кольори світла кадру для слайдера й банерів: найнасиченіші відтінки (гістограма відтінків, вага —
 * насиченість² × яскравість: чисті акценти важать більше за тьмяні обличчя), затиснуті в «живі, але не
 * кислотні» (насиченість 0,35–0,6, світлота 0,32–0,45). Тьмяні сіро-бежеві пікселі й тіні не рахуються
 * зовсім — інакше `clampHsl` розганяв їх у жовто-оливковий. Сірий/чорно-білий кадр — порожньо.
 */
fun ambientColors(pixels: IntArray): List<Color> {
    val bins = 12
    val weight = FloatArray(bins)
    val sumR = FloatArray(bins)
    val sumG = FloatArray(bins)
    val sumB = FloatArray(bins)
    val peakSat = FloatArray(bins)
    for (p in pixels) {
        val r = ((p shr 16) and 0xFF) / 255f
        val g = ((p shr 8) and 0xFF) / 255f
        val b = (p and 0xFF) / 255f
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val d = max - min
        if (max < AmbientMinValue || d == 0f) continue
        val sat = d / max
        if (sat < AmbientMinSaturation) continue
        val h = when (max) {
            r -> 60f * (((g - b) / d) % 6f)
            g -> 60f * ((b - r) / d + 2f)
            else -> 60f * ((r - g) / d + 4f)
        }.let { if (it < 0f) it + 360f else it }
        val w = sat * sat * max
        val i = ((h / 360f) * bins).toInt().coerceIn(0, bins - 1)
        weight[i] += w
        if (sat > peakSat[i]) peakSat[i] = sat
        sumR[i] += r * w
        sumG[i] += g * w
        sumB[i] += b * w
    }
    val total = weight.sum()
    if (pixels.isEmpty() || total / pixels.size < AmbientMinWeight) return emptyList()
    return weight.indices.sortedByDescending { weight[it] }.take(2)
        // Відтінок — акцент, лише якщо в ньому є справді чистий піксель: теплі обличчя й бежевий
        // туман («Герої», насиченість до ~0,45) кольором не стають, червоний відблиск — стає.
        .filter { weight[it] > total * AmbientMinShare && peakSat[it] >= AmbientAccentSaturation }
        .map { i -> clampHsl(Color(sumR[i] / weight[i], sumG[i] / weight[i], sumB[i] / weight[i]), 0.35f, 0.6f, 0.32f, 0.45f) }
}

/**
 * [ambientColors] кадру за [imageUrl], рівно два (другий повторює перший, якщо колір один), плавно.
 * Поза UI-потоком, із зменшеного bitmap, кеш за URL. Немає виразного кольору (або ще не пораховано) —
 * нейтральна темна база: плями кольору тла не видно, бурштин теми кадру не нав'язуємо.
 * [settleMs] — debounce: поки тримають стрілку, кадри не декодуються й анімації не накопичуються.
 */
/**
 * Два кольори світла кадру як стани: читати [first]/[second] у фазі малювання (drawBehind, drawWithCache) —
 * тоді перехід кольору ([LikhtarMotion.AmbientMs]) перемальовує лише свій шар, а не перекомпоновує екран щокадру.
 */
@androidx.compose.runtime.Stable
class AmbientLights internal constructor(
    private val a: androidx.compose.runtime.State<Color>,
    private val b: androidx.compose.runtime.State<Color>,
) {
    val first: Color get() = a.value
    val second: Color get() = b.value
}

@Composable
fun rememberAmbientLights(imageUrl: String?, settleMs: Long = BACKDROP_SETTLE_MS): AmbientLights {
    val context = LocalContext.current
    val fallback = LikhtarColors.StageBase
    // Уже пораховане — одразу, без 700 мс розгону від бази (банер, що розкривається, слайдер після повернення).
    var lights by remember { mutableStateOf(imageUrl?.let { AmbientCache[it] } ?: listOf(fallback, fallback)) }
    LaunchedEffect(imageUrl) {
        if (imageUrl == null) { lights = listOf(fallback, fallback); return@LaunchedEffect }
        AmbientCache[imageUrl]?.let { lights = it; return@LaunchedEffect }
        delay(settleMs)
        lights = computeAmbientLights(context, imageUrl)
    }
    val a = androidx.compose.animation.animateColorAsState(lights[0], LikhtarMotion.ambient(), label = "ambient")
    val b = androidx.compose.animation.animateColorAsState(lights.getOrElse(1) { lights[0] }, LikhtarMotion.ambient(), label = "ambient2")
    return remember(a, b) { AmbientLights(a, b) }
}

/** Порахувати й покласти в кеш [rememberAmbientLights] наперед — без стану й анімацій (схований банер). */
suspend fun prefetchAmbientLights(context: android.content.Context, imageUrl: String) {
    if (AmbientCache[imageUrl] == null) computeAmbientLights(context, imageUrl)
}

private suspend fun computeAmbientLights(context: android.content.Context, imageUrl: String): List<Color> {
    val fallback = LikhtarColors.StageBase
    val computed = withContext(Dispatchers.Default) {
        runCatching {
            val result = context.imageLoader.execute(
                // Власний ключ пам'яті: без нього мініатюра 32×18 лягала під ключ повного кадру тієї ж
                // адреси, і кадр вітрини декодувався наново на зворотному проході ряду.
                ImageRequest.Builder(context).data(imageUrl).memoryCacheKey("$imageUrl#ambient").size(Size(32, 18)).allowHardware(false).build(),
            )
            (result.image as? coil3.BitmapImage)?.bitmap?.let { bmp ->
                IntArray(bmp.width * bmp.height).also { bmp.getPixels(it, 0, bmp.width, 0, 0, bmp.width, bmp.height) }
            }?.let(::ambientColors)
        }.getOrNull()
    }.orEmpty().ifEmpty { listOf(fallback) }.let { if (it.size == 1) listOf(it[0], it[0]) else it }
    AmbientCache[imageUrl] = computed
    return computed
}

// Поріг середньої ваги низький: на темному кадрі й невелика червона пляма — це світло (на «Агенті Кімі»
// з 32×18 пікселів червоних лише кілька).
private const val AmbientMinWeight = 0.001f
private const val AmbientAccentSaturation = 0.5f
private const val AmbientMinSaturation = 0.22f
private const val AmbientMinValue = 0.12f
private const val AmbientMinShare = 0.12f

private val AmbientCache = object : LinkedHashMap<String, List<Color>>(32, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<Color>>) = size > 64
}

private fun averageTint(bitmap: Bitmap): Color {
    var r = 0L
    var g = 0L
    var b = 0L
    var count = 0
    val stepX = (bitmap.width / 16).coerceAtLeast(1)
    val stepY = (bitmap.height / 16).coerceAtLeast(1)
    var y = 0
    while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
            val pixel = bitmap.getPixel(x, y)
            r += (pixel shr 16) and 0xFF
            g += (pixel shr 8) and 0xFF
            b += pixel and 0xFF
            count++
            x += stepX
        }
        y += stepY
    }
    if (count == 0) return GlassTintFallback
    // Притемнюємо лише трохи: підкладка має нести колір кадру, а не ставати чорною.
    return lerp(
        Color(r / count / 255f, g / count / 255f, b / count / 255f),
        Color.Black,
        0.3f,
    )
}

private val TintCache = object : LinkedHashMap<String, Color>(32, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Color>?) = size > 128
}

private val GlassTintFallback = LikhtarColors.TintFallback

/** Кадр щойно змінився — чекаємо, поки фокус осяде, і лише тоді рахуємо колір. */
private const val BACKDROP_SETTLE_MS = 180L
