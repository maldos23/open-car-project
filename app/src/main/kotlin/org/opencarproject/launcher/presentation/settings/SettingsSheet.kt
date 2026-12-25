package org.opencarproject.launcher.presentation.settings

import androidx.annotation.StringRes
import androidx.compose.material3.Button
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import org.opencarproject.launcher.data.source.PhoneLinkSource
import org.opencarproject.launcher.core.pure.AppVersion
import org.opencarproject.launcher.data.source.AppRelease
import org.opencarproject.launcher.data.source.ForegroundSource
import org.opencarproject.launcher.data.source.UpdateSource
import org.opencarproject.launcher.presentation.update.UpdateNotifier
import org.opencarproject.launcher.R
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.material.icons.rounded.Block
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import org.opencarproject.launcher.core.model.StartupAnimation
import org.opencarproject.launcher.data.source.StartupMediaSource
import org.opencarproject.launcher.presentation.widget.StartupOverlay
import org.opencarproject.launcher.presentation.widget.thumbnail
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import org.opencarproject.launcher.presentation.reverse.ReverseOverlay
import org.opencarproject.launcher.presentation.widget.ClimateOverlay
import org.opencarproject.launcher.presentation.widget.FloatingIsland
import org.opencarproject.launcher.presentation.common.MusicLevels
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.AnimatedVisibility
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.ui.graphics.toArgb
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import org.opencarproject.launcher.presentation.widget.installedNavigationApps
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import org.opencarproject.launcher.core.pure.GridColumnsRange
import org.opencarproject.launcher.core.pure.ModuleCornerRange
import org.opencarproject.launcher.core.model.AssistantStyle
import org.opencarproject.launcher.core.model.ModuleShape
import org.opencarproject.launcher.presentation.common.AssistantButton
import org.opencarproject.launcher.presentation.grid.moduleShapeOf
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.draw.scale
import org.opencarproject.launcher.core.pure.GridRowsRange
import org.opencarproject.launcher.core.pure.MenuIconScaleRange
import org.opencarproject.launcher.core.pure.MotionGlowSensitivityRange
import org.opencarproject.launcher.core.pure.MotionGlowSmoothnessRange
import org.opencarproject.launcher.core.pure.UiScaleRange
import org.opencarproject.launcher.core.model.AccentColor
import org.opencarproject.launcher.core.model.AppLanguage
import org.opencarproject.launcher.core.model.AppMenuStyle
import org.opencarproject.launcher.core.model.BackgroundStyle
import org.opencarproject.launcher.core.model.DockElement
import org.opencarproject.launcher.core.model.DockIconSize
import org.opencarproject.launcher.core.model.GlowColor
import org.opencarproject.launcher.core.model.MotionSource
import org.opencarproject.launcher.core.model.GridSpec
import org.opencarproject.launcher.core.model.LayoutDefinition
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.SpeedDialStyle
import org.opencarproject.launcher.core.model.SpeedSource
import org.opencarproject.launcher.core.model.SpeedUnit
import org.opencarproject.launcher.core.pure.SpeedUnits
import org.opencarproject.launcher.core.pure.TopBarSides
import kotlin.math.roundToInt
import org.opencarproject.launcher.core.model.TemperatureUnit
import org.opencarproject.launcher.core.model.ThemeMode
import org.opencarproject.launcher.core.model.TimeFormat
import org.opencarproject.launcher.core.model.SceneTheme
import org.opencarproject.launcher.core.model.VehicleColor
import org.opencarproject.launcher.core.model.VehicleShape
import org.opencarproject.launcher.presentation.common.SceneThumbnail
import org.opencarproject.launcher.presentation.common.SpeedDialThumbnail
import org.opencarproject.launcher.presentation.common.VehicleThumbnail
import org.opencarproject.launcher.core.model.WeatherPosition
import org.opencarproject.launcher.core.model.VolumePosition
import org.opencarproject.launcher.core.model.VolumeSize
import java.text.DecimalFormat
import org.opencarproject.launcher.core.ui.theme.swatch
import org.opencarproject.launcher.presentation.common.MatchSystemBarsInDialog

