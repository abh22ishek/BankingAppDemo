package com.example.bankingapp.presentation.transfer

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bankingapp.domain.model.paiseToInr
import com.example.bankingapp.presentation.components.PinDots
import com.example.bankingapp.presentation.components.PinKeypad
import com.example.bankingapp.presentation.components.SectionLabel
import com.example.bankingapp.presentation.theme.CreditGreen

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TransferScreen(
    viewModel: TransferViewModel,
    onAddPayee: () -> Unit,
) {
    val ui by viewModel.state.collectAsStateWithLifecycle()
    val form = ui.form
    AnimatedContent(targetState = form.step, label = "transfer-step") { step ->
        when (step) {
            TransferStep.FORM -> FormStep(ui, viewModel, onAddPayee)
            TransferStep.REVIEW -> ReviewStep(ui, viewModel)
            TransferStep.PIN -> PinStep(form, viewModel)
            TransferStep.SUCCESS -> SuccessStep(ui, viewModel)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun FormStep(
    ui: TransferUiState,
    vm: TransferViewModel,
    onAddPayee: () -> Unit,
) {
    val form = ui.form
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text("Send money", style = MaterialTheme.typography.headlineMedium) }
        item {
            SectionLabel("From")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ui.accounts.forEach { acc ->
                    FilterChip(
                        selected = acc.id == form.fromAccountId,
                        onClick = { vm.setFrom(acc.id) },
                        label = { Text("${acc.displayName} · ${acc.balancePaise.paiseToInr()}") },
                    )
                }
            }
        }
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = form.destKind == DestKind.PAYEE,
                    onClick = { vm.setDestKind(DestKind.PAYEE) },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) { Text("Payee") }
                SegmentedButton(
                    selected = form.destKind == DestKind.OWN,
                    onClick = { vm.setDestKind(DestKind.OWN) },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) { Text("My account") }
            }
        }
        item {
            if (form.destKind == DestKind.PAYEE) {
                SectionLabel("To · mock payee")
                if (ui.payees.isEmpty()) {
                    Text("Add a fake account first.")
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ui.payees.forEach { p ->
                        FilterChip(
                            selected = p.id == form.payeeId,
                            onClick = { vm.setPayee(p.id) },
                            label = { Text(p.name) },
                        )
                    }
                }
                TextButton(onClick = onAddPayee) { Text("Add mock payee") }
            } else {
                SectionLabel("To · your account")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ui.accounts.filter { it.id != form.fromAccountId }.forEach { acc ->
                        FilterChip(
                            selected = acc.id == form.ownDestId,
                            onClick = { vm.setOwnDest(acc.id) },
                            label = { Text(acc.displayName) },
                        )
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = form.amountRupees,
                onValueChange = vm::setAmount,
                label = { Text("Amount (₹)") },
                prefix = { Text("₹ ") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(500, 1_000, 5_000, 10_000).forEach { amt ->
                    FilterChip(selected = false, onClick = { vm.addQuickAmount(amt) }, label = { Text("+$amt") })
                }
            }
        }
        item {
            OutlinedTextField(
                value = form.note,
                onValueChange = vm::setNote,
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
        }
        if (form.error != null) {
            item { Text(form.error, color = MaterialTheme.colorScheme.error) }
        }
        item {
            Button(
                onClick = vm::goReview,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) { Text("Review transfer") }
        }
    }
}

@Composable
private fun ReviewStep(ui: TransferUiState, vm: TransferViewModel) {
    val form = ui.form
    val from = ui.accounts.find { it.id == form.fromAccountId }
    val destLabel = if (form.destKind == DestKind.PAYEE) {
        ui.payees.find { it.id == form.payeeId }?.name.orEmpty()
    } else {
        ui.accounts.find { it.id == form.ownDestId }?.displayName.orEmpty()
    }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Confirm", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp),
        ) {
            Text("You send", color = MaterialTheme.colorScheme.onBackground.copy(0.55f))
            Text("₹ ${form.amountRupees}", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            Text("From  ${from?.displayName}")
            Text("To  $destLabel")
            if (form.note.isNotBlank()) Text("Note  ${form.note}")
        }
        Spacer(Modifier.weight(1f))
        if (form.error != null) Text(form.error, color = MaterialTheme.colorScheme.error)
        Button(onClick = vm::goPin, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text("Confirm with PIN")
        }
        TextButton(onClick = vm::backToForm, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Edit") }
    }
}

@Composable
private fun PinStep(form: TransferForm, vm: TransferViewModel) {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Authorize", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Enter PIN 1234 to complete this mock transfer")
        Spacer(Modifier.height(24.dp))
        PinDots(4, form.pin.length)
        if (form.error != null) {
            Text(form.error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp))
        }
        if (form.isSubmitting) {
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
        }
        Spacer(Modifier.weight(1f))
        PinKeypad(onDigit = vm::onPinDigit, onBackspace = vm::onPinBackspace, enabled = !form.isSubmitting)
        TextButton(onClick = vm::backToForm) { Text("Cancel") }
    }
}

@Composable
private fun SuccessStep(ui: TransferUiState, vm: TransferViewModel) {
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(targetValue = 1f, animationSpec = spring(), label = "ok")
    androidx.compose.runtime.LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("✓", modifier = Modifier.scale(scale), style = MaterialTheme.typography.displaySmall, color = CreditGreen)
        Spacer(Modifier.height(12.dp))
        Text("Sent", style = MaterialTheme.typography.headlineMedium)
        Text("₹ ${ui.form.amountRupees}", style = MaterialTheme.typography.displaySmall)
        Spacer(Modifier.height(8.dp))
        Text("Ref ${ui.form.successRef.orEmpty()}", color = MaterialTheme.colorScheme.onBackground.copy(0.55f))
        Text("Balance updated · alert in Notifications", color = CreditGreen)
        Spacer(Modifier.height(28.dp))
        Button(onClick = vm::reset, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
            Text("Send another")
        }
    }
}
