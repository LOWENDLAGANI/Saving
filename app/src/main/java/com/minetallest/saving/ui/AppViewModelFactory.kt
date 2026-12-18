package com.minetallest.saving.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.minetallest.saving.SavingApplication

inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline create: (SavingApplication) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SavingApplication
        create(app)
    }
}
