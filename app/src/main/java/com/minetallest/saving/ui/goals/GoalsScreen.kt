package com.minetallest.saving.ui.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minetallest.saving.R
import com.minetallest.saving.domain.model.GoalsFilter
import com.minetallest.saving.ui.components.EmptyState
import com.minetallest.saving.ui.components.GoalCard
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    state: GoalsUiState,
    currencyCode: String,
    today: LocalDate,
    listState: LazyListState,
    scrollToTopTick: Int,
    onFilterChange: (GoalsFilter) -> Unit,
    onOpenGoal: (String) -> Unit,
    onNewGoal: () -> Unit,
    onSeeCompleted: () -> Unit,
) {
    LaunchedEffect(scrollToTopTick) {
        if (scrollToTopTick > 0 && listState.layoutInfo.totalItemsCount > 0) listState.scrollToItem(0)
    }
    val visible = if (state.filter == GoalsFilter.ACTIVE) state.active else state.completed
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.goals_title)) })
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = state.filter == GoalsFilter.ACTIVE,
                onClick = { onFilterChange(GoalsFilter.ACTIVE) },
                label = { Text(stringResource(R.string.goals_filter_active)) },
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = state.filter == GoalsFilter.COMPLETED,
                onClick = { onFilterChange(GoalsFilter.COMPLETED) },
                label = { Text(stringResource(R.string.goals_filter_completed)) },
            )
        }
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                Box(Modifier.fillMaxSize()) {
                    if (visible.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (state.filter == GoalsFilter.ACTIVE) {
                                EmptyState(
                                    icon = Icons.Outlined.Savings,
                                    title = stringResource(R.string.goals_empty_active_title),
                                    body = stringResource(R.string.goals_empty_active_body),
                                    actionLabel = stringResource(R.string.goals_new_goal),
                                    onAction = onNewGoal,
                                    secondaryLabel = if (state.completedCount > 0) {
                                        stringResource(R.string.goals_see_completed)
                                    } else {
                                        null
                                    },
                                    onSecondary = if (state.completedCount > 0) onSeeCompleted else null,
                                )
                            } else {
                                EmptyState(
                                    icon = Icons.Outlined.Savings,
                                    title = stringResource(R.string.goals_empty_completed_title),
                                    body = stringResource(R.string.goals_empty_completed_body),
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(visible, key = { it.id }) { goal ->
                                GoalCard(
                                    goal = goal,
                                    currencyCode = currencyCode,
                                    today = today,
                                    onClick = { onOpenGoal(goal.id) },
                                    showStatus = true,
                                )
                            }
                        }
                        ExtendedFloatingActionButton(
                            onClick = onNewGoal,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .navigationBarsPadding()
                                .padding(16.dp),
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            text = { Text(stringResource(R.string.goals_new_goal)) },
                        )
                    }
                }
            }
        }
    }
}
