package com.example.spendly_.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.example.spendly_.SpendlyApp
import com.example.spendly_.ui.auth.AuthViewModel
import com.example.spendly_.ui.finance.FinanceViewModel

fun CreationExtras.app(): SpendlyApp = this[APPLICATION_KEY] as SpendlyApp

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { AuthViewModel(app().userPrefs, app().applicationScope) }
        initializer { FinanceViewModel(app().repository, app().userPrefs) }
    }
}
