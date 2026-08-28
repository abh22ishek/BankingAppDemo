package com.example.bankingapp.domain.usecase

import com.example.bankingapp.domain.repository.BankRepository

class AddPayeeUseCase(
    private val repository: BankRepository,
) {
    suspend operator fun invoke(
        name: String,
        accountNumber: String,
        bankName: String,
        ifsc: String,
    ): Result<Unit> {
        if (name.trim().length < 3) {
            return Result.failure(IllegalArgumentException("Enter the payee name."))
        }
        val acc = accountNumber.filter { it.isDigit() }
        if (acc.length < 8) {
            return Result.failure(IllegalArgumentException("Account number should be at least 8 digits (mock)."))
        }
        if (ifsc.trim().length < 4) {
            return Result.failure(IllegalArgumentException("Enter a mock IFSC."))
        }
        repository.addPayee(
            name = name.trim(),
            accountNumber = acc,
            bankName = bankName.trim().ifBlank { "Mock Bank" },
            ifsc = ifsc.trim().uppercase(),
        )
        return Result.success(Unit)
    }
}
