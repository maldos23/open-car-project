package org.opencarproject.launcher.presentation.launcher

import java.io.IOException
import org.opencarproject.launcher.core.model.DockSide
import org.opencarproject.launcher.core.model.GridSpec
import org.opencarproject.launcher.domain.usecase.ReleaseRemovedWidgets
import org.opencarproject.launcher.domain.usecase.RestoreItem
import org.opencarproject.launcher.R
import org.opencarproject.launcher.core.model.CatalogItem
import org.opencarproject.launcher.core.model.CatalogItemKind
import org.opencarproject.launcher.core.model.Cell
import org.opencarproject.launcher.core.model.LauncherSettings
import org.opencarproject.launcher.core.model.LayoutDefinition
import org.opencarproject.launcher.core.model.LayoutMode
import org.opencarproject.launcher.core.model.PlacedItem
import org.opencarproject.launcher.domain.repository.CatalogRepository
import org.opencarproject.launcher.domain.repository.LayoutRepository
import org.opencarproject.launcher.domain.repository.SettingsRepository
import org.opencarproject.launcher.domain.repository.WidgetHostGateway
import org.opencarproject.launcher.domain.usecase.AddBoundWidget
import org.opencarproject.launcher.domain.usecase.AddItem
import org.opencarproject.launcher.domain.usecase.ChangeGridSize
import org.opencarproject.launcher.domain.usecase.DeleteWidgetId
import org.opencarproject.launcher.domain.usecase.LaunchApp
import org.opencarproject.launcher.domain.usecase.LaunchAssistant
import org.opencarproject.launcher.domain.usecase.LoadLayout
import org.opencarproject.launcher.domain.usecase.MoveItem
import org.opencarproject.launcher.domain.usecase.ObserveCatalog
import org.opencarproject.launcher.domain.usecase.ObserveSettings
import org.opencarproject.launcher.domain.usecase.RemoveItem
import org.opencarproject.launcher.domain.usecase.ResizeItem
import org.opencarproject.launcher.domain.usecase.UpdateSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Layout repository whose save takes a while, like DataStore: exposes lost updates. */
private class SlowLayoutRepository(initial: LayoutDefinition) : LayoutRepository {
    val state = MutableStateFlow(initial)
    override fun observeLayout(): Flow<LayoutDefinition> = state
    override suspend fun saveLayout(layout: LayoutDefinition) {
        delay(50)
        state.value = layout
    }
}

/** The one app that can't be opened. */
private const val GONE = "pkg/gone"

private open class NoopHost : WidgetHostGateway {
    override fun allocateAppWidgetId() = 1
    override fun bindWidgetIfAllowed(appWidgetId: Int, provider: String) = true
    override fun deleteWidget(appWidgetId: Int) = Unit
    override fun launchApp(component: String) = component != GONE
    override fun launchAssistant() = Unit

    companion object : NoopHost()
}

private class RecordingHost : NoopHost() {
    val deleted = mutableListOf<Int>()
    override fun deleteWidget(appWidgetId: Int) { deleted += appWidgetId }
}

@OptIn(ExperimentalCoroutinesApi::class)
class LauncherViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun twoQuickDeletes_bothStick() = runTest(dispatcher) {
        val repo = SlowLayoutRepository(LayoutDefinition(items = listOf(app("a", 0), app("b", 2), app("c", 4))))
        val vm = viewModel(repo)
        advanceUntilIdle()

        vm.onDeleteItem("app-pkg/a")
        vm.onDeleteItem("app-pkg/b")
        advanceUntilIdle()

