package com.likhtar.home.core.tv

import com.likhtar.home.core.data.http
import android.util.Log
import com.likhtar.home.core.data.SettingsRepository
import java.net.HttpURLConnection
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Звідки ТВ Ефір бере список каналів.
 *
 * Шов заведено тому, що `channel-links.json` — це не список каналів, а особисті підписки:
 * у людини без них кнопка відкриє застосунок і впреться в платну заглушку. Сітка 5B
 * при цьому не змінюється взагалі — вона працює з `ChannelSchedule`, і їй байдуже, хто його
 * наповнив. Розбір і порядок кроків — у `docs/plan-tv-sources.md`.
 */
interface TvSource {
    suspend fun channels(): List<ChannelLink>
}

/**
 * Вбудовані прив'язки з `channel-links.json`. Лишається типовим джерелом: поки немає ні
 * парсера M3U, ні онбордингу, будь-яке інше зробило б ТВ Ефір порожнім.
 */
@Singleton
class BuiltinTvSource @Inject constructor(
    private val links: ChannelLinksRepository,
) : TvSource {
    override suspend fun channels(): List<ChannelLink> = links.links()
}


/**
 * Канали з плейлиста M3U, який вказала сама людина.
 *
 * Це те джерело, яке робить ТВ Ефір придатним для чужих рук: посилання на потік, назви,
 * групи й логотипи приходять від її провайдера, а не з наших підписок.
 *
 * `packageName` порожній навмисно: пряме посилання на потік відкриває плеєр, а не застосунок
 * провайдера, тож перехоплювати нічого. Порожній список (не впало, а нічого не прийшло) —
 * привід лишити людину з вбудованим джерелом, і саме так робить [DefaultTvSource].
 */
