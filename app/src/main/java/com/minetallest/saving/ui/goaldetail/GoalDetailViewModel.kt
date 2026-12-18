package com.minetallest.saving.ui.goaldetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.model.Contribution
import com.minetallest.saving.domain.model.Goal
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GoalDetailUiState(
    val loading: Boolean = true,
    val goal: Goal? = null,
    val entries: List<Contribution> = emptyList(),
)

class GoalDetailViewModel(
    private val repository: SavingsRepository,
    private val goalId: String,
) : ViewModel() {

    val uiState: StateFlow<GoalDetailUiState> =
        combine(repository.observeGoal(goalId), repository.observeEntries(goalId)) { goal, entries ->
            GoalDetailUiState(loading = false, goal = goal, entries = entries)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GoalDetailUiState())

    fun deleteGoal(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
            onDone()
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch { repository.deleteEntry(entryId) }
    }
}
