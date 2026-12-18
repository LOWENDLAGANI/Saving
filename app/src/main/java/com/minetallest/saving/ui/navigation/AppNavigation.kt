package com.minetallest.saving.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import com.minetallest.saving.R
import com.minetallest.saving.SavingApplication
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.GoalsFilter
import com.minetallest.saving.domain.model.Settings
import com.minetallest.saving.ui.activity.ActivityScreen
import com.minetallest.saving.ui.activity.ActivityViewModel
import com.minetallest.saving.ui.appViewModelFactory
import com.minetallest.saving.ui.entrysheet.EntrySheet
import com.minetallest.saving.ui.entrysheet.EntrySheetMode
import com.minetallest.saving.ui.entrysheet.EntrySheetResult
import com.minetallest.saving.ui.entrysheet.GoalPickerSheet
import com.minetallest.saving.ui.entrysheet.GoalReachedInfo
import com.minetallest.saving.ui.entrysheet.GoalReachedSheet
import com.minetallest.saving.ui.goaldetail.GoalDetailScreen
import com.minetallest.saving.ui.goaldetail.GoalDetailViewModel
import com.minetallest.saving.ui.goalform.GoalFormScreen
import com.minetallest.saving.ui.goalform.GoalFormViewModel
import com.minetallest.saving.ui.goals.GoalsScreen
import com.minetallest.saving.ui.goals.GoalsViewModel
import com.minetallest.saving.ui.home.HomeScreen
import com.minetallest.saving.ui.home.HomeViewModel
import com.minetallest.saving.ui.insights.InsightsScreen
import com.minetallest.saving.ui.insights.InsightsViewModel
import com.minetallest.saving.ui.settings.SettingsScreen
import com.minetallest.saving.ui.settings.SettingsViewModel
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data object HomeKey : NavKey

@Serializable
data object GoalsKey : NavKey

@Serializable
data object ActivityKey : NavKey

@Serializable
data object InsightsKey : NavKey

@Serializable
data object SettingsKey : NavKey

@Serializable
data class GoalKey(val goalId: String) : NavKey

@Serializable
data class GoalFormKey(val goalId: String?, val formId: String) : NavKey

private enum class Tab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME(R.string.tab_home, Icons.Filled.Home, Icons.Outlined.Home),
    GOALS(R.string.tab_goals, Icons.Filled.Savings, Icons.Outlined.Savings),
    ACTIVITY(R.string.tab_activity, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    INSIGHTS(R.string.tab_insights, Icons.Filled.ShowChart, Icons.Outlined.ShowChart),
}

private data class EntrySheetRequest(
    val nonce: Int,
    val mode: EntrySheetMode,
    val goalId: String,
    val entryId: String?,
)

