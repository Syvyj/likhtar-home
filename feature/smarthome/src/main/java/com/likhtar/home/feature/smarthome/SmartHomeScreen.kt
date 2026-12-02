package com.likhtar.home.feature.smarthome

import androidx.compose.foundation.border
import com.likhtar.home.core.designsystem.SmartHomeColors
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.sp
import com.likhtar.home.core.designsystem.focusGlow
import com.likhtar.home.core.designsystem.FocusRing
import com.likhtar.home.core.designsystem.R as DsR
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.likhtar.home.core.designsystem.FocusableSurface
import com.likhtar.home.core.designsystem.LikhtarButton
import com.likhtar.home.core.designsystem.LikhtarColors
import com.likhtar.home.core.designsystem.LikhtarDimens
import com.likhtar.home.core.designsystem.LikhtarScreenScaffold
import com.likhtar.home.core.designsystem.LikhtarType
import com.likhtar.home.core.designsystem.DeviceIcons
import com.likhtar.home.core.designsystem.MicrophoneIcon
import com.likhtar.home.core.designsystem.MarkIcon
import com.likhtar.home.core.designsystem.MarkOption
import com.likhtar.home.core.designsystem.MarkOptionSpec
import com.likhtar.home.core.designsystem.Notice
import com.likhtar.home.core.designsystem.PageHeader
import com.likhtar.home.core.designsystem.PhoneQrDialog
import com.likhtar.home.core.smarthome.HaLinkStatus
import com.likhtar.home.core.designsystem.focusDirections
import com.likhtar.home.core.designsystem.rememberInitialFocusRequester
import com.likhtar.home.core.model.LikhtarSection
import com.likhtar.home.core.smarthome.SmartDevice
import com.likhtar.home.core.smarthome.SmartDeviceKind
import com.likhtar.home.core.smarthome.SmartHomeStatus
import com.likhtar.home.core.smarthome.R as CoreR
import java.util.Locale

private const val GRID_COLUMNS = 4

/**
 * «Смарт дім»: кімнати з HA, у кожній — усе, що в ній є: спершу те, чим керують, далі показники
 * (температура, фази, COP…) такими самими плитками. Довге OK — «Сховати з Ліхтаря»; повертає
 * «Показати сховане» тут або сторінка на телефоні. Велика кімната згорнута за «Ще N».
 */
