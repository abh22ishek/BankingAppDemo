package com.example.bankingapp.domain.model

data class Payee(
    val id: String,
    val name: String,
    val accountNumber: String,
    val bankName: String,
    val ifsc: String,
)
