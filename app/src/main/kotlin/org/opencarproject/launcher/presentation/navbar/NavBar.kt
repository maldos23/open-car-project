package org.opencarproject.launcher.presentation.navbar

import android.view.HapticFeedbackConstants
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.BackgroundStyle
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.NavBarBackground
import org.opencarproject.launcher.core.model.NavExtraButton
import org.opencarproject.launcher.core.pure.AccentPalette
import org.opencarproject.launcher.core.pure.NavBarMath
import kotlin.math.abs

/** What the bar asks the system to do. */
enum class NavCommand { BACK, HOME, RECENTS, ASSISTANT, SPLIT_SCREEN, NOTIFICATIONS, QUICK_SETTINGS, PREVIOUS_APP }

/** A button of the navigation bar: its name, what a tap does and, for some, what holding it does. */
enum class NavAction(val label: Int, val tap: NavCommand, val holdLabel: Int? = null, val hold: NavCommand? = null) {
    BACK(R.string.nav_back, NavCommand.BACK),
    HOME(R.string.nav_home, NavCommand.HOME, R.string.element_assistant, NavCommand.ASSISTANT),
    RECENTS(R.string.nav_recents, NavCommand.RECENTS, R.string.nav_split_screen, NavCommand.SPLIT_SCREEN),
    NOTIFICATIONS(R.string.notifications, NavCommand.NOTIFICATIONS),
    QUICK_SETTINGS(R.string.nav_quick_settings, NavCommand.QUICK_SETTINGS),
    ASSISTANT(R.string.element_assistant, NavCommand.ASSISTANT),
}

/** The buttons shown, from left to right. */
private fun buttonsOf(settings: LauncherSettings): List<NavAction> = listOfNotNull(
    NavAction.BACK,
    NavAction.HOME,
    NavAction.RECENTS,
    settings.navExtraButton.action,
)

internal val NavExtraButton.action: NavAction?
    get() = when (this) {
        NavExtraButton.NONE -> null
        NavExtraButton.NOTIFICATIONS -> NavAction.NOTIFICATIONS
        NavExtraButton.QUICK_SETTINGS -> NavAction.QUICK_SETTINGS
        NavExtraButton.ASSISTANT -> NavAction.ASSISTANT
    }

/** What the bar reflects besides the settings. */
data class NavBarState(
    /** Back closes the on-screen keyboard first, and looks like it. */
    val keyboardOpen: Boolean = false,
    /** How many notifications are waiting: a dot on their button, which rings when one arrives. */
    val unread: Int = 0,
    /** The launcher is in front: the home icon stays lit. */
    val homeInFront: Boolean = false,
)

/** Without a touch for this long the icons dim (if set). */
private const val IDLE_MS = 5_000L

/** Wider than any button: a hand that slides to steady itself must not switch apps. */
private val SWIPE = 160.dp

/** The most the buttons follow a swipe. */
private val PULL = 24.dp

/** A tap may slide this far on a bumpy road before it counts as a swipe. */
private val TOUCH_SLOP = 24.dp

/** Longer than Android's: a hesitant press must not split the screen. */
private const val HOLD_MS = 800L

private const val TAP_MS = 110
private const val COLOR_MS = 350
private const val APPEAR_MS = 240
private const val APPEAR_STEP_MS = 45

/** A plain tap ends before the ring starts. */
private const val HOLD_DELAY_MS = 200L

/** Same color as the launcher's flat background, or the theme's surface behind the other styles. */
@Composable
private fun barColor(settings: LauncherSettings): Color = when (settings.navBarBackground) {
    NavBarBackground.BLACK -> Color.Black
    NavBarBackground.LAUNCHER ->
        settings.backgroundColor?.takeIf { settings.background == BackgroundStyle.SOLID }?.let(::Color)
            ?: MaterialTheme.colorScheme.surface
}

/** Touch thresholds for a moving car; a longer hold chosen in Accessibility still wins. */
private class DrivingTouch(base: ViewConfiguration, override val touchSlop: Float) : ViewConfiguration by base {
    override val longPressTimeoutMillis: Long = maxOf(HOLD_MS, base.longPressTimeoutMillis)
}

/** The launcher's navigation bar: three plain line icons on the launcher's background color. */
@Composable
fun NavBar(settings: LauncherSettings, state: NavBarState, onCommand: (NavCommand) -> Unit, modifier: Modifier = Modifier) {
    val base = LocalViewConfiguration.current
    val slop = with(LocalDensity.current) { TOUCH_SLOP.toPx() }
    CompositionLocalProvider(LocalViewConfiguration provides remember(base, slop) { DrivingTouch(base, slop) }) {
        Bar(settings, state, onCommand, modifier)
    }
}

