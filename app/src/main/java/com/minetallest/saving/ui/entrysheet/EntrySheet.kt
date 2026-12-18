package com.minetallest.saving.ui.entrysheet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.minetallest.saving.R
import com.minetallest.saving.SavingApplication
import com.minetallest.saving.domain.calculator.AmountError
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.EntryError
import com.minetallest.saving.domain.model.EntryType
import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.ui.appViewModelFactory
import com.minetallest.saving.ui.components.GoalIcon
import com.minetallest.saving.ui.components.GoalProgressBar
import com.minetallest.saving.ui.components.SavingDatePickerDialog
import com.minetallest.saving.ui.components.formatDateMedium
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntrySheet(
    mode: EntrySheetMode,
    goalId: String,
    entryId: String?,
    sheetKey: Int,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSaved: (EntrySheetResult.Saved) -> Unit,
) {
    val vm: EntrySheetViewModel = viewModel(
        key = "entry_${mode.name}_${goalId}_${entryId ?: "new"}_$sheetKey",
        factory = appViewModelFactory { app ->
            EntrySheetViewModel(
                repository = app.container.savingsRepository,
                clock = app.container.clock,
                mode = mode,
                goalId = goalId,
                entryId = entryId,
                currencyCode = currencyCode,
            )
        },
    )
    val state by vm.state.collectAsStateWithLifecycle()
    val currentOnSaved by rememberUpdatedState(onSaved)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(state.result) {
        val result = state.result
        if (result is EntrySheetResult.Saved) {
            currentOnSaved(result)
            onDismiss()
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(
                    when (mode) {
                        EntrySheetMode.ADD -> R.string.entry_add_title
                        EntrySheetMode.WITHDRAW -> R.string.entry_withdraw_title
                        EntrySheetMode.EDIT -> R.string.entry_edit_title
                    },
                ),
                style = MaterialTheme.typography.headlineSmall,
            )
            when {
                state.loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }
                !state.goalFound -> {
                    Text(
                        text = stringResource(R.string.entry_goal_missing),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.cancel))
                    }
                }
                else -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GoalIcon(state.goalIconKey, state.goalAccentKey, size = 32.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = state.goalName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val parsed = Money.parse(state.amountText, currencyCode)
                    val amountError = parsed.error
                    OutlinedTextField(
                        value = state.amountText,
                        onValueChange = vm::onAmountChange,
                        label = { Text(stringResource(R.string.entry_amount)) },
                        prefix = { Text(currencyCode) },
                        singleLine = true,
                        isError = state.amountTouched && amountError != null,
                        supportingText = if (state.amountTouched && amountError != null) {
                            { Text(amountErrorMessage(amountError, currencyCode)) }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val date = LocalDate.ofEpochDay(state.dateEpochDay)
                    val dateError = state.dateTouched && !vm.isDateValid()
                    OutlinedTextField(
                        value = formatDateMedium(date),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(stringResource(R.string.entry_date)) },
                        isError = dateError,
                        supportingText = if (dateError) {
                            { Text(stringResource(R.string.entry_date_future_error)) }
                        } else {
                            null
                        },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.CalendarMonth,
                                    contentDescription = stringResource(R.string.entry_pick_date),
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (mode == EntrySheetMode.EDIT) {
                        Text(
                            text = stringResource(R.string.entry_type),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = state.type == EntryType.ADD,
                                onClick = { vm.onTypeChange(EntryType.ADD) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                label = { Text(stringResource(R.string.entry_type_added)) },
                            )
                            SegmentedButton(
                                selected = state.type == EntryType.WITHDRAW,
                                onClick = { vm.onTypeChange(EntryType.WITHDRAW) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                label = { Text(stringResource(R.string.entry_type_withdrawn)) },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.note,
                        onValueChange = vm::onNoteChange,
                        label = { Text(stringResource(R.string.entry_note)) },
                        placeholder = { Text(stringResource(R.string.entry_note_placeholder)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val failure = state.result as? EntrySheetResult.Failed
                    if (failure != null) {
                        Text(
                            text = failureMessage(failure, currencyCode),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.cancel))
                        }
                        Button(
                            onClick = vm::save,
                            enabled = vm.canSave(),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (state.saving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = LocalContentColor.current,
                                )
                            } else {
                                Text(primaryLabel(mode, parsed.minor, currencyCode))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        SavingDatePickerDialog(
            initialDate = LocalDate.ofEpochDay(state.dateEpochDay),
            maxDate = LocalDate.ofEpochDay(state.todayEpochDay),
            onConfirm = {
                showDatePicker = false
                vm.onDateSelected(it)
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun primaryLabel(mode: EntrySheetMode, minor: Long?, currencyCode: String): String {
    val amountText = minor?.let { Money.format(it, currencyCode) }
    return when (mode) {
        EntrySheetMode.ADD -> if (amountText != null) {
            stringResource(R.string.entry_add_button, amountText)
        } else {
            stringResource(R.string.entry_add_button_plain)
        }
        EntrySheetMode.WITHDRAW -> if (amountText != null) {
            stringResource(R.string.entry_withdraw_button, amountText)
        } else {
            stringResource(R.string.entry_withdraw_button_plain)
        }
        EntrySheetMode.EDIT -> stringResource(R.string.entry_save_button)
    }
}

@Composable
fun amountErrorMessage(error: AmountError, currencyCode: String): String = when (error) {
    AmountError.EMPTY -> stringResource(R.string.entry_amount_error_empty)
    AmountError.INVALID -> stringResource(R.string.entry_amount_error_invalid)
    AmountError.NOT_POSITIVE -> stringResource(R.string.entry_amount_error_not_positive)
    AmountError.TOO_MANY_DECIMALS -> stringResource(R.string.entry_amount_error_decimals, Money.fractionDigits(currencyCode))
    AmountError.TOO_LARGE -> stringResource(R.string.entry_amount_error_too_large)
}

@Composable
private fun failureMessage(failure: EntrySheetResult.Failed, currencyCode: String): String = when (failure.error) {
    EntryError.WITHDRAW_EXCEEDS_SAVED -> stringResource(
        R.string.entry_error_withdraw_limit,
        Money.format(failure.maxMinor ?: 0L, currencyCode),
    )
    EntryError.AMOUNT_TOO_LARGE -> stringResource(R.string.entry_error_too_large)
    EntryError.FUTURE_DATE -> stringResource(R.string.entry_date_future_error)
    else -> stringResource(R.string.entry_error_generic)
}

data class GoalReachedInfo(
    val goalId: String,
    val goalName: String,
    val savedMinor: Long,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalReachedSheet(
    info: GoalReachedInfo,
    currencyCode: String,
    onDone: () -> Unit,
    onAddExtra: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scheme = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDone, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(28.dp),
                color = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.goal_reached_title),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.goal_reached_body,
                    info.goalName,
                    Money.format(info.savedMinor, currencyCode),
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            ) {
                Text(stringResource(R.string.goal_reached_done))
            }
            TextButton(onClick = onAddExtra, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.goal_reached_add_extra))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalPickerSheet(
    goals: List<Goal>,
    currencyCode: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Text(
                text = stringResource(R.string.picker_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Spacer(Modifier.height(12.dp))
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                items(goals, key = { it.id }) { goal ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onPick(goal.id) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GoalIcon(goal.iconKey, goal.accentKey, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = goal.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(
                                    R.string.goal_saved_of_target,
                                    Money.format(goal.savedMinor, currencyCode),
                                    Money.format(goal.targetMinor, currencyCode),
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.width(64.dp)) {
                            GoalProgressBar(goal.progressFraction)
                        }
                    }
                }
            }
        }
    }
}