/** Settings sheet: fullscreen, theme and grid size. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: LauncherSettings,
    grid: GridSpec,
    gridError: GridSpec?,
    /** Plain one-field changes: receives the copy to apply (e.g. `{ it.copy(fullscreen = true) }`). */
    onChange: ((LauncherSettings) -> LauncherSettings) -> Unit,
    // Changes with a rule (coupled fields, clamping, rounding) go through their own callback.
    onWeatherPositionChange: (WeatherPosition) -> Unit,
    onSpeedDialPositionChange: (WeatherPosition) -> Unit,
    onSpeedSceneChange: (Boolean) -> Unit,
    onRocketKmhChange: (Int) -> Unit,
    onUltraTakeoffKmhChange: (Int) -> Unit,
    onUltraTakeoffTest: () -> Unit,
    onUiScaleChange: (Float) -> Unit,
    onMenuIconScaleChange: (Float) -> Unit,
    onMotionGlowSensitivityChange: (Float) -> Unit,
    onMotionGlowSmoothnessChange: (Float) -> Unit,
    onMotionGlowTest: () -> Unit,
    onElementVisibilityChange: (DockElement, Boolean) -> Unit,
    onLockLayoutChange: (Boolean) -> Unit,
    /** Closes the settings and opens the home screen's edit mode. */
    onEditHome: () -> Unit,
    onGridChange: (GridSpec) -> Unit,
    onDismiss: () -> Unit,
    /** The head unit's own AC popup (null: no vendor CAN app, the option is hidden). */
    nativeAcPopup: Boolean?,
    onNativeAcPopupChange: (Boolean) -> Unit,
    // Hoisted by the caller so the position survives closing and reopening (e.g. around "Test").
    scrollState: ScrollState = rememberScrollState(),
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        MatchSystemBarsInDialog()
        Column(
            Modifier
                .fillMaxWidth()
                // With more options the sheet may not fit vertically: it scrolls.
                .verticalScroll(scrollState)
                .padding(horizontal = 28.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineSmall)

            Choice(
                title = stringResource(R.string.settings_language),
                options = listOf(
                    AppLanguage.SYSTEM to stringResource(R.string.option_system),
                    AppLanguage.ES to stringResource(R.string.language_es),
                    AppLanguage.EN to stringResource(R.string.language_en),
                    AppLanguage.ZH to stringResource(R.string.language_zh),
                    AppLanguage.PT to stringResource(R.string.language_pt),
                    AppLanguage.FR to stringResource(R.string.language_fr),
                ),
                selected = settings.appLanguage,
                onSelect = { v -> onChange { it.copy(appLanguage = v) } },
            )

            // Commits on release only: each change recreates the screen at the new density.
            SliderRow(
                title = stringResource(R.string.settings_ui_scale),
                value = settings.uiScale,
                range = UiScaleRange,
                steps = 9,
                onChange = onUiScaleChange,
            )

            SwitchRow(stringResource(R.string.settings_fullscreen), stringResource(R.string.settings_fullscreen_desc), settings.fullscreen) { v ->
                onChange { it.copy(fullscreen = v) }
            }

            Choice(
                title = stringResource(R.string.settings_theme),
                options = listOf(ThemeMode.SYSTEM to stringResource(R.string.option_system), ThemeMode.LIGHT to stringResource(R.string.theme_light), ThemeMode.DARK to stringResource(R.string.theme_dark)),
                selected = settings.themeMode,
                onSelect = { v -> onChange { it.copy(themeMode = v) } },
            )

            AccentPicker(selected = settings.accentColor, onSelect = { v -> onChange { it.copy(accentColor = v) } })

            Choice(
                title = stringResource(R.string.settings_background),
                options = listOf(
                    BackgroundStyle.SOLID to stringResource(R.string.background_solid),
                    BackgroundStyle.WALLPAPER to stringResource(R.string.background_wallpaper),
                    BackgroundStyle.GRADIENT to stringResource(R.string.background_gradient),
                ),
                selected = settings.background,
                onSelect = { v -> onChange { it.copy(background = v) } },
            )
            // Only applies to the flat background.
            AnimatedVisibility(settings.background == BackgroundStyle.SOLID) {
                BackgroundColorPicker(settings.backgroundColor) { v -> onChange { it.copy(backgroundColor = v) } }
            }
            // Only applies to the gradient.
            AnimatedVisibility(settings.background == BackgroundStyle.GRADIENT) {
                SwitchRow(stringResource(R.string.settings_particles), stringResource(R.string.settings_particles_desc), settings.gradientParticles) { v ->
                    onChange { it.copy(gradientParticles = v) }
                }
            }

            Choice(
                title = stringResource(R.string.settings_speed_unit),
                options = listOf(SpeedUnit.AUTO to stringResource(R.string.option_auto), SpeedUnit.KMH to SpeedUnits.label(mph = false), SpeedUnit.MPH to SpeedUnits.label(mph = true)),
                selected = settings.speedUnit,
                onSelect = { v -> onChange { it.copy(speedUnit = v) } },
            )

            Choice(
                title = stringResource(R.string.settings_temperature),
                options = listOf(
                    TemperatureUnit.AUTO to stringResource(R.string.option_auto),
                    TemperatureUnit.CELSIUS to stringResource(R.string.temperature_celsius),
                    TemperatureUnit.FAHRENHEIT to stringResource(R.string.temperature_fahrenheit),
                ),
                selected = settings.temperatureUnit,
                onSelect = { v -> onChange { it.copy(temperatureUnit = v) } },
            )

            Choice(
                title = stringResource(R.string.settings_weather_position),
                options = listOf(WeatherPosition.LEFT to stringResource(R.string.position_left), WeatherPosition.CENTER to stringResource(R.string.position_center), WeatherPosition.RIGHT to stringResource(R.string.position_right)),
                selected = settings.weatherPosition,
                onSelect = onWeatherPositionChange,
                // The center is freed when the speed scene is disabled.
                enabled = { it != WeatherPosition.CENTER || !settings.speedScene },
                note = if (settings.speedScene) stringResource(R.string.settings_weather_center_unavailable) else null,
            )

            AnimatedVisibility(settings.speedScene || settings.showSpeedDial) {
                Choice(
                    title = stringResource(R.string.settings_speed_source),
                    options = listOf(SpeedSource.GPS to stringResource(R.string.speed_source_gps), SpeedSource.SENSORS to stringResource(R.string.speed_source_sensors)),
                    selected = settings.speedSource,
                    onSelect = { v -> onChange { it.copy(speedSource = v) } },
                )
            }

            SwitchRow(
                stringResource(R.string.settings_speed_dial),
                stringResource(if (settings.speedScene) R.string.settings_speed_dial_desc_scene else R.string.settings_speed_dial_desc),
                settings.showSpeedDial,
            ) { v -> onChange { it.copy(showSpeedDial = v) } }
            AnimatedVisibility(settings.showSpeedDial) {
                Choice(
                    title = stringResource(R.string.settings_speed_dial_position),
                    options = listOf(WeatherPosition.LEFT to stringResource(R.string.position_left), WeatherPosition.CENTER to stringResource(R.string.position_center), WeatherPosition.RIGHT to stringResource(R.string.position_right)),
                    selected = TopBarSides.speedometer(settings.speedDialPosition.takeUnless { settings.speedScene }, settings.weatherPosition),
                    onSelect = onSpeedDialPositionChange,
                    // Inside the scene it goes where the scene is.
                    enabled = { !settings.speedScene },
                    note = if (settings.speedScene) stringResource(R.string.settings_speed_dial_position_scene) else null,
                )
            }
            AnimatedVisibility(settings.showSpeedDial) {
                val mph = SpeedUnits.usesMph(settings.speedUnit, androidx.compose.ui.text.intl.Locale.current.region)
                Catalog(
                    title = stringResource(R.string.settings_speed_dial_style),
                    options = SpeedDialStyle.entries.map { it to stringResource(speedDialLabel(it)) },
                    selected = settings.speedDialStyle,
                    onSelect = { v -> onChange { it.copy(speedDialStyle = v) } },
                ) { style, preview ->
                    SpeedDialThumbnail(
                        style,
                        mph,
                        settings.rocketKmh,
                        ink = MaterialTheme.colorScheme.onSurface,
                        modifier = preview.background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    )
                }
            }

            SwitchRow(stringResource(R.string.settings_motion_glow), stringResource(R.string.settings_motion_glow_desc), settings.motionGlow) { v ->
                onChange { it.copy(motionGlow = v) }
            }
            AnimatedVisibility(settings.motionGlow) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SliderRow(
                        title = stringResource(R.string.settings_motion_glow_sensitivity),
                        value = settings.motionGlowSensitivity,
                        range = MotionGlowSensitivityRange,
                        steps = 14,
                        onChange = onMotionGlowSensitivityChange,
                    )
                    SliderRow(
                        title = stringResource(R.string.settings_motion_glow_smoothness),
                        value = settings.motionGlowSmoothness,
                        range = MotionGlowSmoothnessRange,
                        steps = 9,
                        onChange = onMotionGlowSmoothnessChange,
                    )
                    Choice(
                        title = stringResource(R.string.settings_motion_source),
                        options = listOf(
                            MotionSource.SENSORS_AND_GPS to stringResource(R.string.motion_source_sensors_gps),
                            MotionSource.GPS_ONLY to stringResource(R.string.motion_source_gps),
                        ),
                        selected = settings.motionSource,
                        onSelect = { v -> onChange { it.copy(motionSource = v) } },
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.settings_motion_glow_color), style = MaterialTheme.typography.titleMedium)
                        val accent = MaterialTheme.colorScheme.primary
                        ColorSwatches(
                            options = GlowColor.entries.map { it to (it.argb?.let(::Color) ?: accent) },
                            selected = settings.motionGlowColor,
                            onSelect = { v -> onChange { it.copy(motionGlowColor = v) } },
                        )
                    }
                    FilledTonalButton(onClick = onMotionGlowTest, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.settings_motion_glow_test))
                    }
                }
            }

            NavBarSettings(settings, onChange)

            FloatingIslandSettings(settings, onChange)

            ReverseCameraSettings(settings, onChange)

            SwitchRow(stringResource(R.string.settings_ultra_takeoff), stringResource(R.string.settings_ultra_takeoff_desc), settings.ultraTakeoff) { v ->
                onChange { it.copy(ultraTakeoff = v) }
            }
            AnimatedVisibility(settings.ultraTakeoff) {
                SpeedThreshold(R.string.settings_ultra_takeoff_from, settings.ultraTakeoffKmh, settings.speedUnit, onUltraTakeoffKmhChange)
            }
            // Always there: it can be tried before turning it on.
            FilledTonalButton(onClick = onUltraTakeoffTest, modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.settings_motion_glow_test))
            }

            SwitchRow(stringResource(R.string.settings_speed_scene), stringResource(R.string.settings_speed_scene_desc), settings.speedScene, onCheckedChange = onSpeedSceneChange)
            AnimatedVisibility(settings.speedScene) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SpeedThreshold(R.string.settings_rocket_from, settings.rocketKmh, settings.speedUnit, onRocketKmhChange)
                    val vehicleColor = Color(settings.vehicleColor.argb)
                    val ground = MaterialTheme.colorScheme.outlineVariant
                    Catalog(
                        title = stringResource(R.string.settings_vehicle_shape),
                        options = listOf(
                            VehicleShape.CAR to stringResource(R.string.vehicle_car),
                            VehicleShape.SPORTS to stringResource(R.string.vehicle_sports),
                            VehicleShape.SUV to stringResource(R.string.vehicle_suv),
                            VehicleShape.PICKUP to stringResource(R.string.vehicle_pickup),
                            VehicleShape.VAN to stringResource(R.string.vehicle_van),
                            VehicleShape.BUS to stringResource(R.string.vehicle_bus),
                            VehicleShape.MOTORBIKE to stringResource(R.string.vehicle_motorbike),
                            VehicleShape.CAT to stringResource(R.string.vehicle_cat),
                            VehicleShape.DOG to stringResource(R.string.vehicle_dog),
                            VehicleShape.PIXEL_CAT to stringResource(R.string.vehicle_pixel_cat),
                        ),
                        selected = settings.vehicleShape,
                        onSelect = { v -> onChange { it.copy(vehicleShape = v) } },
                    ) { shape, preview -> VehicleThumbnail(shape, vehicleColor, ground, preview.background(MaterialTheme.colorScheme.surfaceContainerHighest)) }
                    Catalog(
                        title = stringResource(R.string.settings_scene_theme),
                        options = listOf(
                            SceneTheme.CITY to stringResource(R.string.scene_city),
                            SceneTheme.PIXEL to stringResource(R.string.scene_pixel),
                            SceneTheme.COUNTRYSIDE to stringResource(R.string.scene_countryside),
                            SceneTheme.BEACH to stringResource(R.string.scene_beach),
                            SceneTheme.DESERT to stringResource(R.string.scene_desert),
                            SceneTheme.SNOW to stringResource(R.string.scene_snow),
                            SceneTheme.JUNGLE to stringResource(R.string.scene_jungle),
                        ),
                        selected = settings.sceneTheme,
                        onSelect = { v -> onChange { it.copy(sceneTheme = v) } },
                    ) { theme, preview -> SceneThumbnail(theme, preview) }
                    // The pixel cat has its own fixed palette.
                    Column(
                        Modifier.alpha(if (settings.vehicleShape == VehicleShape.PIXEL_CAT) 0.38f else 1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(stringResource(R.string.settings_color), style = MaterialTheme.typography.titleMedium)
                        ColorSwatches(
                            options = VehicleColor.entries.map { it to Color(it.argb) },
                            selected = settings.vehicleColor,
                            onSelect = { v -> onChange { it.copy(vehicleColor = v) } },
                        )
                    }
                }
            }

            Choice(
                title = stringResource(R.string.settings_time_format),
                options = listOf(TimeFormat.SYSTEM to stringResource(R.string.option_auto), TimeFormat.H12 to stringResource(R.string.time_12h), TimeFormat.H24 to stringResource(R.string.time_24h)),
                selected = settings.timeFormat,
                onSelect = { v -> onChange { it.copy(timeFormat = v) } },
            )

            Choice(
                title = stringResource(R.string.settings_app_menu),
                options = listOf(
                    AppMenuStyle.BOTTOM_SHEET to stringResource(R.string.app_menu_bottom_sheet),
                    AppMenuStyle.SWIPE_PAGE to stringResource(R.string.app_menu_swipe_page),
                ),
                selected = settings.appMenuStyle,
                onSelect = { v -> onChange { it.copy(appMenuStyle = v) } },
            )

            SliderRow(
                title = stringResource(R.string.settings_menu_icon_size),
                value = settings.menuIconScale,
                range = MenuIconScaleRange,
                steps = 14,
                onChange = onMenuIconScaleChange,
            )

            SwitchRow(stringResource(R.string.settings_smooth_animations), stringResource(R.string.settings_smooth_animations_desc), settings.smoothAnimations) { v ->
                onChange { it.copy(smoothAnimations = v) }
            }
            SwitchRow(stringResource(R.string.settings_app_labels), stringResource(R.string.settings_app_labels_desc), settings.showAppLabels) { v ->
                onChange { it.copy(showAppLabels = v) }
            }

            Catalog(
                title = stringResource(R.string.settings_module_shape),
                options = listOf(
                    ModuleShape.ROUNDED to stringResource(R.string.module_shape_rounded),
                    ModuleShape.SCALLOPED to stringResource(R.string.module_shape_scalloped),
                ),
                selected = settings.moduleShape,
                onSelect = { v -> onChange { it.copy(moduleShape = v) } },
            ) { shape, preview ->
                Box(preview.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(96.dp, 48.dp).background(MaterialTheme.colorScheme.primaryContainer, moduleShapeOf(shape, settings.moduleCornerDp)))
                }
            }
            Stepper(stringResource(R.string.settings_module_roundness), settings.moduleCornerDp, ModuleCornerRange, step = 4) { v ->
                onChange { it.copy(moduleCornerDp = v.coerceIn(ModuleCornerRange)) }
            }

            val context = LocalContext.current
            val navApps = remember { context.installedNavigationApps() }
            if (navApps.isNotEmpty()) {
                Choice(
                    title = stringResource(R.string.settings_embedded_map_app),
                    options = listOf("" to stringResource(R.string.embedded_map_app_auto)) + navApps.map { it.packageName to it.label },
                    selected = settings.embeddedMapApp.takeIf { pkg -> navApps.any { it.packageName == pkg } } ?: "",
                    onSelect = { v -> onChange { it.copy(embeddedMapApp = v) } },
                )
                Choice(
                    title = stringResource(R.string.settings_embedded_map_scale),
                    options = listOf(100, 75, 50).map { it to stringResource(R.string.percent_value, it) },
                    selected = settings.embeddedMapScale,
                    onSelect = { v -> onChange { it.copy(embeddedMapScale = v) } },
                    note = stringResource(R.string.settings_embedded_map_scale_note),
                )
            }
            val hasZLink = remember { context.packageManager.getLaunchIntentForPackage(PhoneLinkSource.ZLINK) != null }
            if (hasZLink) {
                SwitchRow(stringResource(R.string.settings_phone_covers_top), stringResource(R.string.settings_phone_covers_top_desc), settings.phoneCoversTopBar) { v ->
                    onChange { it.copy(phoneCoversTopBar = v) }
                }
            }

            Choice(
                title = stringResource(R.string.settings_dock_icon_size),
                options = listOf(DockIconSize.SMALL to stringResource(R.string.size_small), DockIconSize.MEDIUM to stringResource(R.string.size_medium), DockIconSize.LARGE to stringResource(R.string.size_large)),
                selected = settings.dockIconSize,
                onSelect = { v -> onChange { it.copy(dockIconSize = v) } },
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.settings_show), style = MaterialTheme.typography.titleMedium)
                Text(
                    stringResource(R.string.settings_show_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                // Two columns of switches so the sheet doesn't get too long.
                DOCK_ELEMENT_LABELS.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        pair.forEach { (element, label) ->
                            SwitchRow(
                                title = stringResource(label),
                                subtitle = null,
                                checked = element !in settings.hiddenElements,
                                onCheckedChange = { onElementVisibilityChange(element, it) },
                                modifier = Modifier.weight(1f).height(56.dp),
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }

            AnimatedVisibility(DockElement.ASSISTANT !in settings.hiddenElements) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Catalog(
                        title = stringResource(R.string.settings_assistant_style),
                        options = listOf(
                            AssistantStyle.GOOGLE_ANIMATED to stringResource(R.string.assistant_style_google),
                            AssistantStyle.APP_LOGO to stringResource(R.string.assistant_style_logo),
                            AssistantStyle.SPARKLES to stringResource(R.string.assistant_style_sparkles),
                        ),
                        selected = settings.assistantStyle,
                        onSelect = { v -> onChange { it.copy(assistantStyle = v) } },
                    ) { style, preview ->
                        // The real button, scaled down; tapping it selects the style instead of opening the assistant.
                        Box(preview.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                            AssistantButton(
                                style = style,
                                showGlow = settings.assistantGlow,
                                onClick = { onChange { it.copy(assistantStyle = style) } },
                                modifier = if (style == AssistantStyle.SPARKLES) Modifier.scale(0.9f) else Modifier.requiredWidth(280.dp).scale(0.4f),
                            )
                        }
                    }
                    AnimatedVisibility(settings.assistantStyle != AssistantStyle.SPARKLES) {
                        SwitchRow(stringResource(R.string.settings_assistant_glow), stringResource(R.string.settings_assistant_glow_desc), settings.assistantGlow) { v ->
                            onChange { it.copy(assistantGlow = v) }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.settings_grid), style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Stepper(stringResource(R.string.settings_columns), grid.columns, GridColumnsRange) { onGridChange(grid.copy(columns = it)) }
                        Stepper(stringResource(R.string.settings_rows), grid.rows, GridRowsRange) { onGridChange(grid.copy(rows = it)) }
                    }
                    Spacer(Modifier.width(24.dp))
                    GridPreview(grid, Modifier.width(180.dp))
                }
                // The last error stays shown while the message animates out.
                var lastError by remember { mutableStateOf(gridError) }
                SideEffect { if (gridError != null) lastError = gridError }
                AnimatedVisibility(gridError != null) {
                    Text(
                        text = (gridError ?: lastError)?.let { stringResource(R.string.settings_grid_error, it.columns / LayoutDefinition.COLUMN_SCALE, it.rows) }.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            // The visible way into edit mode, besides the long press.
            FilledTonalButton(onClick = onEditHome, enabled = !settings.lockLayout, modifier = Modifier.height(48.dp)) {
                Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.settings_edit_home))
            }
            SwitchRow(stringResource(R.string.settings_lock_layout), stringResource(R.string.settings_lock_layout_desc), settings.lockLayout, onCheckedChange = onLockLayoutChange)

            if (nativeAcPopup != null) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(stringResource(R.string.settings_climate), style = MaterialTheme.typography.titleMedium)
                    // The value lives in the head unit (its CAN app); this switch only asks it to change.
                    SwitchRow(stringResource(R.string.settings_climate_native_popup), stringResource(R.string.settings_climate_native_popup_desc), nativeAcPopup, onCheckedChange = onNativeAcPopupChange)
                    SwitchRow(stringResource(R.string.settings_climate_bar), stringResource(R.string.settings_climate_bar_desc), settings.climateBar) { v ->
                        onChange { it.copy(climateBar = v) }
                    }
                    ClimateEverywhereSettings(settings, onChange)
                    SwitchRow(stringResource(R.string.settings_door_alert), stringResource(R.string.settings_door_alert_desc), settings.launcherDoorAlert) { v ->
                        onChange { it.copy(launcherDoorAlert = v) }
                    }
                    OverlayPermissionButton(settings.launcherDoorAlert)
                    SwitchRow(stringResource(R.string.settings_volume_indicator), stringResource(R.string.settings_volume_indicator_desc), settings.launcherVolumeIndicator) { v ->
                        onChange { it.copy(launcherVolumeIndicator = v) }
                    }
                    OverlayPermissionButton(settings.launcherVolumeIndicator)
                    if (settings.launcherVolumeIndicator) VolumeIndicatorSettings(settings, onChange)
                }
            }

            StartupAnimationSettings(settings, onChange)

            UpdateSettings(settings, onChange)

            // Attribution required by the CC BY 4.0 license of the weather data.
            Text(
                text = stringResource(R.string.settings_weather_attribution),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Labels of the items that can be hidden (in the order they appear). */
private val DOCK_ELEMENT_LABELS = listOf(
    DockElement.WEATHER to R.string.element_weather,
    DockElement.CLOCK to R.string.element_clock,
    DockElement.APPS to R.string.apps,
    DockElement.ASSISTANT to R.string.element_assistant,
    DockElement.HOTSPOT to R.string.element_hotspot,
    DockElement.SIGNAL to R.string.element_signal,
    DockElement.VOLUME to R.string.element_volume,
    DockElement.NOTIFICATIONS to R.string.notifications,
)

/** Startup animations in the order they're shown. */
private val STARTUP_LABELS = listOf(
    StartupAnimation.OFF to R.string.startup_off,
    StartupAnimation.CUSTOM to R.string.startup_custom,
    StartupAnimation.KIA_GT_LINE to R.string.brand_kia_gt_line,
    StartupAnimation.KIA to R.string.brand_kia,
    StartupAnimation.JEEP to R.string.brand_jeep,
    StartupAnimation.CHEVROLET to R.string.brand_chevrolet,
    StartupAnimation.FORD to R.string.brand_ford,
    StartupAnimation.TOYOTA to R.string.brand_toyota,
    StartupAnimation.NISSAN to R.string.brand_nissan,
    StartupAnimation.SUZUKI to R.string.brand_suzuki,
    StartupAnimation.HONDA to R.string.brand_honda,
)

/** Accent names in the order they're shown. */
private val ACCENT_LABELS = listOf(
    AccentColor.BLUE to R.string.accent_blue,
    AccentColor.TEAL to R.string.accent_teal,
    AccentColor.GREEN to R.string.accent_green,
    AccentColor.PURPLE to R.string.accent_purple,
    AccentColor.PINK to R.string.accent_pink,
    AccentColor.ORANGE to R.string.accent_orange,
    AccentColor.RED to R.string.accent_red,
    AccentColor.DYNAMIC to R.string.accent_dynamic,
)

/** 48 dp circular swatches; the selected one gets a ring and ✓. "Dinámico" only on Android 12+. */
@Composable
private fun AccentPicker(selected: AccentColor, onSelect: (AccentColor) -> Unit) {
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val options = ACCENT_LABELS.filter { (accent, _) ->
        accent != AccentColor.DYNAMIC || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.settings_accent), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            options.forEach { (accent, label) ->
                // Swatch and name are one target: bigger to hit, and read together by TalkBack.
                Column(
                    Modifier.selectable(accent == selected, role = Role.RadioButton) { onSelect(accent) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val fill = if (accent == AccentColor.DYNAMIC) DynamicSwatch else SolidColor(accent.swatch(dark))
                    Swatch(fill, accent == selected, outlined = false, checkTint = Color.White)
                    Text(stringResource(label), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    }
}

/** Ready-made launcher backgrounds (ARGB), dark first: the launcher's text follows the theme. */
private val BACKGROUND_PRESETS = listOf(
    0xFF000000, 0xFF1C1C1E, 0xFF0B1A2E, 0xFF0F2A1E, 0xFF2B0F14, 0xFF241334, 0xFFF2F2F7,
).map { it.toInt() }

/**
 * Background color of the flat background: the theme's own (null), a preset, or a custom color
 * picked with hue / saturation / brightness sliders. A custom color shows as the last swatch.
 */
@Composable
private fun BackgroundColorPicker(selected: Int?, onSelect: (Int?) -> Unit) {
    var editing by remember { mutableStateOf(false) }
    val custom = selected?.takeIf { it !in BACKGROUND_PRESETS }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.settings_background_color), style = MaterialTheme.typography.titleMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ColorSwatches(
                options = listOf<Pair<Int?, Color>>(null to MaterialTheme.colorScheme.surface) + BACKGROUND_PRESETS.map { it to Color(it) },
                selected = selected,
                onSelect = onSelect,
            )
            // Custom: the current custom color, or a color wheel until one is picked.
            Swatch(
                fill = custom?.let { SolidColor(Color(it)) } ?: CustomSwatch,
                selected = custom != null,
                outlined = true,
                checkTint = if (custom != null && Color(custom).luminance() > 0.5f) Color.Black else Color.White,
                modifier = Modifier.selectable(custom != null, role = Role.Button) { editing = true },
            )
            Text(stringResource(R.string.background_color_custom), style = MaterialTheme.typography.labelLarge)
        }
    }
    if (editing) {
        CustomColorDialog(
            initial = Color(selected ?: MaterialTheme.colorScheme.surface.toArgb()),
            onDismiss = { editing = false },
            onConfirm = { onSelect(it.toArgb()); editing = false },
        )
    }
}

/** Hue / saturation / brightness sliders over a live preview. */
@Composable
private fun CustomColorDialog(initial: Color, onDismiss: () -> Unit, onConfirm: (Color) -> Unit) {
    val hsv = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial.toArgb(), it) } }
    var hue by remember { mutableStateOf(hsv[0]) }
    var saturation by remember { mutableStateOf(hsv[1]) }
    var value by remember { mutableStateOf(hsv[2]) }
    val color = Color.hsv(hue, saturation, value)
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = { onConfirm(color) }) { Text(stringResource(R.string.background_color_apply)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        title = { Text(stringResource(R.string.background_color_custom)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(12.dp)).background(color)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
                )
                Text(stringResource(R.string.color_hue), style = MaterialTheme.typography.labelLarge)
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                Text(stringResource(R.string.color_saturation), style = MaterialTheme.typography.labelLarge)
                Slider(value = saturation, onValueChange = { saturation = it })
                Text(stringResource(R.string.color_brightness), style = MaterialTheme.typography.labelLarge)
                Slider(value = value, onValueChange = { value = it })
            }
        },
    )
}

