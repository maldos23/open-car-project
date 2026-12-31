package org.opencarproject.launcher.core.model

import kotlinx.serialization.Serializable

/**
 * DTOs / data models shared by all layers.
 *
 * They are "shape carriers" (DTOs): they contain no business logic or references
 * to Android, so domain and JVM tests can use them without coupling.
 */

/** A grid cell (row, column). Also reused as `span` (height, width). */
@Serializable
data class Cell(val row: Int, val column: Int)

/** Grid dimensions in number of cells. */
@Serializable
data class GridSpec(val columns: Int, val rows: Int)

/** Item offered in the picker panel: a system widget or an app. */
@Serializable
data class CatalogItem(
    val kind: CatalogItemKind,
    /** Stable identifier: "package/class" (widget) or "package/activity" (app). */
    val key: String,
    val title: String,
    val packageName: String,
    val description: String = "",
    /** Initial size suggested by the widget (rows × columns); `null` = the default. */
    val suggestedSpan: Cell? = null,
)

/** Item already placed on the desktop. */
@Serializable
data class PlacedItem(
    /** Stable, unique identity of the placed instance (see [Companion.identity]). */
    val id: String,
    val kind: CatalogItemKind,
    /** Source component: "package/class" (widget) or "package/activity" (app). */
    val componentKey: String,
    /** Native appWidgetId for [CatalogItemKind.WIDGET] (`-1`: restored from a backup, still without its widget); `-1` for apps. */
    val widgetId: Int = -1,
    val cell: Cell,
    val span: Cell,
    val title: String,
    val packageName: String,
) {
    companion object {
        /**
         * Builds the stable identity of a placed instance. Widgets are
         * distinguished by their `appWidgetId` (two instances of the same provider can coexist);
         * apps, by their component (an app is placed only once).
         */
        fun identity(kind: CatalogItemKind, componentKey: String, widgetId: Int): String =
            when (kind) {
                CatalogItemKind.WIDGET -> "widget-$widgetId"
                CatalogItemKind.APP -> "app-$componentKey"
                // Built-in modules: a single instance per type.
                else -> "${kind.name.lowercase()}-$componentKey"
            }
    }
}

/** Something just removed that can still be put back. */
sealed interface Removal {
    /** A card, with the cell and size it had. */
    data class Card(val item: PlacedItem) : Removal

    /** A shortcut of the bottom bar, with the position it had on its [side]. */
    data class DockShortcut(val side: DockSide, val componentKey: String, val index: Int) : Removal
}

