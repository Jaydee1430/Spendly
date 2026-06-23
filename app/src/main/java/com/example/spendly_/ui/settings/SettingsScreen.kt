package com.example.spendly_.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.ui.auth.AuthViewModel
import com.example.spendly_.ui.auth.Biometric
import com.example.spendly_.ui.components.SpendlyCard

private val currencies = listOf("PHP", "USD", "EUR", "GBP", "JPY", "INR")

@Composable
fun SettingsScreen(
    authVm: AuthViewModel,
    onSetupPin: () -> Unit,
    onLogout: () -> Unit
) {
    val settings by authVm.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showCurrency by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "${settings.displayName.ifBlank { "Spendly user" }} · ${settings.email}",
            style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))

        SettingsGroup("Preferences") {
            SettingRow(Icons.Filled.Payments, "Currency", settings.currency, onClick = { showCurrency = true })
            ToggleRow(Icons.Filled.DarkMode, "Dark mode", settings.darkMode) { authVm.setDarkMode(it) }
        }
        Spacer(Modifier.height(16.dp))

        SettingsGroup("Security") {
            ToggleRow(Icons.Filled.Lock, "App PIN", settings.pinEnabled) { enabled ->
                if (enabled) onSetupPin() else authVm.disablePin()
            }
            ToggleRow(Icons.Filled.Fingerprint, "Biometric unlock", settings.biometricEnabled) { enabled ->
                if (enabled && context is FragmentActivity && Biometric.isAvailable(context)) {
                    authVm.setBiometric(true)
                } else if (!enabled) {
                    authVm.setBiometric(false)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        SettingsGroup("Account") {
            SettingRow(Icons.AutoMirrored.Filled.Logout, "Log out", "", onClick = { showLogout = true })
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Spendly · offline-first. Your data stays on this device.",
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showCurrency) {
        AlertDialog(
            onDismissRequest = { showCurrency = false },
            title = { Text("Currency") },
            text = {
                Column {
                    currencies.forEach { c ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { authVm.setCurrency(c); showCurrency = false }
                                .padding(vertical = 12.dp, horizontal = 8.dp)
                        ) { Text(c, style = MaterialTheme.typography.bodyLarge) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCurrency = false }) { Text("Close") } }
        )
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text("Log out?") },
            text = { Text("You'll need your email and password to log back in.") },
            confirmButton = { TextButton(onClick = { showLogout = false; onLogout() }) { Text("Log out") } },
            dismissButton = { TextButton(onClick = { showLogout = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingsGroup(title: String, content: @Composable () -> Unit) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(8.dp))
    SpendlyCard { Column { content() } }
}

@Composable
private fun SettingRow(icon: ImageVector, title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(14.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ToggleRow(icon: ImageVector, title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(14.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