@Composable
fun SmartHomeScreen(
    onSelectSection: (LikhtarSection) -> Unit,
    viewModel: SmartHomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val menuFocusRequester = rememberInitialFocusRequester(state.devices.isEmpty())
    val firstDeviceFocusRequester = rememberInitialFocusRequester(state.devices.isNotEmpty())
    val voiceFocusRequester = remember { FocusRequester() }
    val googleFocusRequester = remember { FocusRequester() }
    val context = androidx.compose.ui.platform.LocalContext.current
    // Панель «Дім» самого Google TV — той самий дашборд, що в застосунку Google Home на телефоні.
    // Кнопка є лише там, де ця панель встановлена (Google TV), і нічого не налаштовує сама.
    val googleHome = remember { googleHomeIntent().takeIf { it.resolveActivity(context.packageManager) != null } }
    val tv by viewModel.tv.collectAsStateWithLifecycle()
    var tvOpen by remember { mutableStateOf(false) }
    var menuFor by remember { mutableStateOf<SmartDevice?>(null) }
    var hiddenOpen by remember { mutableStateOf(false) }
    // Сховали плитку під фокусом — фокус на сусідню в тій самій кімнаті, а не в меню.
    var focusAfterHide by remember { mutableStateOf<String?>(null) }
    // ↑ з першого ряду карток веде на кнопку голосу чи Google Home, якщо вони є, і лише потім у меню.
    val gridUpFocusRequester = when {
        state.voiceEnabled -> voiceFocusRequester
        googleHome != null -> googleFocusRequester
        else -> menuFocusRequester
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LikhtarScreenScaffold(
            section = LikhtarSection.SMART_HOME,
            onSelectSection = onSelectSection,
            menuFocusRequester = menuFocusRequester,
            contentFocusRequester = firstDeviceFocusRequester,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = LikhtarDimens.ScreenPadding),
            ) {
                // .head прототипу: «Смарт дім» 64 px / 700 і стан 26 px; «Голосом» праворуч.
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(LikhtarSection.SMART_HOME.titleRes),
                            style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 32.sp, letterSpacing = (-0.64).sp),
                            color = Color.White,
                        )
                        Text(
                            statusText(state.status, state.devices),
                            style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp),
                            color = LikhtarColors.TextDim,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    // Телевізор через HDMI-CEC — лише коли приставка його бачить (ADB і CEC є).
                    if (tv != null) {
                        com.likhtar.home.core.designsystem.ProtoButton(
                            label = stringResource(R.string.fsmarthome_tv),
                            icon = com.likhtar.home.core.designsystem.R.drawable.ic_solar_tv,
                            onClick = { tvOpen = true },
                            modifier = Modifier
                                .padding(end = 10.dp)
                                .focusDirections { up = menuFocusRequester },
                        )
                    }
                    googleHome?.let { intent ->
                        com.likhtar.home.core.designsystem.ProtoButton(
                            label = stringResource(R.string.fsmarthome_google_home),
                            icon = com.likhtar.home.core.designsystem.R.drawable.ic_solar_widget,
                            onClick = {
                                // Панель бере акаунт у лаунчера Google TV: коли його вимкнено (Ліхтар замість
                                // нього), вона відкривається й одразу закривається — «account mode is not
                                // valid». Пояснюємо словами, а не мовчки нічого не показуємо.
                                if (!googleTvLauncherEnabled(context)) {
                                    viewModel.onGoogleHomeNeedsGoogleTv()
                                } else {
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: ActivityNotFoundException) {
                                        viewModel.onGoogleHomeUnavailable()
                                    }
                                }
                            },
                            modifier = Modifier
                                .padding(end = if (state.voiceEnabled) 10.dp else 0.dp)
                                .focusRequester(googleFocusRequester)
                                .focusDirections { up = menuFocusRequester },
                        )
                    }
                    if (state.voiceEnabled) {
                        VoiceButton(
                            onPhrase = viewModel::onVoicePhrase,
                            onUnavailable = viewModel::onVoiceUnavailable,
                            modifier = Modifier
                                .focusRequester(voiceFocusRequester)
                                .focusDirections { up = menuFocusRequester },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))

                when (val status = state.status) {
                    is SmartHomeStatus.NotConfigured -> SetupHint(
                        configFilePath = state.configFilePath,
                        onTest = viewModel::testConnection,
                        onLink = viewModel::startPhoneLink,
                        focusRequester = firstDeviceFocusRequester,
                        menuFocusRequester = menuFocusRequester,
                    )

                    is SmartHomeStatus.Error -> if (state.devices.isEmpty()) {
                        SetupHint(
                            configFilePath = state.configFilePath,
                            onTest = viewModel::testConnection,
                        onLink = viewModel::startPhoneLink,
                            focusRequester = firstDeviceFocusRequester,
                            menuFocusRequester = menuFocusRequester,
                            error = status.message,
                        )
                    } else {
                        // Короткий збій опитування: останні стани лишаються, у шапці — помилка.
                        DeviceGrid(state.devices, state.hidden.size, firstDeviceFocusRequester, gridUpFocusRequester, viewModel::toggle, { menuFor = it }, { hiddenOpen = true }, focusAfterHide, { focusAfterHide = null })
                    }

                    else -> DeviceGrid(state.devices, state.hidden.size, firstDeviceFocusRequester, gridUpFocusRequester, viewModel::toggle, { menuFor = it }, { hiddenOpen = true }, focusAfterHide, { focusAfterHide = null })
                }
            }
        }
        Notice(
            message = state.message,
            modifier = Modifier.align(Alignment.BottomCenter),
            onShown = viewModel::clearMessage,
        )
        menuFor?.let { device ->
            DeviceMenu(
                device = device,
                hiddenCount = state.hidden.size,
                onHide = {
                    val room = state.devices.filter { it.room == device.room }
                    val i = room.indexOf(device)
                    focusAfterHide = (room.getOrNull(i + 1) ?: room.getOrNull(i - 1) ?: state.devices.firstOrNull { it != device })?.entityId
                    menuFor = null
                    viewModel.hide(device)
                },
                onShowHidden = { menuFor = null; hiddenOpen = true },
                onDismiss = { menuFor = null },
            )
        }
        if (hiddenOpen && state.hidden.isNotEmpty()) {
            HiddenPanel(state.hidden, onShow = viewModel::unhide, onShowAll = { hiddenOpen = false; viewModel.unhideAll() }, onDismiss = { hiddenOpen = false })
        }
        tv?.takeIf { tvOpen }?.let { state -> TvPanel(state, onWake = { viewModel.wakeTv(); tvOpen = false }, onVolume = viewModel::toggleTvVolume, onDismiss = { tvOpen = false }) }
        val link by viewModel.link.collectAsStateWithLifecycle()
        val linkStatus by viewModel.linkStatus.collectAsStateWithLifecycle()
        link?.let { url ->
            PhoneQrDialog(
                title = stringResource(R.string.fsmarthome_link_title),
                url = url.ifEmpty { null },
                lines = listOf(
                    stringResource(R.string.fsmarthome_link_line_scan),
                    stringResource(R.string.fsmarthome_link_line_password),
                ),
                status = when (val s = linkStatus) {
                    HaLinkStatus.Waiting -> null
                    HaLinkStatus.Opened -> stringResource(R.string.fsmarthome_link_opened)
                    HaLinkStatus.Done -> stringResource(R.string.fsmarthome_link_done)
                    is HaLinkStatus.Failed -> stringResource(R.string.fsmarthome_link_failed, s.message)
                },
                statusOk = linkStatus == HaLinkStatus.Done,
                onDismiss = viewModel::closePhoneLink,
            )
        }
    }
}

