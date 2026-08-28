package com.example.bankingapp.domain.repository

import com.example.bankingapp.domain.model.BankAccount
import com.example.bankingapp.domain.model.BankTransaction
import com.example.bankingapp.domain.model.InAppNotification
import com.example.bankingapp.domain.model.Payee
import com.example.bankingapp.domain.model.TransferCommand
import com.example.bankingapp.domain.model.TransferOutcome
import kotlinx.coroutines.flow.Flow

interface BankRepository {
    fun observeAccounts(): Flow<List<BankAccount>>
    fun observePayees(): Flow<List<Payee>>
    fun observeTransactions(): Flow<List<BankTransaction>>
    fun observeNotifications(): Flow<List<InAppNotification>>
    fun observeUnreadCount(): Flow<Int>

    suspend fun addOwnAccount(displayName: String, typeName: String)
    suspend fun addPayee(name: String, accountNumber: String, bankName: String, ifsc: String)
    suspend fun transfer(command: TransferCommand): TransferOutcome
    suspend fun markNotificationsRead()
}
