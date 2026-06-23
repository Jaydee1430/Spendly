package com.example.spendly_.ui.finance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spendly_.data.Account
import com.example.spendly_.data.Bill
import com.example.spendly_.data.Budget
import com.example.spendly_.data.Category
import com.example.spendly_.data.CategoryType
import com.example.spendly_.data.Goal
import com.example.spendly_.data.SpendlyRepository
import com.example.spendly_.data.Txn
import com.example.spendly_.data.TxnType
import com.example.spendly_.data.UserPrefs
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class CategorySpend(val category: Category, val amount: Double)

data class DashboardState(
    val totalBalance: Double = 0.0,
    val monthIncome: Double = 0.0,
    val monthExpense: Double = 0.0,
    val currency: String = "PHP"
)

class FinanceViewModel(
    private val repo: SpendlyRepository,
    prefs: UserPrefs
) : ViewModel() {

    private fun <T> stateList(flow: kotlinx.coroutines.flow.Flow<List<T>>) =
        flow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val accounts: StateFlow<List<Account>> = stateList(repo.activeAccounts)
    val allAccounts: StateFlow<List<Account>> = stateList(repo.allAccounts)
    val categories: StateFlow<List<Category>> = stateList(repo.allCategories)
    val transactions: StateFlow<List<Txn>> = stateList(repo.allTransactions)
    val recent: StateFlow<List<Txn>> = stateList(repo.recentTransactions(15))
    val budgets: StateFlow<List<Budget>> = stateList(repo.allBudgets)
    val goals: StateFlow<List<Goal>> = stateList(repo.allGoals)
    val bills: StateFlow<List<Bill>> = stateList(repo.allBills)

    private val currencyFlow = prefs.settings.map { it.currency }

    val dashboard: StateFlow<DashboardState> =
        combine(repo.activeAccounts, repo.allTransactions, currencyFlow) { accts, txns, currency ->
            val (start, end) = monthRange()
            val monthTxns = txns.filter { it.dateMillis in start..end }
            DashboardState(
                totalBalance = accts.sumOf { it.balance },
                monthIncome = monthTxns.filter { it.type == TxnType.INCOME }.sumOf { it.amount },
                monthExpense = monthTxns.filter { it.type == TxnType.EXPENSE }.sumOf { it.amount },
                currency = currency
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    val currency: StateFlow<String> =
        currencyFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "PHP")

    /** Spend by category for the current month (expenses only). */
    val spendByCategory: StateFlow<List<CategorySpend>> =
        combine(repo.allTransactions, repo.allCategories) { txns, cats ->
            val (start, end) = monthRange()
            val byCat = txns.filter {
                it.type == TxnType.EXPENSE && it.dateMillis in start..end && it.categoryId != null
            }.groupBy { it.categoryId }
            byCat.mapNotNull { (catId, list) ->
                cats.firstOrNull { it.id == catId }?.let { CategorySpend(it, list.sumOf { t -> t.amount }) }
            }.sortedByDescending { it.amount }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun categoryById(id: Long?): Category? = categories.value.firstOrNull { it.id == id }
    fun accountById(id: Long?): Account? = allAccounts.value.firstOrNull { it.id == id }

    // Actions
    fun addTransaction(txn: Txn) = viewModelScope.launch { repo.addTransaction(txn) }
    fun updateTransaction(txn: Txn) = viewModelScope.launch { repo.updateTransaction(txn) }
    fun deleteTransaction(txn: Txn) = viewModelScope.launch { repo.deleteTransaction(txn) }

    fun saveAccount(account: Account) = viewModelScope.launch { repo.saveAccount(account) }
    fun setAccountArchived(id: Long, archived: Boolean) =
        viewModelScope.launch { repo.setAccountArchived(id, archived) }

    fun saveCategory(category: Category) = viewModelScope.launch { repo.saveCategory(category) }
    fun deleteCategory(category: Category) = viewModelScope.launch { repo.deleteCategory(category) }

    fun saveBudget(budget: Budget) = viewModelScope.launch { repo.saveBudget(budget) }
    fun deleteBudget(budget: Budget) = viewModelScope.launch { repo.deleteBudget(budget) }

    fun saveGoal(goal: Goal) = viewModelScope.launch { repo.saveGoal(goal) }
    fun deleteGoal(goal: Goal) = viewModelScope.launch { repo.deleteGoal(goal) }
    fun contribute(goal: Goal, amount: Double) =
        viewModelScope.launch { repo.contributeToGoal(goal, amount) }

    fun saveBill(bill: Bill) = viewModelScope.launch { repo.saveBill(bill) }
    fun deleteBill(bill: Bill) = viewModelScope.launch { repo.deleteBill(bill) }
    fun markBillPaid(bill: Bill) = viewModelScope.launch { repo.saveBill(bill.copy(paid = true)) }

    /** Spent this month for a given category (or overall when categoryId is null). */
    fun spentThisMonth(categoryId: Long?): Double {
        val (start, end) = monthRange()
        return transactions.value.filter {
            it.type == TxnType.EXPENSE && it.dateMillis in start..end &&
                (categoryId == null || it.categoryId == categoryId)
        }.sumOf { it.amount }
    }

    fun expenseCategories(): List<Category> = categories.value.filter { it.type == CategoryType.EXPENSE }
    fun incomeCategories(): List<Category> = categories.value.filter { it.type == CategoryType.INCOME }

    private fun monthRange(): Pair<Long, Long> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        cal.add(Calendar.MONTH, 1)
        val end = cal.timeInMillis - 1
        return start to end
    }
}
