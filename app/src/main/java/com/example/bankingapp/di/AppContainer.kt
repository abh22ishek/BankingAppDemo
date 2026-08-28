package com.example.bankingapp.di

import android.content.Context
import com.example.bankingapp.data.notification.TransactionAlertNotifier
import com.example.bankingapp.data.repository.BankRepositoryImpl
import com.example.bankingapp.domain.repository.BankRepository
import com.example.bankingapp.domain.usecase.AddOwnAccountUseCase
import com.example.bankingapp.domain.usecase.AddPayeeUseCase
import com.example.bankingapp.domain.usecase.TransferMoneyUseCase
import com.example.bankingapp.domain.usecase.VerifyPinUseCase

class AppContainer(context: Context) {
    private val alerts = TransactionAlertNotifier(context.applicationContext)
    val repository: BankRepository = BankRepositoryImpl(alerts)

    val transferMoney = TransferMoneyUseCase(repository)
    val addOwnAccount = AddOwnAccountUseCase(repository)
    val addPayee = AddPayeeUseCase(repository)
    val verifyPin = VerifyPinUseCase()
}
