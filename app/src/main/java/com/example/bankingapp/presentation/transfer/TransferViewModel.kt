package com.example.bankingapp.presentation.transfer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bankingapp.domain.model.BankAccount
import com.example.bankingapp.domain.model.Payee
import com.example.bankingapp.domain.model.TransferCommand
import com.example.bankingapp.domain.model.TransferDestination
import com.example.bankingapp.domain.model.TransferOutcome
import com.example.bankingapp.domain.model.rupeesToPaiseOrNull
import com.example.bankingapp.domain.repository.BankRepository
import com.example.bankingapp.domain.usecase.TransferMoneyUseCase
import com.example.bankingapp.domain.usecase.VerifyPinUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TransferStep { FORM, REVIEW, PIN, SUCCESS }
enum class DestKind { PAYEE, OWN }

data class TransferForm(
    val step: TransferStep = TransferStep.FORM,
    val fromAccountId: String? = null,
    val destKind: DestKind = DestKind.PAYEE,
    val payeeId: String? = null,
    val ownDestId: String? = null,
    val amountRupees: String = "",
    val note: String = "",
    val pin: String = "",
    val error: String? = null,
    val isSubmitting: Boolean = false,
    val successRef: String? = null,
)

data class TransferUiState(
    val form: TransferForm = TransferForm(),
    val accounts: List<BankAccount> = emptyList(),
    val payees: List<Payee> = emptyList(),
)

class TransferViewModel(
    repository: BankRepository,
    private val transferMoney: TransferMoneyUseCase,
    private val verifyPin: VerifyPinUseCase,
) : ViewModel() {
    private val form = MutableStateFlow(TransferForm())

    val state: StateFlow<TransferUiState> = combine(
        form,
        repository.observeAccounts(),
        repository.observePayees(),
    ) { f, accounts, payees ->
        val withDefault = if (f.fromAccountId == null && accounts.isNotEmpty()) {
            f.copy(fromAccountId = accounts.first().id)
        } else f
        TransferUiState(form = withDefault, accounts = accounts, payees = payees)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TransferUiState())

    fun setFrom(id: String) = form.update { it.copy(fromAccountId = id, error = null) }
    fun setDestKind(kind: DestKind) = form.update { it.copy(destKind = kind, error = null) }
    fun setPayee(id: String) = form.update { it.copy(payeeId = id, error = null) }
    fun setOwnDest(id: String) = form.update { it.copy(ownDestId = id, error = null) }
    fun setAmount(value: String) {
        if (value.all { it.isDigit() || it == '.' } && value.count { it == '.' } <= 1) {
            form.update { it.copy(amountRupees = value, error = null) }
        }
    }
    fun addQuickAmount(rupees: Int) {
        val current = form.value.amountRupees.toDoubleOrNull() ?: 0.0
        form.update { it.copy(amountRupees = (current + rupees).toInt().toString(), error = null) }
    }
    fun setNote(value: String) = form.update { it.copy(note = value.take(40)) }

    fun goReview() {
        val f = form.value
        val paise = f.amountRupees.rupeesToPaiseOrNull()
            ?: return form.update { it.copy(error = "Enter a valid amount.") }
        val from = state.value.accounts.find { it.id == f.fromAccountId }
            ?: return form.update { it.copy(error = "Pick a source account.") }
        if (from.balancePaise < paise) {
            return form.update { it.copy(error = "Not enough balance.") }
        }
        when (f.destKind) {
            DestKind.PAYEE -> if (f.payeeId == null) {
                return form.update { it.copy(error = "Pick or add a payee.") }
            }
            DestKind.OWN -> {
                if (f.ownDestId == null) return form.update { it.copy(error = "Pick a destination account.") }
                if (f.ownDestId == f.fromAccountId) return form.update { it.copy(error = "Accounts must be different.") }
            }
        }
        form.update { it.copy(step = TransferStep.REVIEW, error = null) }
    }

    fun backToForm() = form.update { it.copy(step = TransferStep.FORM, pin = "", error = null) }
    fun goPin() = form.update { it.copy(step = TransferStep.PIN, pin = "", error = null) }

    fun onPinDigit(d: String) {
        val pin = form.value.pin
        if (pin.length >= 4 || form.value.isSubmitting) return
        val next = pin + d
        form.update { it.copy(pin = next, error = null) }
        if (next.length == 4) confirm(next)
    }

    fun onPinBackspace() = form.update { it.copy(pin = it.pin.dropLast(1)) }

    private fun confirm(pin: String) {
        if (!verifyPin(pin)) {
            form.update { it.copy(pin = "", error = "Wrong PIN. Use 1234.") }
            return
        }
        val f = form.value
        val paise = f.amountRupees.rupeesToPaiseOrNull() ?: return
        val destination = when (f.destKind) {
            DestKind.PAYEE -> TransferDestination.Beneficiary(f.payeeId!!)
            DestKind.OWN -> TransferDestination.OwnAccount(f.ownDestId!!)
        }
        viewModelScope.launch {
            form.update { it.copy(isSubmitting = true, error = null) }
            when (val result = transferMoney(
                TransferCommand(
                    fromAccountId = f.fromAccountId!!,
                    destination = destination,
                    amountPaise = paise,
                    note = f.note,
                ),
            )) {
                is TransferOutcome.Success -> form.update {
                    it.copy(
                        isSubmitting = false,
                        step = TransferStep.SUCCESS,
                        successRef = result.reference,
                    )
                }
                is TransferOutcome.Failure -> form.update {
                    it.copy(isSubmitting = false, error = result.message, pin = "")
                }
            }
        }
    }

    fun reset() {
        val from = form.value.fromAccountId
        form.value = TransferForm(fromAccountId = from)
    }
}
