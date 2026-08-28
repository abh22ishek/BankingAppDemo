package com.example.bankingapp.presentation.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bankingapp.presentation.components.DemoChip
import com.example.bankingapp.presentation.components.PinDots
import com.example.bankingapp.presentation.components.PinKeypad
import com.example.bankingapp.presentation.theme.Aqua
import com.example.bankingapp.presentation.theme.Navy

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoggedIn: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) onLoggedIn()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy, Color(0xFF0A4A58), Color(0xFF0E6A6A))))
            .systemBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(36.dp))
            Text("AUREUS", color = Aqua, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Welcome back", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(8.dp))
            DemoChip()
            Spacer(Modifier.height(28.dp))
            Text("Enter 4-digit PIN", color = Color.White.copy(alpha = 0.8f))
            Spacer(Modifier.height(16.dp))
            PinDots(length = 4, filled = state.pin.length, activeColor = Aqua)
            AnimatedVisibility(visible = state.error != null) {
                Text(
                    text = state.error.orEmpty(),
                    color = Color(0xFFFFCDD2),
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("Demo PIN  1234", color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.bodyMedium)
        }

        PinKeypad(
            onDigit = viewModel::onDigit,
            onBackspace = viewModel::onBackspace,
            contentColor = Color.White,
        )
        Text("Abhishek · customer 8849 2011", color = Color.White.copy(alpha = 0.5f))
    }
}