@Composable
private fun Bar(settings: LauncherSettings, state: NavBarState, onCommand: (NavCommand) -> Unit, modifier: Modifier) {
    val base = barColor(settings)
    val inkOnBase = Color(
        if (settings.navBarAccent) AccentPalette.iconOn(base.toArgb(), MaterialTheme.colorScheme.primary.toArgb())
        else AccentPalette.legibleOn(base.toArgb()),
    )
    // Day to night, or a new accent, without a flash.
    val background by animateColorAsState(base, tween(COLOR_MS), label = "background")
    val ink by animateColorAsState(inkOnBase, tween(COLOR_MS), label = "ink")
    var touches by remember { mutableIntStateOf(0) }
    var idle by remember { mutableStateOf(false) }
    // A new notification lights the bar up too.
    LaunchedEffect(touches, state.unread, settings.navBarDim) {
        idle = false
        if (settings.navBarDim) {
            delay(IDLE_MS)
            idle = true
        }
    }
    val dimmed = remember(inkOnBase, base) { AccentPalette.dimAlpha(inkOnBase.toArgb(), base.toArgb()) }
    // Fades slowly, so it goes unnoticed, and wakes at once under the finger.
    val light by animateFloatAsState(if (idle) dimmed else 1f, tween(if (idle) 900 else 100), label = "light")
    // A swipe along the bar goes back to the previous app; the buttons follow the finger a little.
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val pull = remember { Animatable(0f) }
    var dragged by remember { mutableFloatStateOf(0f) }
    val swipePx = with(LocalDensity.current) { SWIPE.toPx() }
    val pullPx = with(LocalDensity.current) { PULL.toPx() }
    val follow = { delta: Float ->
        val before = abs(dragged) >= swipePx
        dragged += delta
        // A tick where letting go starts to count.
        if (abs(dragged) >= swipePx != before) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        scope.launch { pull.snapTo(NavBarMath.rubberBand(dragged, pullPx)) }
        Unit
    }
    val release = { scope.launch { pull.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) }; Unit }
    val command by rememberUpdatedState(onCommand)
    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .background(background)
            // Only watches: the buttons still get every touch.
            .pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial); touches++ } },
    ) {
        // On a side bar back stays at the bottom, the nearest to the hand, as on Android's.
        val vertical = maxHeight > maxWidth
        val swipe = Modifier.pointerInput(vertical, swipePx) {
            val start = { _: Offset -> dragged = 0f }
            // Only a lifted finger counts: the system also ends the gesture, when an app goes full screen.
            val end = { if (abs(dragged) >= swipePx) command(NavCommand.PREVIOUS_APP); release() }
            if (vertical) detectVerticalDragGestures(start, end, release) { change, delta -> change.consume(); follow(delta) }
            else detectHorizontalDragGestures(start, end, release) { change, delta -> change.consume(); follow(delta) }
        }
        val buttons = buttonsOf(settings).let { if (settings.navBackOnRight != vertical) it.reversed() else it }
        val length = if (vertical) maxHeight.value else maxWidth.value
        val slot = NavBarMath.slot(buttons.size, length, settings.navIconSize.slotDp.toFloat())
        Box(Modifier.fillMaxSize().then(swipe)) {
            buttons.forEachIndexed { index, action ->
                key(action) {
                    // One after another when the bar appears.
                    val appear = remember { Animatable(0f) }
                    LaunchedEffect(Unit) { appear.animateTo(1f, tween(APPEAR_MS, delayMillis = index * APPEAR_STEP_MS)) }
                    // Glides to its new place when the order, the position or the size changes.
                    val at by animateDpAsState(
                        NavBarMath.offset(index, buttons.size, length, slot, settings.navBarAlign).dp,
                        spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow),
                        label = "at",
                    )
                    val place = if (vertical) Modifier.offset { IntOffset(0, at.roundToPx()) }.fillMaxWidth().height(slot.dp)
                    else Modifier.offset { IntOffset(at.roundToPx(), 0) }.fillMaxHeight().width(slot.dp)
                    NavButton(action, settings, state, base, ink, place.graphicsLayer {
                        alpha = appear.value * light
                        translationX = if (vertical) 0f else pull.value
                        translationY = (1f - appear.value) * 10.dp.toPx() + if (vertical) pull.value else 0f
                    }, onCommand)
                }
            }
        }
    }
}

