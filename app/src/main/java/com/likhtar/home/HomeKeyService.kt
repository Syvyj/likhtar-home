package com.likhtar.home

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import androidx.compose.ui.graphics.toArgb
import com.likhtar.home.core.data.KeyAction
import com.likhtar.home.core.data.KeyPress
import com.likhtar.home.core.data.RemoteKeyCatcher
import com.likhtar.home.core.data.RemoteKeys
import com.likhtar.home.core.data.RemoteKeysRepository
import com.likhtar.home.core.data.RemotePressTracker
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Кнопки пульта: HOME → LIKHTAR і кнопки, які людина «зловила» в Налаштуваннях.
 *
 * На Google TV системний лаунчер виграє резолвінг HOME (`priority=2`), тож саму кнопку
 * досі перехоплював сторонній застосунок. Він читає пульт через `getevent` у потоках, які
 * накопичуються (15 за 3 доби, 351 % CPU на 7-й день аптайму), і підписаний на всі
 * події доступності — через це Compose тримає дерево семантики живим.
 *
 * Тут — лише фільтр клавіш: жодних подій, жодного вмісту вікон. Кнопки без дії йдуть далі
 * без змін.
 */
@AndroidEntryPoint
class HomeKeyService : AccessibilityService() {

    @Inject lateinit var keys: RemoteKeysRepository
    @Inject lateinit var catcher: RemoteKeyCatcher
    @Inject lateinit var settings: com.likhtar.home.core.data.SettingsRepository
    @Inject lateinit var restore: com.likhtar.home.core.data.KeyServiceRestore
    @Inject lateinit var nowPlaying: com.likhtar.home.nowplaying.NowPlayingSessions
    @Inject lateinit var listenerGrant: com.likhtar.home.core.data.NotificationListenerGrant

    /** Остання кнопка пульта будь-де — від неї рахує заставка (як Projectivy, без ADB). */
    @Volatile private var lastKeyAt = android.os.SystemClock.uptimeMillis()
    @Volatile private var saverMinutes = 0

    private val scope = MainScope()
    @Volatile private var bindings: Map<Pair<Int, KeyPress>, KeyAction> = emptyMap()
    private val tracker = RemotePressTracker()
    /** Кнопки, які на DOWN вирішили віддати далі, — їхні UP теж ідуть далі. */
    private val passing = mutableSetOf<Int>()
    /** Кнопка, що прибрала шар музики, — її UP ковтаємо. */
    private var swallowCode = 0
    private var musicView: android.view.View? = null
    private var bannerView: android.view.View? = null

    override fun onServiceConnected() {
        instance = this
        restore.wanted = true
        scope.launch { keys.seedDefaults() }
        scope.launch { keys.bindings.collect { list -> bindings = list.associate { (it.keyCode to it.press) to it.action } } }
        scope.launch { settings.settings.collect { saverMinutes = it.screensaverMinutes } }
        scope.launch {
            while (true) {
                kotlinx.coroutines.delay(IDLE_CHECK_MS)
                maybeScreensaver()
            }
        }
    }

