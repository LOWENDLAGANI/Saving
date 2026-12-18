package com.minetallest.saving.ui.settings

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings as AndroidSettings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minetallest.saving.BuildConfig
import com.minetallest.saving.R
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.Settings
import com.minetallest.saving.domain.model.ThemeMode
import com.minetallest.saving.security.BiometricAuthenticator
import com.minetallest.saving.ui.components.ConfirmDialog
import com.minetallest.saving.ui.components.CurrencyPickerDialog
import com.minetallest.saving.ui.components.SectionHeader
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val scheme = MaterialTheme.colorScheme
    val goalsCount by viewModel.goalsCount.collectAsStateWithLifecycle()

    var hasPermission by remember { mutableStateOf(hasNotificationPermission(context)) }
    var permissionDenied by remember { mutableStateOf(false) }
    var pendingEnable by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (granted) {
            permissionDenied = false
            if (pendingEnable) viewModel.setRemindersEnabled(true)
        } else {
            permissionDenied = true
        }
        pendingEnable = false
    }

    var showCurrencyPicker by remember { mutableStateOf(false) }
    var showDayPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showLicences by remember { mutableStateOf(false) }
    var appLockMessage by remember { mutableStateOf<String?>(null) }
    var appLockNeedsSetup by remember { mutableStateOf(false) }

    fun openSettingsIntent(intent: Intent, fallback: Intent? = null) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            if (fallback != null) {
                try {
                    context.startActivity(fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: ActivityNotFoundException) {
                    // No settings screen is available.
                }
            }
        }
    }

    fun openNotificationSettings() {
        openSettingsIntent(
            Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName),
            Intent(
                AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS,
                android.net.Uri.parse("package:${context.packageName}"),
            ),
        )
    }

    fun openSecuritySettings() {
        openSettingsIntent(Intent(AndroidSettings.ACTION_SECURITY_SETTINGS))
    }

    fun requestAppLockChange(enable: Boolean) {
        appLockMessage = null
        appLockNeedsSetup = false
        val act = activity
        if (act == null) {
            appLockMessage = context.getString(R.string.settings_app_lock_cancelled)
            return
        }
        if (!BiometricAuthenticator.canAuthenticate(act)) {
            appLockNeedsSetup = true
            return
        }
        BiometricAuthenticator.authenticate(
            activity = act,
            title = context.getString(
                if (enable) R.string.settings_app_lock_prompt_title else R.string.settings_app_lock_off_title,
            ),
            subtitle = context.getString(R.string.settings_app_lock_prompt_subtitle),
            negativeLabel = context.getString(R.string.settings_biometric_cancel),
            onSuccess = { viewModel.setAppLockEnabled(enable) },
            onError = { appLockMessage = context.getString(R.string.settings_app_lock_cancelled) },
        )
    }

    fun confirmDeleteAll() {
        val act = activity
        if (settings.appLockEnabled && act != null && BiometricAuthenticator.canAuthenticate(act)) {
            BiometricAuthenticator.authenticate(
                activity = act,
                title = context.getString(R.string.settings_delete_auth_title),
                subtitle = context.getString(R.string.settings_delete_auth_subtitle),
                negativeLabel = context.getString(R.string.settings_biometric_cancel),
                onSuccess = {
                    showDeleteConfirm = false
                    viewModel.deleteAllData()
                },
                onError = { appLockMessage = context.getString(R.string.settings_app_lock_cancelled) },
            )
        } else {
            showDeleteConfirm = false
            viewModel.deleteAllData()
        }
    }

    val reminderPermissionOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || hasPermission
    val reminderActive = settings.remindersEnabled && reminderPermissionOk
    val showPermissionProblem = (settings.remindersEnabled && !reminderPermissionOk) || permissionDenied

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.settings_title)) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back),
                    )
                }
            },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 0.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "money_header") { SectionHeader(stringResource(R.string.settings_section_money)) }
            item(key = "currency") {
                SettingsGroup {
                    SettingRow(
                        title = stringResource(R.string.settings_currency),
                        supporting = if (goalsCount > 0) {
                            stringResource(R.string.settings_currency_locked)
                        } else {
                            "${settings.currencyCode} · ${Money.displayName(settings.currencyCode)}"
                        },
                        leadingIcon = Icons.Outlined.CurrencyExchange,
                        enabled = goalsCount == 0,
                        onClick = { showCurrencyPicker = true },
                        trailing = {
                            TrailingChevron(enabled = goalsCount == 0)
                        },
                    )
                }
            }

            item(key = "appearance_header") { SectionHeader(stringResource(R.string.settings_section_appearance)) }
            item(key = "appearance") {
                SettingsGroup {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.settings_theme),
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeChip(
                                label = stringResource(R.string.settings_theme_system),
                                selected = settings.themeMode == ThemeMode.SYSTEM,
                                onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                            )
                            ThemeChip(
                                label = stringResource(R.string.settings_theme_light),
                                selected = settings.themeMode == ThemeMode.LIGHT,
                                onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                            )
                            ThemeChip(
                                label = stringResource(R.string.settings_theme_dark),
                                selected = settings.themeMode == ThemeMode.DARK,
                                onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                            )
                        }
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        SettingRow(
                            title = stringResource(R.string.settings_wallpaper_colours),
                            leadingIcon = Icons.Outlined.Palette,
                            trailing = {
                                Switch(
                                    checked = settings.dynamicColor,
                                    onCheckedChange = viewModel::setDynamicColor,
                                )
                            },
                        )
                        Text(
                            text = stringResource(R.string.settings_wallpaper_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        )
                    }
                }
            }

            item(key = "reminders_header") { SectionHeader(stringResource(R.string.settings_section_reminders)) }
            item(key = "reminders") {
                SettingsGroup {
                    SettingRow(
                        title = stringResource(R.string.settings_reminder_switch),
                        supporting = stringResource(R.string.settings_reminder_helper),
                        leadingIcon = Icons.Outlined.Notifications,
                        trailing = {
                            Switch(
                                checked = reminderActive,
                                onCheckedChange = { checked ->
                                    if (checked) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                                            pendingEnable = true
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            permissionDenied = false
                                            viewModel.setRemindersEnabled(true)
                                        }
                                    } else {
                                        permissionDenied = false
                                        viewModel.setRemindersEnabled(false)
                                    }
                                },
                            )
                        },
                    )
                    if (showPermissionProblem) {
                        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                            Text(
                                text = stringResource(R.string.settings_permission_needed),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.error,
                            )
                            TextButton(
                                onClick = { openNotificationSettings() },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            ) {
                                Text(stringResource(R.string.settings_open_system_settings))
                            }
                        }
                    }
                    SettingRow(
                        title = stringResource(R.string.settings_reminder_day),
                        enabled = reminderActive,
                        onClick = { showDayPicker = true },
                        trailing = {
                            Text(
                                text = DayOfWeek.of(settings.reminderDayOfWeek.coerceIn(1, 7))
                                    .getDisplayName(TextStyle.FULL, Locale.getDefault()),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        },
                    )
                    SettingRow(
                        title = stringResource(R.string.settings_reminder_time),
                        enabled = reminderActive,
                        onClick = { showTimePicker = true },
                        trailing = {
                            Text(
                                text = LocalTime.of(
                                    settings.reminderHour.coerceIn(0, 23),
                                    settings.reminderMinute.coerceIn(0, 59),
                                ).format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.onSurfaceVariant,
                            )
                        },
                    )
                }
            }

            item(key = "privacy_header") { SectionHeader(stringResource(R.string.settings_section_privacy)) }
            item(key = "privacy") {
                SettingsGroup {
                    SettingRow(
                        title = stringResource(R.string.settings_app_lock),
                        supporting = stringResource(R.string.settings_app_lock_helper),
                        leadingIcon = Icons.Outlined.Lock,
                        trailing = {
                            Switch(
                                checked = settings.appLockEnabled,
                                onCheckedChange = { checked -> requestAppLockChange(checked) },
                            )
                        },
                    )
                    if (appLockNeedsSetup) {
                        Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                            Text(
                                text = stringResource(R.string.settings_app_lock_needs_lock),
                                style = MaterialTheme.typography.bodyMedium,
                                color = scheme.error,
                            )
                            TextButton(
                                onClick = { openSecuritySettings() },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                            ) {
                                Text(stringResource(R.string.settings_open_system_settings))
                            }
                        }
                    }
                    if (appLockMessage != null) {
                        Text(
                            text = appLockMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                        )
                    }
                    SettingRow(
                        title = stringResource(R.string.settings_delete_all),
                        leadingIcon = Icons.Outlined.Delete,
                        titleColor = scheme.error,
                        onClick = { showDeleteConfirm = true },
                    )
                }
            }

            item(key = "about_header") { SectionHeader(stringResource(R.string.settings_section_about)) }
            item(key = "about") {
                SettingsGroup {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.settings_privacy_note),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(R.string.settings_backup_note),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringResource(R.string.settings_version, BuildConfig.VERSION_NAME),
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    SettingRow(
                        title = stringResource(R.string.settings_licences),
                        leadingIcon = Icons.Outlined.Info,
                        onClick = { showLicences = true },
                        trailing = { TrailingChevron(enabled = true) },
                    )
                    Text(
                        text = stringResource(R.string.settings_disclaimer),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                    )
                }
            }
        }
    }

    if (showCurrencyPicker) {
        CurrencyPickerDialog(
            selectedCode = settings.currencyCode,
            onSelect = {
                viewModel.setCurrency(it)
                showCurrencyPicker = false
            },
            onDismiss = { showCurrencyPicker = false },
        )
    }

    if (showDayPicker) {
        AlertDialog(
            onDismissRequest = { showDayPicker = false },
            title = { Text(stringResource(R.string.day_picker_title)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    (1..7).forEach { day ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    viewModel.setReminderDay(day)
                                    showDayPicker = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = settings.reminderDayOfWeek == day, onClick = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = DayOfWeek.of(day).getDisplayName(TextStyle.FULL, Locale.getDefault()),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDayPicker = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showTimePicker) {
        ReminderTimeDialog(
            initialHour = settings.reminderHour,
            initialMinute = settings.reminderMinute,
            onConfirm = { hour, minute ->
                viewModel.setReminderTime(hour, minute)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.settings_delete_all_title),
            body = stringResource(R.string.settings_delete_all_body),
            confirmLabel = stringResource(R.string.settings_delete_confirm),
            onConfirm = { confirmDeleteAll() },
            onDismiss = { showDeleteConfirm = false },
        )
    }

    if (showLicences) {
        AlertDialog(
            onDismissRequest = { showLicences = false },
            title = { Text(stringResource(R.string.settings_licences)) },
            text = { Text(stringResource(R.string.settings_licences_body)) },
            confirmButton = {
                TextButton(onClick = { showLicences = false }) {
                    Text(stringResource(R.string.ok))
                }
            },
        )
    }
}

@Composable
private fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(vertical = 4.dp), content = content)
    }
}

@Composable
private fun ThemeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun TrailingChevron(enabled: Boolean) {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        tint = if (enabled) {
            MaterialTheme.colorScheme.onSurfaceVariant
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        },
    )
}

@Composable
private fun SettingRow(
    title: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    titleColor: Color = Color.Unspecified,
) {
    val scheme = MaterialTheme.colorScheme
    val rowModifier = if (onClick != null) {
        Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
    } else {
        Modifier.fillMaxWidth()
    }
    Row(
        modifier = modifier
            .then(rowModifier)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (enabled) LocalContentColor.current else scheme.onSurfaceVariant.copy(alpha = 0.5f),
            )
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = when {
                    titleColor != Color.Unspecified -> titleColor
                    enabled -> scheme.onSurface
                    else -> scheme.onSurfaceVariant.copy(alpha = 0.7f)
                },
            )
            if (supporting != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
private fun ReminderTimeDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val state = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = DateFormat.is24HourFormat(context),
    )
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.time_picker_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Spacer(Modifier.height(16.dp))
                TimePicker(state = state)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                        Text(stringResource(R.string.ok))
                    }
                }
            }
        }
    }
}

private fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

private tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Suppress("unused")
private val unusedActivity: Class<Activity> = Activity::class.java
