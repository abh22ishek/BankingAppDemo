package com.example.bankingapp.domain.model

enum class TransactionDirection { DEBIT, CREDIT }

data class BankTransaction(
    val id: String,
    val accountId: String,
    val counterparty: String,
    val note: String,
    val amountPaise: Long,
    val direction: TransactionDirection,
    val createdAt: Long,
    val reference: String,
    val status: String = "Success",
)
