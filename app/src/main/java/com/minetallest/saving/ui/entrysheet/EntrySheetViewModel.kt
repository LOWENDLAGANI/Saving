package com.minetallest.saving.ui.entrysheet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.minetallest.saving.data.repository.SavingsRepository
import com.minetallest.saving.domain.AppClock
import com.minetallest.saving.domain.calculator.Money
import com.minetallest.saving.domain.model.EntryError
import com.minetallest.saving.domain.model.EntryType
import com.minetallest.saving.domain.model.EntryWriteResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class EntrySheetMode { ADD, WITHDRAW, EDIT }

sealed interface EntrySheetResult {
    data class Saved(
        val entryId: String,
        val goalId: String,
        val goalName: String,
        val amountMinor: Long,
        val signedMinor: Long,
        val savedMinor: Long,
        val goalReached: Boolean,
        val wasEdit: Boolean,
    ) : EntrySheetResult

    data class Failed(val error: EntryError, val maxMinor: Long?) : EntrySheetResult
}

data class EntrySheetUiState(
    val loading: Boolean = true,
    val goalFound: Boolean = true,
    val goalName: String = "",
    val goalIconKey: String = "savings",
    val goalAccentKey: String = "teal",
    val amountText: String = "",
    val dateEpochDay: Long = 0L,
    val note: String = "",
    val type: EntryType = EntryType.ADD,
    val amountTouched: Boolean = false,
    val dateTouched: Boolean = false,
    val noteTouched: Boolean = false,
    val saving: Boolean = false,
    val result: EntrySheetResult? = null,
    val todayEpochDay: Long = 0L,
)

class EntrySheetViewModel(
    private val repository: SavingsRepository,
    private val clock: AppClock,
    private val mode: EntrySheetMode,
    private val goalId: String,
    private val entryId: String?,
    private val currencyCode: String,
) : ViewModel() {

    private val _state = MutableStateFlow(EntrySheetUiState())
    val state: StateFlow<EntrySheetUiState> = _state.asStateFlow()

    init {
        val today = clock.today().toEpochDay()
        viewModelScope.launch {
            val goal = repository.getGoal(goalId)
            if (goal == null) {
                _state.update { it.copy(loading = false, goalFound = false, todayEpochDay = today) }
                return@launch
            }
            val base = EntrySheetUiState(
                loading = false,
                goalFound = true,
                goalName = goal.name,
                goalIconKey = goal.iconKey,
                goalAccentKey = goal.accentKey,
                dateEpochDay = today,
                type = if (mode == EntrySheetMode.WITHDRAW) EntryType.WITHDRAW else EntryType.ADD,
                todayEpochDay = today,
            )
            if (mode == EntrySheetMode.EDIT && entryId != null) {
                val entry = repository.getEntry(entryId)
                if (entry == null) {
                    _state.value = base.copy(
                        result = EntrySheetResult.Failed(EntryError.ENTRY_NOT_FOUND, null),
                    )
                    return@launch
                }
                _state.value = base.copy(
                    amountText = Money.toInput(kotlin.math.abs(entry.amountMinor), currencyCode),
                    dateEpochDay = entry.date.toEpochDay(),
                    note = entry.note.orEmpty(),
                    type = if (entry.amountMinor < 0L) EntryType.WITHDRAW else EntryType.ADD,
                )
            } else {
                _state.value = base
            }
        }
    }

    fun onAmountChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }.take(16)
        _state.update { it.copy(amountText = filtered, amountTouched = true) }
    }

    fun onDateSelected(date: LocalDate) {
        _state.update { it.copy(dateEpochDay = date.toEpochDay(), dateTouched = true) }
    }

    fun onNoteChange(value: String) {
        _state.update { it.copy(note = value.take(100), noteTouched = true) }
    }

    fun onTypeChange(type: EntryType) {
        _state.update { it.copy(type = type) }
    }

    fun isDateValid(): Boolean = _state.value.dateEpochDay <= _state.value.todayEpochDay

    fun amountMinor(): Long? = Money.parse(_state.value.amountText, currencyCode).minor

    fun canSave(): Boolean {
        val st = _state.value
        return !st.loading && !st.saving && st.goalFound && st.result !is EntrySheetResult.Saved &&
            amountMinor() != null && isDateValid()
    }

    fun save() {
        val st = _state.value
        if (st.saving || st.loading || !st.goalFound) return
        val amount = amountMinor()
        if (amount == null) {
            _state.update { it.copy(amountTouched = true) }
            return
        }
        if (!isDateValid()) {
            _state.update { it.copy(dateTouched = true) }
            return
        }
        val date = LocalDate.ofEpochDay(st.dateEpochDay)
        val note = st.note.trim().takeIf { it.isNotEmpty() }
        val maxMinor = Money.maxMinor(currencyCode)
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            val write = when (mode) {
                EntrySheetMode.ADD -> repository.addEntry(goalId, amount, date, note, maxMinor)
                EntrySheetMode.WITHDRAW -> repository.withdrawEntry(goalId, amount, date, note, maxMinor)
                EntrySheetMode.EDIT -> repository.editEntry(entryId ?: "", st.type, amount, date, note, maxMinor)
            }
            val result = when (write) {
                is EntryWriteResult.Success -> EntrySheetResult.Saved(
                    entryId = write.entryId,
                    goalId = write.goalId,
                    goalName = write.goalName,
                    amountMinor = amount,
                    signedMinor = write.signedMinor,
                    savedMinor = write.savedMinor,
                    goalReached = write.goalReached,
                    wasEdit = mode == EntrySheetMode.EDIT,
                )
                is EntryWriteResult.Failure -> EntrySheetResult.Failed(write.error, write.maxMinor)
            }
            _state.update { it.copy(saving = false, result = result) }
        }
    }
}