/** Launcher settings (persisted separately from the layout). */
@Serializable
data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Rain, snow or possible ice coming in the forecast: a line in the weather pill and an alert on the island. */
    val weatherWarnings: Boolean = false,
    /** With [ThemeMode.AUTO], turning the headlights on also makes the theme dark (off for cars that keep them always on). */
    val themeFollowsHeadlights: Boolean = true,
    /** Hides the system status and navigation bars (revealed by swiping from the edge). */
    val fullscreen: Boolean = false,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.AUTO,
    val weatherPosition: WeatherPosition = WeatherPosition.LEFT,
    val background: BackgroundStyle = BackgroundStyle.SOLID,
    /** ARGB of the [BackgroundStyle.SOLID] background; null = the theme surface. */
    val backgroundColor: Int? = null,
    /** Light particles over the gradient background. */
    val gradientParticles: Boolean = true,
    /** Speed scene (car/rocket) on the side opposite the weather; excludes centered weather. */
    val speedScene: Boolean = true,
    val speedSource: SpeedSource = SpeedSource.GPS,
    /** Above this speed the car turns into a rocket. */
    val rocketKmh: Int = 90,
    /** The speedometer turns red above [assistSpeedLimitKmh], with or without the [DriverAssist.SPEED] alert. */
    val speedAlert: Boolean = false,
    /** The whole screen takes off when the car reaches [ultraTakeoffKmh]. */
    val ultraTakeoff: Boolean = false,
    val ultraTakeoffKmh: Int = 120,
    /** Circle showing the speed inside the top scene. */
    val showSpeedDial: Boolean = true,
    val speedDialStyle: SpeedDialStyle = SpeedDialStyle.CIRCLE,
    /** Spot of the speedometer when it is alone, without the scene; `null` = opposite the weather. */
    val speedDialPosition: WeatherPosition? = null,
    val speedUnit: SpeedUnit = SpeedUnit.AUTO,
    val vehicleShape: VehicleShape = VehicleShape.CAR,
    val vehicleColor: VehicleColor = VehicleColor.RED,
    val sceneTheme: SceneTheme = SceneTheme.CITY,
    val timeFormat: TimeFormat = TimeFormat.SYSTEM,
    val appMenuStyle: AppMenuStyle = AppMenuStyle.BOTTOM_SHEET,
    val accentColor: AccentColor = AccentColor.BLUE,
    val dockIconSize: DockIconSize = DockIconSize.MEDIUM,
    /** Label under the icon of desktop apps (icon only by default). */
    val showAppLabels: Boolean = false,
    /** Long press doesn't open the home screen's edit mode. */
    val lockLayout: Boolean = false,
    /** Decorative animations at full frame rate instead of the lighter ~12 fps. */
    val smoothAnimations: Boolean = false,
    /** Shortcuts ("package/activity") on each side of the bottom bar, in order. */
    val dockLeftApps: List<String> = emptyList(),
    val dockRightApps: List<String> = emptyList(),
    /** Items hidden by the user (everything visible by default). */
    val hiddenElements: Set<DockElement> = emptySet(),
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    /** Zoom of the whole UI (1 = device density). */
    val uiScale: Float = 1f,
    /** Size of the app menu icons relative to the default. */
    val menuIconScale: Float = 1f,
    /** Neon glow on the screen edges following turns, acceleration and braking. */
    val motionGlow: Boolean = false,
    /** Multiplies the measured motion before thresholds (calibration for each car/sensor). */
    val motionGlowSensitivity: Float = 1f,
    /** How softly the glow glides between directions (0 = snappy, 1 = very soft). */
    val motionGlowSmoothness: Float = 0.5f,
    val motionGlowColor: GlowColor = GlowColor.ACCENT,
    /** Where the glow reads turns from. */
    val motionSource: MotionSource = MotionSource.SENSORS_AND_GPS,
    val moduleShape: ModuleShape = ModuleShape.ROUNDED,
    /** Corner radius of the module cards, in dp. */
    val moduleCornerDp: Int = 12,
    val assistantStyle: AssistantStyle = AssistantStyle.GOOGLE_ANIMATED,
    /** Colored halo and border around the assistant pill. */
    val assistantGlow: Boolean = true,
    /** Bar at the bottom of the home screen that shows the climate for a few seconds when it changes. */
    val climateBar: Boolean = false,
    /** The climate bar floats over every app, not only Home (needs "display over other apps"). */
    val climateBarEverywhere: Boolean = false,
    /** The climate bar stays docked at the bottom over every app, which are resized above it (wm overscan, root adb). */
    val climateBarDocked: Boolean = false,
    /** What the centre of the docked bar can show; none counts as [BarView.CLIMATE]. */
    val barViews: Set<BarView> = setOf(BarView.CLIMATE),
    /** The docked bar's climate view has buttons for what the car accepts: defoggers, A/C, AUTO, recirculation. */
    val barClimateButtons: Boolean = false,
    /** Turn signals from the OBD adapter, at [turnSignalsPlace]. */
    val barTurnSignals: Boolean = false,
    /** Gear lever's position from the OBD adapter, at [leverPlace]. */
    val barGearLever: Boolean = false,
    /** Chosen spots; read [leverPlace] and [turnSignalsPlace] instead. */
    val leverPosition: LeverPosition = LeverPosition.BOTTOM_RIGHT,
    val turnSignalsPosition: TurnSignalsPosition = TurnSignalsPosition.BOTTOM,
    val gearStyle: GearStyle = GearStyle.PLATE,
    val islandPosition: IslandPosition = IslandPosition.TOP,
    /** A connected phone (Android Auto / CarPlay) also takes the top bar's place, which stops its weather updates and the decorative animations. */
    val phoneCoversTopBar: Boolean = false,
    /** The user turned the stereo's own AC popup off here; the launcher keeps it off. */
    val hideNativeAcPopup: Boolean = false,
    /** Door/trunk/hood alert drawn by the launcher over every app instead of the stereo's own. */
    val launcherDoorAlert: Boolean = false,
    /** The launcher's volume pill over every app when the volume changes (the stereo's bar still shows). */
    val launcherVolumeIndicator: Boolean = false,
    val volumePosition: VolumePosition = VolumePosition.BOTTOM,
    val volumeSize: VolumeSize = VolumeSize.MEDIUM,
    /** How long the volume indicator stays on screen after the last change. */
    val volumeShowMs: Int = 2_500,
    /** Driver assists turned on; each one speaks over every app (needs "display over other apps" and GPS). */
    val driverAssists: Set<DriverAssist> = emptySet(),
    /** Speed the [DriverAssist.SPEED] assist warns above, in km/h. */
    val assistSpeedLimitKmh: Int = 110,
    /** Short tone with each driver assist alert. */
    val assistSound: Boolean = true,
    /** Announces every learned bump, and every curve above its comfortable speed, even if the driver is slowing down. */
    val assistAlways: Boolean = false,
    /** Also warns about the bumps and curves of the downloaded OpenStreetMap map, not only the learned ones. */
    val assistMap: Boolean = false,
    /** Full-screen animation when the car turns on (needs "display over other apps"). */
    val startupAnimation: StartupAnimation = StartupAnimation.OFF,
    /** When the car starts, lowers the volume to [wakeVolumePercent] if it was left louder. */
    val wakeVolume: Boolean = false,
    val wakeVolumePercent: Int = 30,
    /** When the car starts, plays the last music where it was. */
    val wakeMusic: Boolean = false,
    /** The launcher's own back / home / recents bar over the system's (needs its accessibility service). */
    val navBar: Boolean = false,
    /** Color behind the navigation buttons. */
    val navBarBackground: NavBarBackground = NavBarBackground.LAUNCHER,
    /** Drawing of the navigation icons. */
    val navIconStyle: NavIconStyle = NavIconStyle.LINE,
    /** Size of the navigation icons and their touch area. */
    val navIconSize: NavIconSize = NavIconSize.MEDIUM,
    /** Where the navigation buttons sit along the bar. */
    val navBarAlign: NavBarAlign = NavBarAlign.CENTER,
    /** Back goes on the right and recents on the left (closer to a right-hand reach). */
    val navBackOnRight: Boolean = false,
    /** Navigation icons in the accent color. */
    val navBarAccent: Boolean = false,
    /** Optional fourth button, next to recents. */
    val navExtraButton: NavExtraButton = NavExtraButton.NONE,
    /** The navigation icons dim after a few seconds without a touch. */
    val navBarDim: Boolean = false,
    /** Checks GitHub once a day and notifies when a newer release is out. */
    val updateNotify: Boolean = true,
    /** Floating reverse camera + parking radar over any app while in reverse (off = system camera only). */
    val reverseOverlay: Boolean = false,
    /** Camera2 id of the reverse camera (on QF head units the rear input is "1"). */
    val reverseCameraId: String = "1",
    /** Closes the system's own full-screen reverse view so the floating one is visible. */
    val hideSystemReverseView: Boolean = false,
    /** GPU cleanup of the analog reverse video (deinterlace, denoise, sharpen). */
    val reverseCleanImage: Boolean = false,
    /** Strength of the cleanup's noise reduction, 0..1. */
    val reverseDenoise: Float = 0.8f,
    /** Strength of the cleanup's sharpening, 0..1. */
    val reverseSharpness: Float = 0.2f,
    /** Brightness of the cleaned image, 0..1 (0.5 = unchanged). */
    val reverseBrightness: Float = 0.5f,
    /** Contrast of the cleaned image, 0..1 (0.5 = unchanged). */
    val reverseContrast: Float = 0.5f,
    /** Floating music island over other apps while something plays and Home isn't in front. */
    val floatingIsland: Boolean = false,
    /** Lets a tap on the title shrink the floating island to a bubble (off = always expanded). */
    val floatingIslandShrink: Boolean = false,
    /** Where the floating island was left, as fractions (0..1) of the room it can move in. */
    val floatingIslandX: Float = 0.5f,
    val floatingIslandY: Float = 0f,
    /** Music bars (widget, island, bubble) follow the audio actually playing; needs the mic permission. */
    val musicReactiveBars: Boolean = false,
    /** Package the "Maps (embedded)" module runs; empty = the default navigation app. */
    val embeddedMapApp: String = "",
    /** Resolution (% of the card) the embedded app draws at; lower costs less on weak GPUs. */
    val embeddedMapScale: Int = 100,
) {
    /** The bar docked over every app: it only exists as the climate bar floating over them. */
    val bottomBar: Boolean get() = climateBar && climateBarEverywhere && climateBarDocked

    /** Without the docked bar, the same side of the top. */
    val leverPlace: LeverPosition
        get() = if (bottomBar) leverPosition
        else if (leverPosition.left) LeverPosition.TOP_LEFT else LeverPosition.TOP_RIGHT

    /** Next to the lever only if there is one, and at the bottom only with the docked bar. */
    val turnSignalsPlace: TurnSignalsPosition
        get() = when {
            turnSignalsPosition == TurnSignalsPosition.WITH_LEVER && barGearLever -> TurnSignalsPosition.WITH_LEVER
            turnSignalsPosition == TurnSignalsPosition.TOP_LEFT || turnSignalsPosition == TurnSignalsPosition.TOP_RIGHT -> turnSignalsPosition
            bottomBar -> TurnSignalsPosition.BOTTOM
            barGearLever -> TurnSignalsPosition.WITH_LEVER
            else -> TurnSignalsPosition.TOP_RIGHT
        }

    /** The gear lever is at that side of Home's top bar. */
    fun leverOnTop(left: Boolean): Boolean = barGearLever && leverPlace.top && leverPlace.left == left

    /** The turn signals are at that side of Home's top bar; around the lever if it is there too. */
    fun turnSignalsOnTop(left: Boolean): Boolean = barTurnSignals && when (turnSignalsPlace) {
        TurnSignalsPosition.WITH_LEVER -> leverOnTop(left)
        TurnSignalsPosition.TOP_LEFT -> left
        TurnSignalsPosition.TOP_RIGHT -> !left
        TurnSignalsPosition.BOTTOM -> false
    }

    /** Home's top bar has the turn signals or the gear lever at that side. */
    fun carSignalsOnTop(left: Boolean): Boolean = leverOnTop(left) || turnSignalsOnTop(left)

    /** The docked bar can show the speed: from the GPS, or the car with [SpeedSource.OBD]. */
    val barHasSpeed: Boolean get() = bottomBar && BarView.SPEED in barViews

    /** The speed is measured by GPS, and the weather is the one where the car is. */
    val barUsesLocation: Boolean get() = barHasSpeed || bottomBar && BarView.WEATHER in barViews
}

