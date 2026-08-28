package com.example.bankingapp.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bankingapp.domain.model.BankAccount
import com.example.bankingapp.domain.model.BankTransaction
import com.example.bankingapp.domain.repository.BankRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HistoryUiState(
    val transactions: List<BankTransaction> = emptyList(),
    val accounts: List<BankAccount> = emptyList(),
    val selectedAccountId: String? = null,
) {
    val visible: List<BankTransaction>
        get() = if (selectedAccountId == null) transactions
        else transactions.filter { it.accountId == selectedAccountId }
}

class HistoryViewModel(
    repository: BankRepository,
) : ViewModel() {
    private val selected = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)

    val state: StateFlow<HistoryUiState> = combine(
        repository.observeTransactions(),
        repository.observeAccounts(),
        selected,
    ) { tx, acc, sel ->
        HistoryUiState(transactions = tx, accounts = acc, selectedAccountId = sel)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun selectAccount(id: String?) {
        selected.value = id
    }
}