@Singleton
class PlaylistTvSource @Inject constructor(
    private val settings: SettingsRepository,
) : TvSource {

    // Плейлист провайдера — кілька мегабайтів, а ТВ Ефір питає канали кожні 5 хв.
    private val cache = ConditionalCache<List<ChannelLink>>(CACHE_TTL_MS)

    /** Телепрограма з заголовка плейлиста (див. [M3uParser.guideUrl]); порожньо — не було. */
    @Volatile private var headerGuide = ""

    /**
     * Чому плейлист не дав каналів, коли адресу вказано; `null` — дав або адреси немає. У публічній збірці
     * інших каналів немає, і без цього збій виглядав як «телеканалів поки немає».
     */
    @Volatile var failure: PlaylistFailure? = null
        private set

    /** Адреса телепрограми з плейлиста; спершу дочитує сам плейлист, якщо ще не читали. */
    suspend fun guideUrl(): String {
        channels()
        return headerGuide
    }

    override suspend fun channels(): List<ChannelLink> = withContext(Dispatchers.IO) {
        // Вставлена з телефона адреса часто несе пробіл чи перенос рядка — URL з ним не відкривався.
        val url = settings.settings.first().tvPlaylistUrl.trim()
        if (url.isBlank()) return@withContext emptyList<ChannelLink>().also { failure = null }
        runCatching { cache.get(url) { etag, lastModified -> download(url, etag, lastModified) } }
            // Адреса плейлиста часто несе токен провайдера, а текст винятку — усю адресу: логуємо
            // лише хост і клас помилки.
            .onFailure { Log.w("LikhtarTv", "Плейлист не завантажився: ${runCatching { java.net.URI(url).host }.getOrNull() ?: "файл"} (${it.javaClass.simpleName})") }
            .onSuccess { failure = if (it.isEmpty()) failure ?: PlaylistFailure.Empty else null }
            .onFailure { failure = (it as? PlaylistException)?.reason ?: PlaylistFailure.Network }
            .getOrDefault(emptyList())
    }

    /** `null` — сервер відповів 304: те, що в кеші, досі актуальне. */
    private fun download(url: String, etag: String?, lastModified: String?): ConditionalCache.Fetched<List<ChannelLink>>? {
        // Плейлист, переданий файлом із телефона: лежить у лаунчері, мережа не потрібна.
        if (url.startsWith("file:")) {
            val file = java.io.File(java.net.URI(url.substringBefore('#')))
            return ConditionalCache.Fetched(file.inputStream().use { links(it) }, null, null)
        }
        val conditional = buildMap {
            put("Cache-Control", NO_HTTP_CACHE)
            etag?.let { put("If-None-Match", it) }
            lastModified?.let { put("If-Modified-Since", it) }
        }
        failure = null
        // Cloudflare перед частиною провайдерів відмовляє деяким приставкам 403, хоча
        // з іншого пристрою та сама адреса відкривається. Тоді — ще раз як IPTV-плеєр, далі як браузер.
        PLAYLIST_AGENTS.forEachIndexed { i, agent ->
            try {
                return fetch(url, if (agent == null) conditional else conditional + ("User-Agent" to agent))
            } catch (e: PlaylistException) {
                if (e.reason != PlaylistFailure.Http(HttpURLConnection.HTTP_FORBIDDEN) || i == PLAYLIST_AGENTS.lastIndex) throw e
                Log.i("LikhtarTv", "Плейлист: 403, пробую інший User-Agent (${i + 1})")
            }
        }
        error("unreachable")
    }

    private fun fetch(url: String, headers: Map<String, String>): ConditionalCache.Fetched<List<ChannelLink>>? {
        return http(url, TIMEOUT_MS, READ_TIMEOUT_MS, headers = headers) { connection ->
            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_MODIFIED) return null
            if (code >= 400) throw PlaylistException(PlaylistFailure.Http(code))
            val links = connection.inputStream.use { stream ->
                // Сторінка перевірки Cloudflare чи помилка провайдера HTML-ом приходить із кодом 200 — це не M3U.
                val buffered = java.io.BufferedInputStream(stream)
                buffered.mark(PEEK_BYTES)
                val head = ByteArray(PEEK_BYTES).let { b -> String(b, 0, buffered.read(b).coerceAtLeast(0)) }
                buffered.reset()
                val parsed = links(buffered)
                failure = playlistFailure(head, parsed.size)
                parsed
            }
            ConditionalCache.Fetched(links, connection.getHeaderField("ETag"), connection.getHeaderField("Last-Modified"))
        }
    }

    private fun links(input: java.io.InputStream) = M3uParser().let { parser ->
        parser.parse(input).also { headerGuide = parser.guideUrl }
    }.map { channel ->
        ChannelLink(
            name = channel.name,
            packageName = "",
            url = channel.url,
            category = channel.group,
            epgId = channel.id,
            logo = channel.logo,
            archive = ChannelArchive.of(channel.catchupType, channel.catchupDays, channel.catchupSource, channel.url),
        )
    }.let(::withGuessedArchive)

    /**
     * Плейлист без жодного `catchup-*`, а сервер — Flussonic з архівом: архів усім його каналам.
     * Одна проба на завантаження плейлиста (раз на пів години, 304 її не повторює). Плейлист, що
     * оголошує архів хоч одному каналу, — як є: провайдер сказав, де архів є.
     */
    private fun withGuessedArchive(links: List<ChannelLink>): List<ChannelLink> {
        if (links.any { it.archive != null }) return links
        val now = System.currentTimeMillis() / 1000
        val probe = links.firstNotNullOfOrNull { ChannelArchive.flussonicProbe(it.url, now) } ?: return links
        val found = runCatching {
            http(probe, TIMEOUT_MS / 2) { connection ->
                connection.responseCode == HttpURLConnection.HTTP_OK &&
                    connection.inputStream.bufferedReader().use { it.readLine() }?.trim()?.startsWith("#EXTM3U") == true
            }
        }.getOrDefault(false)
        if (!found) return links
        return links.map { link ->
            if (ChannelArchive.flussonicProbe(link.url, now) == null) link
            else link.copy(archive = ChannelArchive.of("flussonic", ChannelArchive.GUESSED_DAYS, "", link.url))
        }
    }

    private companion object {
        const val TIMEOUT_MS = 15_000

        /** Свій системний (null), далі VLC — його провайдери пропускають завжди, — і браузер. */
        val PLAYLIST_AGENTS = listOf(
            null,
            "VLC/3.0.21 LibVLC/3.0.21",
            "Mozilla/5.0 (Linux; Android 11; TV) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        )

        /** Плейлисти провайдерів бувають на кілька мегабайтів — читання довше за з'єднання. */
        const val READ_TIMEOUT_MS = 60_000

        /** Провайдер міняє список каналів рідко; через пів години — умовний запит, а не повний. */
        const val CACHE_TTL_MS = 30 * 60 * 1000L
    }
}

/**
 * Одне значення в пам'яті з TTL і умовним запитом (ETag / Last-Modified).
 *
 * Свіже — віддаємо без мережі. Протухле — [get] питає `fetch` з валідаторами попередньої
 * відповіді; `null` від нього означає 304, і старе значення живе ще один TTL. Кешуємо лише
 * успіх: виняток із `fetch` летить далі й кеш не чіпає, а порожній результат не зберігаємо —
 * порожній плейлист із 200 найчастіше сторінка-заглушка провайдера.
 */
