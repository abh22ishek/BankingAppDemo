package com.example.bankingapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bankingapp.domain.model.BankAccount
import com.example.bankingapp.domain.model.BankTransaction
import com.example.bankingapp.domain.repository.BankRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class HomeUiState(
    val customerName: String = "Abhishek",
    val accounts: List<BankAccount> = emptyList(),
    val recent: List<BankTransaction> = emptyList(),
    val unreadCount: Int = 0,
    val hideBalance: Boolean = false,
) {
    val totalPaise: Long get() = accounts.sumOf { it.balancePaise }
}

class HomeViewModel(
    repository: BankRepository,
) : ViewModel() {
    private val hideBalance = MutableStateFlow(false)

    val state: StateFlow<HomeUiState> = combine(
        repository.observeAccounts(),
        repository.observeTransactions(),
        repository.observeUnreadCount(),
        hideBalance,
    ) { accounts, txns, unread, hidden ->
        HomeUiState(
            accounts = accounts,
            recent = txns.take(6),
            unreadCount = unread,
            hideBalance = hidden,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun toggleHideBalance() {
        hideBalance.update { !it }
    }
}