/** Current weather for the dock. */
data class Weather(
    /** Always in °C: the unit is applied on display, so changing it needs no new request. */
    val celsius: Double,
    val condition: WeatherCondition,
    /** Day/night as reported at fetch time; prefer `WeatherSchedule.isDay` with the sun times. */
    val isDay: Boolean,
    /** City resolved by the system geocoder; `null` if unavailable. */
    val city: String?,
    /** Today's sunrise and sunset there (Unix seconds), to tell day from night at any later time. */
    val sunriseSeconds: Long? = null,
    val sunsetSeconds: Long? = null,
    /** Where it was fetched, to refetch once the car has moved far enough. */
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    /** When it was fetched (Unix milliseconds): old forecasts say so, and don't warn. */
    val fetchedAtMs: Long = 0,
    /** Today's and tomorrow's hours, past ones included; empty if the service didn't send them. */
    val hours: List<HourForecast> = emptyList(),
)

/** One hour of the forecast. */
data class HourForecast(
    val timeSeconds: Long,
    val celsius: Double,
    val condition: WeatherCondition,
    /** Freezing rain or drizzle: it turns to ice as it lands. */
    val freezing: Boolean,
    /** Chance of rain or snow; null if unknown. */
    val chancePercent: Int?,
    /** Rain and melted snow fallen during the hour before [timeSeconds]. */
    val precipitationMm: Double,
)

