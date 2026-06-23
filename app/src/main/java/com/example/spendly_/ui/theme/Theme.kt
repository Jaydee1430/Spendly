package com.example.spendly_.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = SpendlyBlue,
    onPrimary = Color.White,
    primaryContainer = SpendlyBlueContainer,
    onPrimaryContainer = SpendlyBlueDark,
    secondary = SpendlyBlueLight,
    onSecondary = Color.White,
    tertiary = IncomeGreen,
    onTertiary = Color.White,
    error = ExpenseRed,
    onError = Color.White,
    background = SurfaceLight,
    onBackground = OnSurfaceLight,
    surface = SurfaceLightElevated,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = Color(0xFF5A5E66),
    outline = OutlineLight,
    outlineVariant = Color(0xFFE3E6EB)
)

private val DarkColors = darkColorScheme(
    primary = SpendlyBlueLight,
    onPrimary = Color.White,
    primaryContainer = SpendlyBlueDark,
    onPrimaryContainer = SpendlyBlueContainer,
    secondary = SpendlyBlue,
    onSecondary = Color.White,
    tertiary = IncomeGreen,
    onTertiary = Color.White,
    error = ExpenseRed,
    onError = Color.White,
    background = SurfaceDark,
    onBackground = OnSurfaceDark,
    surface = SurfaceDarkElevated,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = Color(0xFF9DA2AB),
    outline = OutlineDark,
    outlineVariant = Color(0xFF2A2E36)
)

@Composable
fun Spendly_Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars =
                colorScheme.background.luminance() > 0.5f
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
