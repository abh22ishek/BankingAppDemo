package com.example.bankingapp.presentation.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bankingapp.domain.model.AccountType
import com.example.bankingapp.domain.model.paiseToInr
import com.example.bankingapp.presentation.components.DemoChip
import com.example.bankingapp.presentation.components.SectionLabel
import kotlinx.coroutines.delay

@Composable
fun MoreScreen(
    viewModel: MoreViewModel,
    onLogout: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val form = state.form

    LaunchedEffect(form.message) {
        if (form.message != null) {
            delay(3500)
            viewModel.clearMessage()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("You", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            DemoChip()
            Text("Abhishek Raj · demo customer", modifier = Modifier.padding(top = 8.dp))
        }
        if (form.message != null) {
            item {
                Text(
                    form.message,
                    color = if (form.isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                )
            }
        }
        item { SectionLabel("Own accounts") }
        items(state.accounts, key = { it.id }) { acc ->
            Card(colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(acc.displayName, style = MaterialTheme.typography.titleMedium)
                    Text("${acc.maskedNumber} · ${acc.ifsc}")
                    Text(acc.balancePaise.paiseToInr(), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        item {
            SectionLabel("Add a mock own account")
            OutlinedTextField(
                value = form.accountName,
                onValueChange = viewModel::onAccountName,
                label = { Text("Nickname") },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                FilterChip(
                    selected = form.accountType == AccountType.SAVINGS,
                    onClick = { viewModel.onAccountType(AccountType.SAVINGS) },
                    label = { Text("Savings") },
                )
                FilterChip(
                    selected = form.accountType == AccountType.CURRENT,
                    onClick = { viewModel.onAccountType(AccountType.CURRENT) },
                    label = { Text("Current") },
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = viewModel::submitAccount, shape = RoundedCornerShape(14.dp)) {
                Text("Add account (₹0)")
            }
        }
        item { SectionLabel("Payees / fake accounts") }
        items(state.payees, key = { it.id }) { p ->
            Card(colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp).fillMaxWidth()) {
                    Text(p.name, style = MaterialTheme.typography.titleMedium)
                    Text("${p.bankName} · ${p.accountNumber}")
                    Text(p.ifsc, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            SectionLabel("Add mock payee")
            OutlinedTextField(form.payeeName, viewModel::onPayeeName, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(form.payeeNumber, viewModel::onPayeeNumber, label = { Text("Account number") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(form.payeeBank, viewModel::onPayeeBank, label = { Text("Bank name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(form.payeeIfsc, viewModel::onPayeeIfsc, label = { Text("IFSC") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Button(onClick = viewModel::submitPayee, shape = RoundedCornerShape(14.dp)) { Text("Save payee") }
        }
        item {
            Text(
                "This app mimics a retail bank: ledger (debit/credit), PIN, in-app + system alerts. Nothing is sent to a real bank.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(0.55f),
            )
            TextButton(onClick = onLogout) { Text("Lock app") }
        }
    }
}
