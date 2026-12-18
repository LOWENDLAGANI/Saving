package com.minetallest.saving.ui.goalform

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minetallest.saving.R
import com.minetallest.saving.domain.calculator.AmountError
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.ui.components.AccentChoices
import com.minetallest.saving.ui.components.ConfirmDialog
import com.minetallest.saving.ui.components.GoalIconChoices
import com.minetallest.saving.ui.components.SavingDatePickerDialog
import com.minetallest.saving.ui.components.accentLabelRes
import com.minetallest.saving.ui.components.formatDateMedium
import com.minetallest.saving.ui.components.iconLabelRes
import com.minetallest.saving.ui.entrysheet.amountErrorMessage
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalFormScreen(
    viewModel: GoalFormViewModel,
    currencyCode: String,
    today: LocalDate,
    onClose: () -> Unit,
    onCreated: (GoalFormResult.Created) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    var showDatePicker by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    val startingNote = stringResource(R.string.starting_amount_note)

    LaunchedEffect(state.result) {
        when (val result = state.result) {
            is GoalFormResult.Created -> onCreated(result)
            GoalFormResult.Updated -> onClose()
            else -> Unit
        }
    }

    fun tryClose() {
        if (viewModel.isDirty() && state.result == null) showDiscard = true else onClose()
    }

    BackHandler(enabled = true) { tryClose() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (state.isEdit) R.string.goal_form_edit_title else R.string.goal_form_new_title,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { tryClose() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    TextButton(
                        onClick = { viewModel.save(startingNote) },
                        enabled = viewModel.canSave(),
                    ) {
                        Text(stringResource(R.string.save))
                    }
                },
            )
            if (state.loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val parsedTarget = Money.parse(state.targetText, currencyCode)
                val targetError = parsedTarget.error
                val startingParsed = if (state.startingText.isBlank()) null else Money.parse(state.startingText, currencyCode, allowZero = true)
                val startingError = startingParsed?.error
                val startingTooBig = viewModel.isStartingTooBig()
                val dateError = state.dateTouched && !viewModel.isDateValid()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "name") {
                        OutlinedTextField(
                            value = state.name,
                            onValueChange = viewModel::onNameChange,
                            label = { Text(stringResource(R.string.goal_form_name)) },
                            placeholder = { Text(stringResource(R.string.goal_form_name_placeholder)) },
                            singleLine = true,
                            isError = state.nameTouched && !viewModel.isNameValid(),
                            supportingText = if (state.nameTouched && !viewModel.isNameValid()) {
                                { Text(stringResource(R.string.goal_form_name_error)) }
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item(key = "target") {
                        OutlinedTextField(
                            value = state.targetText,
                            onValueChange = viewModel::onTargetChange,
                            label = { Text(stringResource(R.string.goal_form_target)) },
                            prefix = { Text(currencyCode) },
                            singleLine = true,
                            isError = state.targetTouched && targetError != null,
                            supportingText = if (state.targetTouched && targetError != null) {
                                {
                                    Text(
                                        if (targetError == AmountError.TOO_LARGE) {
                                            stringResource(R.string.entry_amount_error_too_large)
                                        } else {
                                            stringResource(R.string.goal_form_target_error)
                                        },
                                    )
                                }
                            } else {
                                null
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (!state.isEdit) {
                        item(key = "starting") {
                            OutlinedTextField(
                                value = state.startingText,
                                onValueChange = viewModel::onStartingChange,
                                label = { Text(stringResource(R.string.goal_form_starting)) },
                                prefix = { Text(currencyCode) },
                                singleLine = true,
                                isError = state.startingTouched && (startingError != null || startingTooBig),
                                supportingText = {
                                    Text(
                                        when {
                                            state.startingTouched && startingTooBig ->
                                                stringResource(R.string.goal_form_starting_error_too_big)
                                            state.startingTouched && startingError != null ->
                                                amountErrorMessage(startingError, currencyCode)
                                            else -> stringResource(R.string.goal_form_starting_helper)
                                        },
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                    item(key = "date") {
                        Column {
                            OutlinedTextField(
                                value = state.targetDate?.let { formatDateMedium(it) }.orEmpty(),
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.goal_form_date)) },
                                placeholder = { Text(stringResource(R.string.goal_form_pick_date)) },
                                isError = dateError,
                                supportingText = if (dateError) {
                                    { Text(stringResource(R.string.goal_form_date_error_future)) }
                                } else {
                                    null
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarMonth,
                                            contentDescription = stringResource(R.string.goal_form_pick_date),
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (state.targetDate != null) {
                                TextButton(onClick = viewModel::clearDate) {
                                    Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.goal_form_clear_date))
                                }
                            }
                        }
                    }
                    item(key = "icons") {
                        Text(
                            text = stringResource(R.string.goal_form_icon),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoalIconChoices.chunked(4).forEach { rowItems ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectableGroup(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowItems.forEach { (key, icon) ->
                                        val selected = state.iconKey == key
                                        val label = stringResource(iconLabelRes(key))
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .selectable(
                                                    selected = selected,
                                                    onClick = { viewModel.onIconSelected(key) },
                                                    role = Role.RadioButton,
                                                )
                                                .padding(vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(
                                                        if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh,
                                                    )
                                                    .border(
                                                        width = 2.dp,
                                                        color = if (selected) scheme.primary else Color.Transparent,
                                                        shape = RoundedCornerShape(16.dp),
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = label,
                                                    tint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                                    modifier = Modifier.size(24.dp),
                                                )
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item(key = "colours") {
                        Text(
                            text = stringResource(R.string.goal_form_colour),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                        )
                        Row(
                            modifier = Modifier.selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AccentChoices.forEach { accent ->
                                val selected = state.accentKey == accent.key
                                val label = stringResource(accentLabelRes(accent.key))
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(accent.container)
                                        .border(
                                            width = 2.dp,
                                            color = if (selected) scheme.primary else Color.Transparent,
                                            shape = CircleShape,
                                        )
                                        .semantics { contentDescription = label }
                                        .selectable(
                                            selected = selected,
                                            onClick = { viewModel.onAccentSelected(accent.key) },
                                            role = Role.RadioButton,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = accent.onContainer,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item(key = "note") {
                        OutlinedTextField(
                            value = state.note,
                            onValueChange = viewModel::onNoteChange,
                            label = { Text(stringResource(R.string.goal_form_note)) },
                            placeholder = { Text(stringResource(R.string.goal_form_note_placeholder)) },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (state.result == GoalFormResult.Failed) {
                        item(key = "error") {
                            Text(
                                text = stringResource(R.string.goal_form_save_failed),
                                color = scheme.error,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                    item(key = "create_button") {
                        Button(
                            onClick = { viewModel.save(startingNote) },
                            enabled = viewModel.canSave(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            Text(
                                stringResource(
                                    if (state.isEdit) R.string.goal_form_save_changes else R.string.goal_form_create,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        SavingDatePickerDialog(
            initialDate = state.targetDate ?: today,
            minDate = today,
            onConfirm = {
                showDatePicker = false
                viewModel.onDateSelected(it)
            },
            onDismiss = { showDatePicker = false },
        )
    }

    if (showDiscard) {
        ConfirmDialog(
            title = stringResource(R.string.goal_form_discard_title),
            body = stringResource(R.string.goal_form_discard_body),
            confirmLabel = stringResource(R.string.goal_form_discard),
            dismissLabel = stringResource(R.string.goal_form_keep_editing),
            onConfirm = {
                showDiscard = false
                onClose()
            },
            onDismiss = { showDiscard = false },
        )
    }
}