/** "Custom" before one is picked: a hue wheel. */
private val CustomSwatch = Brush.sweepGradient(
    listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red),
)

/** Row of 48 dp color circles; the selected one gets a ring and ✓ (dark on light colors). */
@Composable
private fun <T> ColorSwatches(options: List<Pair<T, Color>>, selected: T, onSelect: (T) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        options.forEach { (value, color) ->
            Swatch(
                fill = SolidColor(color),
                selected = value == selected,
                outlined = true,
                checkTint = if (color.luminance() > 0.5f) Color.Black else Color.White,
                // Selectable before the padding: the whole 48 dp circle is the touch target.
                modifier = Modifier.selectable(value == selected, role = Role.RadioButton) { onSelect(value) },
            )
        }
    }
}

/** 48 dp color circle; the selected one gets a ring and ✓. */
@Composable
private fun Swatch(fill: Brush, selected: Boolean, outlined: Boolean, checkTint: Color, modifier: Modifier = Modifier) {
    val ring = when {
        selected -> MaterialTheme.colorScheme.onSurface
        outlined -> MaterialTheme.colorScheme.outline
        else -> Color.Transparent
    }
    Box(
        modifier
            .size(48.dp)
            .border(if (selected) 3.dp else 1.dp, ring, CircleShape)
            .padding(5.dp)
            .clip(CircleShape)
            .background(fill),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = checkTint, modifier = Modifier.size(18.dp))
    }
}