/**
 * Голосова команда: системне розпізнавання (`ACTION_RECOGNIZE_SPEECH`) віддає текст, а далі
 * фраза йде в Assist Home Assistant. Власного мікрофона й дозволу RECORD_AUDIO не просимо —
 * запис робить системний розпізнавач.
 */
@Composable
private fun VoiceButton(
    onPhrase: (String) -> Unit,
    onUnavailable: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val recognizer = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val phrase = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
        onPhrase(phrase)
    }

    val prompt = stringResource(R.string.fsmarthome_voice_prompt)
    com.likhtar.home.core.designsystem.ProtoButton(
        label = stringResource(R.string.fsmarthome_voice),
        icon = com.likhtar.home.core.designsystem.R.drawable.ic_solar_mic,
        onClick = {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
            // Розпізнавача може не бути (наприклад, у збірці без сервісів Google).
            try {
                recognizer.launch(intent)
            } catch (e: ActivityNotFoundException) {
                onUnavailable()
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun statusText(status: SmartHomeStatus, devices: List<SmartDevice>): String = when (status) {
    SmartHomeStatus.NotConfigured -> stringResource(CoreR.string.smarthome_not_configured)
    SmartHomeStatus.Connecting -> stringResource(R.string.fsmarthome_connecting)
    is SmartHomeStatus.Connected -> {
        val on = devices.count { it.isControllable && it.isOn }
        listOfNotNull(
            "Home Assistant",
            pluralStringResource(CoreR.plurals.smarthome_devices, status.deviceCount, status.deviceCount),
            if (on > 0) stringResource(R.string.fsmarthome_on_count, on) else null,
        ).joinToString(" · ")
    }
    is SmartHomeStatus.Error -> status.message
}

@Composable
private fun SetupHint(
    configFilePath: String,
    onTest: () -> Unit,
    onLink: () -> Unit,
    focusRequester: FocusRequester,
    menuFocusRequester: FocusRequester,
    error: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        error?.let {
            Text(text = it, style = LikhtarType.Body1, color = LikhtarColors.Live)
        }
        Note(
            stringResource(R.string.fsmarthome_setup_phone),
        )
        Note(
            stringResource(R.string.fsmarthome_setup_manual, configFilePath),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LikhtarButton(
                label = stringResource(R.string.fsmarthome_connect_phone),
                onClick = onLink,
                primary = true,
                modifier = Modifier
                    .focusRequester(focusRequester)
                    .focusDirections { up = menuFocusRequester },
            )
            LikhtarButton(
                label = stringResource(R.string.fsmarthome_test_connection),
                onClick = onTest,
                modifier = Modifier.focusDirections { up = menuFocusRequester },
            )
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(
        text = text,
        style = LikhtarType.Body2,
        color = LikhtarColors.TextTertiary,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(LikhtarDimens.CornerMedium))
            .background(LikhtarColors.SurfaceAlt)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}

@Composable
private fun DeviceGrid(
    devices: List<SmartDevice>,
    hiddenCount: Int,
    firstDeviceFocusRequester: FocusRequester,
    upFocusRequester: FocusRequester,
    onToggle: (SmartDevice) -> Unit,
    onMenu: (SmartDevice) -> Unit,
    onShowHidden: () -> Unit,
    focusTo: String?,
    onFocused: () -> Unit,
) {
    if (devices.isEmpty()) {
        Note(stringResource(if (hiddenCount > 0) R.string.fsmarthome_all_hidden else R.string.fsmarthome_no_devices))
        if (hiddenCount > 0) {
            LikhtarButton(
                label = stringResource(R.string.fsmarthome_show_hidden, hiddenCount),
                onClick = onShowHidden,
                primary = true,
                modifier = Modifier.padding(top = 10.dp).focusRequester(firstDeviceFocusRequester).focusDirections { up = upFocusRequester },
            )
        }
        return
    }
    // Кімнатами, як у HA; без кімнати — «Інше» в кінці (мапер уже так відсортував).
    // Прототип: кожна кімната — темне «приміщення» колонкою, у якому горить справжнє
    // світло: люстра — пляма зі стелі, підсвітка — тепло знизу, стрічка — смуга по низу.
    val rooms = devices.groupBy { it.room }.toList()
    val first = devices.first()
    val target = remember { FocusRequester() }
    LaunchedEffect(focusTo, devices) {
        if (focusTo == null || devices.none { it.entityId == focusTo }) return@LaunchedEffect
        // Діалог ще закривається — його вікно забрало б запит фокуса.
        kotlinx.coroutines.delay(200)
        runCatching { target.requestFocus() }
        onFocused()
    }
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
    ) {
        items(rooms, key = { it.first ?: "" }) { (room, inRoom) ->
            var expanded by androidx.compose.runtime.saveable.rememberSaveable(room) { mutableStateOf(false) }
            var justExpanded by remember { mutableStateOf(false) }
            val folded = !expanded && inRoom.size > ROOM_LIMIT + 1
            val shown = if (folded) inRoom.take(ROOM_LIMIT) else inRoom
            val afterMore = remember { FocusRequester() }
            Room(
                title = room ?: stringResource(if (rooms.size > 1) R.string.fsmarthome_room_other else R.string.fsmarthome_room_devices),
                lamps = inRoom.filter { it.kind == SmartDeviceKind.LIGHT || (it.lamp() == Lamp.STRIP && it.isControllable) },
                width = if (rooms.size <= 3) ((864 - 36) / 3).dp else 276.dp,
                modifier = Modifier.fillParentMaxHeight(),
            ) {
                itemsIndexed(shown, key = { _, d -> d.entityId }) { i, device ->
                    DeviceCard(
                        device = device,
                        onClick = { onToggle(device) },
                        onLongClick = { onMenu(device) },
                        modifier = Modifier
                            .then(if (device === first) Modifier.focusRequester(firstDeviceFocusRequester) else Modifier)
                            .then(if (i == 0) Modifier.focusDirections { up = upFocusRequester } else Modifier)
                            .then(if (i == ROOM_LIMIT) Modifier.focusRequester(afterMore) else Modifier)
                            .then(if (device.entityId == focusTo) Modifier.focusRequester(target) else Modifier),
                    )
                }
                if (folded) {
                    item(key = "more") {
                        MoreCard(inRoom.size - ROOM_LIMIT) { expanded = true; justExpanded = true }
                    }
                }
            }
            // «Ще N» зник з-під фокуса — фокус на першу з розгорнутих плиток, а не в нікуди.
            LaunchedEffect(justExpanded) {
                if (justExpanded) {
                    androidx.compose.runtime.withFrameNanos { }
                    runCatching { afterMore.requestFocus() }
                    justExpanded = false
                }
            }
        }
    }
}

/** Скільки плиток кімната показує одразу; більше — за «Ще N» (великий HA — сотні сенсорів). */
private const val ROOM_LIMIT = 8

/** Як світить пристрій у кімнаті: люстра — зі стелі, стрічка — смугою, решта — знизу. */
private enum class Lamp { CEILING, FLOOR, STRIP }

private fun SmartDevice.lamp(): Lamp {
    // Спершу значок з HA — його людина ставить сама й однаково будь-якою мовою; назва —
    // запасний шлях для пристроїв без значка.
    val i = icon.orEmpty()
    when {
        "ceiling" in i || "chandelier" in i -> return Lamp.CEILING
        "led-strip" in i || "string-lights" in i -> return Lamp.STRIP
        // Лише однозначні значки: «mdi:desk-lamp» на LED-стрічці робив її торшером.
        "floor-lamp" in i -> return Lamp.FLOOR
    }
    val n = name.lowercase()
    return when {
        "люстр" in n || "ceiling" in n || "стел" in n -> Lamp.CEILING
        "стрічк" in n || "strip" in n || "led" in n -> Lamp.STRIP
        else -> Lamp.FLOOR
    }
}

/**
 * Кімната (.room прототипу): 552×720 px, --deep з тонкою рамкою, скруглення 28 px; назва 30 px
 * і показники моно 20 px; світло ввімкнених ламп — статичні градієнти, що наростають за .9s.
 */
@Composable
private fun Room(
    title: String,
    lamps: List<SmartDevice>,
    width: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier
            .width(width)
            .clip(shape)
            .background(LikhtarColors.BackgroundDeep)
            .border(0.75.dp, LikhtarColors.Faint, shape),
    ) {
        lamps.forEachIndexed { i, lampDevice ->
            val lit by androidx.compose.animation.core.animateFloatAsState(if (lampDevice.isOn) 1f else 0f, androidx.compose.animation.core.tween(900), label = "lamp")
            val kind = lampDevice.lamp()
            // «Підсвітка принтера» — правіше (--x: 75 % у прототипі), щоб дві плями не злились.
            val x = if (kind == Lamp.FLOOR && lamps.count { it.lamp() == Lamp.FLOOR } > 1 && i > 0) 0.75f else 0.5f
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = lit }
                    .drawBehind {
                        when (kind) {
                            Lamp.CEILING -> {
                                // radial 70 % × 62 % у (50 %, −6 %): .42 → .12 на 55 % → 0.
                                val c = androidx.compose.ui.geometry.Offset(size.width * 0.5f, -size.height * 0.06f)
                                val rx = size.width * 0.7f
                                val ry = size.height * 0.62f
                                scale(rx / ry, 1f, c) {
                                    drawCircle(Brush.radialGradient(0f to SmartHomeColors.Ceiling.copy(alpha = 0.42f), 0.55f to LikhtarColors.Amber.copy(alpha = 0.12f), 1f to Color.Transparent, center = c, radius = ry), ry, c)
                                }
                            }
                            Lamp.FLOOR -> {
                                // radial 80 % × 46 % у (x, 108 %): .36 → .10 на 55 % → 0.
                                val c = androidx.compose.ui.geometry.Offset(size.width * x, size.height * 1.08f)
                                val rx = size.width * 0.8f
                                val ry = size.height * 0.46f
                                scale(rx / ry, 1f, c) {
                                    drawCircle(Brush.radialGradient(0f to SmartHomeColors.FloorLamp.copy(alpha = 0.36f), 0.55f to LikhtarColors.Amber.copy(alpha = 0.1f), 1f to Color.Transparent, center = c, radius = ry), ry, c)
                                }
                            }
                            Lamp.STRIP -> {
                                // 0deg: --glow 5 px, далі .30 → .06 на 180 px → 0 на 260 px.
                                val h = size.height
                                val px = 1f / h
                                drawRect(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        1f - 130.dp.toPx() * px to Color.Transparent,
                                        1f - 90.dp.toPx() * px to LikhtarColors.Amber.copy(alpha = 0.06f),
                                        1f - 2.5.dp.toPx() * px to SmartHomeColors.Strip.copy(alpha = 0.3f),
                                        1f - 2.5.dp.toPx() * px to LikhtarColors.Glow,
                                        1f to LikhtarColors.Glow,
                                    ),
                                )
                            }
                        }
                    },
            )
        }
        Column {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.padding(start = 15.dp, end = 15.dp, top = 15.dp, bottom = 15.dp),
            ) {
                Text(
                    title,
                    style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, fontSize = 15.sp),
                    color = Color.White,
                    maxLines = 1,
                )
            }
            // Своя прокрутка в кімнаті: показників буває більше, ніж влазить у висоту екрана.
            androidx.compose.foundation.lazy.LazyColumn(
                verticalArrangement = Arrangement.spacedBy(11.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(top = 3.dp, bottom = 15.dp),
                content = content,
            )
        }
    }
}

