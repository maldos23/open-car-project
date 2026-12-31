package org.opencarproject.launcher.presentation.launcher

import android.text.format.DateFormat
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.platform.LocalLayoutDirection
import org.opencarproject.launcher.core.model.TimeFormat
import org.opencarproject.launcher.core.pure.DockSlot
import org.opencarproject.launcher.core.pure.PhonePlacement
import org.opencarproject.launcher.presentation.common.StatusBarSpeedometer
import org.opencarproject.launcher.presentation.widget.bar.LEVER_ARROW
import org.opencarproject.launcher.presentation.widget.bar.CarSignalsGroup
import org.opencarproject.launcher.presentation.navbar.StatusBarTouch
import org.opencarproject.launcher.core.model.IslandPosition
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.offset
import android.graphics.Rect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.delay
import org.opencarproject.launcher.data.source.AppScreensSource
import org.opencarproject.launcher.presentation.common.undoTimeoutMs
import org.opencarproject.launcher.presentation.common.UndoBar
import org.opencarproject.launcher.core.model.Removal
import org.opencarproject.launcher.presentation.common.SceneHeight
import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.absoluteOffset
import org.opencarproject.launcher.presentation.common.rememberAmbientFloat
import org.opencarproject.launcher.R
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import org.opencarproject.launcher.core.util.requestUninstall
import org.opencarproject.launcher.data.embed.EmbedSlot
import org.opencarproject.launcher.data.embed.EmbeddedAppSession
import org.opencarproject.launcher.data.source.PhoneLinkSource
import org.opencarproject.launcher.presentation.common.AmbientClockEffect
import org.opencarproject.launcher.presentation.common.MotionGlowOverlay
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AppBlocking
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.opencarproject.launcher.core.model.AppMenuStyle
import org.opencarproject.launcher.core.model.BackgroundStyle
import org.opencarproject.launcher.core.model.CatalogItem
import org.opencarproject.launcher.core.model.MotionSource
import org.opencarproject.launcher.core.model.CatalogItemKind
import org.opencarproject.launcher.core.model.DockElement
import org.opencarproject.launcher.core.model.DockSide
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.LayoutDefinition
import org.opencarproject.launcher.core.model.LayoutMode
import org.opencarproject.launcher.core.model.TemperatureUnit
import org.opencarproject.launcher.core.model.WeatherPosition
import org.opencarproject.launcher.core.pure.IslandGap
import org.opencarproject.launcher.core.pure.IslandSpot
import org.opencarproject.launcher.core.pure.MissingApps
import org.opencarproject.launcher.core.pure.SpeedUnits
import org.opencarproject.launcher.core.pure.TopBarSides
import org.opencarproject.launcher.core.model.PanelState
import org.opencarproject.launcher.core.ui.theme.Dimens
import org.opencarproject.launcher.data.widget.LauncherAppWidgetHost
import org.opencarproject.launcher.presentation.common.ClockText
import org.opencarproject.launcher.presentation.common.AssistantButton
import org.opencarproject.launcher.presentation.common.DockFavorites
import org.opencarproject.launcher.presentation.common.slotWidth
import org.opencarproject.launcher.presentation.common.HotspotIndicator
import org.opencarproject.launcher.presentation.common.VehicleIndicators
import org.opencarproject.launcher.presentation.common.rememberVehicleSignals
import org.opencarproject.launcher.presentation.common.MatchSystemBarsInDialog
import org.opencarproject.launcher.presentation.common.SignalIndicator
import org.opencarproject.launcher.presentation.common.SpeedScene
import org.opencarproject.launcher.presentation.common.StandaloneSpeedometer
import org.opencarproject.launcher.presentation.common.ScreenTakeoff
import org.opencarproject.launcher.presentation.common.TakeoffLight
import org.opencarproject.launcher.presentation.common.TakeoffSpace
import org.opencarproject.launcher.presentation.common.UltraSpeedEffect
import org.opencarproject.launcher.presentation.common.activeSpeedAlertKmh
import org.opencarproject.launcher.presentation.common.takingOff
import org.opencarproject.launcher.presentation.common.VolumeButton
import org.opencarproject.launcher.presentation.common.WeatherIndicator
import org.opencarproject.launcher.data.source.LauncherNotificationListener
import org.opencarproject.launcher.data.source.MediaSessionSource
import org.opencarproject.launcher.presentation.drawer.AppDrawerSheet
import org.opencarproject.launcher.presentation.drawer.AppsPage
import org.opencarproject.launcher.presentation.grid.LocalModuleShape
import org.opencarproject.launcher.presentation.grid.LocalShowAppLabels
import org.opencarproject.launcher.presentation.grid.moduleShapeOf
import org.opencarproject.launcher.presentation.grid.WidgetGrid
import org.opencarproject.launcher.presentation.picker.WidgetPickerPanel
import org.opencarproject.launcher.presentation.settings.SettingsActions
import org.opencarproject.launcher.presentation.settings.SettingsCategory
import org.opencarproject.launcher.presentation.settings.SettingsDevice
import org.opencarproject.launcher.presentation.settings.SettingsScreen
import org.opencarproject.launcher.presentation.widget.IslandCompactHeight
import org.opencarproject.launcher.presentation.widget.IslandMinWidth
import org.opencarproject.launcher.presentation.widget.NotificationIsland
import org.opencarproject.launcher.presentation.widget.ClimateBar
import org.opencarproject.launcher.presentation.widget.ClimateOverlay
import org.opencarproject.launcher.data.source.BackupFiles
import org.opencarproject.launcher.data.source.ClimateSource
import org.opencarproject.launcher.data.source.UpdateSource
import org.opencarproject.launcher.presentation.widget.NotificationsCard
import org.opencarproject.launcher.presentation.widget.PhoneProjection
import kotlinx.coroutines.launch

/**
 * Root screen of the launcher with native Material 3 components (Scaffold + top bar
 * with `FilledTonalIconButton`), grid and picker panel.
 */
