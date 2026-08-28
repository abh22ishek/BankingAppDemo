package com.example.bankingapp.domain.model

data class InAppNotification(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long,
    val isRead: Boolean,
)
