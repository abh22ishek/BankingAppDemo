package com.example.bankingapp.presentation.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bankingapp.domain.model.BankTransaction
import com.example.bankingapp.domain.model.TransactionDirection
import com.example.bankingapp.domain.model.paiseToInr
import com.example.bankingapp.domain.model.paiseToInrCompact
import com.example.bankingapp.presentation.components.DemoChip
import com.example.bankingapp.presentation.theme.Aqua
import com.example.bankingapp.presentation.theme.CardDark
import com.example.bankingapp.presentation.theme.CreditGreen
import com.example.bankingapp.presentation.theme.DebitRed
import com.example.bankingapp.presentation.theme.Gold
import com.example.bankingapp.presentation.theme.Navy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onPay: () -> Unit,
    onActivity: () -> Unit,
    onNotifications: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Good ${greeting()}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(0.6f))
                    Text(state.customerName, style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = onNotifications) {
                    BadgedBox(badge = {
                        if (state.unreadCount > 0) Badge { Text("${state.unreadCount}") }
                    }) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Alerts")
                    }
                }
            }
        }
        item { DemoChip() }
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Navy, CardDark, Color(0xFF146577))))
                    .padding(22.dp)
                    .animateContentSize(),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Total balance", color = Color.White.copy(0.75f))
                        IconButton(onClick = viewModel::toggleHideBalance) {
                            Icon(
                                if (state.hideBalance) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = "Hide balance",
                                tint = Color.White,
                            )
                        }
                    }
                    AnimatedContent(targetState = state.hideBalance to state.totalPaise, label = "bal") { (hidden, total) ->
                        Text(
                            text = if (hidden) "₹ ••••••••" else total.paiseToInr(),
                            color = Color.White,
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Across ${state.accounts.size} accounts", color = Aqua)
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        QuickPill("Send", Icons.Outlined.Send, onPay)
                        QuickPill("Activity", Icons.Outlined.AccountBalanceWallet, onActivity)
                    }
                }
            }
        }
        item {
            Text("Your accounts", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.accounts.forEach { account ->
                    Card(
                        modifier = Modifier.width(220.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(2.dp),
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(account.displayName, fontWeight = FontWeight.SemiBold)
                            Text(account.maskedNumber, color = MaterialTheme.colorScheme.onBackground.copy(0.55f))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (state.hideBalance) "••••" else account.balancePaise.paiseToInrCompact(),
                                style = MaterialTheme.typography.titleLarge,
                                color = Gold,
                            )
                            Text(account.type.name.lowercase().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item { Text("Recent activity", style = MaterialTheme.typography.titleMedium) }
        items(state.recent, key = { it.id }) { txn ->
            TransactionTile(txn)
        }
        if (state.recent.isEmpty()) {
            item { Text("No transactions yet.", color = MaterialTheme.colorScheme.onBackground.copy(0.5f)) }
        }
    }
}

@Composable
private fun QuickPill(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color.White)
    }
}

@Composable
fun TransactionTile(txn: BankTransaction) {
    val debit = txn.direction == TransactionDirection.DEBIT
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(if (debit) DebitRed.copy(0.12f) else CreditGreen.copy(0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(txn.counterparty.take(1).uppercase(), fontWeight = FontWeight.Bold, color = if (debit) DebitRed else CreditGreen)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(txn.counterparty, fontWeight = FontWeight.Medium)
            Text(
                "${txn.note} · ${formatTime(txn.createdAt)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(0.5f),
            )
        }
        Text(
            (if (debit) "−" else "+") + txn.amountPaise.paiseToInr(),
            color = if (debit) DebitRed else CreditGreen,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun greeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "morning"
        in 12..16 -> "afternoon"
        else -> "evening"
    }
}

fun formatTime(millis: Long): String =
    SimpleDateFormat("dd MMM, h:mm a", Locale("en", "IN")).format(Date(millis))
