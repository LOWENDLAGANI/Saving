package com.minetallest.saving.ui.goaldetail

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.minetallest.saving.R
import com.minetallest.saving.domain.calculator.GoalCalculator
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.Contribution
import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.domain.model.GoalStatus
import com.minetallest.saving.ui.components.ConfirmDialog
import com.minetallest.saving.ui.components.EmptyState
import com.minetallest.saving.ui.components.GoalIcon
import com.minetallest.saving.ui.components.GoalProgressBar
import com.minetallest.saving.ui.components.StatusChip
import com.minetallest.saving.ui.components.dateGroupLabel
import com.minetallest.saving.ui.components.formatDateMedium
import com.minetallest.saving.ui.entrysheet.EntrySheet
import com.minetallest.saving.ui.entrysheet.EntrySheetMode
import com.minetallest.saving.ui.entrysheet.EntrySheetResult
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalDetailScreen(
    state: GoalDetailUiState,
    currencyCode: String,
    today: LocalDate,
    viewModel: GoalDetailViewModel,
    onBack: () -> Unit,
    onEditGoal: () -> Unit,
    onEntrySaved: (EntrySheetResult.Saved) -> Unit,
    onMessage: (String) -> Unit,
) {
    val context = LocalContext.current
    val goal = state.goal
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteGoal by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<Contribution?>(null) }
    var sheetNonce by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var showWithdraw by remember { mutableStateOf(false) }
    var editEntryId by remember { mutableStateOf<String?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Text(
                        text = goal?.name.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    if (goal != null) {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = stringResource(R.string.action_more),
                            )
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.goal_detail_edit_goal)) },
                                onClick = {
                                    showMenu = false
                                    onEditGoal()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.goal_detail_delete_goal)) },
                                onClick = {
                                    showMenu = false
                                    showDeleteGoal = true
                                },
                            )
                        }
                    }
                },
            )
            when {
                state.loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                goal == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.entry_goal_missing),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                else -> {
                    val listState = rememberLazyListState()
                    Box(Modifier.fillMaxSize()) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            item(key = "hero") {
                                GoalHeroCard(
                                    goal = goal,
                                    currencyCode = currencyCode,
                                    today = today,
                                    onWithdraw = {
                                        sheetNonce++
                                        showWithdraw = true
                                    },
                                )
                            }
                            item(key = "history_header") {
                                Text(
                                    text = stringResource(R.string.goal_detail_history),
                                    style = MaterialTheme.typography.titleLarge,
                                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                                )
                            }
                            if (state.entries.isEmpty()) {
                                item(key = "no_entries") {
                                    EmptyState(
                                        icon = Icons.Outlined.Savings,
                                        title = stringResource(R.string.goal_detail_no_entries_title),
                                        body = stringResource(R.string.goal_detail_no_entries_body),
                                    )
                                }
                            } else {
                                val grouped = state.entries.groupBy { it.date }.toList()
                                grouped.forEach { (date, dayEntries) ->
                                    item(key = "header_${date.toEpochDay()}") {
                                        Text(
                                            text = dateGroupLabel(date, today),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                                        )
                                    }
                                    items(dayEntries, key = { it.id }) { entry ->
                                        EntryRow(
                                            entry = entry,
                                            currencyCode = currencyCode,
                                            onEdit = {
                                                sheetNonce++
                                                editEntryId = entry.id
                                            },
                                            onDelete = { entryToDelete = entry },
                                        )
                                    }
                                }
                            }
                        }
                        ExtendedFloatingActionButton(
                            onClick = {
                                sheetNonce++
                                showAdd = true
                            },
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

    if (goal != null) {
        if (showDeleteGoal) {
            ConfirmDialog(
                title = stringResource(R.string.delete_goal_title, goal.name),
                body = pluralStringResource(R.plurals.delete_goal_body, goal.entryCount, goal.entryCount),
                confirmLabel = stringResource(R.string.delete_goal_confirm),
                onConfirm = {
                    showDeleteGoal = false
                    showMenu = false
                    viewModel.deleteGoal { onBack() }
                },
                onDismiss = { showDeleteGoal = false },
            )
        }
        if (showAdd) {
            EntrySheet(
                mode = EntrySheetMode.ADD,
                goalId = goal.id,
                entryId = null,
                sheetKey = sheetNonce,
                currencyCode = currencyCode,
                onDismiss = { showAdd = false },
                onSaved = onEntrySaved,
            )
        }
        if (showWithdraw) {
            EntrySheet(
                mode = EntrySheetMode.WITHDRAW,
                goalId = goal.id,
                entryId = null,
                sheetKey = sheetNonce,
                currencyCode = currencyCode,
                onDismiss = { showWithdraw = false },
                onSaved = onEntrySaved,
            )
        }
        val editingId = editEntryId
        if (editingId != null) {
            EntrySheet(
                mode = EntrySheetMode.EDIT,
                goalId = goal.id,
                entryId = editingId,
                sheetKey = sheetNonce,
                currencyCode = currencyCode,
                onDismiss = { editEntryId = null },
                onSaved = { saved ->
                    editEntryId = null
                    onEntrySaved(saved)
                },
            )
        }
    }

    val deletingEntry = entryToDelete
    if (deletingEntry != null) {
        val isAdded = deletingEntry.amountMinor > 0L
        val amountText = Money.format(kotlin.math.abs(deletingEntry.amountMinor), currencyCode)
        val description = stringResource(
            if (isAdded) R.string.entry_delete_desc_added else R.string.entry_delete_desc_withdrawn,
            amountText,
        )
        ConfirmDialog(
            title = stringResource(R.string.delete_entry_title),
            body = stringResource(
                R.string.delete_entry_body,
                description,
                goal?.name.orEmpty(),
                formatDateMedium(deletingEntry.date),
            ),
            confirmLabel = stringResource(R.string.delete_entry_confirm),
            onConfirm = {
                entryToDelete = null
                viewModel.deleteEntry(deletingEntry.id)
                onMessage(context.getString(R.string.snackbar_entry_deleted))
            },
            onDismiss = { entryToDelete = null },
        )
    }
}

