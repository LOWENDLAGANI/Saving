package com.minetallest.saving.domain.calculator

import com.minetallest.saving.domain.model.Contribution
import com.minetallest.saving.domain.model.InsightRange
import com.minetallest.saving.domain.model.MonthBucket
import java.time.LocalDate
import java.time.YearMonth

data class InsightsSummary(
    val range: InsightRange,
    val buckets: List<MonthBucket>,
) {
    val netMinor: Long get() = buckets.sumOf { it.netMinor }
    val addedMinor: Long get() = buckets.sumOf { it.addedMinor }
    val withdrawnMinor: Long get() = buckets.sumOf { it.withdrawnMinor }
    val isEmpty: Boolean get() = buckets.all { it.addedMinor == 0L && it.withdrawnMinor == 0L }
}

object InsightsCalculator {

    /** Buckets for the selected number of calendar months, ending with the current month. */
    fun compute(entries: List<Contribution>, range: InsightRange, today: LocalDate): InsightsSummary {
        val current = YearMonth.from(today)
        val months = (range.months - 1 downTo 0).map { current.minusMonths(it.toLong()) }
        val byMonth = entries.groupBy { YearMonth.from(it.date) }
        val buckets = months.map { month ->
            val list = byMonth[month].orEmpty()
            val added = list.filter { it.amountMinor > 0L }.sumOf { it.amountMinor }
            val withdrawn = list.filter { it.amountMinor < 0L }.sumOf { -it.amountMinor }
            MonthBucket(month = month, netMinor = added - withdrawn, addedMinor = added, withdrawnMinor = withdrawn)
        }
        return InsightsSummary(range = range, buckets = buckets)
    }

    fun netThisMonth(entries: List<Contribution>, today: LocalDate): Long {
        val current = YearMonth.from(today)
        return entries.filter { YearMonth.from(it.date) == current }.sumOf { it.amountMinor }
    }
}