/**
 * Пристрій (.dev прототипу): 130 px заввишки, значок 44 px, назва 27 px і стан 22 px. Увімкнене —
 * теплий відсвіт і бурштин; застереження — червоне; фокус — тепла біла плитка з кільцем.
 */
@Composable
private fun DeviceCard(
    device: SmartDevice,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warn = device.warning
    val lit = device.isOn && !warn
    val shape = RoundedCornerShape(10.dp)
    FocusableSurface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
            .height(65.dp)
            .then(
                if (lit) Modifier.drawBehind {
                    drawRoundRect(
                        Brush.radialGradient(listOf(SmartHomeColors.Halo.copy(alpha = 0.25f), Color.Transparent), center = center, radius = size.width * 0.6f),
                        topLeft = androidx.compose.ui.geometry.Offset(-20.dp.toPx(), -14.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(size.width + 40.dp.toPx(), size.height + 28.dp.toPx()),
                    )
                } else Modifier,
            )
            .focusGlow(10.dp),
        shape = shape,
        focusedScale = 1.03f,
        background = if (lit) SmartHomeColors.LitTile.copy(alpha = 0.72f) else LikhtarColors.ShadeWarm.copy(alpha = 0.62f),
        focusedBackground = LikhtarColors.Paper,
        borderColor = if (lit) LikhtarColors.Glow.copy(alpha = 0.22f) else LikhtarColors.Paper.copy(alpha = 0.06f),
        instantFill = true,
    ) { focused ->
        val ink = LikhtarColors.Background
        val stateColor = when {
            focused -> ink
            warn -> SmartHomeColors.Fault
            lit -> LikhtarColors.Glow
            else -> LikhtarColors.TextDim
        }
        val iconTint = when {
            focused && lit -> LikhtarColors.AmberOnPaper
            focused -> ink
            warn -> SmartHomeColors.Fault
            lit -> LikhtarColors.Glow
            else -> LikhtarColors.TextPrimary.copy(alpha = 0.45f)
        }
        Box(Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                modifier = Modifier.fillMaxSize().padding(horizontal = 13.dp),
            ) {
                DeviceIcon(device, iconTint)
                Column(Modifier.weight(1f)) {
                    Text(
                        text = device.name,
                        style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, fontSize = 13.5.sp),
                        color = if (focused) ink else LikhtarColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = device.readableState?.replace("µg/m³", stringResource(R.string.fsmarthome_unit_ugm3))?.replace("μg/m³", stringResource(R.string.fsmarthome_unit_ugm3)) ?: stringResource(
                            when {
                                device.kind == SmartDeviceKind.SCENE -> CoreR.string.smarthome_scene
                                device.isOn -> CoreR.string.smarthome_on
                                else -> CoreR.string.smarthome_off
                            },
                        ),
                        style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 11.5.sp),
                        color = stateColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
                device.extra?.let {
                    Text(text = it, style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Mono, fontSize = 11.5.sp), color = stateColor, maxLines = 1)
                }
            }
            device.progress?.let { done ->
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(Color.White.copy(alpha = 0.16f)),
                ) {
                    Box(Modifier.fillMaxWidth(done.coerceIn(0f, 1f)).fillMaxSize().background(LikhtarColors.Amber))
                }
            }
            FocusRing(focused, 10.dp)
        }
    }
}

