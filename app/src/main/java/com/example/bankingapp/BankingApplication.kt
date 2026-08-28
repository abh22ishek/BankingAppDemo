package com.example.bankingapp

import android.app.Application
import com.example.bankingapp.di.AppContainer

class BankingApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