        assertEquals(listOf("app-pkg/c"), repo.state.value.items.map { it.id })
    }

    @Test
    fun lockedLayout_rejectsEditMode() = runTest(dispatcher) {
        val vm = viewModel(SlowLayoutRepository(LayoutDefinition()), LauncherSettings(lockLayout = true))
        val messages = mutableListOf<Int>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.messages.collect { messages += it } }
        advanceUntilIdle()

        assertFalse(vm.enterEditMode())
        advanceUntilIdle()
        assertEquals(LayoutMode.NORMAL, vm.uiState.value.layoutMode)
        assertEquals(listOf(R.string.layout_locked), messages)

        vm.onLockLayoutChange(false)
        advanceUntilIdle()
        assertTrue(vm.enterEditMode())
        advanceUntilIdle()
        assertEquals(LayoutMode.EDIT, vm.uiState.value.layoutMode)
    }

    @Test
    fun locking_endsTheEditInProgress() = runTest(dispatcher) {
        val vm = viewModel(SlowLayoutRepository(LayoutDefinition()))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        vm.enterEditMode()
        advanceUntilIdle()
        assertEquals(LayoutMode.EDIT, vm.uiState.value.layoutMode)

        vm.onLockLayoutChange(true)
        advanceUntilIdle()
        assertEquals(LayoutMode.NORMAL, vm.uiState.value.layoutMode)
        assertTrue(vm.settings.value.lockLayout)
    }

    @Test
    fun brokenShortcut_isOfferedAndRemovedEverywhere() = runTest(dispatcher) {
        val repo = SlowLayoutRepository(LayoutDefinition(items = listOf(app("gone", 0), app("b", 2))))
        val vm = viewModel(repo, LauncherSettings(dockLeftApps = listOf("pkg/b", GONE), dockRightApps = listOf(GONE)))
        advanceUntilIdle()

        vm.onLaunchApp("pkg/b")
        assertNull(vm.brokenShortcut.value)
        vm.onLaunchApp(GONE)
        assertEquals(GONE, vm.brokenShortcut.value)

        vm.onBrokenShortcutRemove()
        advanceUntilIdle()
        assertNull(vm.brokenShortcut.value)
        assertEquals(listOf("app-pkg/b"), repo.state.value.items.map { it.id })
        assertEquals(listOf("pkg/b"), vm.settings.value.dockLeftApps)
        assertEquals(emptyList<String>(), vm.settings.value.dockRightApps)
    }

    @Test
    fun brokenShortcut_dismissed_keepsIt() = runTest(dispatcher) {
        val repo = SlowLayoutRepository(LayoutDefinition(items = listOf(app("gone", 0))))
        val vm = viewModel(repo)
        advanceUntilIdle()

        vm.onLaunchApp(GONE)
        vm.onBrokenShortcutDismiss()
        advanceUntilIdle()
        assertNull(vm.brokenShortcut.value)
        assertEquals(1, repo.state.value.items.size)
    }

    @Test
    fun failedLaunch_withoutShortcut_onlyShowsAMessage() = runTest(dispatcher) {
        val vm = viewModel(SlowLayoutRepository(LayoutDefinition()))
        val messages = mutableListOf<Int>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.messages.collect { messages += it } }
        advanceUntilIdle()

        vm.onLaunchApp(GONE)
        advanceUntilIdle()
        assertNull(vm.brokenShortcut.value)
        assertEquals(listOf(R.string.app_missing), messages)
    }

    @Test
    fun undo_putsBackEverythingRemoved_lastFirst() = runTest(dispatcher) {
        val initial = LayoutDefinition(items = listOf(app("a", 0), widget(7, 2)))
        val repo = SlowLayoutRepository(initial)
        val host = RecordingHost()
        val vm = viewModel(repo, LauncherSettings(dockLeftApps = listOf("pkg/x", "pkg/y", "pkg/z")), host)
        advanceUntilIdle()

        vm.onDeleteItem("widget-7")
        advanceUntilIdle()
        vm.onDockAppRemove(DockSide.LEFT, "pkg/y")
        advanceUntilIdle()
        assertEquals(listOf("app-pkg/a"), repo.state.value.items.map { it.id })
        assertEquals(listOf("pkg/x", "pkg/z"), vm.settings.value.dockLeftApps)
        assertEquals(emptyList<Int>(), host.deleted)

        vm.onUndoRemoval()
        advanceUntilIdle()
        assertEquals(listOf("pkg/x", "pkg/y", "pkg/z"), vm.settings.value.dockLeftApps)
        assertEquals(1, vm.removals.value.size)

        vm.onUndoRemoval()
        advanceUntilIdle()
        assertEquals(initial, repo.state.value)
        assertTrue(vm.removals.value.isEmpty())
        vm.onRemovalsExpired()
        advanceUntilIdle()
        assertEquals(emptyList<Int>(), host.deleted)
    }

    @Test
    fun expiredUndo_freesTheWidget_butNotOneDeletedRightThen() = runTest(dispatcher) {
        val repo = SlowLayoutRepository(LayoutDefinition(items = listOf(widget(7, 0), widget(8, 2))))
        val host = RecordingHost()
        val vm = viewModel(repo, host = host)
        advanceUntilIdle()
        vm.onDeleteItem("widget-7")
        advanceUntilIdle()

        vm.onDeleteItem("widget-8")
        vm.onRemovalsExpired()
        advanceUntilIdle()
        assertEquals(listOf(7), host.deleted)
        assertEquals(listOf(8), repo.state.value.removedWidgetIds)
        assertEquals(1, vm.removals.value.size)
    }

    @Test
    fun widgetsLeftByADeadProcess_areFreedAtStartup() = runTest(dispatcher) {
        val repo = SlowLayoutRepository(LayoutDefinition(items = listOf(widget(7, 0)), removedWidgetIds = listOf(9)))
        val host = RecordingHost()
        viewModel(repo, host = host)
        advanceUntilIdle()
        assertEquals(listOf(9), host.deleted)
        assertEquals(emptyList<Int>(), repo.state.value.removedWidgetIds)
    }

    @Test
    fun fullStorageAtStartup_stillLoadsTheHomeScreen() = runTest(dispatcher) {
        val saved = LayoutDefinition(items = listOf(widget(7, 0)), removedWidgetIds = listOf(9))
        val repo = object : LayoutRepository by SlowLayoutRepository(saved) {
            override suspend fun saveLayout(layout: LayoutDefinition) = throw IOException("no space left")
        }
        val vm = viewModel(repo)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        assertTrue(vm.ready.value)
        assertEquals(listOf("widget-7"), vm.uiState.value.items.map { it.id })
    }

    @Test
    fun cancelledWidgetSetup_offersNoUndo() = runTest(dispatcher) {
        val repo = SlowLayoutRepository(LayoutDefinition(items = listOf(widget(7, 0))))
        val host = RecordingHost()
        val vm = viewModel(repo, host = host)
        advanceUntilIdle()
        vm.onWidgetConfigureCancelled(7)
        advanceUntilIdle()
        assertTrue(repo.state.value.items.isEmpty())
        assertEquals(listOf(7), host.deleted)
        assertTrue(vm.removals.value.isEmpty())
    }

    @Test
    fun undoWithoutRoom_saysSoAndCanBeTriedAgain() = runTest(dispatcher) {
        val grid = GridSpec(columns = 1, rows = 1)
        val repo = SlowLayoutRepository(LayoutDefinition(grid = grid, items = listOf(app("a", 0)), columnScale = LayoutDefinition.COLUMN_SCALE))
        val vm = viewModel(repo)
        val messages = mutableListOf<Int>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.messages.collect { messages += it } }
        advanceUntilIdle()
        vm.onDeleteItem("app-pkg/a")
        advanceUntilIdle()
        vm.onAddItem(CatalogItem(CatalogItemKind.APP, "pkg/b", "b", "pkg"))
        advanceUntilIdle()

        vm.onUndoRemoval()
        advanceUntilIdle()
        assertEquals(listOf(R.string.grid_no_space), messages)
        assertEquals(1, vm.removals.value.size)
    }

    private fun widget(id: Int, column: Int) = app("w", column).copy(id = "widget-$id", kind = CatalogItemKind.WIDGET, widgetId = id)

    private fun viewModel(
        repo: LayoutRepository,
        initial: LauncherSettings = LauncherSettings(),
        host: WidgetHostGateway = NoopHost,
    ): LauncherViewModel {
        val settings = object : SettingsRepository {
            private val state = MutableStateFlow(initial)
            override fun observeSettings() = state
            override suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) = state.update(transform)
        }
        val catalog = object : CatalogRepository {
            override fun observeCatalog() = flowOf(emptyList<CatalogItem>())
        }
        return LauncherViewModel(
            observeCatalog = ObserveCatalog(catalog),
            loadLayout = LoadLayout(repo),
            addItem = AddItem(NoopHost, repo),
            addBoundWidget = AddBoundWidget(repo),
            deleteWidgetId = DeleteWidgetId(NoopHost),
            removeItem = RemoveItem(repo),
            restoreItem = RestoreItem(repo),
            releaseRemovedWidgets = ReleaseRemovedWidgets(host, repo),
            moveItem = MoveItem(repo),
            resizeItem = ResizeItem(repo),
            launchApp = LaunchApp(NoopHost),
            launchAssistant = LaunchAssistant(NoopHost),
            observeSettings = ObserveSettings(settings),
            updateSettings = UpdateSettings(settings),
            changeGridSize = ChangeGridSize(repo),
        )
    }

    private fun app(name: String, column: Int) = PlacedItem(
        id = PlacedItem.identity(CatalogItemKind.APP, "pkg/$name", -1),
        kind = CatalogItemKind.APP,
        componentKey = "pkg/$name",
        cell = Cell(0, column),
        span = Cell(1, 1),
        title = name,
        packageName = "pkg",
    )
}
