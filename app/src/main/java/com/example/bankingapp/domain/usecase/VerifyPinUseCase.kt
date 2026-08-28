package com.example.bankingapp.domain.usecase

class VerifyPinUseCase {
    companion object {
        const val DEMO_PIN = "1234"
    }

    operator fun invoke(pin: String): Boolean = pin == DEMO_PIN
}