@Composable
private fun DeviceIcon(device: SmartDevice, tint: Color) {
    val icon = when {
        device.warning -> DsR.drawable.ic_solar_danger
        device.lamp() == Lamp.STRIP -> DsR.drawable.ic_solar_bulb_bolt
        device.kind == SmartDeviceKind.LIGHT -> DsR.drawable.ic_solar_bulb
        device.kind == SmartDeviceKind.PRINTER -> DsR.drawable.ic_solar_printer
        device.kind == SmartDeviceKind.SENSOR -> DsR.drawable.ic_solar_widget
        device.domain == "fan" || "очисн" in device.name.lowercase() || "purif" in device.name.lowercase() -> DsR.drawable.ic_solar_wind
        else -> DsR.drawable.ic_solar_power
    }
    androidx.tv.material3.Icon(androidx.compose.ui.res.painterResource(icon), null, tint = tint, modifier = Modifier.size(22.dp))
}

/** «Ще N» — у тій самій формі, що плитка, щоб кімната не ламалась. */
@Composable
private fun MoreCard(count: Int, onClick: () -> Unit) {
    FocusableSurface(
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp).fillMaxWidth().height(44.dp).focusGlow(10.dp),
        shape = RoundedCornerShape(10.dp),
        focusedScale = 1.03f,
        background = LikhtarColors.ShadeWarm.copy(alpha = 0.4f),
        focusedBackground = LikhtarColors.Paper,
        borderColor = LikhtarColors.Paper.copy(alpha = 0.06f),
        instantFill = true,
    ) { focused ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                stringResource(R.string.fsmarthome_more, count),
                style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, fontSize = 13.sp),
                color = if (focused) LikhtarColors.Background else LikhtarColors.TextDim,
            )
            FocusRing(focused, 10.dp)
        }
    }
}

