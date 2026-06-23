package com.example.spendly_.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.spendly_.ui.components.PrimaryButton

@Composable
fun SignupScreen(
    onSignup: (name: String, email: String, password: String, onResult: (Result<Unit>) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        Spacer(Modifier.height(8.dp))
        Text("Create account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Start managing your money with Spendly",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))

        AuthField(name, { name = it; error = null }, "Full name", Modifier.fillMaxWidth(), Icons.Filled.Person)
        Spacer(Modifier.height(14.dp))
        AuthField(email, { email = it; error = null }, "Email", Modifier.fillMaxWidth(), Icons.Filled.Email, keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(14.dp))
        AuthField(password, { password = it; error = null }, "Password", Modifier.fillMaxWidth(), Icons.Filled.Lock, isPassword = true)
        Spacer(Modifier.height(14.dp))
        AuthField(confirm, { confirm = it; error = null }, "Confirm password", Modifier.fillMaxWidth(), Icons.Filled.Lock, isPassword = true)

        Spacer(Modifier.height(16.dp))
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
        }
        PrimaryButton(
            text = "Create account",
            loading = loading,
            onClick = {
                if (password != confirm) { error = "Passwords don't match"; return@PrimaryButton }
                loading = true
                onSignup(name, email, password) { result ->
                    loading = false
                    error = result.exceptionOrNull()?.message
                }
            }
        )
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("Already have an account?", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onBack) { Text("Log in", fontWeight = FontWeight.SemiBold) }
        }
    }
}