internal class ConditionalCache<T : Collection<*>>(
    private val ttlMs: Long,
    private val now: () -> Long = System::currentTimeMillis,
) {
    class Fetched<T>(val value: T, val etag: String?, val lastModified: String?)

    private class Entry<T>(val key: String, val fetched: Fetched<T>, val at: Long)

    @Volatile private var entry: Entry<T>? = null

    // Один завантажувач за раз: паралельні виклики (ТБ Ефір і редактор каналів) інакше кожен
    // качали той самий плейлист на мегабайти.
    @Synchronized
    fun get(key: String, fetch: (etag: String?, lastModified: String?) -> Fetched<T>?): T {
        val old = entry?.takeIf { it.key == key }
        if (old != null && now() - old.at < ttlMs) return old.fetched.value
        val fetched = fetch(old?.fetched?.etag, old?.fetched?.lastModified)
            ?: old?.fetched
            // 304 без того, що кешували, — сервер плутає; нічого показати не можемо.
            ?: throw java.io.IOException("304 без кешу")
        if (fetched.value.isNotEmpty()) entry = Entry(key, fetched, now())
        return fetched.value
    }
}

/**
 * Хто саме віддає канали: плейлист, якщо людина його вказала, інакше вбудоване.
 *
 * Перевіряємо не лише налаштування, а й результат: якщо плейлист вказано, але він не
 * завантажився чи виявився порожнім, розділ мовчки повертається до вбудованого замість того,
 * щоб показати порожній екран. Порожній ТВ Ефір — гірша відповідь, ніж застарілий.
 */
@Singleton
class DefaultTvSource @Inject constructor(
    private val builtin: BuiltinTvSource,
    private val playlist: PlaylistTvSource,
    private val system: SystemTvSource,
    private val portal: StalkerPortal,
) : TvSource {
    // Вбудований набір — українські канали під наші підписки: у публічній збірці лише плейлист людини.
    // У домашній — плейлист і вбудоване разом (ТБ Ефір міксує, а не перемикає).
    override suspend fun channels(): List<ChannelLink> {
        // Канали, що застосунки зареєстрували в Android TV, — в обох збірках: це не наші таблиці.
        // Портал віддає всі канали провайдера, а свій список людина править у кабінеті — і ця правка
        // доходить лише до плейлиста. Є плейлист — з порталу лише канали, що є в ньому.
        val listed = playlist.channels()
        val names = listed.map { channelKey(it.name) }.toSet()
        val fromPortal = portal.channels().let { all -> if (listed.isEmpty()) all else all.filter { channelKey(it.name) in names } }
        val own = listed + fromPortal + system.channels()
        if (com.likhtar.home.core.model.Distribution.store) return own
        val urls = own.map { it.url }.toSet()
        return own + builtin.channels().filter { it.url !in urls }
    }
}

/** Чому плейлист не дав каналів — показується в порожньому ТВ Ефірі замість «каналів поки немає». */
sealed interface PlaylistFailure {
    /** Сервер відповів помилкою (403 — часто захист Cloudflare чи прив'язка до IP/пристрою). */
    data class Http(val code: Int) : PlaylistFailure
    /** Відповідь — не M3U (HTML-сторінка перевірки чи помилки). */
    data object NotM3u : PlaylistFailure
    /** M3U без жодного каналу. */
    data object Empty : PlaylistFailure
    /** Немає з'єднання, таймаут, хибна адреса. */
    data object Network : PlaylistFailure
}

/** Відповідь 200 без каналів: HTML чи інший текст — «не M3U», порожній M3U — «немає каналів»; канали є — `null`. */
internal fun playlistFailure(head: String, channels: Int): PlaylistFailure? = when {
    channels > 0 -> null
    "#EXTM3U" !in head && "#EXTINF" !in head -> PlaylistFailure.NotM3u
    else -> PlaylistFailure.Empty
}

internal class PlaylistException(val reason: PlaylistFailure) : java.io.IOException("playlist: $reason")

private const val PEEK_BYTES = 1024

/**
 * Плейлист і XMLTV — повз HTTP-кеш лаунчера (`HttpResponseCache` у LikhtarApplication). Провайдер
 * віддає їх з `max-age` на 30 днів, і кеш місяць підсовував перший завантажений файл — більшість
 * каналів стояла «Прямим ефіром». Свіжість цих файлів ми тримаємо самі (свій кеш, ETag), а десятки мегабайтів
 * у спільному кеші лише витісняли б постери.
 */
internal const val NO_HTTP_CACHE = "no-cache, no-store"