    /**
     * Заставка: пульт не чіпали [saverMinutes] хв, екран увімкнений і нічого не грає. Поки щось
     * грає (фільм, музика), відлік стоїть — після кінця він піде заново, а не спрацює одразу.
     */
    private fun maybeScreensaver() {
        val minutes = saverMinutes
        if (minutes <= 0 || ScreensaverActivity.showing) return
        val now = android.os.SystemClock.uptimeMillis()
        if (getSystemService(android.media.AudioManager::class.java)?.isMusicActive == true) {
            lastKeyAt = now
            return
        }
        // Поки екран погашений, відлік теж стоїть: інакше після пробудження простій рахувався від
        // кнопки перед сном, і заставка вмикалась одразу, ще до першого натискання.
        if (getSystemService(android.os.PowerManager::class.java)?.isInteractive != true) {
            lastKeyAt = now
            return
        }
        if (now - lastKeyAt < minutes * 60_000L) return
        Log.i(TAG, "пульт не чіпали $minutes хв → заставка")
        lastKeyAt = now
        runCatching {
            startActivity(Intent(this, ScreensaverActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }.onFailure { Log.w(TAG, "заставка не відкрилась", it) }
    }

    /** Систему кличе, коли службу вимкнули в налаштуваннях; при заміні пакета процес просто вбивають. */
    override fun onUnbind(intent: Intent?): Boolean {
        restore.wanted = false
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        hideMusic()
        if (instance === this) instance = null
        scope.cancel()
        super.onDestroy()
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        lastKeyAt = android.os.SystemClock.uptimeMillis()
        val code = event.keyCode
        val down = event.action == KeyEvent.ACTION_DOWN
        // Шар музики прибирає будь-яке нове натискання (не автоповтор тієї, що його відкрила); HOME після цього робить своє.
        if (musicView != null && down && event.repeatCount == 0) {
            hideMusic()
            if (code != KeyEvent.KEYCODE_HOME) {
                swallowCode = code
                return true
            }
        }
        if (code == swallowCode) {
            if (!down) swallowCode = 0
            return true
        }
        if (code == KeyEvent.KEYCODE_HOME) {
            // Пару DOWN/UP забираємо цілою: віддати системі лише половину — це «утримання» HOME.
            if (event.action == KeyEvent.ACTION_UP) {
                Log.i(TAG, "HOME → LIKHTAR")
                openLikhtar()
            }
            return true
        }
        if (code in RemoteKeys.RESERVED) return false
        if (catcher.listening.value) {
            if (event.action == KeyEvent.ACTION_UP) catcher.catch(code)
            return true
        }
        val short = bindings[code to KeyPress.SHORT]
        val long = bindings[code to KeyPress.LONG]
        if (short == null && long == null) return false
        if (down && event.repeatCount == 0) {
            if (passes(short, long)) passing += code else passing -= code
        }
        if (code in passing) {
            if (!down) passing -= code
            return false
        }
        tracker.onEvent(event.action == KeyEvent.ACTION_DOWN, event.repeatCount, event.eventTime, short, long)
            ?.let(::perform)
        return true
    }

    /**
     * Наші «загальні» дії (таймер сну, режим музика) не забирають кнопку в «Ліхтар ТБ» — там кольорові
     * кнопки свої. Режим музика без того, що грає, віддає кнопку далі.
     */
    private fun passes(short: KeyAction?, long: KeyAction?): Boolean {
        val actions = listOfNotNull(short, long)
        val global = actions.all { it is KeyAction.SleepTimer || it is KeyAction.SleepCancel || it is KeyAction.MusicMode }
        if (!global) return false
        val sessions = listenerGrant.granted(android.content.ComponentName(this, com.likhtar.home.nowplaying.NowPlayingListener::class.java))
        val audio = getSystemService(android.media.AudioManager::class.java)?.isMusicActive == true
        // Без доступу до сповіщень сесій не видно: що грає «Ліхтар ТБ», лише здогадуємось — встановлений і звук іде.
        val tvPlaying = if (sessions) TV_PLAYER in nowPlaying.playingPackages else audio && tvPlayerInstalled()
        if (tvPlaying) return true
        val somethingPlays = if (sessions) (nowPlaying.playingPackages - TV_PLAYER).isNotEmpty() else audio
        return actions == listOf(KeyAction.MusicMode) && !somethingPlays
    }

    private fun tvPlayerInstalled() = runCatching { packageManager.getPackageInfo(TV_PLAYER, 0) }.isSuccess

    private fun perform(action: KeyAction) {
        Log.i(TAG, "кнопка → $action")
        when (action) {
            is KeyAction.App -> {
                val intent = packageManager.getLeanbackLaunchIntentForPackage(action.packageName)
                    ?: packageManager.getLaunchIntentForPackage(action.packageName)
                    ?: return
                runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            }
            is KeyAction.Section -> openLikhtar { putExtra(MainActivity.EXTRA_SECTION, action.route) }
            is KeyAction.Streaming -> openLikhtar { putExtra(MainActivity.EXTRA_STREAMING, action.brand) }
            KeyAction.Assistant -> openLikhtar { putExtra(MainActivity.EXTRA_ASSISTANT, true) }
            KeyAction.SleepTimer -> banner(getString(R.string.sleep_timer_set, com.likhtar.home.assistant.AssistantTimers.addSleep(SLEEP_STEP_MIN)), BANNER_MS)
            KeyAction.SleepCancel -> banner(
                getString(if (com.likhtar.home.assistant.AssistantTimers.cancelSleep()) R.string.sleep_timer_cancelled else R.string.sleep_timer_none),
                BANNER_MS,
            )
            KeyAction.MusicMode -> showMusic()
        }
    }

    private fun openLikhtar(extras: Intent.() -> Unit = {}) {
        startActivity(
            Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_HOME)
                .setClass(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .apply(extras),
        )
    }

    /**
     * Головна Google TV вийшла наперед сама (пробудження, системний HOME-інтент) — на її місце
     * Ліхтар. Google TV лишається увімкненим заради панелі Google Home, але домашнім екраном
     * людина обрала Ліхтар. Події приходять лише з пакета Google TV (home_key_service.xml).
     */
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (event.packageName != GOOGLE_TV_LAUNCHER) return
        if (event.className?.toString()?.endsWith(".HomeActivity") != true) return
        Log.i(TAG, "головна Google TV наперед → LIKHTAR")
        openLikhtar()
    }

    override fun onInterrupt() = Unit

    /** Режим музика: на весь екран, без фокуса — застосунок під ним грає далі й на паузу не йде. */
    private fun showMusic() {
        if (musicView != null) return
        val view = MusicClockView(this) {
            val np = nowPlaying.state.value
            Triple(np?.artist?.ifBlank { np.app } ?: np?.app, np?.title?.ifBlank { null }, getSystemService(android.media.AudioManager::class.java)?.isMusicActive == true)
        }
        val params = overlayParams(android.view.WindowManager.LayoutParams.MATCH_PARENT, android.view.WindowManager.LayoutParams.MATCH_PARENT)
        runCatching { getSystemService(android.view.WindowManager::class.java).addView(view, params) }
            .onSuccess { musicView = view }
            .onFailure { Log.w(TAG, "режим музика не показався", it) }
    }

    private fun hideMusic() {
        musicView?.let { v -> runCatching { getSystemService(android.view.WindowManager::class.java).removeView(v) } }
        musicView = null
    }

    private fun overlayParams(w: Int, h: Int) = android.view.WindowManager.LayoutParams(
        w, h,
        android.view.WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
        android.graphics.PixelFormat.TRANSLUCENT,
    )

    private fun reminder(text: String) = banner(getString(R.string.assistant_reminder, text), REMINDER_MS)

    /** Плашка зверху поверх будь-якого застосунку — вікном служби доступності (без окремого дозволу). Нова заміняє стару. */
    private fun banner(text: String, ms: Long) {
        val wm = getSystemService(android.view.WindowManager::class.java) ?: return
        bannerView?.let { runCatching { wm.removeView(it) } }
        bannerView = null
        val density = resources.displayMetrics.density
        val view = android.widget.TextView(this).apply {
            this.text = text
            textSize = 22f
            setTextColor(com.likhtar.home.core.designsystem.LikhtarColors.Paper.toArgb())
            setPadding((28 * density).toInt(), (18 * density).toInt(), (28 * density).toInt(), (18 * density).toInt())
            background = android.graphics.drawable.GradientDrawable().apply {
                cornerRadius = 18 * density
                setColor(com.likhtar.home.core.designsystem.LikhtarColors.Background.copy(alpha = 0.95f).toArgb())
                setStroke((2 * density).toInt(), com.likhtar.home.core.designsystem.LikhtarColors.Amber.toArgb())
            }
        }
        val params = overlayParams(android.view.WindowManager.LayoutParams.WRAP_CONTENT, android.view.WindowManager.LayoutParams.WRAP_CONTENT).apply {
            gravity = android.view.Gravity.TOP or android.view.Gravity.CENTER_HORIZONTAL
            y = (48 * density).toInt()
        }
        runCatching { wm.addView(view, params) }.onFailure { Log.w(TAG, "плашка не показалась", it); return }
        bannerView = view
        view.postDelayed({
            runCatching { wm.removeView(view) }
            if (bannerView === view) bannerView = null
        }, ms)
    }

    companion object {
        private const val TAG = "LikhtarHomeKey"
        private const val REMINDER_MS = 20_000L
        private const val BANNER_MS = 4_000L
        private const val SLEEP_STEP_MIN = 20
        /** «Ліхтар ТБ»: кольорові кнопки там свої (програма, канали, режим музика, попередній канал). */
        private const val TV_PLAYER = "com.justplus.player.likhtar.tv"
        private const val IDLE_CHECK_MS = 20_000L
        private const val GOOGLE_TV_LAUNCHER = "com.google.android.apps.tv.launcherx"

        @Volatile private var instance: HomeKeyService? = null

        /** Приспати приставку (і через HDMI-CEC — телевізор): «заблокувати екран» служби доступності. */
        fun sleepNow(): Boolean =
            // До Android 9 такої дії немає — кажемо чесне «не вийшло», а не шлемо невідомий код.
            android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P &&
                instance?.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) == true

        fun showReminder(text: String): Boolean = instance?.let { it.reminder(text); true } ?: false
    }
}
