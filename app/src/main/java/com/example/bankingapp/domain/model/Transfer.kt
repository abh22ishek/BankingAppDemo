package com.example.bankingapp.domain.model

sealed interface TransferDestination {
    data class OwnAccount(val accountId: String) : TransferDestination
    data class Beneficiary(val payeeId: String) : TransferDestination
}

data class TransferCommand(
    val fromAccountId: String,
    val destination: TransferDestination,
    val amountPaise: Long,
    val note: String,
)

sealed interface TransferOutcome {
    data class Success(val reference: String) : TransferOutcome
    data class Failure(val message: String) : TransferOutcome
}
