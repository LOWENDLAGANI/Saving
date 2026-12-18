package com.minetallest.saving.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.minetallest.saving.R
import java.time.LocalDate

fun iconLabelRes(key: String): Int = when (key) {
    "savings" -> R.string.icon_savings
    "flight" -> R.string.icon_flight
    "home" -> R.string.icon_home
    "car" -> R.string.icon_car
    "school" -> R.string.icon_school
    "health" -> R.string.icon_health
    "gift" -> R.string.icon_gift
    "device" -> R.string.icon_device
    "celebration" -> R.string.icon_celebration
    else -> R.string.icon_other
}

fun accentLabelRes(key: String): Int = when (key) {
    "teal" -> R.string.accent_teal
    "green" -> R.string.accent_green
    "blue" -> R.string.accent_blue
    "amber" -> R.string.accent_amber
    "purple" -> R.string.accent_purple
    "rose" -> R.string.accent_rose
    else -> R.string.accent_teal
}

@Composable
fun dateGroupLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.today)
    today.minusDays(1) -> stringResource(R.string.yesterday)
    else -> formatDateMedium(date)
}
