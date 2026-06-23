package com.example.spendly_.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly_.data.AppSettings
import com.example.spendly_.data.UserPrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(
    private val prefs: UserPrefs,
    private val appScope: CoroutineScope
) : ViewModel() {

    val settings: StateFlow<AppSettings> =
        prefs.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    suspend fun initialSettings(): AppSettings = prefs.settings.first()

    fun completeOnboarding() = appScope.launch { prefs.setOnboardingDone() }

    fun signUp(name: String, email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        if (name.isBlank()) return onResult(Result.failure(Exception("Enter your name")))
        if (!isValidEmail(email)) return onResult(Result.failure(Exception("Enter a valid email")))
        if (password.length < 6) return onResult(Result.failure(Exception("Password must be at least 6 characters")))
        viewModelScope.launch {
            prefs.register(name, email, password)
            onResult(Result.success(Unit))
        }
    }

    fun login(email: String, password: String, onResult: (Result<Unit>) -> Unit) {
        if (!isValidEmail(email)) return onResult(Result.failure(Exception("Enter a valid email")))
        if (password.isEmpty()) return onResult(Result.failure(Exception("Enter your password")))
        viewModelScope.launch {
            if (prefs.checkLogin(email, password)) onResult(Result.success(Unit))
            else onResult(Result.failure(Exception("Incorrect email or password")))
        }
    }

    fun resetPassword(email: String, newPassword: String, onResult: (Result<Unit>) -> Unit) {
        viewModelScope.launch {
            val onRecord = prefs.emailOnRecord()
            when {
                onRecord != email.trim().lowercase() ->
                    onResult(Result.failure(Exception("No account found for this email")))
                newPassword.length < 6 ->
                    onResult(Result.failure(Exception("Password must be at least 6 characters")))
                else -> {
                    prefs.resetPassword(newPassword)
                    onResult(Result.success(Unit))
                }
            }
        }
    }

    fun setPin(pin: String) = appScope.launch { prefs.setPin(pin) }
    fun disablePin() = appScope.launch { prefs.disablePin() }
    suspend fun checkPin(pin: String) = prefs.checkPin(pin)
    fun setBiometric(enabled: Boolean) = appScope.launch { prefs.setBiometric(enabled) }
    fun setCurrency(code: String) = appScope.launch { prefs.setCurrency(code) }
    fun setDarkMode(enabled: Boolean) = appScope.launch { prefs.setDarkMode(enabled) }

    private fun isValidEmail(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
}