/** Something in the forecast worth a warning, [inHours] from now (0: less than half an hour). */
data class WeatherWarning(val kind: WeatherWarningKind, val atSeconds: Long, val inHours: Int)

/** Device connected to the hotspot (only visible if the launcher is a system app). */
data class HotspotClient(val name: String?, val ip: String?, val mac: String?)

/**
 * Full definition of the layout persisted in DataStore.
 *
 * Columns are stored in "half cells" ([columnScale] = 2): an app takes 1 column (half a
 * cell, 2 fit per cell) and everything else takes twice that. Layouts saved earlier lack the
 * field (it defaults to 1) and [toFineColumns] converts them without moving anything.
 */
@Serializable
data class LayoutDefinition(
    val grid: GridSpec = GridSpec(columns = 6, rows = 4),
    val items: List<PlacedItem> = emptyList(),
    val columnScale: Int = 1,
    /**
     * Widgets taken off the home screen that can still be put back: their `appWidgetId`s are kept
     * until the undo expires. Saved with the layout so that, if the process dies meanwhile, the next
     * start releases them.
     */
    val removedWidgetIds: List<Int> = emptyList(),
) {
    /** Converts a whole-cell layout to half cells (idempotent). */
    fun toFineColumns(): LayoutDefinition {
        if (columnScale == COLUMN_SCALE) return this
        val factor = COLUMN_SCALE / columnScale.coerceAtLeast(1)
        return copy(
            grid = grid.copy(columns = grid.columns * factor),
            items = items.map {
                it.copy(
                    cell = it.cell.copy(column = it.cell.column * factor),
                    span = it.span.copy(column = it.span.column * factor),
                )
            },
            columnScale = COLUMN_SCALE,
        )
    }

    companion object {
        /** Fine columns per visible cell. */
        const val COLUMN_SCALE = 2

        private const val PKG = "org.opencarproject.launcher"

        private fun builtin(kind: CatalogItemKind, key: String, title: String, cell: Cell, span: Cell) =
            PlacedItem(
                id = PlacedItem.identity(kind, key, -1),
                kind = kind,
                componentKey = key,
                cell = cell,
                span = span,
                title = title,
                packageName = PKG,
            )

        /** Head-unit main menu on first launch: navigation + player + notifications. */
        val DEFAULT = LayoutDefinition(
            items = listOf(
                builtin(CatalogItemKind.MAP, BuiltinKeys.MAP, "Navegación", Cell(0, 0), Cell(4, 3)),
                builtin(CatalogItemKind.MEDIA, BuiltinKeys.MEDIA, "Reproductor", Cell(0, 3), Cell(2, 3)),
                builtin(CatalogItemKind.NOTIFICATIONS, BuiltinKeys.NOTIFICATIONS, "Notificaciones", Cell(2, 3), Cell(2, 3)),
            ),
        ).toFineColumns()
    }
}

/** Component keys of the built-in modules (shared by the catalog and the default layout). */
object BuiltinKeys {
    const val MAP = "builtin/map"
    const val MEDIA = "builtin/media"
    const val NOTIFICATIONS = "builtin/notifications"
    const val CLIMATE = "builtin/climate"
    const val EMBEDDED_MAP = "builtin/embedded_map"
    const val WEATHER = "builtin/weather"
    const val TACHOMETER = "builtin/tachometer"
    const val CAR_STATUS = "builtin/car_status"
}

/**
 * Immutable UI state of the launcher (single source of truth for the screen).
 * Not serialized: it is the live state derived from layout + catalog + interaction.
 */
data class LauncherUiState(
    val grid: GridSpec = GridSpec(columns = 6, rows = 4),
    val items: List<PlacedItem> = emptyList(),
    val catalog: List<CatalogItem> = emptyList(),
    val layoutMode: LayoutMode = LayoutMode.NORMAL,
    val panelState: PanelState = PanelState.CLOSED,
    val dragPhase: DragPhase = DragPhase.IDLE,
    val activeItemId: String? = null,
    val previewCell: Cell? = null,
    val previewSpan: Cell? = null,
)