@Composable
fun LauncherScreen(
    viewModel: LauncherViewModel,
    widgetHost: LauncherAppWidgetHost?,
    /** Opens the settings on this page (back from the restart that applies a language or zoom). */
    initialSettingsCategory: SettingsCategory? = null,
    /** Settings page on screen, null when they close. */
    onSettingsPageShown: (SettingsCategory?) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var drawerOpen by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(initialSettingsCategory != null) }
    // "Test" in settings: they step aside while the glow plays its demo, then come back.
    var glowDemo by remember { mutableStateOf(false) }
    var settingsCategory by rememberSaveable { mutableStateOf(initialSettingsCategory) }
    SideEffect { onSettingsPageShown(if (settingsOpen) settingsCategory ?: SettingsCategory.APPEARANCE else null) }
    // A new page starts at its top; the open one keeps its position while the settings are closed.
    val settingsList = rememberSaveable(settingsCategory, saver = LazyListState.Saver) { LazyListState() }
    var notificationsOpen by rememberSaveable { mutableStateOf(false) }
    // Free room in the top bar: the island never covers its side elements nor a centered speedometer.
    var islandSpot by remember { mutableStateOf(IslandSpot()) }
    // Side of the bar a shortcut is being added to (null = picker closed).
    var dockPickerSide by remember { mutableStateOf<DockSide?>(null) }
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val gridError by viewModel.gridError.collectAsStateWithLifecycle()
    // The media session is always observed: the island announces song changes even if the
    // player card is not on the home screen.
    val appContext = LocalContext.current
    DisposableEffect(appContext) {
        MediaSessionSource.start(appContext)
        onDispose { MediaSessionSource.stop() }
    }

    // Permissions at startup in a single request (Android doesn't allow two dialogs at once):
    // phone state (4G/5G in the signal) and approximate location (dock weather).
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { /* cada módulo re-evalúa su permiso al volver (rememberOnResume) */ }
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        val missing = STARTUP_PERMISSIONS.filter {
            context.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) permissionLauncher.launch(missing.toTypedArray())
    }

    // Asked again on every opening, but the last answer stays: their settings are there at once.
    var settingsDevice by remember { mutableStateOf(SettingsDevice()) }
    var nativeAcPopup by remember { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(settingsOpen) {
        if (!settingsOpen) return@LaunchedEffect
        launch { settingsDevice = SettingsDevice.load(context) }
        ClimateSource.nativePopup(context).collect { nativeAcPopup = it }
    }

    // On the home screen "back" does nothing: without this Android sends the launcher to the background and
    // reveals the previous app. It is registered first so the following ones (editing, apps page)
    // take priority when they apply.
    BackHandler(enabled = true) { }
    // "Back" ends editing.
    BackHandler(enabled = state.layoutMode == LayoutMode.EDIT) { viewModel.toggleEditMode() }

    // Embedded app sessions outlive their card; close the map's once no such card is left.
    val hasEmbeddedMap = state.items.any { it.kind == CatalogItemKind.EMBEDDED_MAP }
    LaunchedEffect(hasEmbeddedMap) { if (!hasEmbeddedMap) EmbeddedAppSession.release(EmbedSlot.MAP) }
    // A connected phone (Android Auto / CarPlay) takes the grid's place between the bars.
    val phoneConnected by PhoneLinkSource.projecting.collectAsStateWithLifecycle()
    val showPhone = phoneConnected && state.layoutMode == LayoutMode.NORMAL
    val phoneCoversTopBar = showPhone && settings.phoneCoversTopBar
    LaunchedEffect(showPhone) { PhoneLinkSource.shownOnHome.value = showPhone }

    // Decorative loops tick together on one low-rate clock (see AmbientClock). Under a phone that
    // covers nearly everything they freeze: each tick redraws the whole window.
    // Nor behind the settings, except for the assistant buttons drawn on their bars page.
    val hiddenBySettings = settingsOpen && settingsCategory != SettingsCategory.BARS
    // They also rest while nobody uses the screen and no music plays.
    val musicPlaying by remember { MediaSessionSource.nowPlaying.map { it?.isPlaying == true }.distinctUntilChanged() }
        .collectAsStateWithLifecycle(false)
    if (!phoneCoversTopBar && !hiddenBySettings) AmbientClockEffect(smooth = settings.smoothAnimations, playing = musicPlaying)

    // Ultra speed: the whole screen takes off. Never over the phone's screen, while editing or
    // behind the settings; one of those showing up cuts it short.
    val takeoff = remember { ScreenTakeoff() }
    val canTakeOff = settings.ultraTakeoff && !showPhone && !settingsOpen && state.layoutMode == LayoutMode.NORMAL
    if (settings.ultraTakeoff) {
        UltraSpeedEffect(takeoff, settings.speedSource, settings.ultraTakeoffKmh) { if (canTakeOff) takeoff.start() }
    }
    LaunchedEffect(canTakeOff) { if (!canTakeOff && !takeoff.isDemo) takeoff.stop() }

    TakeoffSpace(takeoff, mph = SpeedUnits.usesMph(settings.speedUnit, androidx.compose.ui.text.intl.Locale.current.region))
    LauncherBackground(settings.background, particles = settings.gradientParticles, modifier = Modifier.takingOff(takeoff))
    Scaffold(
        modifier = Modifier.takingOff(takeoff),
        containerColor = if (settings.background == BackgroundStyle.SOLID) settings.backgroundColor?.let(::Color) ?: MaterialTheme.colorScheme.surface else Color.Transparent,
        // With a transparent background Material doesn't know which content color to use: it is set to the theme's.
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) { padding ->
        val swipeMenu = settings.appMenuStyle == AppMenuStyle.SWIPE_PAGE
        val pagerState = rememberPagerState(initialPage = HOME_PAGE) { 2 }
        val scope = rememberCoroutineScope()
        val apps = remember(state.catalog) { state.catalog.filter { it.kind == CatalogItemKind.APP } }
        val missingApps = remember(state.catalog, state.items, settings.dockLeftApps, settings.dockRightApps) {
            val placed = state.items.filter { it.kind == CatalogItemKind.APP }.map { it.componentKey }
            MissingApps.of(placed + settings.dockLeftApps + settings.dockRightApps, state.catalog) { AppScreensSource.exists(context, it) }
        }
        val launchFromMenu = { app: CatalogItem ->
            viewModel.onLaunchApp(app.key)
            drawerOpen = false
            // When returning to the launcher, the home screen is shown, not the list.
            scope.launch { pagerState.scrollToPage(HOME_PAGE) }
            Unit
        }
        val openApps: () -> Unit = {
            if (swipeMenu) scope.launch { pagerState.animateScrollToPage(APPS_PAGE) } else drawerOpen = true
        }
        LaunchedEffect(swipeMenu) { pagerState.scrollToPage(HOME_PAGE) }
        // Home button: closes sheets and returns to the home-screen page.
        LaunchedEffect(Unit) {
            viewModel.homePressed.collect {
                drawerOpen = false
                settingsOpen = false
                notificationsOpen = false
                if (pagerState.currentPage != HOME_PAGE) pagerState.animateScrollToPage(HOME_PAGE)
            }
        }
        BackHandler(enabled = swipeMenu && pagerState.currentPage == APPS_PAGE) {
            scope.launch { pagerState.animateScrollToPage(HOME_PAGE) }
        }

        val density = LocalDensity.current
        var dockWidth by remember { mutableIntStateOf(0) }
        var dockHeight by remember { mutableIntStateOf(0) }
        // Everything on each side of the dock, shortcuts included.
        var dockLeft by remember { mutableIntStateOf(0) }
        var dockRight by remember { mutableIntStateOf(0) }
        // While the phone shows, the island takes the assistant's place in the dock whenever it has something.
        var islandShown by remember { mutableStateOf(false) }
        val statusBar = padding.calculateTopPadding()
        // Under the phone's screen the speedometer goes up, to the status bar, and the lever down.
        val speedInStatusBar = showPhone && PhonePlacement.speedInStatusBar(settings, statusBar.value)
        val climateFloating by ClimateOverlay.active.collectAsStateWithLifecycle()
        val leverMoves = showPhone && PhonePlacement.hasLever(settings)
        val leverInBar = leverMoves && settings.bottomBar && climateFloating
        val leverSlot = if (leverMoves && !leverInBar) leverSlotIn(settings, padding) else null
        val topBar = if (showPhone) PhonePlacement.topBar(settings, speedInStatusBar, leverInBar || leverSlot != null) else settings
        // Behind the settings, which don't reach the status bar, it goes back to its usual place.
        val islandInStatusBar = settings.islandPosition == IslandPosition.STATUS_BAR && statusBar > 0.dp && !settingsOpen &&
            // One of them at a time: the island has the dock.
            !speedInStatusBar &&
            // Taller than the status bar, it would cover the top of the phone.
            (!showPhone || statusBar >= IslandCompactHeight)
        val islandAtBottom = !islandInStatusBar && (showPhone || settings.islandPosition == IslandPosition.BOTTOM)
        val islandInDock = islandAtBottom && islandShown
        if (islandInStatusBar) StatusBarTouchEffect(active = islandShown)

        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize().padding(Dimens.ScreenPadding)) {
                val shown = { element: DockElement -> element !in settings.hiddenElements }
                // With no weather and not editing, the top bar would be empty: it collapses.
                AnimatedVisibility(
                    visible = !phoneCoversTopBar &&
                        (shown(DockElement.WEATHER) || topBar.speedScene || topBar.showSpeedDial || topBar.carSignalsOnTop(left = true) || topBar.carSignalsOnTop(left = false) || state.layoutMode == LayoutMode.EDIT),
                    // At once while the phone shows: each step would resize the embedded app.
                    enter = if (showPhone) EnterTransition.None else expandVertically() + fadeIn(),
                    exit = if (showPhone) ExitTransition.None else shrinkVertically() + fadeOut(),
                ) {
                    TopBar(
                        layoutMode = state.layoutMode,
                        showWeather = shown(DockElement.WEATHER),
                        weatherPosition = settings.weatherPosition,
                        settings = topBar,
                        phoneShown = showPhone,
                        temperatureUnit = settings.temperatureUnit,
                        onToggleEdit = viewModel::toggleEditMode,
                        onAdd = viewModel::openPanel,
                        onIslandSpot = { islandSpot = it },
                    )
                }
                // Only the middle content slides: with the "page to the right" menu, swiping
                // left shifts the cards and brings in the app list; the
                // top and bottom bars stay fixed. Without that mode (or while editing) it doesn't slide.
                HorizontalPager(
                    state = pagerState,
                    // Swipes on the phone's screen belong to the phone.
                    userScrollEnabled = swipeMenu && state.layoutMode == LayoutMode.NORMAL && !showPhone,
                    // Swiping a fifth (not half) is enough to change pages: short
                    // gestures while driving.
                    flingBehavior = PagerDefaults.flingBehavior(state = pagerState, snapPositionalThreshold = 0.2f),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                ) { page ->
                    if (page == APPS_PAGE) {
                        if (swipeMenu) {
                            AppsPage(
                                apps = apps,
                                onLaunch = launchFromMenu,
                                iconScale = settings.menuIconScale,
                                onUninstall = { context.requestUninstall(it.packageName) },
                                onBack = { scope.launch { pagerState.animateScrollToPage(HOME_PAGE) } },
                            )
                        }
                    } else {
                        val moduleShape = remember(settings.moduleShape, settings.moduleCornerDp) {
                            moduleShapeOf(settings.moduleShape, settings.moduleCornerDp)
                        }
                        CompositionLocalProvider(
                            LocalShowAppLabels provides settings.showAppLabels,
                            LocalModuleShape provides moduleShape,
                        ) {
                            if (showPhone) PhoneProjection()
                            else WidgetGrid(state = state, widgetHost = widgetHost, viewModel = viewModel, missingApps = missingApps)
                        }
                    }
                }
                // Bottom dock: time, apps | assistant (center, within the driver's reach) |
                // hotspot, signal, volume, notifications, settings.
                // Space for shortcuts: what remains in each half after the fixed elements
                // and half the max width of the assistant pill.
                var leftFixed by remember { mutableIntStateOf(0) }
                var rightFixed by remember { mutableIntStateOf(0) }
                // Measured pill width (widest seen, so rotating hints don't make slots jitter).
                var assistantWidth by remember(settings.assistantStyle, leverSlot != null) { mutableIntStateOf(0) }
                fun capacity(fixedPx: Int): Int = with(density) {
                    val centerReserve = maxOf(
                        if (shown(DockElement.ASSISTANT)) assistantWidth / 2f else 0f,
                        // Always kept where the island is chosen to be, so that shortcuts don't come and go with it.
                        if (islandInDock || leverSlot != null || settings.islandPosition == IslandPosition.BOTTOM) IslandMinWidth.toPx() / 2f else 0f,
                    ) + 16.dp.toPx()
                    val free = dockWidth / 2f - centerReserve - fixedPx - 16.dp.toPx()
                    (free / settings.dockIconSize.slotWidth().toPx()).toInt().coerceAtLeast(0)
                }
                val editing = state.layoutMode == LayoutMode.EDIT
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .onSizeChanged {
                            dockWidth = it.width
                            dockHeight = it.height
                        }
                        // Keeps its height when the assistant leaves: a change would resize the cards or the phone's display.
                        .heightIn(min = if (islandAtBottom || showPhone) with(density) { dockHeight.toDp() } else 0.dp),
                ) {
                    Row(
                        Modifier.align(Alignment.CenterStart).onSizeChanged { dockLeft = it.width }.padding(start = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(Modifier.onSizeChanged { leftFixed = it.width }, verticalAlignment = Alignment.CenterVertically) {
                        DockItem(shown(DockElement.CLOCK) && leverSlot?.clock != false, atOnce = showPhone) {
                            ClockText(timeFormat = settings.timeFormat)
                            Spacer(Modifier.width(20.dp))
                        }
                        DockItem(shown(DockElement.APPS)) {
                            IconButton(onClick = openApps, modifier = Modifier.size(settings.dockIconSize.slotDp.dp)) {
                                Icon(Icons.Rounded.Apps, contentDescription = stringResource(R.string.apps_title), modifier = Modifier.size((settings.dockIconSize.iconDp * 0.8f).dp))
                            }
                        }
                        // Always as wide, so that nothing moves when the car starts to answer.
                        if (leverSlot != null) {
                            Box(Modifier.padding(start = PhonePlacement.DOCK_GAP_DP.dp).width(leverSlot.widthDp.dp), contentAlignment = Alignment.CenterStart) {
                                CarSignalsGroup(settings.copy(gearStyle = leverSlot.style), settings.leverPlace.left, arrowSize = LEVER_ARROW)
                            }
                        }
                        }
                        Spacer(Modifier.width(8.dp))
                        DockFavorites(
                            apps = settings.dockLeftApps,
                            capacity = capacity(leftFixed),
                            size = settings.dockIconSize,
                            editing = editing,
                            plusFirst = false,
                            onLaunch = viewModel::onLaunchApp,
                            onRemove = { viewModel.onDockAppRemove(DockSide.LEFT, it) },
                            onAdd = { dockPickerSide = DockSide.LEFT },
                            missing = missingApps,
                        )
                    }
                    // Fully qualified name: inside the Column the ColumnScope variant would be resolved.
                    androidx.compose.animation.AnimatedVisibility(
                        visible = shown(DockElement.ASSISTANT) && !islandInDock,
                        enter = fadeIn() + scaleIn(initialScale = 0.9f),
                        exit = fadeOut() + scaleOut(targetScale = 0.9f),
                        modifier = Modifier
                            .align(Alignment.Center)
                            // Next to the lever it makes do with what is left.
                            .widthIn(
                                max = if (leverSlot == null) Dp.Unspecified
                                else with(density) { (dockWidth - 2 * maxOf(leftFixed, rightFixed)).toDp() - 64.dp }.coerceAtLeast(AssistantMinWidth),
                            )
                            .onSizeChanged { assistantWidth = maxOf(assistantWidth, it.width) },
                    ) {
                        AssistantButton(style = settings.assistantStyle, showGlow = settings.assistantGlow, onClick = {
                            // System assist session: an overlay like long-press Home, no activity launch,
                            // so it opens fast and the launcher (and its widgets) stays started. The
                            // intent is only the fallback when no default assistant is set.
                            if ((context as? Activity)?.showAssist(null) != true) viewModel.onLaunchAssistant()
                        })
                    }
                    Row(
                        Modifier.align(Alignment.CenterEnd).onSizeChanged { dockRight = it.width }.padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DockFavorites(
                            apps = settings.dockRightApps,
                            capacity = capacity(rightFixed),
                            size = settings.dockIconSize,
                            editing = editing,
                            plusFirst = true,
                            onLaunch = viewModel::onLaunchApp,
                            onRemove = { viewModel.onDockAppRemove(DockSide.RIGHT, it) },
                            onAdd = { dockPickerSide = DockSide.RIGHT },
                            missing = missingApps,
                        )
                        Spacer(Modifier.width(8.dp))
                        Row(Modifier.onSizeChanged { rightFixed = it.width }, verticalAlignment = Alignment.CenterVertically) {
                        // With the bottom bar docked, the tell-tales live there instead.
                        if (!settings.bottomBar) {
                            val vehicle = rememberVehicleSignals()
                            // One R is enough.
                            VehicleIndicators(Modifier.padding(end = 12.dp), vehicle.copy(reverse = vehicle.reverse && !settings.barGearLever))
                        }
                        DockItem(shown(DockElement.HOTSPOT)) {
                            HotspotIndicator()
                            Spacer(Modifier.width(12.dp))
                        }
                        DockItem(shown(DockElement.SIGNAL)) {
                            SignalIndicator()
                            Spacer(Modifier.width(16.dp))
                        }
                        DockItem(shown(DockElement.VOLUME)) {
                            VolumeButton()
                            Spacer(Modifier.width(8.dp))
                        }
                        DockItem(shown(DockElement.NOTIFICATIONS)) {
                            NotificationsButton(onClick = { notificationsOpen = true })
                            Spacer(Modifier.width(8.dp))
                        }
                        IconButton(onClick = { settingsOpen = true }, modifier = Modifier.size(56.dp)) {
                            Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.settings_title), modifier = Modifier.size(30.dp))
                        }
                        }
                    }
                }
            }

            if (speedInStatusBar) {
                StatusBarSpeedometer(settings, statusBar, Modifier.align(Alignment.TopCenter).offset(y = -statusBar))
            }

            // Beside the middle of the dock when one of its sides reaches there.
            val dockSpot = with(density) {
                val width = dockWidth.toFloat()
                IslandGap.spot(0f to width, listOf(0f to dockLeft.toFloat(), width - dockRight to width), null, IslandMinWidth.toPx(), 8.dp.toPx())
            }
            // Notification island where chosen (above everything except the sheets). While the phone shows,
            // never at the top: in the middle of the dock instead, so it doesn't rest on the phone's own top edge.
            val barShowsPlayer by ClimateOverlay.showsPlayer.collectAsStateWithLifecycle(false)
            NotificationIsland(
                modifier = if (islandInStatusBar) {
                    val statusBarPx = with(density) { statusBar.toPx() }
                    Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = -statusBar + ((statusBar - IslandCompactHeight) / 2).coerceAtLeast(0.dp))
                        .onGloballyPositioned {
                            val b = it.boundsInWindow()
                            StatusBarTouch.bounds.value = Rect(b.left.roundToInt(), b.top.roundToInt(), b.right.roundToInt(), minOf(b.bottom, statusBarPx).roundToInt())
                        }
                } else if (islandAtBottom) {
                    val centering = with(density) { (dockHeight.toDp() - IslandCompactHeight) / 2 }.coerceAtLeast(0.dp)
                    Modifier.align(Alignment.BottomCenter).padding(bottom = Dimens.ScreenPadding + centering).absoluteOffset { IntOffset(dockSpot.offset.roundToInt(), 0) }
                } else {
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = if (islandSpot.below) Dimens.ScreenPadding + SceneHeight + 8.dp else 8.dp)
                        .absoluteOffset { IntOffset(islandSpot.offset.roundToInt(), 0) }
                },
                maxWidth = if (islandInStatusBar) {
                    // The clock and the icons keep a quarter at each side.
                    with(density) { (dockWidth / 2).toDp() }
                } else if (islandAtBottom) {
                    with(density) { dockSpot.maxWidth?.toDp() ?: ((dockWidth - 2 * maxOf(dockLeft, dockRight)).toDp() - 16.dp) }
                } else {
                    islandSpot.maxWidth?.let { with(density) { it.toDp() } } ?: Dp.Unspecified
                },
                atBottom = islandAtBottom,
                // There is little room left above it.
                swipe = if (islandInStatusBar) 8.dp else 24.dp,
                onShownChange = { islandShown = it },
                weatherWarnings = settings.weatherWarnings,
                // In the dock it would sit right above the same track.
                ownMusic = !(islandAtBottom && barShowsPlayer),
            )

            // What was just removed can be put back for a few seconds; each removal starts the wait again.
            val removals by viewModel.removals.collectAsStateWithLifecycle()
            val undoMs = undoTimeoutMs(UNDO_REMOVAL_MS)
            LaunchedEffect(removals) {
                if (removals.isNotEmpty()) {
                    delay(undoMs)
                    viewModel.onRemovalsExpired()
                }
            }
            // Kept while the bar fades out, when there is nothing left to undo.
            var lastRemoval by remember { mutableStateOf<Removal?>(null) }
            removals.lastOrNull()?.let { lastRemoval = it }
            // Just above the dock, one over the other so neither hides the other.
            Column(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 104.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnimatedVisibility(
                    visible = removals.isNotEmpty(),
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    UndoBar(
                        text = stringResource(if (lastRemoval is Removal.DockShortcut) R.string.removed_from_bar else R.string.removed_from_home),
                        onUndo = viewModel::onUndoRemoval,
                    )
                }
                // The launcher's own climate popup (unless it floats over every app).
                if (settings.climateBar && !climateFloating) ClimateBar(Modifier.padding(top = 8.dp))
            }

            if (settingsOpen) {
                SettingsScreen(
                    settings = settings,
                    // Settings are in visible cells; the layout uses half cells.
                    grid = state.grid.copy(columns = state.grid.columns / LayoutDefinition.COLUMN_SCALE),
                    gridError = gridError,
                    device = settingsDevice,
                    nativeAcPopup = nativeAcPopup,
                    category = settingsCategory,
                    onCategoryChange = { settingsCategory = it },
                    list = settingsList,
                    onDismiss = { settingsOpen = false },
                    actions = SettingsActions(
                        onChange = viewModel::onSettingsChange,
                        onWeatherPositionChange = viewModel::onWeatherPositionChange,
                        onSpeedDialPositionChange = viewModel::onSpeedDialPositionChange,
                        onSpeedSceneChange = viewModel::onSpeedSceneChange,
                        onRocketKmhChange = viewModel::onRocketKmhChange,
                        onUltraTakeoffKmhChange = viewModel::onUltraTakeoffKmhChange,
                        onUltraTakeoffTest = {
                            // Unlike the glow's demo, it lands on the home screen, not back in settings.
                            settingsOpen = false
                            scope.launch { pagerState.scrollToPage(HOME_PAGE) }
                            takeoff.start(demoKmh = settings.ultraTakeoffKmh)
                        },
                        onUiScaleChange = viewModel::onUiScaleChange,
                        onMenuIconScaleChange = viewModel::onMenuIconScaleChange,
                        onMotionGlowSensitivityChange = viewModel::onMotionGlowSensitivityChange,
                        onMotionGlowSmoothnessChange = viewModel::onMotionGlowSmoothnessChange,
                        onMotionGlowTest = {
                            settingsOpen = false
                            glowDemo = true
                        },
                        onElementVisibilityChange = viewModel::onElementVisibilityChange,
                        onLockLayoutChange = viewModel::onLockLayoutChange,
                        onEditHome = {
                            settingsOpen = false
                            scope.launch { pagerState.scrollToPage(HOME_PAGE) }
                            viewModel.enterEditMode()
                        },
                        onGridChange = { viewModel.onGridChange(it.copy(columns = it.columns * LayoutDefinition.COLUMN_SCALE)) },
                        onNativeAcPopupChange = { show ->
                            ClimateSource.setNativePopup(context, show)
                            viewModel.onSettingsChange { it.copy(hideNativeAcPopup = !show) }
                        },
                        currentBackup = {
                            viewModel.currentBackup(UpdateSource.currentVersion(context), BackupFiles.device, System.currentTimeMillis())
                        },
                        onRestoreBackup = { viewModel.restoreBackup(it, BackupFiles.device) },
                    ),
                )
            }

            if (notificationsOpen) {
                NotificationsSheet(onDismiss = { notificationsOpen = false })
            }

            dockPickerSide?.let { side ->
                AppDrawerSheet(
                    apps = apps,
                    iconScale = settings.menuIconScale,
                    title = stringResource(if (side == DockSide.LEFT) R.string.dock_add_left else R.string.dock_add_right),
                    onLaunch = {
                        viewModel.onDockAppAdd(side, it.key)
                        dockPickerSide = null
                    },
                    onDismiss = { dockPickerSide = null },
                )
            }

            val brokenShortcut by viewModel.brokenShortcut.collectAsStateWithLifecycle()
            if (brokenShortcut != null) {
                BrokenShortcutDialog(onRemove = viewModel::onBrokenShortcutRemove, onDismiss = viewModel::onBrokenShortcutDismiss)
            }

            if (!swipeMenu && drawerOpen) {
                AppDrawerSheet(
                    apps = apps,
                    onLaunch = launchFromMenu,
                    onDismiss = { drawerOpen = false },
                    iconScale = settings.menuIconScale,
                    onUninstall = { context.requestUninstall(it.packageName) },
                )
            }

            AnimatedVisibility(
                visible = state.panelState == PanelState.OPEN,
                enter = slideInVertically { it },
                exit = slideOutVertically { it },
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                WidgetPickerPanel(
                    catalog = state.catalog,
                    onSelect = viewModel::onAddItem,
                    onClose = viewModel::closePanel,
                )
            }
        }
    }
    TakeoffLight(takeoff, onEnd = takeoff::stop)
    // Over everything (true screen edges, not the Scaffold's inset box) but above an opaque
    // navigation bar/taskbar, which would hide the braking glow; draw-only.
    if (settings.motionGlow || glowDemo) {
        MotionGlowOverlay(
            sensitivity = settings.motionGlowSensitivity,
            smoothness = settings.motionGlowSmoothness,
            useSensors = settings.motionSource == MotionSource.SENSORS_AND_GPS,
            color = settings.motionGlowColor.argb?.let(::Color) ?: MaterialTheme.colorScheme.primary,
            demo = glowDemo,
            onDemoEnd = {
                glowDemo = false
                settingsOpen = true
            },
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        )
    }
}

