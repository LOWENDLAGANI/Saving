package com.minetallest.saving.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.AppClock
import com.minetallest.saving.domain.calculator.InsightsCalculator
import com.minetallest.saving.domain.calculator.InsightsSummary
import com.minetallest.saving.domain.model.InsightRange
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class InsightsUiState(
    val loading: Boolean = true,
    val range: InsightRange = InsightRange.SIX,
    val summary: InsightsSummary? = null,
)

class InsightsViewModel(
    repository: SavingsRepository,
    private val clock: AppClock,
) : ViewModel() {

    private val _range = MutableStateFlow(InsightRange.SIX)
    val range: StateFlow<InsightRange> = _range.asStateFlow()

    val uiState: StateFlow<InsightsUiState> =
        combine(repository.observeActivity(), _range) { items, range ->
            InsightsUiState(
                loading = false,
                range = range,
                summary = InsightsCalculator.compute(items.map { it.contribution }, range, clock.today()),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InsightsUiState())

    fun setRange(range: InsightRange) {
        _range.value = range
    }
}
