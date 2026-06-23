package com.example.spendly_.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

private val Context.dataStore by preferencesDataStore(name = "spendly_prefs")

data class AppSettings(
    val onboardingDone: Boolean = false,
    val isRegistered: Boolean = false,
    val displayName: String = "",
    val email: String = "",
    val pinEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val currency: String = "PHP",
    val darkMode: Boolean = false
)

class UserPrefs(private val context: Context) {

    private object Keys {
        val onboardingDone = booleanPreferencesKey("onboarding_done")
        val isRegistered = booleanPreferencesKey("is_registered")
        val displayName = stringPreferencesKey("display_name")
        val email = stringPreferencesKey("email")
        val passwordHash = stringPreferencesKey("password_hash")
        val pinHash = stringPreferencesKey("pin_hash")
        val pinEnabled = booleanPreferencesKey("pin_enabled")
        val biometricEnabled = booleanPreferencesKey("biometric_enabled")
        val currency = stringPreferencesKey("currency")
        val darkMode = booleanPreferencesKey("dark_mode")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            onboardingDone = p[Keys.onboardingDone] ?: false,
            isRegistered = p[Keys.isRegistered] ?: false,
            displayName = p[Keys.displayName] ?: "",
            email = p[Keys.email] ?: "",
            pinEnabled = p[Keys.pinEnabled] ?: false,
            biometricEnabled = p[Keys.biometricEnabled] ?: false,
            currency = p[Keys.currency] ?: "PHP",
            darkMode = p[Keys.darkMode] ?: false
        )
    }

    suspend fun setOnboardingDone() = context.dataStore.edit { it[Keys.onboardingDone] = true }

    suspend fun register(name: String, email: String, password: String) {
        context.dataStore.edit {
            it[Keys.isRegistered] = true
            it[Keys.displayName] = name
            it[Keys.email] = email.trim().lowercase()
            it[Keys.passwordHash] = sha256(password)
        }
    }

    /** Returns true if email+password match the stored credentials. */
    suspend fun checkLogin(email: String, password: String): Boolean {
        val p = context.dataStore.data.first()
        return p[Keys.email] == email.trim().lowercase() &&
            p[Keys.passwordHash] == sha256(password)
    }

    suspend fun resetPassword(newPassword: String) =
        context.dataStore.edit { it[Keys.passwordHash] = sha256(newPassword) }

    suspend fun emailOnRecord(): String =
        context.dataStore.data.first()[Keys.email] ?: ""

    suspend fun setPin(pin: String) = context.dataStore.edit {
        it[Keys.pinHash] = sha256(pin)
        it[Keys.pinEnabled] = true
    }

    suspend fun disablePin() = context.dataStore.edit {
        it[Keys.pinEnabled] = false
        it.remove(Keys.pinHash)
    }

    suspend fun checkPin(pin: String): Boolean {
        val p = context.dataStore.data.first()
        return p[Keys.pinHash] == sha256(pin)
    }

    suspend fun setBiometric(enabled: Boolean) =
        context.dataStore.edit { it[Keys.biometricEnabled] = enabled }

    suspend fun setCurrency(code: String) =
        context.dataStore.edit { it[Keys.currency] = code }

    suspend fun setDarkMode(enabled: Boolean) =
        context.dataStore.edit { it[Keys.darkMode] = enabled }

    private fun sha256(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