@OptIn(ExperimentalMaterial3AdaptiveApi::class)
@Composable
fun MainScaffold(settingsVm: SettingsViewModel) {
    val context = LocalContext.current
    val container = remember(context) { (context.applicationContext as SavingApplication).container }
    val settings by settingsVm.settings.collectAsStateWithLifecycle()
    val currencyCode = settings?.currencyCode ?: "USD"
    val today = container.clock.today()

    val homeVm: HomeViewModel = viewModel(
        factory = appViewModelFactory { HomeViewModel(it.container.savingsRepository, it.container.clock) },
    )
    val goalsVm: GoalsViewModel = viewModel(
        factory = appViewModelFactory { GoalsViewModel(it.container.savingsRepository) },
    )
    val activityVm: ActivityViewModel = viewModel(
        factory = appViewModelFactory { ActivityViewModel(it.container.savingsRepository) },
    )
    val insightsVm: InsightsViewModel = viewModel(
        factory = appViewModelFactory { InsightsViewModel(it.container.savingsRepository, it.container.clock) },
    )

    val homeState by homeVm.uiState.collectAsStateWithLifecycle()
    val goalsState by goalsVm.uiState.collectAsStateWithLifecycle()
    val activityState by activityVm.uiState.collectAsStateWithLifecycle()
    val insightsState by insightsVm.uiState.collectAsStateWithLifecycle()

    val homeStack = rememberNavBackStack(HomeKey)
    val goalsStack = rememberNavBackStack(GoalsKey)
    val activityStack = rememberNavBackStack(ActivityKey)
    val insightsStack = rememberNavBackStack(InsightsKey)

    var currentTabName by rememberSaveable { mutableStateOf(Tab.HOME.name) }
    val currentTab = Tab.entries.firstOrNull { it.name == currentTabName } ?: Tab.HOME
    val activeStack: NavBackStack<NavKey> = when (currentTab) {
        Tab.HOME -> homeStack
        Tab.GOALS -> goalsStack
        Tab.ACTIVITY -> activityStack
        Tab.INSIGHTS -> insightsStack
    }

    val homeListState = rememberLazyListState()
    val goalsListState = rememberLazyListState()
    val activityListState = rememberLazyListState()
    var homeTick by remember { mutableIntStateOf(0) }
    var goalsTick by remember { mutableIntStateOf(0) }
    var activityTick by remember { mutableIntStateOf(0) }
    var insightsTick by remember { mutableIntStateOf(0) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var goalReached by remember { mutableStateOf<GoalReachedInfo?>(null) }
    var entryRequest by remember { mutableStateOf<EntrySheetRequest?>(null) }
    var sheetNonce by remember { mutableIntStateOf(0) }
    var pickerOpen by remember { mutableStateOf(false) }

    fun showMessage(message: String, undoEntryId: String? = null) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = if (undoEntryId != null) context.getString(R.string.undo) else null,
                duration = if (undoEntryId != null) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed && undoEntryId != null) {
                val undo = container.savingsRepository.undoEntry(undoEntryId)
                if (undo.undone) {
                    if (undo.goalReached && undo.goalId != null && undo.goalName != null) {
                        goalReached = GoalReachedInfo(undo.goalId, undo.goalName, undo.savedMinor)
                    } else {
                        showMessage(context.getString(R.string.snackbar_undone))
                    }
                }
            }
        }
    }

    val onEntrySaved: (EntrySheetResult.Saved) -> Unit = { saved ->
        entryRequest = null
        val magnitude = Money.format(kotlin.math.abs(saved.signedMinor), currencyCode)
        val message = when {
            saved.wasEdit -> context.getString(R.string.snackbar_entry_updated)
            saved.signedMinor > 0L -> context.getString(R.string.snackbar_added, magnitude, saved.goalName)
            else -> context.getString(R.string.snackbar_withdrew, magnitude, saved.goalName)
        }
        showMessage(message, undoEntryId = if (saved.wasEdit) null else saved.entryId)
        if (saved.goalReached) {
            goalReached = GoalReachedInfo(saved.goalId, saved.goalName, saved.savedMinor)
        }
    }

    fun selectTab(tab: Tab) {
        if (tab == currentTab) {
            val stack = when (tab) {
                Tab.HOME -> homeStack
                Tab.GOALS -> goalsStack
                Tab.ACTIVITY -> activityStack
                Tab.INSIGHTS -> insightsStack
            }
            while (stack.size > 1) stack.removeLastOrNull()
            when (tab) {
                Tab.HOME -> homeTick++
                Tab.GOALS -> goalsTick++
                Tab.ACTIVITY -> activityTick++
                Tab.INSIGHTS -> insightsTick++
            }
        } else {
            currentTabName = tab.name
        }
    }

    fun openGoal(goalId: String) {
        val wasGoals = currentTab == Tab.GOALS
        currentTabName = Tab.GOALS.name
        if (!wasGoals) {
            while (goalsStack.size > 1) goalsStack.removeLastOrNull()
        }
        if (goalsStack.isEmpty()) goalsStack.add(GoalsKey)
        if (wasGoals && goalsStack.lastOrNull() is GoalKey) goalsStack.removeLastOrNull()
        if (goalsStack.lastOrNull() != GoalKey(goalId)) goalsStack.add(GoalKey(goalId))
    }

    fun openNewGoal() {
        currentTabName = Tab.GOALS.name
        goalsStack.add(GoalFormKey(goalId = null, formId = UUID.randomUUID().toString()))
    }

    fun startAddMoney() {
        val pick = if (homeState.activeGoals.isNotEmpty()) homeState.activeGoals else homeState.goals
        when {
            pick.isEmpty() -> Unit
            pick.size == 1 -> {
                sheetNonce++
                entryRequest = EntrySheetRequest(sheetNonce, EntrySheetMode.ADD, pick.first().id, null)
            }
            else -> pickerOpen = true
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val expanded = maxWidth >= 840.dp
        val showNav = activeStack.size == 1 ||
            (expanded && currentTab == Tab.GOALS && activeStack.firstOrNull() is GoalsKey)
        val listDetailStrategy = rememberListDetailSceneStrategy<NavKey>()

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showNav && !expanded) {
                    ShortNavigationBar {
                        Tab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            ShortNavigationBarItem(
                                selected = selected,
                                onClick = { selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                            )
                        }
                    }
                }
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showNav && expanded) {
                    NavigationRail {
                        Tab.entries.forEach { tab ->
                            val selected = tab == currentTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                            )
                        }
                    }
                }
                NavDisplay(
                    backStack = activeStack,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    onBack = { if (activeStack.size > 1) activeStack.removeLastOrNull() },
                    entryDecorators = listOf(
                        rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
                        rememberViewModelStoreNavEntryDecorator<NavKey>(),
                    ),
                    sceneStrategies = listOf(listDetailStrategy),
                    entryProvider = entryProvider {
                        entry<HomeKey> {
                            HomeScreen(
                                state = homeState,
                                currencyCode = currencyCode,
                                today = today,
                                listState = homeListState,
                                scrollToTopTick = homeTick,
                                onOpenSettings = { homeStack.add(SettingsKey) },
                                onOpenGoal = { goalId -> openGoal(goalId) },
                                onSeeAll = { currentTabName = Tab.GOALS.name },
                                onSeeCompleted = {
                                    goalsVm.setFilter(GoalsFilter.COMPLETED)
                                    currentTabName = Tab.GOALS.name
                                },
                                onCreateGoal = { openNewGoal() },
                                onAddMoney = { startAddMoney() },
                            )
                        }
                        entry<GoalsKey>(
                            metadata = ListDetailSceneStrategy.listPane(
                                detailPlaceholder = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.goal_detail_placeholder),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                },
                            ),
                        ) {
                            GoalsScreen(
                                state = goalsState,
                                currencyCode = currencyCode,
                                today = today,
                                listState = goalsListState,
                                scrollToTopTick = goalsTick,
                                onFilterChange = goalsVm::setFilter,
                                onOpenGoal = { goalId -> openGoal(goalId) },
                                onNewGoal = { openNewGoal() },
                                onSeeCompleted = { goalsVm.setFilter(GoalsFilter.COMPLETED) },
                            )
                        }
                        entry<GoalKey>(
                            metadata = ListDetailSceneStrategy.detailPane(),
                        ) { key ->
                            val detailVm: GoalDetailViewModel = viewModel(
                                key = "detail_${key.goalId}",
                                factory = appViewModelFactory {
                                    GoalDetailViewModel(it.container.savingsRepository, key.goalId)
                                },
                            )
                            val detailState by detailVm.uiState.collectAsStateWithLifecycle()
                            GoalDetailScreen(
                                state = detailState,
                                currencyCode = currencyCode,
                                today = today,
                                viewModel = detailVm,
                                onBack = {
                                    if (goalsStack.lastOrNull() is GoalKey) goalsStack.removeLastOrNull()
                                },
                                onEditGoal = {
                                    goalsStack.add(
                                        GoalFormKey(
                                            goalId = key.goalId,
                                            formId = UUID.randomUUID().toString(),
                                        ),
                                    )
                                },
                                onEntrySaved = onEntrySaved,
                                onMessage = { message -> showMessage(message) },
                            )
                        }
                        entry<GoalFormKey> { key ->
                            val formVm: GoalFormViewModel = viewModel(
                                key = "form_${key.formId}",
                                factory = appViewModelFactory {
                                    GoalFormViewModel(
                                        repository = it.container.savingsRepository,
                                        clock = it.container.clock,
                                        goalId = key.goalId,
                                        currencyCode = currencyCode,
                                    )
                                },
                            )
                            GoalFormScreen(
                                viewModel = formVm,
                                currencyCode = currencyCode,
                                today = today,
                                onClose = {
                                    if (goalsStack.lastOrNull() is GoalFormKey) goalsStack.removeLastOrNull()
                                },
                                onCreated = { created ->
                                    if (goalsStack.lastOrNull() is GoalFormKey) goalsStack.removeLastOrNull()
                                    if (goalsStack.lastOrNull() != GoalKey(created.goalId)) {
                                        goalsStack.add(GoalKey(created.goalId))
                                    }
                                    if (created.goalReached) {
                                        goalReached = GoalReachedInfo(
                                            created.goalId,
                                            created.goalName,
                                            created.savedMinor,
                                        )
                                    }
                                },
                            )
                        }
                        entry<ActivityKey> {
                            ActivityScreen(
                                state = activityState,
                                currencyCode = currencyCode,
                                today = today,
                                listState = activityListState,
                                scrollToTopTick = activityTick,
                                onFilterChange = activityVm::setFilter,
                                onOpenGoal = { goalId -> openGoal(goalId) },
                                onGoToGoals = { currentTabName = Tab.GOALS.name },
                            )
                        }
                        entry<InsightsKey> {
                            InsightsScreen(
                                state = insightsState,
                                currencyCode = currencyCode,
                                today = today,
                                onRangeChange = insightsVm::setRange,
                            )
                        }
                        entry<SettingsKey> {
                            SettingsScreen(
                                settings = settings ?: Settings(),
                                viewModel = settingsVm,
                                onBack = { if (homeStack.lastOrNull() is SettingsKey) homeStack.removeLastOrNull() },
                            )
                        }
                    },
                )
            }
        }

        entryRequest?.let { request ->
            EntrySheet(
                mode = request.mode,
                goalId = request.goalId,
                entryId = request.entryId,
                sheetKey = request.nonce,
                currencyCode = currencyCode,
                onDismiss = { entryRequest = null },
                onSaved = onEntrySaved,
            )
        }

        if (pickerOpen) {
            val pick = if (homeState.activeGoals.isNotEmpty()) homeState.activeGoals else homeState.goals
            GoalPickerSheet(
                goals = pick,
                currencyCode = currencyCode,
                onPick = { goalId ->
                    pickerOpen = false
                    sheetNonce++
                    entryRequest = EntrySheetRequest(sheetNonce, EntrySheetMode.ADD, goalId, null)
                },
                onDismiss = { pickerOpen = false },
            )
        }

        goalReached?.let { info ->
            GoalReachedSheet(
                info = info,
                currencyCode = currencyCode,
                onDone = { goalReached = null },
                onAddExtra = {
                    goalReached = null
                    sheetNonce++
                    entryRequest = EntrySheetRequest(sheetNonce, EntrySheetMode.ADD, info.goalId, null)
                },
            )
        }
    }
}
