package com.example.bankingapp.presentation.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bankingapp.domain.model.InAppNotification
import com.example.bankingapp.domain.repository.BankRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val repository: BankRepository,
) : ViewModel() {
    val notifications: StateFlow<List<InAppNotification>> = repository.observeNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun markRead() {
        viewModelScope.launch { repository.markNotificationsRead() }
    }
}
