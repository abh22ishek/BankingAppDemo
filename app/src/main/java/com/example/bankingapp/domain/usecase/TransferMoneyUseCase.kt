package com.example.bankingapp.domain.usecase

import com.example.bankingapp.domain.model.TransferCommand
import com.example.bankingapp.domain.model.TransferOutcome
import com.example.bankingapp.domain.repository.BankRepository

class TransferMoneyUseCase(
    private val repository: BankRepository,
) {
    suspend operator fun invoke(command: TransferCommand): TransferOutcome {
        if (command.amountPaise <= 0) {
            return TransferOutcome.Failure("Enter an amount greater than zero.")
        }
        return repository.transfer(command)
    }
}
