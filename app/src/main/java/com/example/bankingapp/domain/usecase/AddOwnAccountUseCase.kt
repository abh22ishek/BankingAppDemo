package com.example.bankingapp.domain.usecase

import com.example.bankingapp.domain.repository.BankRepository

class AddOwnAccountUseCase(
    private val repository: BankRepository,
) {
    suspend operator fun invoke(displayName: String, typeName: String): Result<Unit> {
        val name = displayName.trim()
        if (name.length < 3) return Result.failure(IllegalArgumentException("Give this account a name (min 3 letters)."))
        repository.addOwnAccount(name, typeName)
        return Result.success(Unit)
    }
}