/** As thick as the bar and long enough to hit without looking. */
@Composable
private fun NavButton(
    action: NavAction,
    settings: LauncherSettings,
    state: NavBarState,
    base: Color,
    ink: Color,
    modifier: Modifier,
    onCommand: (NavCommand) -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val view = LocalView.current
    // A short tick on touch, as Android's own buttons do; the system's vibration setting rules.
    // Collected one by one: a tap shorter than a frame never shows in [pressed].
    LaunchedEffect(interactions) {
        interactions.interactions.collect { if (it is PressInteraction.Press) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
    }
    // Gives under the finger and springs back.
    val scale by animateFloatAsState(if (pressed) 0.82f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "press")
    val halo by animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 80 else 260), label = "halo")
    // Buttons with a second action show how long is left to hold.
    val hold = remember { Animatable(0f) }
    val holdMs = LocalViewConfiguration.current.longPressTimeoutMillis.toInt()
    LaunchedEffect(pressed) {
        if (!pressed) return@LaunchedEffect hold.snapTo(0f)
        if (action.hold == null) return@LaunchedEffect
        delay(HOLD_DELAY_MS)
        hold.animateTo(1f, tween((holdMs - HOLD_DELAY_MS.toInt()).coerceAtLeast(0), easing = LinearEasing))
    }
    // 0..1..0 after each tap; every icon turns it into its own small gesture.
    val tap = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val iconSize by animateDpAsState(settings.navIconSize.iconDp.dp, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow), label = "size")
    val hidesKeyboard = action == NavAction.BACK && state.keyboardOpen
    // The arrow turns down, to where the keyboard goes.
    val turn by animateFloatAsState(if (hidesKeyboard) -90f else 0f, spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow), label = "turn")
    val swing = remember { Animatable(0f) }
    if (action == NavAction.NOTIFICATIONS) {
        var known by remember { mutableIntStateOf(state.unread) }
        LaunchedEffect(state.unread) {
            val arrived = state.unread > known
            known = state.unread
            // Dies out like a bell.
            if (arrived) for (degrees in listOf(16f, -13f, 9f, -5f, 0f)) swing.animateTo(degrees, tween(90)) else swing.snapTo(0f)
        }
    }
    val lit by animateFloatAsState(if (action == NavAction.HOME && state.homeInFront) 1f else 0f, tween(300), label = "lit")
    val label = stringResource(if (hidesKeyboard) R.string.nav_hide_keyboard else action.label)
    val unread = stringResource(R.string.nav_unread)
    val previousApp = stringResource(R.string.nav_previous_app)
    Box(
        modifier
            .combinedClickable(
                interactionSource = interactions,
                indication = null, // The halo below replaces the rectangular ripple.
                role = Role.Button,
                onLongClickLabel = action.holdLabel?.let { stringResource(it) },
                onLongClick = action.hold?.let { hold ->
                    {
                        // Stronger than the touch: the second action has started, the finger can go.
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onCommand(hold)
                    }
                },
                hapticFeedbackEnabled = false, // Done above, through the view's own setting.
                onClick = {
                    scope.launch {
                        tap.animateTo(1f, tween(TAP_MS))
                        tap.animateTo(0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow))
                    }
                    onCommand(action.tap)
                },
            )
            .semantics {
                contentDescription = label
                if (action == NavAction.NOTIFICATIONS && state.unread > 0) stateDescription = unread
                // The swipe along the bar, for TalkBack.
                if (action == NavAction.RECENTS) {
                    customActions = listOf(CustomAccessibilityAction(previousApp) { onCommand(NavCommand.PREVIOUS_APP); true })
                }
            }
            .drawBehind {
                // A soft pill that opens from the middle while the button is held down.
                val pill = Size(72.dp.toPx() * (0.7f + 0.3f * halo), 40.dp.toPx()).let { Size(minOf(it.width, size.width), minOf(it.height, size.height)) }
                val corner = Offset((size.width - pill.width) / 2, (size.height - pill.height) / 2)
                drawRoundRect(ink.copy(alpha = 0.14f * halo), corner, pill, CornerRadius(pill.minDimension / 2))
                if (hold.value > 0f) {
                    val stroke = 2.5f.dp.toPx()
                    val ring = Size(pill.height - stroke, pill.height - stroke)
                    drawArc(ink, -90f, 360f * hold.value, useCenter = false, Offset(center.x - ring.width / 2, center.y - ring.height / 2), ring, style = Stroke(stroke, cap = StrokeCap.Round))
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val hasDot = action == NavAction.NOTIFICATIONS && state.unread > 0
        Box(Modifier.size(iconSize).graphicsLayer { scaleX = scale; scaleY = scale }) {
            // One drawing melts into the other.
            Crossfade(settings.navIconStyle, animationSpec = tween(220), label = "style") { style ->
                NavGlyph(
                    action,
                    style,
                    ink,
                    Modifier.fillMaxSize().graphicsLayer {
                        rotationZ = turn + swing.value
                        // The bell hangs from its top.
                        if (action == NavAction.NOTIFICATIONS) transformOrigin = TransformOrigin(0.5f, 0.1f)
                    },
                    tap = { tap.value },
                    lit = { lit },
                )
            }
            val dot by animateFloatAsState(if (hasDot) 1f else 0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow), label = "dot")
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .graphicsLayer { scaleX = dot; scaleY = dot }
                    .background(Color(AccentPalette.iconOn(base.toArgb(), MaterialTheme.colorScheme.error.toArgb())), CircleShape),
            )
        }
    }
}
