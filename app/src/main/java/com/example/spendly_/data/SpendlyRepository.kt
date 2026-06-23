package com.example.spendly_.data

import kotlinx.coroutines.flow.Flow

class SpendlyRepository(private val db: SpendlyDatabase) {

    private val accountDao = db.accountDao()
    private val categoryDao = db.categoryDao()
    private val txnDao = db.txnDao()
    private val budgetDao = db.budgetDao()
    private val goalDao = db.goalDao()
    private val billDao = db.billDao()

    // Accounts
    val activeAccounts: Flow<List<Account>> = accountDao.observeActive()
    val allAccounts: Flow<List<Account>> = accountDao.observeAll()
    suspend fun accountById(id: Long) = accountDao.byId(id)
    suspend fun saveAccount(account: Account) = accountDao.upsert(account)
    suspend fun updateAccount(account: Account) = accountDao.update(account)
    suspend fun setAccountArchived(id: Long, archived: Boolean) = accountDao.setArchived(id, archived)
    suspend fun adjustAccountBalance(id: Long, newBalance: Double) {
        val current = accountDao.byId(id) ?: return
        accountDao.adjustBalance(id, newBalance - current.balance)
    }

    // Categories
    val allCategories: Flow<List<Category>> = categoryDao.observeAll()
    fun categoriesByType(type: CategoryType) = categoryDao.observeByType(type)
    suspend fun saveCategory(category: Category) = categoryDao.upsert(category)
    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)

    // Transactions
    val allTransactions: Flow<List<Txn>> = txnDao.observeAll()
    fun recentTransactions(limit: Int = 10) = txnDao.observeRecent(limit)
    fun transactionsBetween(start: Long, end: Long) = txnDao.observeBetween(start, end)

    suspend fun addTransaction(txn: Txn): Long {
        applyBalance(txn, reverse = false)
        return txnDao.insert(txn)
    }

    suspend fun updateTransaction(txn: Txn) {
        val old = txnDao.byId(txn.id)
        if (old != null) applyBalance(old, reverse = true)
        applyBalance(txn, reverse = false)
        txnDao.update(txn)
    }

    suspend fun deleteTransaction(txn: Txn) {
        applyBalance(txn, reverse = true)
        txnDao.delete(txn)
    }

    private suspend fun applyBalance(txn: Txn, reverse: Boolean) {
        val sign = if (reverse) -1 else 1
        when (txn.type) {
            TxnType.INCOME -> accountDao.adjustBalance(txn.accountId, sign * txn.amount)
            TxnType.EXPENSE -> accountDao.adjustBalance(txn.accountId, sign * -txn.amount)
            TxnType.TRANSFER -> {
                accountDao.adjustBalance(txn.accountId, sign * -txn.amount)
                txn.toAccountId?.let { accountDao.adjustBalance(it, sign * txn.amount) }
            }
        }
    }

    // Budgets
    val allBudgets: Flow<List<Budget>> = budgetDao.observeAll()
    suspend fun saveBudget(budget: Budget) = budgetDao.upsert(budget)
    suspend fun deleteBudget(budget: Budget) = budgetDao.delete(budget)

    // Goals
    val allGoals: Flow<List<Goal>> = goalDao.observeAll()
    suspend fun saveGoal(goal: Goal) = goalDao.upsert(goal)
    suspend fun deleteGoal(goal: Goal) = goalDao.delete(goal)
    suspend fun contributeToGoal(goal: Goal, amount: Double) =
        goalDao.upsert(goal.copy(savedAmount = goal.savedAmount + amount))

    // Bills
    val allBills: Flow<List<Bill>> = billDao.observeAll()
    suspend fun saveBill(bill: Bill) = billDao.upsert(bill)
    suspend fun deleteBill(bill: Bill) = billDao.delete(bill)
}