/** "Dynamic" accent: the wallpaper decides, shown as a Google-colors wheel. */
private val DynamicSwatch = Brush.sweepGradient(
    listOf(Color(0xFF4285F4), Color(0xFFEA4335), Color(0xFFFBBC05), Color(0xFF34A853), Color(0xFF4285F4)),
)

/**
 * Title + horizontally scrolling row of picture cards (a drawn [preview] with its label);
 * the selected card gets a thick primary border. Each card is well above 48 dp.
 */
@Composable
internal fun <T> Catalog(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    preview: @Composable (T, Modifier) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { (value, label) ->
                val isSelected = value == selected
                val shape = RoundedCornerShape(16.dp)
                Column(
                    Modifier
                        .width(128.dp)
                        .clip(shape)
                        .border(if (isSelected) 3.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, shape)
                        .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .selectable(isSelected, role = Role.RadioButton) { onSelect(value) }
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    preview(value, Modifier.fillMaxWidth().height(64.dp).clip(RoundedCornerShape(10.dp)))
                    Text(
                        label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Name of a speedometer style in the catalog. */
@StringRes
private fun speedDialLabel(style: SpeedDialStyle): Int = when (style) {
    SpeedDialStyle.CIRCLE -> R.string.speed_dial_circle
    SpeedDialStyle.INLINE -> R.string.speed_dial_inline
    SpeedDialStyle.PIXEL_DIGITS -> R.string.speed_dial_pixel_digits
    SpeedDialStyle.PIXEL_TACH -> R.string.speed_dial_pixel_tach
    SpeedDialStyle.PIXEL_STAIRS -> R.string.speed_dial_pixel_stairs
    SpeedDialStyle.PIXEL_HEARTS -> R.string.speed_dial_pixel_hearts
    SpeedDialStyle.PIXEL_HANDHELD -> R.string.speed_dial_pixel_handheld
    SpeedDialStyle.MINIMAL_NUMBER -> R.string.speed_dial_minimal_number
    SpeedDialStyle.MINIMAL_ARC -> R.string.speed_dial_minimal_arc
    SpeedDialStyle.MINIMAL_NEEDLE -> R.string.speed_dial_minimal_needle
    SpeedDialStyle.MINIMAL_LINE -> R.string.speed_dial_minimal_line
    SpeedDialStyle.MINIMAL_DOTS -> R.string.speed_dial_minimal_dots
    SpeedDialStyle.CLASSIC_TACH -> R.string.speed_dial_classic_tach
    SpeedDialStyle.SPORT_TACH -> R.string.speed_dial_sport_tach
    SpeedDialStyle.SHIFT_LIGHTS -> R.string.speed_dial_shift_lights
    SpeedDialStyle.RISING_TACH -> R.string.speed_dial_rising_tach
    SpeedDialStyle.SEVEN_SEGMENT -> R.string.speed_dial_seven_segment
    SpeedDialStyle.NEON -> R.string.speed_dial_neon
    SpeedDialStyle.HUD -> R.string.speed_dial_hud
    SpeedDialStyle.VINTAGE -> R.string.speed_dial_vintage
    SpeedDialStyle.ODOMETER -> R.string.speed_dial_odometer
    SpeedDialStyle.TERMINAL -> R.string.speed_dial_terminal
}

/** Title + single-choice segmented buttons. */
@Composable
internal fun <T> Choice(
    title: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    enabled: (T) -> Boolean = { true },
    note: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, (value, label) ->
                val isEnabled = enabled(value)
                SegmentedButton(
                    selected = selected == value,
                    onClick = { onSelect(value) },
                    enabled = isEnabled,
                    shape = SegmentedButtonDefaults.itemShape(index, options.size),
                    icon = { if (!isEnabled) Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) else SegmentedButtonDefaults.Icon(selected == value) },
                ) { Text(label) }
            }
        }
        if (note != null) {
            Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Where, how big and how long the launcher's volume indicator shows. */
@Composable
private fun VolumeIndicatorSettings(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    Choice(
        title = stringResource(R.string.settings_volume_position),
        options = listOf(
            VolumePosition.TOP to stringResource(R.string.position_top),
            VolumePosition.CENTER to stringResource(R.string.position_center),
            VolumePosition.BOTTOM to stringResource(R.string.position_bottom),
        ),
        selected = settings.volumePosition,
        onSelect = { v -> onChange { it.copy(volumePosition = v) } },
    )
    Choice(
        title = stringResource(R.string.settings_volume_size),
        options = listOf(
            VolumeSize.SMALL to stringResource(R.string.size_small),
            VolumeSize.MEDIUM to stringResource(R.string.size_medium),
            VolumeSize.LARGE to stringResource(R.string.size_large),
        ),
        selected = settings.volumeSize,
        onSelect = { v -> onChange { it.copy(volumeSize = v) } },
    )
    val seconds = remember { DecimalFormat("0.#") }
    Choice(
        title = stringResource(R.string.settings_volume_duration),
        options = VolumeShowMsOptions.map { it to stringResource(R.string.seconds_short, seconds.format(it / 1000.0)) },
        // A value from an older build that isn't an option selects nothing.
        selected = settings.volumeShowMs,
        onSelect = { v -> onChange { it.copy(volumeShowMs = v) } },
    )
}

/** Volume indicator durations offered, in ms; 2.5 s is the original. */
private val VolumeShowMsOptions = listOf(1_500, 2_500, 4_000, 6_000)

/** Title (and optional description) with a switch; the whole row toggles it, not only the switch. */
@Composable
internal fun SwitchRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier
            .heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            if (subtitle == null) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
            } else {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Floating music island over other apps: switch and, if missing, the overlay permission. */
@Composable
private fun FloatingIslandSettings(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    val context = LocalContext.current
    var canDraw by remember { mutableStateOf(FloatingIsland.canDraw(context)) }
    var canSeeFront by remember { mutableStateOf(ForegroundSource.canRead(context)) }
    // Back from the system "display over other apps" or "usage access" screen.
    LifecycleResumeEffect(Unit) {
        canDraw = FloatingIsland.canDraw(context)
        canSeeFront = ForegroundSource.canRead(context)
        onPauseOrDispose { }
    }
    SwitchRow(stringResource(R.string.settings_floating_island), stringResource(R.string.settings_floating_island_desc), settings.floatingIsland) { v ->
        onChange { it.copy(floatingIsland = v) }
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    SwitchRow(stringResource(R.string.settings_music_bars), stringResource(R.string.settings_music_bars_desc), settings.musicReactiveBars) { v ->
        if (v && !MusicLevels.canListen(context)) micPermission.launch(Manifest.permission.RECORD_AUDIO)
        onChange { it.copy(musicReactiveBars = v) }
    }
    AnimatedVisibility(settings.floatingIsland) {
        SwitchRow(
            stringResource(R.string.settings_floating_island_shrink),
            stringResource(R.string.settings_floating_island_shrink_desc),
            settings.floatingIslandShrink,
        ) { v -> onChange { it.copy(floatingIslandShrink = v) } }
    }
    AnimatedVisibility(settings.floatingIsland && !canDraw) {
        FilledTonalButton(
            onClick = {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            },
            modifier = Modifier.height(48.dp),
        ) { Text(stringResource(R.string.settings_reverse_permission)) }
    }
    // Optional: without it the island also shows over the player app itself.
    AnimatedVisibility(settings.floatingIsland && !canSeeFront) {
        FilledTonalButton(
            onClick = {
                runCatching {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            },
            modifier = Modifier.height(48.dp),
        ) { Text(stringResource(R.string.settings_floating_island_usage)) }
    }
}

/** Installed version, check and install from the latest GitHub release, and the daily notice. */
@Composable
private fun UpdateSettings(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installed = remember { UpdateSource.currentVersion(context) }
    var release by remember { mutableStateOf<AppRelease?>(null) }
    /** Message under the buttons (string resource), null before the first check. */
    var status by remember { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    var canNotify by remember { mutableStateOf(UpdateNotifier.canNotify(context)) }
    val notifyPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { canNotify = it }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.settings_updates), style = MaterialTheme.typography.titleMedium)
        Column {
            Text(stringResource(R.string.settings_updates_version, installed), style = MaterialTheme.typography.bodyLarge)
            Text(stringResource(R.string.settings_updates_keep), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FilledTonalButton(
                enabled = !busy,
                onClick = {
                    busy = true
                    status = R.string.settings_updates_checking
                    scope.launch {
                        val latest = UpdateSource.latest()
                        release = latest?.takeIf { AppVersion.isNewer(it.version, installed) }
                        status = when {
                            latest == null -> R.string.settings_updates_error
                            release != null -> R.string.settings_updates_available
                            else -> R.string.settings_updates_latest
                        }
                        busy = false
                    }
                },
                modifier = Modifier.height(48.dp),
            ) { Text(stringResource(R.string.settings_updates_check)) }
            release?.let { r ->
                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        status = R.string.settings_updates_downloading
                        scope.launch {
                            // Success shows Android's install screen; the app restarts once it's done.
                            if (!UpdateSource.install(context, r)) status = R.string.settings_updates_error
                            busy = false
                        }
                    },
                    modifier = Modifier.height(48.dp),
                ) { Text(stringResource(R.string.settings_updates_install)) }
            }
        }
        status?.let { Text(stringResource(it, release?.version.orEmpty()), style = MaterialTheme.typography.bodyMedium) }
        SwitchRow(stringResource(R.string.settings_updates_notify), stringResource(R.string.settings_updates_notify_desc), settings.updateNotify) { v ->
            onChange { it.copy(updateNotify = v) }
        }
        AnimatedVisibility(settings.updateNotify && !canNotify && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            FilledTonalButton(
                onClick = { notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS) },
                modifier = Modifier.height(48.dp),
            ) { Text(stringResource(R.string.settings_updates_allow_notifications)) }
        }
    }
}

/** Startup animation: brand catalog, the driver's own file, overlay permission and a test button. */
@Composable
private fun StartupAnimationSettings(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val selected = settings.startupAnimation
    var canDraw by remember { mutableStateOf(Settings.canDrawOverlays(context)) }
    LifecycleResumeEffect(Unit) {
        canDraw = Settings.canDrawOverlays(context)
        onPauseOrDispose { }
    }
    fun failed() = Toast.makeText(context, R.string.startup_custom_error, Toast.LENGTH_LONG).show()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            if (StartupMediaSource.import(context.applicationContext, uri)) {
                onChange { it.copy(startupAnimation = StartupAnimation.CUSTOM) }
            } else {
                failed()
            }
        }
    }
    // Some head units ship without a file picker.
    fun pick() { runCatching { picker.launch(arrayOf("video/*", "image/*")) }.onFailure { failed() } }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Catalog(
            title = stringResource(R.string.settings_startup),
            options = STARTUP_LABELS.map { (value, label) -> value to stringResource(label) },
            selected = selected,
            onSelect = { v ->
                if (v == StartupAnimation.CUSTOM && StartupMediaSource.current(context) == null) pick()
                else onChange { it.copy(startupAnimation = v) }
            },
        ) { value, modifier ->
            val thumbnail = value.thumbnail
            if (thumbnail != null) {
                Image(painterResource(thumbnail), contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
            } else {
                Box(modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest), contentAlignment = Alignment.Center) {
                    Icon(if (value == StartupAnimation.OFF) Icons.Rounded.Block else Icons.Rounded.Add, contentDescription = null)
                }
            }
        }
        Text(stringResource(R.string.settings_startup_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OverlayPermissionButton(selected != StartupAnimation.OFF)
        if (selected != StartupAnimation.OFF) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilledTonalButton(onClick = { StartupOverlay.preview(context) }, enabled = canDraw, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_reverse_test))
                }
                if (selected == StartupAnimation.CUSTOM) {
                    FilledTonalButton(onClick = ::pick, modifier = Modifier.height(48.dp)) { Text(stringResource(R.string.startup_custom_change)) }
                }
            }
        }
    }
}

