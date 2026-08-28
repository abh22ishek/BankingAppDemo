package com.example.bankingapp.data.repository

import com.example.bankingapp.data.local.DemoSeed
import com.example.bankingapp.data.notification.TransactionAlertNotifier
import com.example.bankingapp.domain.model.AccountType
import com.example.bankingapp.domain.model.BankAccount
import com.example.bankingapp.domain.model.BankTransaction
import com.example.bankingapp.domain.model.InAppNotification
import com.example.bankingapp.domain.model.Payee
import com.example.bankingapp.domain.model.TransactionDirection
import com.example.bankingapp.domain.model.TransferCommand
import com.example.bankingapp.domain.model.TransferDestination
import com.example.bankingapp.domain.model.TransferOutcome
import com.example.bankingapp.domain.model.paiseToInr
import com.example.bankingapp.domain.repository.BankRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID
import kotlin.random.Random

class BankRepositoryImpl(
    private val alerts: TransactionAlertNotifier,
) : BankRepository {

    private val mutex = Mutex()
    private val now = System.currentTimeMillis()

    private val accounts = MutableStateFlow(DemoSeed.accounts())
    private val payees = MutableStateFlow(DemoSeed.payees())
    private val transactions = MutableStateFlow(DemoSeed.openingLedger(now))
    private val notifications = MutableStateFlow(listOf(DemoSeed.welcome(now)))

    override fun observeAccounts(): Flow<List<BankAccount>> = accounts.asStateFlow()

    override fun observePayees(): Flow<List<Payee>> = payees.asStateFlow()

    override fun observeTransactions(): Flow<List<BankTransaction>> =
        transactions.asStateFlow().map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeNotifications(): Flow<List<InAppNotification>> =
        notifications.asStateFlow().map { list -> list.sortedByDescending { it.createdAt } }

    override fun observeUnreadCount(): Flow<Int> =
        notifications.asStateFlow().map { list -> list.count { !it.isRead } }

    override suspend fun addOwnAccount(displayName: String, typeName: String) {
        val type = runCatching { AccountType.valueOf(typeName) }.getOrDefault(AccountType.SAVINGS)
        val last4 = Random.nextInt(1000, 9999).toString()
        mutex.withLock {
            accounts.update { current ->
                current + BankAccount(
                    id = UUID.randomUUID().toString(),
                    displayName = displayName,
                    type = type,
                    maskedNumber = "•••• $last4",
                    ifsc = "AURB0001234",
                    balancePaise = 0L,
                    isPrimary = false,
                )
            }
        }
    }

    override suspend fun addPayee(
        name: String,
        accountNumber: String,
        bankName: String,
        ifsc: String,
    ) {
        mutex.withLock {
            payees.update { current ->
                current + Payee(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    accountNumber = accountNumber,
                    bankName = bankName,
                    ifsc = ifsc,
                )
            }
        }
    }

    override suspend fun markNotificationsRead() {
        mutex.withLock {
            notifications.update { list -> list.map { it.copy(isRead = true) } }
        }
    }

    override suspend fun transfer(command: TransferCommand): TransferOutcome = mutex.withLock {
        val from = accounts.value.firstOrNull { it.id == command.fromAccountId }
            ?: return TransferOutcome.Failure("Source account not found.")
        if (from.balancePaise < command.amountPaise) {
            return TransferOutcome.Failure("Insufficient balance on ${from.displayName}.")
        }

        val at = System.currentTimeMillis()
        val reference = "AUR${at.toString().takeLast(10)}"
        val note = command.note.ifBlank { "Fund transfer" }

        return try {
            when (val dest = command.destination) {
                is TransferDestination.OwnAccount -> {
                    if (dest.accountId == command.fromAccountId) {
                        error("Choose a different destination account.")
                    }
                    val to = accounts.value.firstOrNull { it.id == dest.accountId }
                        ?: error("Destination account not found.")
                    accounts.update { list ->
                        list.map { acc ->
                            when (acc.id) {
                                from.id -> acc.copy(balancePaise = acc.balancePaise - command.amountPaise)
                                to.id -> acc.copy(balancePaise = acc.balancePaise + command.amountPaise)
                                else -> acc
                            }
                        }
                    }
                    appendTxns(
                        txn(from.id, to.displayName, note, command.amountPaise, TransactionDirection.DEBIT, at, reference),
                        txn(to.id, from.displayName, note, command.amountPaise, TransactionDirection.CREDIT, at, reference),
                    )
                    notifyLedger(
                        title = "Transferred ${command.amountPaise.paiseToInr()}",
                        body = "From ${from.displayName} to ${to.displayName}. Ref $reference",
                        at = at,
                    )
                }

                is TransferDestination.Beneficiary -> {
                    val payee = payees.value.firstOrNull { it.id == dest.payeeId }
                        ?: error("Payee not found. Add a mock account first.")
                    accounts.update { list ->
                        list.map { acc ->
                            if (acc.id == from.id) {
                                acc.copy(balancePaise = acc.balancePaise - command.amountPaise)
                            } else {
                                acc
                            }
                        }
                    }
                    appendTxns(
                        txn(from.id, payee.name, note, command.amountPaise, TransactionDirection.DEBIT, at, reference),
                    )
                    notifyLedger(
                        title = "Paid ${command.amountPaise.paiseToInr()}",
                        body = "To ${payee.name} (${payee.bankName}). Ref $reference",
                        at = at,
                    )
                }
            }
            alerts.show(
                title = "Aureus · transaction successful",
                body = "${command.amountPaise.paiseToInr()} · Ref $reference (demo, not real money)",
            )
            TransferOutcome.Success(reference)
        } catch (t: Throwable) {
            TransferOutcome.Failure(t.message ?: "Transfer failed.")
        }
    }

    private fun appendTxns(vararg rows: BankTransaction) {
        transactions.update { it + rows }
    }

    private fun notifyLedger(title: String, body: String, at: Long) {
        notifications.update { list ->
            list + InAppNotification(
                id = UUID.randomUUID().toString(),
                title = title,
                body = body,
                createdAt = at,
                isRead = false,
            )
        }
    }

    private fun txn(
        accountId: String,
        counterparty: String,
        note: String,
        amount: Long,
        direction: TransactionDirection,
        at: Long,
        reference: String,
    ) = BankTransaction(
        id = UUID.randomUUID().toString(),
        accountId = accountId,
        counterparty = counterparty,
        note = note,
        amountPaise = amount,
        direction = direction,
        createdAt = at,
        reference = reference,
        status = "Success",
    )
}