private fun WeatherPosition.alignment(): Alignment = when (this) {
    WeatherPosition.LEFT -> Alignment.CenterStart
    WeatherPosition.CENTER -> Alignment.Center
    WeatherPosition.RIGHT -> Alignment.CenterEnd
}

/**
 * Top bar: weather on the left, center or right (configurable); ✓ and + on the
 * right only while editing (entered via long press). The island appears above, centered
 * or beside a centered speedometer.
 */
@Composable
private fun TopBar(
    layoutMode: LayoutMode,
    showWeather: Boolean,
    weatherPosition: WeatherPosition,
    settings: LauncherSettings,
    phoneShown: Boolean,
    temperatureUnit: TemperatureUnit,
    onToggleEdit: () -> Unit,
    onAdd: () -> Unit,
    onIslandSpot: (IslandSpot) -> Unit,
) {
    // Bounds of the side elements (root x), so the island stays in the free room.
    val sides = remember { mutableStateMapOf<String, Pair<Float, Float>>() }
    var bar by remember { mutableStateOf(0f to 0f) }
    val density = LocalDensity.current
    fun Modifier.side(key: String) = onGloballyPositioned { sides[key] = it.boundsInRoot().let { b -> b.left to b.right } }
    val spot = with(density) { IslandGap.spot(bar, sides.values, sides["dial"], IslandMinWidth.toPx(), 8.dp.toPx()) }
    LaunchedEffect(spot) { onIslandSpot(spot) }
    // Without the bar (collapsed), nothing limits the island.
    DisposableEffect(Unit) { onDispose { onIslandSpot(IslandSpot()) } }

    Box(
        // Same bottom margin as top (ScreenPadding), so the weather is centered between edge and cards.
        Modifier
            .fillMaxWidth()
            // Under the phone's screen it can't grow with what arrives late: that would resize the embedded app.
            .heightIn(min = if (phoneShown) SceneHeight + Dimens.ScreenPadding else 48.dp)
            .padding(bottom = Dimens.ScreenPadding)
            .onGloballyPositioned { bar = it.boundsInRoot().let { b -> b.left to b.right } },
        contentAlignment = Alignment.Center,
    ) {
        // On the right, it shifts while editing so it doesn't sit under ✓ and +.
        val editEndPadding by animateDpAsState(
            if (weatherPosition == WeatherPosition.RIGHT && layoutMode == LayoutMode.EDIT) 120.dp else 0.dp,
            label = "weatherPad",
        )
        AnimatedVisibility(
            showWeather,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(weatherPosition.alignment())
                .padding(horizontal = 8.dp)
                .padding(end = editEndPadding)
                .side("weather"),
        ) {
            WeatherIndicator(unit = temperatureUnit, showWarnings = settings.weatherWarnings)
        }
        // Next to whatever is on its side. Unmeasured, its place is unknown: it waits a frame.
        for (left in listOf(true, false)) if (settings.carSignalsOnTop(left)) key(left) {
            var width by remember { mutableIntStateOf(0) }
            val name = if (left) "car left" else "car right"
            CarSignalsGroup(
                settings,
                left,
                Modifier
                    .align(Alignment.CenterStart)
                    .offset {
                        // The right one makes way for the left one, never both for each other.
                        val others = sides.filterKeys { it != name && (!left || it != "car right") }.values
                        val margin = 8.dp.toPx()
                        val room = bar.first + margin to bar.second - margin
                        IntOffset((TopBarSides.beside(room, others, width.toFloat(), left, 2 * margin) - bar.first).roundToInt(), 0)
                    }
                    .onSizeChanged { width = it.width }
                    .graphicsLayer { alpha = if (width == 0) 0f else 1f }
                    .side(name),
            )
            DisposableEffect(Unit) { onDispose { sides.remove(name) } }
        }
        // Speed scene on the side opposite the weather (never when the weather is centered).
        val sceneOnRight = weatherPosition == WeatherPosition.LEFT
        val sceneEndPadding by animateDpAsState(
            if (sceneOnRight && layoutMode == LayoutMode.EDIT) 120.dp else 0.dp,
            label = "scenePad",
        )
        // Without the scene, the speedometer goes alone in its own spot.
        val dialPosition = TopBarSides.speedometer(settings.speedDialPosition, weatherPosition)
        val dialEndPadding by animateDpAsState(
            if (dialPosition == WeatherPosition.RIGHT && layoutMode == LayoutMode.EDIT) 120.dp else 0.dp,
            label = "dialPad",
        )
        val dialShown = !settings.speedScene && settings.showSpeedDial
        val sceneShown = settings.speedScene && weatherPosition != WeatherPosition.CENTER
        LaunchedEffect(dialShown, sceneShown) {
            if (!dialShown) sides.remove("dial")
            if (!sceneShown) sides.remove("scene")
        }
        AnimatedVisibility(
            visible = dialShown,
            // At once under the phone's screen, as the bar itself: until it ends, it keeps its height.
            enter = if (phoneShown) EnterTransition.None else fadeIn() + scaleIn(initialScale = 0.8f),
            exit = if (phoneShown) ExitTransition.None else fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier
                .align(dialPosition.alignment())
                .padding(horizontal = 8.dp)
                .padding(end = dialEndPadding)
                .side("dial"),
        ) {
            StandaloneSpeedometer(
                style = settings.speedDialStyle,
                source = settings.speedSource,
                rocketKmh = settings.rocketKmh,
                alertKmh = settings.activeSpeedAlertKmh,
                mph = SpeedUnits.usesMph(settings.speedUnit, androidx.compose.ui.text.intl.Locale.current.region),
            )
        }
        AnimatedVisibility(
            visible = sceneShown,
            enter = if (phoneShown) EnterTransition.None else fadeIn(),
            exit = if (phoneShown) ExitTransition.None else fadeOut(),
            modifier = Modifier
                .align(if (sceneOnRight) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(horizontal = 8.dp)
                .padding(end = sceneEndPadding)
                .side("scene"),
        ) {
            SpeedScene(
                source = settings.speedSource,
                rocketKmh = settings.rocketKmh,
                alertKmh = settings.activeSpeedAlertKmh,
                vehicle = settings.vehicleShape,
                color = Color(settings.vehicleColor.argb),
                theme = settings.sceneTheme,
                showDial = settings.showSpeedDial,
                dialStyle = settings.speedDialStyle,
                mph = SpeedUnits.usesMph(settings.speedUnit, androidx.compose.ui.text.intl.Locale.current.region),
            )
        }
        AnimatedVisibility(
            visible = layoutMode == LayoutMode.EDIT,
            enter = fadeIn() + slideInHorizontally { it / 2 },
            exit = fadeOut() + slideOutHorizontally { it / 2 },
            modifier = Modifier.align(Alignment.CenterEnd).side("edit"),
        ) {
            Row {
                FilledTonalIconButton(onClick = onToggleEdit) {
                    Icon(imageVector = Icons.Rounded.Check, contentDescription = stringResource(R.string.edit_done))
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalIconButton(onClick = onAdd) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = stringResource(R.string.add))
                }
            }
        }
    }
}

