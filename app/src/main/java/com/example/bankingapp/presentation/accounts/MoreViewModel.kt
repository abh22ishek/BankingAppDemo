package com.example.bankingapp.presentation.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bankingapp.domain.model.AccountType
import com.example.bankingapp.domain.model.BankAccount
import com.example.bankingapp.domain.model.Payee
import com.example.bankingapp.domain.repository.BankRepository
import com.example.bankingapp.domain.usecase.AddOwnAccountUseCase
import com.example.bankingapp.domain.usecase.AddPayeeUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MoreForm(
    val accountName: String = "",
    val accountType: AccountType = AccountType.SAVINGS,
    val payeeName: String = "",
    val payeeNumber: String = "",
    val payeeBank: String = "",
    val payeeIfsc: String = "",
    val message: String? = null,
    val isError: Boolean = false,
)

data class MoreUiState(
    val accounts: List<BankAccount> = emptyList(),
    val payees: List<Payee> = emptyList(),
    val form: MoreForm = MoreForm(),
)

class MoreViewModel(
    repository: BankRepository,
    private val addOwnAccount: AddOwnAccountUseCase,
    private val addPayee: AddPayeeUseCase,
) : ViewModel() {
    private val form = MutableStateFlow(MoreForm())

    val state: StateFlow<MoreUiState> = combine(
        repository.observeAccounts(),
        repository.observePayees(),
        form,
    ) { acc, payees, f -> MoreUiState(acc, payees, f) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MoreUiState())

    fun onAccountName(v: String) = form.update { it.copy(accountName = v, message = null) }
    fun onAccountType(t: AccountType) = form.update { it.copy(accountType = t) }
    fun onPayeeName(v: String) = form.update { it.copy(payeeName = v, message = null) }
    fun onPayeeNumber(v: String) = form.update { it.copy(payeeNumber = v.filter { c -> c.isDigit() }.take(18), message = null) }
    fun onPayeeBank(v: String) = form.update { it.copy(payeeBank = v, message = null) }
    fun onPayeeIfsc(v: String) = form.update { it.copy(payeeIfsc = v.uppercase().take(11), message = null) }

    fun submitAccount() {
        viewModelScope.launch {
            addOwnAccount(form.value.accountName, form.value.accountType.name)
                .onSuccess {
                    form.update {
                        it.copy(accountName = "", message = "Mock account added with ₹0. Transfer from Savings to fund it.", isError = false)
                    }
                }
                .onFailure { e ->
                    form.update { it.copy(message = e.message, isError = true) }
                }
        }
    }

    fun submitPayee() {
        viewModelScope.launch {
            val f = form.value
            addPayee(f.payeeName, f.payeeNumber, f.payeeBank, f.payeeIfsc)
                .onSuccess {
                    form.update {
                        it.copy(
                            payeeName = "",
                            payeeNumber = "",
                            payeeBank = "",
                            payeeIfsc = "",
                            message = "Payee saved. You can send mock money from Pay.",
                            isError = false,
                        )
                    }
                }
                .onFailure { e ->
                    form.update { it.copy(message = e.message, isError = true) }
                }
        }
    }

    fun clearMessage() = form.update { it.copy(message = null) }
}
