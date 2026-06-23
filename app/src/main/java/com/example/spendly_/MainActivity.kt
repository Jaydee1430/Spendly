package com.example.spendly_

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.spendly_.data.AppSettings
import com.example.spendly_.ui.nav.SpendlyRoot
import com.example.spendly_.ui.theme.Spendly_Theme

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = (application as SpendlyApp).userPrefs
        setContent {
            val settings by prefs.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
            Spendly_Theme(darkTheme = settings.darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SpendlyRoot()
                }
            }
        }
    }
}