/** Довге OK на плитці: сховати з Ліхтаря; є сховане — і повернути його. Як меню групи ТВ Ефіру. */
@Composable
private fun DeviceMenu(
    device: SmartDevice,
    hiddenCount: Int,
    onHide: () -> Unit,
    onShowHidden: () -> Unit,
    onDismiss: () -> Unit,
) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val top = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        runCatching { top.requestFocus() }
    }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onDismiss, width = 460.dp, side = true) {
        Text(device.name, style = LikhtarType.SectionTitle, color = LikhtarColors.TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(24.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MarkOption(MarkOptionSpec(MarkIcon.HIDE, res.getString(R.string.fsmarthome_hide), res.getString(R.string.fsmarthome_hide_hint), onHide), Modifier.focusRequester(top))
            if (hiddenCount > 0) {
                MarkOption(MarkOptionSpec(MarkIcon.OK, res.getString(R.string.fsmarthome_show_hidden, hiddenCount), res.getString(R.string.fsmarthome_show_hidden_hint), onShowHidden), Modifier)
            }
        }
    }
}

/** «Показати сховане»: OK повертає одне, перший пункт — усе разом. */
@Composable
private fun HiddenPanel(
    hidden: List<SmartDevice>,
    onShow: (SmartDevice) -> Unit,
    onShowAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val res = androidx.compose.ui.platform.LocalResources.current
    val top = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        androidx.compose.runtime.withFrameNanos { }
        runCatching { top.requestFocus() }
    }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onDismiss, width = 460.dp, side = true) {
        Text(stringResource(R.string.fsmarthome_hidden_title), style = LikhtarType.SectionTitle, color = LikhtarColors.TextPrimary)
        Spacer(Modifier.height(24.dp))
        androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            item(key = "all") {
                MarkOption(MarkOptionSpec(MarkIcon.OK, res.getString(R.string.fsmarthome_unhide_all), res.getString(R.string.fsmarthome_unhide_hint), onShowAll), Modifier.focusRequester(top))
            }
            items(hidden, key = { it.entityId }) { device ->
                val hint = listOfNotNull(device.room, device.readableState).joinToString(" · ").ifEmpty { res.getString(R.string.fsmarthome_unhide_hint) }
                MarkOption(MarkOptionSpec(null, device.name, hint) { onShow(device) }, Modifier)
            }
        }
    }
}

