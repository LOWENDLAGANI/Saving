package com.minetallest.saving.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.model.ActivityFilter
import com.minetallest.saving.domain.model.ActivityItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ActivityUiState(
    val loading: Boolean = true,
    val filter: ActivityFilter = ActivityFilter.ALL,
    val items: List<ActivityItem> = emptyList(),
    val hasAny: Boolean = false,
)

class ActivityViewModel(repository: SavingsRepository) : ViewModel() {

    private val _filter = MutableStateFlow(ActivityFilter.ALL)
    val filter: StateFlow<ActivityFilter> = _filter.asStateFlow()

    val uiState: StateFlow<ActivityUiState> =
        combine(repository.observeActivity(), _filter) { all, filter ->
            val filtered = when (filter) {
                ActivityFilter.ALL -> all
                ActivityFilter.ADDED -> all.filter { it.contribution.amountMinor > 0L }
                ActivityFilter.WITHDRAWN -> all.filter { it.contribution.amountMinor < 0L }
            }
            ActivityUiState(
                loading = false,
                filter = filter,
                items = filtered,
                hasAny = all.isNotEmpty(),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityUiState())

    fun setFilter(filter: ActivityFilter) {
        _filter.value = filter
    }
}