@Composable
private fun GoalHeroCard(
    goal: Goal,
    currencyCode: String,
    today: LocalDate,
    onWithdraw: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val status = GoalCalculator.status(goal, today)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GoalIcon(goal.iconKey, goal.accentKey, size = 48.dp)
                Spacer(Modifier.width(12.dp))
                StatusChip(status)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = Money.format(goal.savedMinor, currencyCode),
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(
                    R.string.goal_detail_of_target,
                    Money.format(goal.targetMinor, currencyCode),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            GoalProgressBar(goal.progressFraction)
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (goal.isCompleted) {
                    stringResource(R.string.home_goal_reached)
                } else {
                    stringResource(R.string.goal_percent, goal.progressPercent)
                },
                style = MaterialTheme.typography.labelLarge,
                color = scheme.primary,
            )
            Spacer(Modifier.height(8.dp))
            if (goal.isCompleted) {
                if (goal.extraMinor > 0L) {
                    Text(
                        text = stringResource(
                            R.string.goal_detail_extra_saved,
                            Money.format(goal.extraMinor, currencyCode),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = stringResource(
                        R.string.goal_detail_remaining,
                        Money.format(goal.remainingMinor, currencyCode),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                val dueText = statusLine(goal, status, today)
                if (dueText != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = dueText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (status == GoalStatus.PAST_DUE) scheme.error else scheme.onSurfaceVariant,
                    )
                }
                val monthly = GoalCalculator.monthlyGuideMinor(goal, today)
                if (monthly != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(
                            R.string.goal_detail_monthly,
                            Money.format(monthly, currencyCode),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(
                onClick = onWithdraw,
                enabled = goal.savedMinor > 0L,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.goal_detail_withdraw))
            }
        }
    }
}

@Composable
private fun statusLine(goal: Goal, status: GoalStatus, today: LocalDate): String? = when (status) {
    GoalStatus.GOAL_REACHED -> null
    GoalStatus.PAST_DUE -> {
        val days = (GoalCalculator.daysOverdue(goal, today) ?: 0L).toInt()
        pluralStringResource(R.plurals.goal_detail_days_overdue, days, days)
    }
    GoalStatus.DUE_SOON -> {
        val daysLeft = GoalCalculator.daysLeft(goal, today) ?: 0L
        if (daysLeft <= 0L) {
            stringResource(R.string.goal_detail_due_today)
        } else {
            pluralStringResource(R.plurals.goal_detail_due_in_days, daysLeft.toInt(), daysLeft.toInt())
        }
    }
    GoalStatus.NO_DEADLINE -> null
    GoalStatus.ON_TRACK, GoalStatus.A_LITTLE_BEHIND -> goal.targetDate?.let {
        stringResource(R.string.goal_detail_due, formatDateMedium(it))
    }
}

@Composable
private fun EntryRow(
    entry: Contribution,
    currencyCode: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    var menu by remember { mutableStateOf(false) }
    val positive = entry.amountMinor > 0L
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onEdit)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = Money.format(entry.amountMinor, currencyCode, withSign = true),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (positive) scheme.primary else scheme.error,
            )
            Text(
                text = entry.note ?: stringResource(
                    if (positive) R.string.entry_added else R.string.entry_withdrawn,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.entry_actions),
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.entry_edit)) },
                    onClick = {
                        menu = false
                        onEdit()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.entry_delete)) },
                    onClick = {
                        menu = false
                        onDelete()
                    },
                )
            }
        }
    }
}