/** Панель розумного дому Google TV (компонент заставки dreamx): улюблені пристрої з Google Home. */
private fun googleHomeIntent(): Intent =
    Intent("com.google.android.libraries.tv.smarthome.intent.action.OPEN_SMART_HOME")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

/** Лаунчер Google TV увімкнено: без нього панель «Дім» не бачить акаунта. */
private fun googleTvLauncherEnabled(context: android.content.Context): Boolean =
    runCatching { context.packageManager.getApplicationInfo(GOOGLE_TV_LAUNCHER, 0).enabled }.getOrDefault(false)

private const val GOOGLE_TV_LAUNCHER = "com.google.android.apps.tv.launcherx"


/**
 * Бічна панель «Телевізор» (HDMI-CEC з приставки): хто в мережі, увімкнути ТВ і перемкнути на
 * приставку, гучність пульта — через ТВ/аудіосистему чи фіксована.
 */
@Composable
private fun TvPanel(
    state: com.likhtar.home.core.data.CecState,
    onWake: () -> Unit,
    onVolume: () -> Unit,
    onDismiss: () -> Unit,
) {
    val first = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
    com.likhtar.home.core.designsystem.LikhtarDialog(onDismiss = onDismiss, width = 420.dp, side = true) {
        Text(
            stringResource(R.string.fsmarthome_tv),
            style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontSize = 22.sp),
            color = Color.White,
        )
        val names = state.devices.map {
            when (it.type) {
                com.likhtar.home.core.data.CEC_TV -> stringResource(R.string.fsmarthome_tv_device_tv)
                com.likhtar.home.core.data.CEC_AUDIO_SYSTEM -> stringResource(R.string.fsmarthome_tv_device_audio)
                else -> it.name
            }
        }
        Text(
            stringResource(R.string.fsmarthome_tv_devices, names.joinToString(", ")),
            style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 13.sp),
            color = LikhtarColors.TextDim,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            com.likhtar.home.core.designsystem.LikhtarButton(
                label = stringResource(R.string.fsmarthome_tv_wake),
                onClick = onWake,
                primary = true,
                modifier = Modifier.fillMaxWidth().focusRequester(first),
            )
            com.likhtar.home.core.designsystem.LikhtarButton(
                label = stringResource(
                    if (state.volumeControl) R.string.fsmarthome_tv_volume_on else R.string.fsmarthome_tv_volume_off,
                ),
                onClick = onVolume,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(R.string.fsmarthome_tv_volume_note),
                style = androidx.compose.ui.text.TextStyle(fontFamily = LikhtarType.Body, fontSize = 12.sp),
                color = LikhtarColors.TextDim,
            )
        }
    }
}
