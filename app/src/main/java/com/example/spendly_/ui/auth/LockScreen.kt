package com.example.spendly_.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.launch

/**
 * PIN entry gate. If [setupMode] is true the user is creating a PIN (single entry, then confirm).
 * Otherwise it verifies against the stored PIN via [verify].
 */
@Composable
fun LockScreen(
    setupMode: Boolean,
    biometricEnabled: Boolean,
    verify: suspend (String) -> Boolean,
    onPinSet: (String) -> Unit,
    onUnlocked: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var entered by remember { mutableStateOf("") }
    var firstEntry by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    val title = when {
        !setupMode -> "Enter your PIN"
        firstEntry == null -> "Create a PIN"
        else -> "Confirm your PIN"
    }

    fun submit(pin: String) {
        if (setupMode) {
            if (firstEntry == null) {
                firstEntry = pin; entered = ""
            } else if (firstEntry == pin) {
                onPinSet(pin)
            } else {
                error = "PINs don't match, try again"
                firstEntry = null; entered = ""
            }
        } else {
            scope.launch {
                if (verify(pin)) onUnlocked()
                else { error = "Incorrect PIN"; entered = "" }
            }
        }
    }

    fun onDigit(d: String) {
        if (entered.length >= 4) return
        error = null
        entered += d
        if (entered.length == 4) submit(entered)
    }

    // Offer biometric immediately on a verify screen
    LaunchedEffect(Unit) {
        if (!setupMode && biometricEnabled && context is FragmentActivity && Biometric.isAvailable(context)) {
            Biometric.prompt(context, onSuccess = onUnlocked)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SpendlyLogo(64)
        Spacer(Modifier.height(28.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(4) { i ->
                val filled = i < entered.length
                Box(
                    Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .then(
                            if (filled) Modifier.background(MaterialTheme.colorScheme.primary)
                            else Modifier.border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                )
            }
        }
        Spacer(Modifier.height(40.dp))

        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        )
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { Keypad(it) { onDigit(it) } }
            }
            Spacer(Modifier.height(20.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            // biometric shortcut (verify mode only)
            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !setupMode && biometricEnabled) {
                        if (context is FragmentActivity) Biometric.prompt(context, onSuccess = onUnlocked)
                    },
                contentAlignment = Alignment.Center
            ) {
                if (!setupMode && biometricEnabled) {
                    Icon(
                        Icons.Filled.Fingerprint,
                        contentDescription = "Use biometrics",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Keypad("0") { onDigit("0") }
            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable(enabled = entered.isNotEmpty()) {
                        entered = entered.dropLast(1); error = null
                    },
                contentAlignment = Alignment.Center
            ) {
                if (entered.isNotEmpty()) {
                    Icon(
                        Icons.AutoMirrored.Filled.Backspace,
                        contentDescription = "Delete",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun Keypad(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.size(72.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 26.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
