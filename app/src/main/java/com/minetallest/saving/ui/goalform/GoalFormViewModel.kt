package com.minetallest.saving.ui.goalform

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.AppClock
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.CreateGoalResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface GoalFormResult {
    data class Created(
        val goalId: String,
        val goalName: String,
        val goalReached: Boolean,
        val savedMinor: Long,
    ) : GoalFormResult
    data object Updated : GoalFormResult
    data object Failed : GoalFormResult
}

data class GoalFormUiState(
    val loading: Boolean = false,
    val isEdit: Boolean = false,
    val name: String = "",
    val targetText: String = "",
    val startingText: String = "",
    val targetDateEpochDay: Long? = null,
    val originalTargetDateEpochDay: Long? = null,
    val note: String = "",
    val iconKey: String = "savings",
    val accentKey: String = "teal",
    val nameTouched: Boolean = false,
    val targetTouched: Boolean = false,
    val startingTouched: Boolean = false,
    val dateTouched: Boolean = false,
    val saving: Boolean = false,
    val result: GoalFormResult? = null,
) {
    val targetDate: LocalDate? get() = targetDateEpochDay?.let { LocalDate.ofEpochDay(it) }
}

private data class FormSnapshot(
    val name: String,
    val targetText: String,
    val startingText: String,
    val targetDateEpochDay: Long?,
    val note: String,
    val iconKey: String,
    val accentKey: String,
)

private fun GoalFormUiState.snapshot() = FormSnapshot(
    name = name,
    targetText = targetText,
    startingText = startingText,
    targetDateEpochDay = targetDateEpochDay,
    note = note,
    iconKey = iconKey,
    accentKey = accentKey,
)

class GoalFormViewModel(
    private val repository: SavingsRepository,
    private val clock: AppClock,
    private val goalId: String?,
    private val currencyCode: String,
) : ViewModel() {

    private val _state = MutableStateFlow(GoalFormUiState(isEdit = goalId != null, loading = goalId != null))
    val state: StateFlow<GoalFormUiState> = _state.asStateFlow()

    private var initial: FormSnapshot? = null

    init {
        if (goalId == null) {
            initial = _state.value.snapshot()
        } else {
            viewModelScope.launch {
                val goal = repository.getGoal(goalId)
                if (goal == null) {
                    _state.update { it.copy(loading = false, result = GoalFormResult.Failed) }
                } else {
                    val loaded = GoalFormUiState(
                        loading = false,
                        isEdit = true,
                        name = goal.name,
                        targetText = Money.toInput(goal.targetMinor, currencyCode),
                        startingText = "",
                        targetDateEpochDay = goal.targetDate?.toEpochDay(),
                        originalTargetDateEpochDay = goal.targetDate?.toEpochDay(),
                        note = goal.note.orEmpty(),
                        iconKey = goal.iconKey,
                        accentKey = goal.accentKey,
                    )
                    initial = loaded.snapshot()
                    _state.value = loaded
                }
            }
        }
    }

    fun isDirty(): Boolean = _state.value.snapshot() != initial

    fun onNameChange(value: String) {
        _state.update { it.copy(name = value.take(80), nameTouched = true) }
    }

    fun onTargetChange(value: String) {
        _state.update { it.copy(targetText = filterAmountInput(value), targetTouched = true) }
    }

    fun onStartingChange(value: String) {
        _state.update { it.copy(startingText = filterAmountInput(value), startingTouched = true) }
    }

    fun onNoteChange(value: String) {
        _state.update { it.copy(note = value.take(200)) }
    }

    fun onDateSelected(date: LocalDate) {
        val today = clock.today()
        val existingOverdue = date.toEpochDay() == _state.value.originalTargetDateEpochDay
        if (date < today && !existingOverdue) {
            _state.update { it.copy(dateTouched = true, targetDateEpochDay = date.toEpochDay()) }
        } else {
            _state.update { it.copy(targetDateEpochDay = date.toEpochDay(), dateTouched = true) }
        }
    }

    fun clearDate() {
        _state.update { it.copy(targetDateEpochDay = null, dateTouched = true) }
    }

    fun onIconSelected(key: String) {
        _state.update { it.copy(iconKey = key) }
    }

    fun onAccentSelected(key: String) {
        _state.update { it.copy(accentKey = key) }
    }

    fun isNameValid(): Boolean = _state.value.name.trim().length in 1..60

    fun targetMinor(): Long? = Money.parse(_state.value.targetText, currencyCode).minor

    fun startingMinor(): Long? {
        val text = _state.value.startingText
        if (text.isBlank()) return 0L
        return Money.parse(text, currencyCode, allowZero = true).minor
    }

    fun isStartingTooBig(): Boolean {
        val start = startingMinor() ?: return false
        val target = targetMinor() ?: return false
        return start > target
    }

    fun isDateValid(): Boolean {
        val date = _state.value.targetDate
        if (date == null) return true
        if (date >= clock.today()) return true
        return _state.value.targetDateEpochDay == _state.value.originalTargetDateEpochDay
    }

    fun canSave(): Boolean {
        val st = _state.value
        if (st.loading || st.saving) return false
        if (st.result is GoalFormResult.Created || st.result is GoalFormResult.Updated) return false
        if (!isNameValid()) return false
        if (targetMinor() == null || targetMinor()!! <= 0L) return false
        if (!st.isEdit) {
            val start = startingMinor() ?: return false
            if (isStartingTooBig()) return false
            if (start < 0L) return false
        }
        return isDateValid()
    }

    fun save(startingNote: String) {
        val st = _state.value
        if (!canSave()) {
            _state.update { it.copy(nameTouched = true, targetTouched = true, startingTouched = true, dateTouched = true) }
            return
        }
        val target = targetMinor() ?: return
        val maxMinor = Money.maxMinor(currencyCode)
        val note = st.note.trim().takeIf { it.isNotEmpty() }
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            if (goalId == null) {
                val start = startingMinor() ?: 0L
                when (val result = repository.createGoal(
                    name = st.name,
                    targetMinor = target,
                    startingMinor = start,
                    startingNote = startingNote,
                    targetDate = st.targetDate,
                    note = note,
                    iconKey = st.iconKey,
                    accentKey = st.accentKey,
                    maxMinor = maxMinor,
                )) {
                    is CreateGoalResult.Success -> _state.update {
                        it.copy(
                            saving = false,
                            result = GoalFormResult.Created(result.goalId, st.name.trim(), result.goalReached, result.savedMinor),
                        )
                    }
                    CreateGoalResult.Invalid -> _state.update {
                        it.copy(saving = false, result = GoalFormResult.Failed)
                    }
                }
            } else {
                val updated = repository.updateGoal(
                    id = goalId,
                    name = st.name,
                    targetMinor = target,
                    targetDate = st.targetDate,
                    note = note,
                    iconKey = st.iconKey,
                    accentKey = st.accentKey,
                    maxMinor = maxMinor,
                )
                _state.update {
                    it.copy(saving = false, result = if (updated) GoalFormResult.Updated else GoalFormResult.Failed)
                }
            }
        }
    }

    private fun filterAmountInput(value: String): String {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }
        return filtered.take(16)
    }
}
