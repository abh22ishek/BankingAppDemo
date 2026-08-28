package com.example.bankingapp

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.bankingapp.di.BankViewModelFactory
import com.example.bankingapp.presentation.BankingApp

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val factory = BankViewModelFactory((application as BankingApplication).container)
        setContent {
            BankingApp(factory)
        }
    }
}
