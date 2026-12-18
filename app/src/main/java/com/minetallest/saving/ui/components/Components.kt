package com.minetallest.saving.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.minetallest.saving.R
import com.minetallest.saving.domain.calculator.GoalCalculator
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.domain.model.GoalStatus
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Currency
import java.util.Locale

val GoalIconChoices: List<Pair<String, ImageVector>> = listOf(
    "savings" to Icons.Outlined.Savings,
    "flight" to Icons.Outlined.Flight,
    "home" to Icons.Outlined.Home,
    "car" to Icons.Outlined.DirectionsCar,
    "school" to Icons.Outlined.School,
    "health" to Icons.Outlined.FavoriteBorder,
    "gift" to Icons.Outlined.CardGiftcard,
    "device" to Icons.Outlined.PhoneAndroid,
    "celebration" to Icons.Outlined.Celebration,
    "other" to Icons.Outlined.Category,
)

fun goalIconFor(key: String): ImageVector =
    GoalIconChoices.firstOrNull { it.first == key }?.second ?: Icons.Outlined.Category

data class AccentChoice(val key: String, val container: Color, val onContainer: Color)

val AccentChoices: List<AccentChoice> = listOf(
    AccentChoice("teal", Color(0xFF9FF2E4), Color(0xFF003731)),
    AccentChoice("green", Color(0xFFB9F0B6), Color(0xFF063A0B)),
    AccentChoice("blue", Color(0xFFCCE5FF), Color(0xFF0B2F4A)),
    AccentChoice("amber", Color(0xFFFFE0A6), Color(0xFF3E2E00)),
    AccentChoice("purple", Color(0xFFE8D5FF), Color(0xFF2E1A4A)),
    AccentChoice("rose", Color(0xFFFFD6DE), Color(0xFF4A1025)),
)

fun accentFor(key: String): AccentChoice =
    AccentChoices.firstOrNull { it.key == key } ?: AccentChoices.first()

@Composable
fun GoalIcon(
    iconKey: String,
    accentKey: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val accent = accentFor(accentKey)
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(percent = 32),
        color = accent.container,
        contentColor = accent.onContainer,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = goalIconFor(iconKey),
                contentDescription = null,
                modifier = Modifier.size(size * 0.52f),
            )
        }
    }
}

@Composable
fun GoalProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
) {
    LinearProgressIndicator(
        progress = { progress.coerceIn(0f, 1f) },
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50)),
        color = color,
        trackColor = trackColor,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

@Composable
fun StatusChip(status: GoalStatus, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val labelRes: Int
    val icon: ImageVector
    val container: Color
    val content: Color
    when (status) {
        GoalStatus.GOAL_REACHED -> {
            labelRes = R.string.status_goal_reached
            icon = Icons.Outlined.EmojiEvents
            container = scheme.primaryContainer
            content = scheme.onPrimaryContainer
        }
        GoalStatus.PAST_DUE -> {
            labelRes = R.string.status_past_due
            icon = Icons.Outlined.Schedule
            container = scheme.errorContainer
            content = scheme.onErrorContainer
        }
        GoalStatus.DUE_SOON -> {
            labelRes = R.string.status_due_soon
            icon = Icons.Outlined.Schedule
            container = scheme.tertiaryContainer
            content = scheme.onTertiaryContainer
        }
        GoalStatus.NO_DEADLINE -> {
            labelRes = R.string.status_no_deadline
            icon = Icons.Outlined.EventBusy
            container = scheme.secondaryContainer
            content = scheme.onSecondaryContainer
        }
        GoalStatus.ON_TRACK -> {
            labelRes = R.string.status_on_track
            icon = Icons.Outlined.TrendingUp
            container = scheme.primaryContainer
            content = scheme.onPrimaryContainer
        }
        GoalStatus.A_LITTLE_BEHIND -> {
            labelRes = R.string.status_a_little_behind
            icon = Icons.Outlined.TrendingDown
            container = scheme.secondaryContainer
            content = scheme.onSecondaryContainer
        }
    }
    Surface(modifier = modifier, shape = RoundedCornerShape(50), color = container, contentColor = content) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(labelRes), style = MaterialTheme.typography.labelMedium)
        }
    }
}

