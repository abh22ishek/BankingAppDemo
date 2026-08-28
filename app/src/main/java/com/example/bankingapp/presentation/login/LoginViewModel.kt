package com.example.bankingapp.presentation.login

import androidx.lifecycle.ViewModel
import com.example.bankingapp.domain.usecase.VerifyPinUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

data class LoginUiState(
    val pin: String = "",
    val error: String? = null,
    val loggedIn: Boolean = false,
)

class LoginViewModel(
    private val verifyPin: VerifyPinUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state

    fun onDigit(digit: String) {
        val current = _state.value.pin
        if (current.length >= 4) return
        val next = current + digit
        _state.update { it.copy(pin = next, error = null) }
        if (next.length == 4) {
            if (verifyPin(next)) {
                _state.update { it.copy(loggedIn = true) }
            } else {
                _state.update { it.copy(pin = "", error = "Incorrect PIN. Demo PIN is 1234.") }
            }
        }
    }

    fun onBackspace() {
        _state.update { it.copy(pin = it.pin.dropLast(1), error = null) }
    }
}
