package com.minetallest.saving.ui.insights

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.minetallest.saving.R
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.InsightRange
import com.minetallest.saving.domain.model.MonthBucket
import com.minetallest.saving.ui.components.EmptyState
import com.minetallest.saving.ui.components.formatMonthLong
import com.minetallest.saving.ui.components.formatMonthShort
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    state: InsightsUiState,
    currencyCode: String,
    today: LocalDate,
    onRangeChange: (InsightRange) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val currentMonth = YearMonth.from(today)
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.insights_title)) })
        when {
            state.loading || state.summary == null -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                val summary = state.summary
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "ranges") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RangeChip(
                                label = stringResource(R.string.insights_range_3),
                                selected = state.range == InsightRange.THREE,
                                onClick = { onRangeChange(InsightRange.THREE) },
                            )
                            Spacer(Modifier.width(8.dp))
                            RangeChip(
                                label = stringResource(R.string.insights_range_6),
                                selected = state.range == InsightRange.SIX,
                                onClick = { onRangeChange(InsightRange.SIX) },
                            )
                            Spacer(Modifier.width(8.dp))
                            RangeChip(
                                label = stringResource(R.string.insights_range_12),
                                selected = state.range == InsightRange.TWELVE,
                                onClick = { onRangeChange(InsightRange.TWELVE) },
                            )
                        }
                    }
                    if (summary.isEmpty) {
                        item(key = "empty") {
                            EmptyState(
                                icon = Icons.Outlined.ShowChart,
                                title = stringResource(R.string.insights_empty_title),
                                body = stringResource(R.string.insights_empty_body),
                            )
                        }
                    } else {
                        item(key = "summary") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.large,
                                colors = CardDefaults.cardColors(containerColor = scheme.surfaceContainerLow),
                            ) {
                                Column(Modifier.padding(20.dp)) {
                                    Text(
                                        text = stringResource(R.string.insights_net_saved),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = scheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = Money.format(summary.netMinor, currencyCode, withSign = true),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = if (summary.netMinor < 0L) scheme.error else scheme.onSurface,
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    Row(Modifier.fillMaxWidth()) {
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.insights_added),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = scheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = Money.format(summary.addedMinor, currencyCode),
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                        }
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.insights_withdrawn),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = scheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = Money.format(summary.withdrawnMinor, currencyCode),
                                                style = MaterialTheme.typography.titleMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "chart") {
                            Column(Modifier.fillMaxWidth()) {
                                InsightsChart(buckets = summary.buckets)
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth()) {
                                    summary.buckets.forEach { bucket ->
                                        Text(
                                            text = formatMonthShort(bucket.month),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (bucket.month == currentMonth) {
                                                scheme.primary
                                            } else {
                                                scheme.onSurfaceVariant
                                            },
                                            fontWeight = if (bucket.month == currentMonth) FontWeight.SemiBold else FontWeight.Normal,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.insights_current_month_marker),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                        items(summary.buckets, key = { it.month.toString() }) { bucket ->
                            val label = if (bucket.month == currentMonth) {
                                stringResource(R.string.insights_this_month)
                            } else {
                                formatMonthLong(bucket.month)
                            }
                            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Text(label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = stringResource(
                                        R.string.insights_month_row,
                                        Money.format(bucket.netMinor, currencyCode, withSign = true),
                                        Money.format(bucket.addedMinor, currencyCode),
                                        Money.format(bucket.withdrawnMinor, currencyCode),
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = scheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RangeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun InsightsChart(
    buckets: List<MonthBucket>,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val error = MaterialTheme.colorScheme.error
    val grid = MaterialTheme.colorScheme.outlineVariant
    val description = stringResource(R.string.insights_chart_description)
    val maxPositive = buckets.maxOfOrNull { it.netMinor.coerceAtLeast(0L) } ?: 0L
    val maxNegative = buckets.maxOfOrNull { (-it.netMinor).coerceAtLeast(0L) } ?: 0L
    val total = (maxPositive + maxNegative).toFloat()
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clearAndSetSemantics { contentDescription = description },
    ) {
        if (total <= 0f || buckets.isEmpty()) return@Canvas
        val top = 8.dp.toPx()
        val bottom = size.height - 8.dp.toPx()
        val chartHeight = bottom - top
        val zeroY = top + chartHeight * (maxPositive / total)
        drawLine(
            color = grid,
            start = Offset(0f, zeroY),
            end = Offset(size.width, zeroY),
            strokeWidth = 2.dp.toPx(),
        )
        val slot = size.width / buckets.size
        val barWidth = (slot * 0.45f).coerceAtMost(28.dp.toPx())
        buckets.forEachIndexed { index, bucket ->
            val centerX = slot * index + slot / 2f
            if (bucket.netMinor > 0L) {
                val height = chartHeight * (bucket.netMinor / total)
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(centerX - barWidth / 2f, zeroY - height),
                    size = Size(barWidth, height),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            } else if (bucket.netMinor < 0L) {
                val height = chartHeight * ((-bucket.netMinor) / total)
                drawRoundRect(
                    color = error,
                    topLeft = Offset(centerX - barWidth / 2f, zeroY),
                    size = Size(barWidth, height),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            } else {
                drawCircle(
                    color = grid,
                    radius = 3.dp.toPx(),
                    center = Offset(centerX, zeroY),
                )
            }
        }
    }
}

@Suppress("unused")
private val unusedColorReference: Color? = null