/** Climate bar over every app: switch and overlay permission, only while the bar is on. */
@Composable
private fun ClimateEverywhereSettings(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    AnimatedVisibility(settings.climateBar) {
        SwitchRow(
            stringResource(R.string.settings_climate_bar_everywhere),
            stringResource(R.string.settings_climate_bar_everywhere_desc),
            settings.climateBarEverywhere,
        ) { v -> onChange { it.copy(climateBarEverywhere = v) } }
    }
    AnimatedVisibility(settings.climateBar && settings.climateBarEverywhere) {
        SwitchRow(
            stringResource(R.string.settings_climate_bar_docked),
            stringResource(R.string.settings_climate_bar_docked_desc),
            settings.climateBarDocked,
        ) { v -> onChange { it.copy(climateBarDocked = v) } }
    }
    OverlayPermissionButton(settings.climateBar && settings.climateBarEverywhere)
}

/** Opens "display over other apps" while [needed] and the permission is missing. */
@Composable
private fun OverlayPermissionButton(needed: Boolean) {
    val context = LocalContext.current
    var canDraw by remember { mutableStateOf(ClimateOverlay.canDraw(context)) }
    LifecycleResumeEffect(Unit) {
        canDraw = ClimateOverlay.canDraw(context)
        onPauseOrDispose { }
    }
    AnimatedVisibility(needed && !canDraw) {
        FilledTonalButton(
            onClick = {
                runCatching {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            },
            modifier = Modifier.height(48.dp),
        ) { Text(stringResource(R.string.settings_reverse_permission)) }
    }
}

/** Reverse camera overlay: switch, camera choice, overlay permission and a preview button. */
@Composable
private fun ReverseCameraSettings(settings: LauncherSettings, onChange: ((LauncherSettings) -> LauncherSettings) -> Unit) {
    val context = LocalContext.current
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    var canDraw by remember { mutableStateOf(ReverseOverlay.canDraw(context)) }
    // Back from the system "display over other apps" screen.
    LifecycleResumeEffect(Unit) {
        canDraw = ReverseOverlay.canDraw(context)
        onPauseOrDispose { }
    }
    SwitchRow(stringResource(R.string.settings_reverse_overlay), stringResource(R.string.settings_reverse_overlay_desc), settings.reverseOverlay) { v ->
        if (v && ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }
        onChange { it.copy(reverseOverlay = v) }
    }
    AnimatedVisibility(settings.reverseOverlay) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            SwitchRow(
                stringResource(R.string.settings_reverse_hide_system),
                stringResource(R.string.settings_reverse_hide_system_desc),
                settings.hideSystemReverseView,
            ) { v -> onChange { it.copy(hideSystemReverseView = v) } }
            SwitchRow(
                stringResource(R.string.settings_reverse_clean_image),
                stringResource(R.string.settings_reverse_clean_image_desc),
                settings.reverseCleanImage,
            ) { v -> onChange { it.copy(reverseCleanImage = v) } }
            AnimatedVisibility(settings.reverseCleanImage) {
                // Applied live: drag the floating camera aside to watch the change while adjusting.
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SliderRow(
                        title = stringResource(R.string.settings_reverse_denoise),
                        value = settings.reverseDenoise,
                        range = 0f..1f,
                        steps = 9,
                    ) { v -> onChange { it.copy(reverseDenoise = v) } }
                    SliderRow(
                        title = stringResource(R.string.settings_reverse_sharpness),
                        value = settings.reverseSharpness,
                        range = 0f..1f,
                        steps = 9,
                    ) { v -> onChange { it.copy(reverseSharpness = v) } }
                    SliderRow(
                        title = stringResource(R.string.settings_reverse_brightness),
                        value = settings.reverseBrightness,
                        range = 0f..1f,
                        steps = 9,
                    ) { v -> onChange { it.copy(reverseBrightness = v) } }
                    SliderRow(
                        title = stringResource(R.string.settings_reverse_contrast),
                        value = settings.reverseContrast,
                        range = 0f..1f,
                        steps = 9,
                    ) { v -> onChange { it.copy(reverseContrast = v) } }
                }
            }
            val ids = remember { runCatching { context.getSystemService(CameraManager::class.java).cameraIdList.toList() }.getOrDefault(emptyList()) }
            if (ids.size > 1) {
                Choice(
                    title = stringResource(R.string.settings_reverse_camera),
                    options = ids.map { it to stringResource(R.string.reverse_camera_option, it) },
                    selected = settings.reverseCameraId,
                    onSelect = { v -> onChange { it.copy(reverseCameraId = v) } },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!canDraw) {
                    FilledTonalButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }
                        },
                        modifier = Modifier.height(48.dp),
                    ) { Text(stringResource(R.string.settings_reverse_permission)) }
                }
                FilledTonalButton(onClick = { ReverseOverlay.preview(context) }, enabled = canDraw, modifier = Modifier.height(48.dp)) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_reverse_test))
                }
            }
        }
    }
}