/** Room for the gear lever in Home's dock; null if there is none. */
@Composable
private fun leverSlotIn(settings: LauncherSettings, padding: PaddingValues): DockSlot? {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val width = with(density) { LocalWindowInfo.current.containerSize.width.toDp() } -
        padding.calculateLeftPadding(direction) - padding.calculateRightPadding(direction) - Dimens.ScreenPadding * 2
    val h24 = settings.timeFormat == TimeFormat.H24 || settings.timeFormat == TimeFormat.SYSTEM && DateFormat.is24HourFormat(LocalContext.current)
    val fontScale = density.fontScale.coerceAtLeast(1f)
    return PhonePlacement.dockSlot(
        dockDp = width.value,
        iconDp = if (DockElement.APPS in settings.hiddenElements) 0f else settings.dockIconSize.slotDp.toFloat(),
        // The widest it gets, with the date below, and the space after it.
        clockDp = if (DockElement.CLOCK in settings.hiddenElements) 0f else (if (h24) 100 else 140) * fontScale + 20,
        style = settings.gearStyle,
        arrows = PhonePlacement.arrowsAroundLever(settings),
        fontScale = fontScale,
    )
}

/** The assistant's icon and the start of its text. */
private val AssistantMinWidth = 120.dp

/** Lets the island be touched in the status bar while Home is in front with nothing open over it. */
@Composable
private fun StatusBarTouchEffect(active: Boolean) {
    val view = LocalView.current
    val focused = LocalWindowInfo.current.isWindowFocused
    DisposableEffect(view, active && focused) {
        val root = view.rootView
        if (active && focused) StatusBarTouch.target.value = root
        // Only its own: after a restart, the new Home is already there when the old one goes.
        onDispose { StatusBarTouch.target.compareAndSet(root, null) }
    }
}

