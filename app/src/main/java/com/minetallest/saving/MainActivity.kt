package com.minetallest.saving

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import android.view.WindowManager
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.minetallest.saving.security.BiometricAuthenticator
import com.minetallest.saving.ui.navigation.MainScaffold
import com.minetallest.saving.ui.settings.SettingsViewModel
import com.minetallest.saving.ui.theme.SavingTheme
import com.minetallest.saving.ui.welcome.WelcomeScreen

class MainActivity : FragmentActivity() {

    private val settingsVm: SettingsViewModel by viewModels {
        SettingsViewModel.factory(application as SavingApplication)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val settings by settingsVm.settings.collectAsStateWithLifecycle()
            val current = settings
            if (current == null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                SavingTheme(current) {
                    if (current.onboardingComplete) {
                        AppLockGate(enabled = current.appLockEnabled) {
                            MainScaffold(settingsVm)
                        }
                    } else {
                        WelcomeScreen(
                            currencyCode = current.currencyCode,
                            onCurrencyChange = settingsVm::setCurrency,
                            onStart = settingsVm::completeOnboarding,
                        )
                    }
                }
            }
        }
    }
}

tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

@Composable
private fun AppLockGate(
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    var locked by rememberSaveable { mutableStateOf(false) }
    var authInProgress by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var needsSetup by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    val enabledNow by rememberUpdatedState(enabled)
    val inProgressNow by rememberUpdatedState(authInProgress)

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && enabledNow && !inProgressNow) {
                locked = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(enabled) {
        if (!enabled) {
            locked = false
            errorMessage = null
            needsSetup = false
        }
    }

    DisposableEffect(enabled, activity) {
        val window = activity?.window
        if (window != null) {
            if (enabled) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
        onDispose {
            if (window != null && enabled) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    val requestUnlock: () -> Unit = {
        val act = activity
        when {
            act == null -> errorMessage = context.getString(R.string.lock_unlock_failed)
            !BiometricAuthenticator.canAuthenticate(act) -> {
                needsSetup = true
                errorMessage = null
            }
            else -> {
                needsSetup = false
                errorMessage = null
                authInProgress = true
                BiometricAuthenticator.authenticate(
                    activity = act,
                    title = context.getString(R.string.lock_prompt_title),
                    subtitle = context.getString(R.string.lock_prompt_subtitle),
                    negativeLabel = context.getString(R.string.cancel),
                    onSuccess = {
                        authInProgress = false
                        locked = false
                    },
                    onError = {
                        authInProgress = false
                        errorMessage = context.getString(R.string.lock_unlock_failed)
                    },
                )
            }
        }
    }

    LaunchedEffect(locked, enabled) {
        if (enabled && locked) requestUnlock()
    }

    Box(Modifier.fillMaxSize()) {
        content()
        if (enabled && locked) {
            LockOverlay(
                needsSetup = needsSetup,
                errorMessage = errorMessage,
                onUnlock = { requestUnlock() },
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun LockOverlay(
    needsSetup: Boolean,
    errorMessage: String?,
    onUnlock: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Surface(modifier = modifier.fillMaxSize(), color = scheme.background) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Surface(
                    modifier = Modifier.size(96.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.lock_title),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.lock_body),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                val message = if (needsSetup) {
                    stringResource(R.string.settings_app_lock_needs_lock)
                } else {
                    errorMessage
                }
                if (message != null) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.error,
                        textAlign = TextAlign.Center,
                    )
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onUnlock,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text(stringResource(R.string.lock_unlock))
                }
                if (needsSetup) {
                    TextButton(
                        onClick = {
                            try {
                                context.startActivity(
                                    Intent(AndroidSettings.ACTION_SECURITY_SETTINGS)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            } catch (_: Exception) {
                                // No security settings screen is available.
                            }
                        },
                    ) {
                        Text(stringResource(R.string.lock_open_settings))
                    }
                }
            }
        }
    }
}
