package com.example.bankingapp.presentation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bankingapp.di.BankViewModelFactory
import com.example.bankingapp.presentation.accounts.MoreScreen
import com.example.bankingapp.presentation.accounts.MoreViewModel
import com.example.bankingapp.presentation.history.HistoryScreen
import com.example.bankingapp.presentation.history.HistoryViewModel
import com.example.bankingapp.presentation.home.HomeScreen
import com.example.bankingapp.presentation.home.HomeViewModel
import com.example.bankingapp.presentation.login.LoginScreen
import com.example.bankingapp.presentation.login.LoginViewModel
import com.example.bankingapp.presentation.notifications.NotificationsScreen
import com.example.bankingapp.presentation.notifications.NotificationsViewModel
import com.example.bankingapp.presentation.theme.BankingTheme
import com.example.bankingapp.presentation.transfer.TransferScreen
import com.example.bankingapp.presentation.transfer.TransferViewModel

private object Route {
    const val Login = "login"
    const val Main = "main"
    const val Alerts = "alerts"
}

@Composable
fun BankingApp(factory: BankViewModelFactory) {
    BankingTheme {
        val nav = rememberNavController()
        val permission = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { }
        LaunchedEffect(Unit) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        NavHost(navController = nav, startDestination = Route.Login) {
            composable(Route.Login) {
                val vm: LoginViewModel = viewModel(factory = factory)
                LoginScreen(vm) {
                    nav.navigate(Route.Main) {
                        popUpTo(Route.Login) { inclusive = true }
                    }
                }
            }
            composable(Route.Main) {
                MainShell(
                    factory = factory,
                    onAlerts = { nav.navigate(Route.Alerts) },
                    onLogout = {
                        nav.navigate(Route.Login) {
                            popUpTo(Route.Main) { inclusive = true }
                        }
                    },
                )
            }
            composable(Route.Alerts) {
                val vm: NotificationsViewModel = viewModel(factory = factory)
                NotificationsScreen(vm) { nav.popBackStack() }
            }
        }
    }
}

@Composable
private fun MainShell(
    factory: BankViewModelFactory,
    onAlerts: () -> Unit,
    onLogout: () -> Unit,
) {
    var tab by remember { mutableIntStateOf(0) }
    val homeVm: HomeViewModel = viewModel(factory = factory)
    val transferVm: TransferViewModel = viewModel(factory = factory)
    val historyVm: HistoryViewModel = viewModel(factory = factory)
    val moreVm: MoreViewModel = viewModel(factory = factory)

    val items = listOf("Home", "Pay", "Activity", "You")
    val icons = listOf(
        Icons.Outlined.Home,
        Icons.Outlined.SwapHoriz,
        Icons.Outlined.AccountBalanceWallet,
        Icons.Outlined.Person,
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = tab == index,
                        onClick = { tab = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { padding ->
        androidx.compose.foundation.layout.Box(Modifier.padding(padding)) {
            when (tab) {
                0 -> HomeScreen(
                    viewModel = homeVm,
                    onPay = { tab = 1 },
                    onActivity = { tab = 2 },
                    onNotifications = onAlerts,
                )
                1 -> TransferScreen(
                    viewModel = transferVm,
                    onAddPayee = { tab = 3 },
                )
                2 -> HistoryScreen(historyVm)
                3 -> MoreScreen(moreVm, onLogout = onLogout)
            }
        }
    }
}