fun formatDateMedium(date: LocalDate): String =
    date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))

fun formatMonthYear(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("MMM yyyy", Locale.getDefault()))

fun formatMonthShort(month: YearMonth): String =
    month.format(DateTimeFormatter.ofPattern("MMM", Locale.getDefault()))

fun formatMonthLong(month: YearMonth): String =
    month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))

@Composable
fun GoalCard(
    goal: Goal,
    currencyCode: String,
    today: LocalDate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showStatus: Boolean = false,
) {
    val shape = MaterialTheme.shapes.large
    val scheme = MaterialTheme.colorScheme
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GoalIcon(goal.iconKey, goal.accentKey)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = goal.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (showStatus) {
                        Spacer(Modifier.height(4.dp))
                        StatusChip(GoalCalculator.status(goal, today))
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (goal.isCompleted) {
                        stringResource(R.string.home_goal_reached)
                    } else {
                        stringResource(R.string.goal_percent, goal.progressPercent)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.primary,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(
                    R.string.goal_saved_of_target,
                    Money.format(goal.savedMinor, currencyCode),
                    Money.format(goal.targetMinor, currencyCode),
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            GoalProgressBar(goal.progressFraction)
            Spacer(Modifier.height(8.dp))
            val bottomText = when {
                goal.isCompleted && goal.extraMinor > 0L -> stringResource(
                    R.string.goal_reached_extra,
                    Money.format(goal.extraMinor, currencyCode),
                )
                goal.isCompleted -> stringResource(R.string.home_goal_reached)
                goal.targetDate != null -> stringResource(
                    R.string.goal_remaining_with_date,
                    Money.format(goal.remainingMinor, currencyCode),
                    formatMonthYear(goal.targetDate),
                )
                else -> stringResource(
                    R.string.goal_remaining_left,
                    Money.format(goal.remainingMinor, currencyCode),
                )
            }
            Text(bottomText, style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = RoundedCornerShape(24.dp),
            color = scheme.secondaryContainer,
            contentColor = scheme.onSecondaryContainer,
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(36.dp))
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(20.dp))
            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
        if (secondaryLabel != null && onSecondary != null) {
            Spacer(Modifier.height(4.dp))
            TextButton(onClick = onSecondary) {
                Text(secondaryLabel)
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = stringResource(R.string.cancel),
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(dismissLabel)
            }
        },
    )
}

fun utcDate(utcMillis: Long): LocalDate =
    Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()

fun localDateToUtcMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingDatePickerDialog(
    initialDate: LocalDate,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
) {
    var effectiveInitial = initialDate
    if (minDate != null && effectiveInitial < minDate) effectiveInitial = minDate
    if (maxDate != null && effectiveInitial > maxDate) effectiveInitial = maxDate
    val state = rememberDatePickerState(
        initialSelectedDateMillis = localDateToUtcMillis(effectiveInitial),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val date = utcDate(utcTimeMillis)
                if (minDate != null && date < minDate) return false
                if (maxDate != null && date > maxDate) return false
                return true
            }
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val selected = state.selectedDateMillis
                    if (selected != null) onConfirm(utcDate(selected)) else onDismiss()
                },
            ) {
                Text(stringResource(R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    ) {
        DatePicker(state = state)
    }
}

@Composable
fun CurrencyPickerDialog(
    selectedCode: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val locale = Locale.getDefault()
    val currencies = remember {
        Currency.getAvailableCurrencies()
            .map { it.currencyCode to it.getDisplayName(locale) }
            .sortedBy { it.first }
    }
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query, currencies) {
        val q = query.trim().lowercase(locale)
        if (q.isEmpty()) {
            currencies
        } else {
            currencies.filter { it.first.lowercase(locale).contains(q) || it.second.lowercase(locale).contains(q) }
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.currency_picker_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.currency_search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(filtered, key = { it.first }) { (code, name) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(code) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = code == selectedCode, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(code, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 20.dp, bottom = 8.dp),
    )
}

@Composable
fun CalendarIconContentDescription(): String = stringResource(R.string.entry_pick_date)

@Suppress("unused")
private val unusedCalendarIcon = Icons.Outlined.CalendarMonth
