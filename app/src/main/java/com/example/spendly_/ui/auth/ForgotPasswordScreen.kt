package com.example.spendly_.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.spendly_.ui.components.PrimaryButton

@Composable
fun ForgotPasswordScreen(
    onReset: (email: String, newPassword: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        Spacer(Modifier.height(8.dp))
        Text("Reset password", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Confirm your email and set a new password.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))

        AuthField(email, { email = it; message = null }, "Email", Modifier.fillMaxWidth(), Icons.Filled.Email, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(14.dp))
        AuthField(newPassword, { newPassword = it; message = null }, "New password", Modifier.fillMaxWidth(), Icons.Filled.Lock, isPassword = true)

        Spacer(Modifier.height(16.dp))
        message?.let {
            Text(
                it,
                color = if (isError) MaterialTheme.colorScheme.error else Color(0xFF2BA84A),
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(8.dp))
        }
        PrimaryButton(
            text = "Update password",
            onClick = {
                onReset(email, newPassword) { result ->
                    isError = result.isFailure
                    message = if (result.isSuccess) "Password updated. You can log in now."
                    else result.exceptionOrNull()?.message
                }
            }
        )
    }
}
