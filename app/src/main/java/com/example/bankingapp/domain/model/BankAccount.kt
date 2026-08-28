package com.example.bankingapp.domain.model

enum class AccountType { SAVINGS, CURRENT }

data class BankAccount(
    val id: String,
    val displayName: String,
    val type: AccountType,
    val maskedNumber: String,
    val ifsc: String,
    val balancePaise: Long,
    val isPrimary: Boolean,
)
