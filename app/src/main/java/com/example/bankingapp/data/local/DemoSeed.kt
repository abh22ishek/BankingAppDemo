package com.example.bankingapp.data.local

import com.example.bankingapp.domain.model.AccountType
import com.example.bankingapp.domain.model.BankAccount
import com.example.bankingapp.domain.model.BankTransaction
import com.example.bankingapp.domain.model.InAppNotification
import com.example.bankingapp.domain.model.Payee
import com.example.bankingapp.domain.model.TransactionDirection
import java.util.UUID

object DemoSeed {
    const val PRIMARY_ACCOUNT_ID = "acc-primary-savings"
    const val CURRENT_ACCOUNT_ID = "acc-current"
    const val ONE_CRORE_PAISE = 1_00_00_000L * 100L

    fun accounts(): List<BankAccount> = listOf(
        BankAccount(
            id = PRIMARY_ACCOUNT_ID,
            displayName = "Aureus Savings",
            type = AccountType.SAVINGS,
            maskedNumber = "•••• 4401",
            ifsc = "AURB0001234",
            balancePaise = ONE_CRORE_PAISE,
            isPrimary = true,
        ),
        BankAccount(
            id = CURRENT_ACCOUNT_ID,
            displayName = "Aureus Current",
            type = AccountType.CURRENT,
            maskedNumber = "•••• 8820",
            ifsc = "AURB0001234",
            balancePaise = 0L,
            isPrimary = false,
        ),
    )

    fun payees(): List<Payee> = listOf(
        Payee(
            id = "payee-rahul",
            name = "Rahul Sharma",
            accountNumber = "501234567890",
            bankName = "HDFC Bank",
            ifsc = "HDFC0001234",
        ),
        Payee(
            id = "payee-priya",
            name = "Priya Nair",
            accountNumber = "918273645012",
            bankName = "ICICI Bank",
            ifsc = "ICIC0002211",
        ),
    )

    fun openingLedger(now: Long): List<BankTransaction> {
        val ref = "AUR${now.toString().takeLast(8)}"
        return listOf(
            BankTransaction(
                id = UUID.randomUUID().toString(),
                accountId = PRIMARY_ACCOUNT_ID,
                counterparty = "Opening balance",
                note = "Demo seed · ₹1 Cr (not real money)",
                amountPaise = ONE_CRORE_PAISE,
                direction = TransactionDirection.CREDIT,
                createdAt = now - 86_400_000L,
                reference = ref,
                status = "Success",
            ),
        )
    }

    fun welcome(now: Long) = InAppNotification(
        id = UUID.randomUUID().toString(),
        title = "Welcome to Aureus",
        body = "This is a mock bank. Your savings starts at ₹1.00 Cr. Transfers update this balance instantly.",
        createdAt = now,
        isRead = false,
    )
}
