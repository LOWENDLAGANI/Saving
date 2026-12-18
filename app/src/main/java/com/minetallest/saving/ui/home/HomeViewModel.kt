package com.minetallest.saving.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minetallest.saving.domain.AppClock
import com.minetallest.saving.domain.calculator.InsightsCalculator
import com.minetallest.saving.domain.model.Goal
import com.minetallest.saving.data.repository.SavingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val loading: Boolean = true,
    val goals: List<Goal> = emptyList(),
    val totalSavedMinor: Long = 0L,
    val totalTargetMinor: Long = 0L,
    val netThisMonthMinor: Long = 0L,
    val activeGoals: List<Goal> = emptyList(),
    val completedCount: Int = 0,
)

class HomeViewModel(
    repository: SavingsRepository,
    private val clock: AppClock,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(repository.observeGoals(), repository.observeActivity()) { goals, activity ->
            val active = goals
                .filter { !it.isCompleted }
                .sortedWith(
                    compareBy<Goal> { it.targetDate == null }
                        .thenBy { it.targetDate?.toEpochDay() ?: Long.MAX_VALUE }
                        .thenBy { it.createdAt },
                )
            HomeUiState(
                loading = false,
                goals = goals,
                totalSavedMinor = goals.sumOf { it.savedMinor },
                totalTargetMinor = goals.sumOf { it.targetMinor },
                netThisMonthMinor = InsightsCalculator.netThisMonth(activity.map { it.contribution }, clock.today()),
                activeGoals = active,
                completedCount = goals.count { it.isCompleted },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}
