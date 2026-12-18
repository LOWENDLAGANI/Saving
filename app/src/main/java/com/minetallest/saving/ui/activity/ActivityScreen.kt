package com.minetallest.saving.ui.activity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.minetallest.saving.R
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.ActivityFilter
import com.minetallest.saving.domain.model.ActivityItem
import com.minetallest.saving.ui.components.EmptyState
import com.minetallest.saving.ui.components.GoalIcon
import com.minetallest.saving.ui.components.dateGroupLabel
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityScreen(
    state: ActivityUiState,
    currencyCode: String,
    today: LocalDate,
    listState: LazyListState,
    scrollToTopTick: Int,
    onFilterChange: (ActivityFilter) -> Unit,
    onOpenGoal: (String) -> Unit,
    onGoToGoals: () -> Unit,
) {
    LaunchedEffect(scrollToTopTick) {
        if (scrollToTopTick > 0 && listState.layoutInfo.totalItemsCount > 0) listState.scrollToItem(0)
    }
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.activity_title)) })
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = state.filter == ActivityFilter.ALL,
                onClick = { onFilterChange(ActivityFilter.ALL) },
                label = { Text(stringResource(R.string.activity_filter_all)) },
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = state.filter == ActivityFilter.ADDED,
                onClick = { onFilterChange(ActivityFilter.ADDED) },
                label = { Text(stringResource(R.string.activity_filter_added)) },
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = state.filter == ActivityFilter.WITHDRAWN,
                onClick = { onFilterChange(ActivityFilter.WITHDRAWN) },
                label = { Text(stringResource(R.string.activity_filter_withdrawn)) },
            )
        }
        when {
            state.loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            !state.hasAny -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        icon = Icons.Outlined.ReceiptLong,
                        title = stringResource(R.string.activity_empty_title),
                        body = stringResource(R.string.activity_empty_body),
                        actionLabel = stringResource(R.string.activity_go_to_goals),
                        onAction = onGoToGoals,
                    )
                }
            }
            state.items.isEmpty() -> {
                val withdrawn = state.filter == ActivityFilter.WITHDRAWN
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    EmptyState(
                        icon = Icons.Outlined.ReceiptLong,
                        title = stringResource(
                            if (withdrawn) R.string.activity_empty_withdrawn_title else R.string.activity_empty_added_title,
                        ),
                        body = stringResource(
                            if (withdrawn) R.string.activity_empty_withdrawn_body else R.string.activity_empty_added_body,
                        ),
                        secondaryLabel = stringResource(R.string.activity_show_all),
                        onSecondary = { onFilterChange(ActivityFilter.ALL) },
                    )
                }
            }
            else -> {
                val grouped = remember(state.items) {
                    state.items.groupBy { it.contribution.date }.toList()
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    grouped.forEach { (date, dayItems) ->
                        item(key = "header_${date.toEpochDay()}") {
                            Text(
                                text = dateGroupLabel(date, today),
                                style = MaterialTheme.typography.titleMedium,
                                color = scheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                            )
                        }
                        items(dayItems, key = { it.contribution.id }) { item ->
                            ActivityRow(
                                item = item,
                                currencyCode = currencyCode,
                                onClick = { onOpenGoal(item.contribution.goalId) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityRow(
    item: ActivityItem,
    currencyCode: String,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val amount = item.contribution.amountMinor
    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GoalIcon(item.iconKey, item.accentKey, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = item.goalName,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.contribution.note ?: stringResource(
                    if (amount > 0L) R.string.entry_added else R.string.entry_withdrawn,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = Money.format(amount, currencyCode, withSign = true),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (amount > 0L) scheme.primary else scheme.error,
        )
    }
}