private val STARTUP_PERMISSIONS = listOf(
    Manifest.permission.READ_PHONE_STATE,
    Manifest.permission.ACCESS_COARSE_LOCATION,
)

/** Dock item that enters/exits by collapsing horizontally, or [atOnce]: neighbors adjust on their own. */
@Composable
private fun DockItem(visible: Boolean, atOnce: Boolean = false, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = if (atOnce) EnterTransition.None else fadeIn() + expandHorizontally(),
        exit = if (atOnce) ExitTransition.None else fadeOut() + shrinkHorizontally(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) { content() }
    }
}

/** A shortcut whose app can't be opened: explains why and offers to remove it. */
@Composable
private fun BrokenShortcutDialog(onRemove: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.AppBlocking, contentDescription = null) },
        title = { Text(stringResource(R.string.app_missing)) },
        text = {
            MatchSystemBarsInDialog()
            Text(stringResource(R.string.app_missing_desc))
        },
        confirmButton = {
            Button(onClick = onRemove, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.app_missing_remove)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) { Text(stringResource(R.string.close)) }
        },
    )
}

/** Dock bell with the total notification count in a badge. */
@Composable
private fun NotificationsButton(onClick: () -> Unit) {
    // Collected here so a new notification only recomposes the bell, not the whole screen.
    val count = LauncherNotificationListener.notifications.collectAsStateWithLifecycle().value.size
    IconButton(onClick = onClick, modifier = Modifier.size(56.dp)) {
        BadgedBox(
            badge = {
                if (count > 0) Badge { Text(if (count > 99) stringResource(R.string.badge_overflow) else "$count") }
            },
        ) {
            Icon(
                imageVector = Icons.Rounded.Notifications,
                contentDescription = if (count > 0) stringResource(R.string.notifications_count, count) else stringResource(R.string.notifications),
                modifier = Modifier.size(30.dp),
            )
        }
    }
}

