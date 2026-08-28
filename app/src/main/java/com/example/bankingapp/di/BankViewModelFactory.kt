package com.example.bankingapp.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bankingapp.presentation.accounts.MoreViewModel
import com.example.bankingapp.presentation.history.HistoryViewModel
import com.example.bankingapp.presentation.home.HomeViewModel
import com.example.bankingapp.presentation.login.LoginViewModel
import com.example.bankingapp.presentation.notifications.NotificationsViewModel
import com.example.bankingapp.presentation.transfer.TransferViewModel

class BankViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val vm = when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(container.verifyPin)
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(container.repository)
            modelClass.isAssignableFrom(TransferViewModel::class.java) ->
                TransferViewModel(container.repository, container.transferMoney, container.verifyPin)
            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(container.repository)
            modelClass.isAssignableFrom(NotificationsViewModel::class.java) ->
                NotificationsViewModel(container.repository)
            modelClass.isAssignableFrom(MoreViewModel::class.java) ->
                MoreViewModel(container.repository, container.addOwnAccount, container.addPayee)
            else -> error("Unknown ViewModel ${modelClass.name}")
        }
        return vm as T
    }
}
