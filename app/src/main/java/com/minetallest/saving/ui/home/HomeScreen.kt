package com.minetallest.saving.ui.home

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minetallest.saving.R
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.ui.components.EmptyState
import com.minetallest.saving.ui.components.GoalCard
import com.minetallest.saving.ui.components.GoalProgressBar
import com.minetallest.saving.ui.theme.SignatureCardShape
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    currencyCode: String,
    today: LocalDate,
    listState: LazyListState,
    scrollToTopTick: Int,
    onOpenSettings: () -> Unit,
    onOpenGoal: (String) -> Unit,
    onSeeAll: () -> Unit,
    onSeeCompleted: () -> Unit,
    onCreateGoal: () -> Unit,
    onAddMoney: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    LaunchedEffect(scrollToTopTick) {
        if (scrollToTopTick > 0 && listState.layoutInfo.totalItemsCount > 0) listState.scrollToItem(0)
    }
    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.app_name)) },
            actions = {
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.action_settings),
                    )
                }
            },
        )
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.goals.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        icon = Icons.Outlined.Savings,
                        title = stringResource(R.string.home_empty_title),
                        body = stringResource(R.string.home_empty_body),
                        actionLabel = stringResource(R.string.home_create_goal),
                        onAction = onCreateGoal,
                    )
                }
            }
            else -> {
                Box(Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "total") {
                            val fraction = if (state.totalTargetMinor <= 0L) {
                                0f
                            } else {
                                (state.totalSavedMinor.toDouble() / state.totalTargetMinor.toDouble())
                                    .coerceIn(0.0, 1.0)
                                    .toFloat()
                            }
                            val reached = state.totalTargetMinor > 0L && state.totalSavedMinor >= state.totalTargetMinor
                            val percent = if (state.totalTargetMinor <= 0L) {
                                0
                            } else {
                                ((state.totalSavedMinor * 100L) / state.totalTargetMinor).coerceIn(0L, 100L).toInt()
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = SignatureCardShape,
                                colors = CardDefaults.cardColors(
                                    containerColor = scheme.primaryContainer,
                                    contentColor = scheme.onPrimaryContainer,
                                ),
                            ) {
                                Column(Modifier.padding(24.dp)) {
                                    Text(
                                        text = stringResource(R.string.home_total_saved),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = Money.format(state.totalSavedMinor, currencyCode),
                                        style = MaterialTheme.typography.displaySmall,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = pluralStringResource(
                                            R.plurals.home_across_goals,
                                            state.goals.size,
                                            Money.format(state.totalTargetMinor, currencyCode),
                                            state.goals.size,
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    GoalProgressBar(
                                        progress = fraction,
                                        color = scheme.primary,
                                        trackColor = scheme.onPrimaryContainer.copy(alpha = 0.16f),
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = if (reached) {
                                            stringResource(R.string.home_goal_reached)
                                        } else {
                                            stringResource(R.string.goal_percent, percent)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = stringResource(
                                            R.string.home_net_this_month,
                                            Money.format(state.netThisMonthMinor, currencyCode, withSign = true),
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                        item(key = "goals_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.home_your_goals),
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = onSeeAll) {
                                    Text(stringResource(R.string.home_see_all))
                                }
                            }
                        }
                        if (state.activeGoals.isEmpty()) {
                            item(key = "all_done") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
                                ) {
                                    Column(Modifier.padding(20.dp)) {
                                        Text(
                                            text = stringResource(R.string.home_all_completed_title),
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(R.string.home_all_completed_body),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = scheme.onSurfaceVariant,
                                        )
                                        TextButton(
                                            onClick = onSeeCompleted,
                                            contentPadding = PaddingValues(0.dp),
                                        ) {
                                            Text(stringResource(R.string.home_see_completed))
                                        }
                                    }
                                }
                            }
                        } else {
                            items(state.activeGoals.take(3), key = { it.id }) { goal ->
                                GoalCard(
                                    goal = goal,
                                    currencyCode = currencyCode,
                                    today = today,
                                    onClick = { onOpenGoal(goal.id) },
                                )
                            }
                        }
                    }
                    ExtendedFloatingActionButton(
                        onClick = onAddMoney,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .navigationBarsPadding()
                            .padding(16.dp),
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.home_add_money)) },
                    )
                }
            }
        }
    }
}