/** Sheet with all notifications (same module as the home-screen card). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationsSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        MatchSystemBarsInDialog()
        NotificationsCard(Modifier.fillMaxWidth().fillMaxHeight(0.8f).padding(horizontal = 12.dp))
    }
}

/** Time to put back a card or shortcut after removing it. */
private const val UNDO_REMOVAL_MS = 6_000L

/** Horizontal pager pages: the apps to the right of the home screen. */
private const val HOME_PAGE = 0
private const val APPS_PAGE = 1

/**
 * Background layer behind everything: animated gradient (theme and accent tones) or, with the
 * system wallpaper, faint scrims top and bottom so bars and text are legible over the photo.
 */
@Composable
private fun LauncherBackground(style: BackgroundStyle, particles: Boolean, modifier: Modifier = Modifier) {
    when (style) {
        BackgroundStyle.SOLID -> Unit
        BackgroundStyle.GRADIENT -> {
            val scheme = MaterialTheme.colorScheme
            val drift by rememberAmbientFloat(0f, 1f, 20_000, reverse = true)
            val c1 = scheme.surface
            val c2 = androidx.compose.ui.graphics.lerp(scheme.surface, scheme.primaryContainer, 0.75f)
            val c3 = androidx.compose.ui.graphics.lerp(scheme.surface, scheme.tertiaryContainer, 0.6f)
            val rise by rememberAmbientFloat(0f, 1f, 30_000)
            val glow = scheme.onSurface
            Box(
                modifier.fillMaxSize().drawBehind {
                    drawRect(
                        Brush.linearGradient(
                            listOf(c2, c1, c3),
                            start = Offset(size.width * drift, 0f),
                            end = Offset(size.width * (1f - drift), size.height),
                        ),
                    )
                    // Light particles that rise slowly and twinkle (stable positions per index).
                    if (particles) for (i in 0 until PARTICLES) {
                        val seedX = particleHash(i, 1)
                        val speed = 0.4f + particleHash(i, 2) * 0.6f
                        val y = (1f - ((particleHash(i, 3) + rise * speed) % 1f)) * size.height
                        val x = seedX * size.width + kotlin.math.sin((rise * 6f + i) * 2f) * 12f
                        val twinkle = 0.5f + 0.5f * kotlin.math.sin(rise * 120f * speed + i)
                        val r = (1.5f + particleHash(i, 4) * 3.5f) * density
                        // Soft halo (radial gradient) + core.
                        drawCircle(
                            Brush.radialGradient(listOf(glow.copy(alpha = 0.18f * twinkle), Color.Transparent), center = Offset(x, y), radius = r * 4f),
                            radius = r * 4f,
                            center = Offset(x, y),
                        )
                        drawCircle(glow.copy(alpha = 0.25f + 0.35f * twinkle), radius = r, center = Offset(x, y))
                    }
                },
            )
        }
        // Scrim behind the bars in the theme's surface color: the bar text uses onSurface,
        // so it stays readable in light theme too (a black scrim made it dark on dark).
        BackgroundStyle.WALLPAPER -> {
            val scrim = MaterialTheme.colorScheme.surface
            Box(
                modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        0f to scrim.copy(alpha = 0.45f),
                        0.18f to Color.Transparent,
                        0.8f to Color.Transparent,
                        1f to scrim.copy(alpha = 0.55f),
                    ),
                ),
            )
        }
    }
}

private const val PARTICLES = 46

/** Stable pseudo-random 0..1 per index, so each particle keeps its trajectory. */
private fun particleHash(i: Int, seed: Int): Float {
    var x = i * 374761393 + seed * 668265263
    x = (x xor (x ushr 13)) * 1274126177
    return ((x xor (x ushr 16)) and 0x7FFFFFFF) / 2147483647f
}