/** Title, percentage and a slider that reports the value when released (not while dragging). */
@Composable
private fun SliderRow(title: String, value: Float, range: ClosedFloatingPointRange<Float>, steps: Int, onChange: (Float) -> Unit) {
    var dragged by remember(value) { mutableFloatStateOf(value) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text(stringResource(R.string.percent, (dragged * 100).roundToInt()), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Slider(
            value = dragged,
            onValueChange = { dragged = it },
            onValueChangeFinished = { if (dragged != value) onChange(dragged) },
            valueRange = range,
            steps = steps,
        )
    }
}

/** Stepper for a speed threshold, stored in km/h and shown in the chosen unit. [label] takes the unit. */
@Composable
private fun SpeedThreshold(@StringRes label: Int, kmh: Int, unit: SpeedUnit, onChange: (Int) -> Unit) {
    val mph = SpeedUnits.usesMph(unit, androidx.compose.ui.text.intl.Locale.current.region)
    Stepper(
        stringResource(label, SpeedUnits.label(mph)),
        SpeedUnits.display(kmh.toFloat(), mph).roundToInt(),
        if (mph) 15..125 else 20..200,
        step = if (mph) 5 else 10,
        onChange = { onChange(SpeedUnits.toKmh(it.toFloat(), mph).roundToInt()) },
    )
}

/** − value + with 48 dp buttons (in-car use). */
@Composable
private fun Stepper(label: String, value: Int, range: IntRange, step: Int = 1, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        FilledTonalIconButton(onClick = { onChange(value - step) }, enabled = value > range.first, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.stepper_decrease, label))
        }
        Text(
            text = "$value",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(48.dp),
            textAlign = TextAlign.Center,
        )
        FilledTonalIconButton(onClick = { onChange(value + step) }, enabled = value < range.last, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.stepper_increase, label))
        }
    }
}

/** Grid thumbnail with the screen's aspect ratio. */
@Composable
private fun GridPreview(grid: GridSpec, modifier: Modifier = Modifier) {
    Column(
        modifier
            .aspectRatio(16f / 10f)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(10.dp))
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        repeat(grid.rows) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(grid.columns) {
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f, matchHeightConstraintsFirst = true)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(3.dp)),
                    )
                }
            }
        }
    }
}
