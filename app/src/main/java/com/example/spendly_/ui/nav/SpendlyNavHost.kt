package com.example.spendly_.ui.nav

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.spendly_.data.AppSettings
import com.example.spendly_.ui.AppViewModelProvider
import com.example.spendly_.ui.accounts.AccountsScreen
import com.example.spendly_.ui.accounts.AddAccountScreen
import com.example.spendly_.ui.auth.AuthViewModel
import com.example.spendly_.ui.auth.ForgotPasswordScreen
import com.example.spendly_.ui.auth.LockScreen
import com.example.spendly_.ui.auth.LoginScreen
import com.example.spendly_.ui.auth.OnboardingScreen
import com.example.spendly_.ui.auth.SignupScreen
import com.example.spendly_.ui.budgets.BudgetsScreen
import com.example.spendly_.ui.dashboard.DashboardScreen
import com.example.spendly_.ui.finance.FinanceViewModel
import com.example.spendly_.ui.goals.GoalsScreen
import com.example.spendly_.ui.reports.ReportsScreen
import com.example.spendly_.ui.settings.SettingsScreen
import com.example.spendly_.ui.transactions.AddTransactionScreen
import com.example.spendly_.ui.transactions.TransactionsScreen

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.DASHBOARD, "Home", Icons.Filled.Home),
    Tab(Routes.ACCOUNTS, "Accounts", Icons.Filled.AccountBalanceWallet),
    Tab(Routes.BUDGETS, "Budgets", Icons.Filled.PieChart),
    Tab(Routes.REPORTS, "Reports", Icons.Filled.BarChart),
    Tab(Routes.SETTINGS, "Settings", Icons.Filled.Settings)
)

@Composable
fun SpendlyRoot() {
    val authVm: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val initial by produceState<AppSettings?>(initialValue = null) {
        value = try {
            authVm.initialSettings()
        } catch (e: Exception) {
            AppSettings()
        }
    }
    val settings = initial
    if (settings == null) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }
        return
    }

    val start = when {
        !settings.onboardingDone -> Routes.ONBOARDING
        !settings.isRegistered -> Routes.SIGNUP
        settings.pinEnabled -> Routes.LOCK
        else -> Routes.LOGIN
    }
    SpendlyNavHost(authVm, start)
}

@Composable
private fun SpendlyNavHost(authVm: AuthViewModel, startDestination: String) {
    val navController = rememberNavController()
    val financeVm: FinanceViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val settings by authVm.settings.collectAsStateWithLifecycle()

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBars = currentRoute in tabs.map { it.route }

    Scaffold(
        bottomBar = {
            AnimatedVisibility(visible = showBars) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.DASHBOARD) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (showBars) {
                FloatingActionButton(
                    onClick = { navController.navigate(Routes.ADD_TXN) },
                    containerColor = MaterialTheme.colorScheme.primary
                ) { Icon(Icons.Filled.Add, "Add transaction", tint = Color.White) }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            authGraph(navController, authVm)
            mainGraph(navController, authVm, financeVm, settings.displayName)
        }
    }
}

private fun NavGraphBuilder.authGraph(
    navController: androidx.navigation.NavHostController,
    authVm: AuthViewModel
) {
    composable(Routes.ONBOARDING) {
        OnboardingScreen(onFinished = {
            authVm.completeOnboarding()
            navController.navigate(Routes.SIGNUP) { popUpTo(Routes.ONBOARDING) { inclusive = true } }
        })
    }
    composable(Routes.LOGIN) {
        LoginScreen(
            onLogin = { email, pass, cb ->
                authVm.login(email, pass) { result ->
                    cb(result)
                    if (result.isSuccess) {
                        navController.navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
                    }
                }
            },
            onNavigateSignup = { navController.navigate(Routes.SIGNUP) },
            onNavigateForgot = { navController.navigate(Routes.FORGOT) }
        )
    }
    composable(Routes.SIGNUP) {
        SignupScreen(
            onSignup = { name, email, pass, cb ->
                authVm.signUp(name, email, pass) { result ->
                    cb(result)
                    if (result.isSuccess) {
                        navController.navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
                    }
                }
            },
            onBack = {
                if (!navController.popBackStack(Routes.LOGIN, false)) {
                    navController.navigate(Routes.LOGIN) { popUpTo(Routes.SIGNUP) { inclusive = true } }
                }
            }
        )
    }
    composable(Routes.FORGOT) {
        ForgotPasswordScreen(
            onReset = { email, pass, cb -> authVm.resetPassword(email, pass, cb) },
            onBack = { navController.popBackStack() }
        )
    }
    composable(Routes.LOCK) {
        val settings by authVm.settings.collectAsStateWithLifecycle()
        LockScreen(
            setupMode = false,
            biometricEnabled = settings.biometricEnabled,
            verify = { authVm.checkPin(it) },
            onPinSet = {},
            onUnlocked = {
                navController.navigate(Routes.DASHBOARD) { popUpTo(0) { inclusive = true } }
            }
        )
    }
    // PIN setup (reached from Settings)
    composable("pin_setup") {
        LockScreen(
            setupMode = true,
            biometricEnabled = false,
            verify = { false },
            onPinSet = { pin -> authVm.setPin(pin); navController.popBackStack() },
            onUnlocked = {}
        )
    }
}

private fun NavGraphBuilder.mainGraph(
    navController: androidx.navigation.NavHostController,
    authVm: AuthViewModel,
    financeVm: FinanceViewModel,
    userName: String
) {
    composable(Routes.DASHBOARD) {
        DashboardScreen(
            vm = financeVm,
            userName = userName,
            onSeeAllTransactions = { navController.navigate(Routes.TRANSACTIONS) },
            onGoals = { navController.navigate(Routes.GOALS) },
            onTransactionClick = { id -> navController.navigate("${Routes.ADD_TXN}?id=$id") }
        )
    }
    composable(Routes.ACCOUNTS) {
        AccountsScreen(
            vm = financeVm,
            onAddAccount = { navController.navigate(Routes.ADD_ACCOUNT) },
            onEditAccount = { id -> navController.navigate("${Routes.ADD_ACCOUNT}?id=$id") }
        )
    }
    composable(Routes.BUDGETS) { BudgetsScreen(financeVm) }
    composable(Routes.REPORTS) { ReportsScreen(financeVm) }
    composable(Routes.GOALS) { GoalsScreen(financeVm) }
    composable(Routes.TRANSACTIONS) {
        TransactionsScreen(financeVm) { id -> navController.navigate("${Routes.ADD_TXN}?id=$id") }
    }
    composable(Routes.SETTINGS) {
        SettingsScreen(
            authVm = authVm,
            onSetupPin = { navController.navigate("pin_setup") },
            onLogout = { navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } } }
        )
    }
    composable(
        route = "${Routes.ADD_TXN}?id={id}",
        arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
    ) { entry ->
        val id = entry.arguments?.getLong("id") ?: -1L
        AddTransactionScreen(financeVm, txnId = id.takeIf { it >= 0 }, onDone = { navController.popBackStack() })
    }
    composable(
        route = "${Routes.ADD_ACCOUNT}?id={id}",
        arguments = listOf(navArgument("id") { type = NavType.LongType; defaultValue = -1L })
    ) { entry ->
        val id = entry.arguments?.getLong("id") ?: -1L
        AddAccountScreen(financeVm, accountId = id.takeIf { it >= 0 }, onDone = { navController.popBackStack() })
    }
}
