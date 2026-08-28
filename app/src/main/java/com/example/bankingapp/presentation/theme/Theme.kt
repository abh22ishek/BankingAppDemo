package com.example.bankingapp.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F3F5),
    secondary = Gold,
    onSecondary = Navy,
    background = Cream,
    surface = Color.White,
    onBackground = Navy,
    onSurface = Navy,
    surfaceVariant = Sand,
    outline = Color(0xFFD2C8B6),
    error = DebitRed,
)

private val DarkColors = darkColorScheme(
    primary = Aqua,
    onPrimary = Navy,
    primaryContainer = CardDark,
    secondary = Gold,
    background = Color(0xFF041820),
    surface = Color(0xFF0B2530),
    onBackground = Cream,
    onSurface = Cream,
    surfaceVariant = Color(0xFF123040),
    error = Color(0xFFFF8A80),
)

@Composable
fun BankingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BankingTypography,
        content = content,
    )
}
