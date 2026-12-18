package com.minetallest.saving.ui.goals

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.domain.model.GoalsFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class GoalsUiState(
    val loading: Boolean = true,
    val filter: GoalsFilter = GoalsFilter.ACTIVE,
    val active: List<Goal> = emptyList(),
    val completed: List<Goal> = emptyList(),
    val hasAnyGoal: Boolean = false,
    val completedCount: Int = 0,
)

class GoalsViewModel(repository: SavingsRepository) : ViewModel() {

    private val _filter = MutableStateFlow(GoalsFilter.ACTIVE)
    val filter: StateFlow<GoalsFilter> = _filter.asStateFlow()

    val uiState: StateFlow<GoalsUiState> =
        combine(repository.observeGoals(), _filter) { goals, filter ->
            val active = goals
                .filter { !it.isCompleted }
                .sortedWith(
                    compareBy<Goal> { it.targetDate == null }
                        .thenBy { it.targetDate?.toEpochDay() ?: Long.MAX_VALUE }
                        .thenBy { it.createdAt },
                )
            val completed = goals
                .filter { it.isCompleted }
                .sortedBy { it.name.lowercase() }
            GoalsUiState(
                loading = false,
                filter = filter,
                active = active,
                completed = completed,
                hasAnyGoal = goals.isNotEmpty(),
                completedCount = completed.size,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalsUiState())

    fun setFilter(filter: GoalsFilter) {
        _filter.value = filter
    }
}
