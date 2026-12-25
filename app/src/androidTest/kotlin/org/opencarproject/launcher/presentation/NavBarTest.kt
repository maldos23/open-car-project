package org.opencarproject.launcher.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.NavExtraButton
import org.opencarproject.launcher.core.model.NavIconSize
import org.opencarproject.launcher.core.ui.theme.LauncherTheme
import org.opencarproject.launcher.presentation.navbar.NavBar
import org.opencarproject.launcher.presentation.navbar.NavBarState
import org.opencarproject.launcher.presentation.navbar.NavCommand

/** What each touch on the navigation bar asks the system to do. */
@RunWith(AndroidJUnit4::class)
class NavBarTest {

    @get:Rule
    val rule = createComposeRule()

    private val commands = mutableListOf<NavCommand>()
    private var settings by mutableStateOf(LauncherSettings(navBar = true))
    private var state by mutableStateOf(NavBarState())

    private fun show(size: DpSize = DpSize(1000.dp, 48.dp)) = rule.setContent {
        LauncherTheme { Box(Modifier.size(size).testTag("bar")) { NavBar(settings, state, { commands += it }) } }
    }

    private fun text(id: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
    private fun button(label: Int) = rule.onNodeWithContentDescription(text(label))
    private fun left(label: Int) = button(label).getUnclippedBoundsInRoot().left
    private fun top(label: Int) = button(label).getUnclippedBoundsInRoot().top

    @Test
    fun tapsPressTheSystemButtons() {
        show()
        listOf(R.string.nav_back, R.string.nav_home, R.string.nav_recents).forEach { button(it).performTouchInput { click() } }
        rule.runOnIdle { assertEquals(listOf(NavCommand.BACK, NavCommand.HOME, NavCommand.RECENTS), commands) }
    }

    @Test
    fun holdingRunsTheSecondActionOnly() {
        show()
        button(R.string.nav_home).performTouchInput { longClick() }
        button(R.string.nav_recents).performTouchInput { longClick() }
        rule.runOnIdle { assertEquals(listOf(NavCommand.ASSISTANT, NavCommand.SPLIT_SCREEN), commands) }
    }

    @Test
    fun aLongSwipeOpensThePreviousAppAndAShortOneDoesNothing() {
        show()
        fun swipe(distance: Float) = rule.onNodeWithTag("bar").performTouchInput {
            swipe(center, center + Offset(distance * density, 0f), durationMillis = 300)
        }
        swipe(120f)
        rule.runOnIdle { assertEquals(emptyList<NavCommand>(), commands) }
        swipe(-300f)
        rule.runOnIdle { assertEquals(listOf(NavCommand.PREVIOUS_APP), commands) }
    }

    @Test
    fun aTapThatSlidesOnABumpStillCounts() {
        show()
        button(R.string.nav_home).performTouchInput { swipe(center, center + Offset(18 * density, 0f), durationMillis = 120) }
        rule.runOnIdle { assertEquals(listOf(NavCommand.HOME), commands) }
    }

    @Test
    fun aSwipeCutShortByTheSystemDoesNothing() {
        show()
        button(R.string.nav_home).performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(-30 * density, 0f)) }
            cancel()
        }
        rule.runOnIdle { assertEquals(emptyList<NavCommand>(), commands) }
    }

    @Test
    fun backSaysThatItHidesTheKeyboard() {
        show()
        state = NavBarState(keyboardOpen = true)
        button(R.string.nav_hide_keyboard).performTouchInput { click() }
        rule.runOnIdle { assertEquals(listOf(NavCommand.BACK), commands) }
    }

    @Test
    fun orderFollowsTheSettingAndTheSideOfTheBar() {
        show()
        assertTrue(left(R.string.nav_back) < left(R.string.nav_recents))
        settings = settings.copy(navBackOnRight = true, navExtraButton = NavExtraButton.QUICK_SETTINGS)
        rule.waitForIdle()
        assertTrue(left(R.string.nav_quick_settings) < left(R.string.nav_recents))
        assertTrue(left(R.string.nav_recents) < left(R.string.nav_back))
    }

    @Test
    fun aSideBarStacksTheButtonsWithBackAtTheBottom() {
        show(DpSize(48.dp, 480.dp))
        assertTrue(top(R.string.nav_recents) < top(R.string.nav_home))
        assertTrue(top(R.string.nav_home) < top(R.string.nav_back))
        button(R.string.nav_back).performTouchInput { click() }
        rule.runOnIdle { assertEquals(listOf(NavCommand.BACK), commands) }
    }

    @Test
    fun touchAreasAreLargeEnoughForDriving() {
        settings = settings.copy(navIconSize = NavIconSize.SMALL)
        show()
        listOf(R.string.nav_back, R.string.nav_home, R.string.nav_recents).forEach {
            button(it).assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
        }
    }
}
