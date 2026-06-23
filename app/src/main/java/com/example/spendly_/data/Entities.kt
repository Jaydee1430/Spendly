package com.example.spendly_.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AccountType { CASH, BANK, CREDIT_CARD, EWALLET, SAVINGS }
enum class CategoryType { INCOME, EXPENSE }
enum class TxnType { INCOME, EXPENSE, TRANSFER }
enum class BudgetPeriod { WEEKLY, MONTHLY }
enum class Recurrence { NONE, DAILY, WEEKLY, MONTHLY, YEARLY }

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: AccountType,
    val balance: Double,
    val currency: String = "PHP",
    val colorArgb: Long,
    val iconKey: String,
    val archived: Boolean = false
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: CategoryType,
    val colorArgb: Long,
    val iconKey: String,
    val parentId: Long? = null,
    val isCustom: Boolean = false
)

@Entity(tableName = "transactions")
data class Txn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TxnType,
    val amount: Double,
    val accountId: Long,
    val toAccountId: Long? = null,
    val categoryId: Long? = null,
    val note: String = "",
    val dateMillis: Long,
    val photoUri: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val tags: String = "",            // comma-separated labels
    val recurrence: Recurrence = Recurrence.NONE,
    val splitParentId: Long? = null   // non-null => this is a split child of another txn
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryId: Long? = null,     // null => overall budget
    val period: BudgetPeriod = BudgetPeriod.MONTHLY,
    val amount: Double,
    val rollover: Boolean = false
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val deadlineMillis: Long? = null,
    val colorArgb: Long
)

@Entity(tableName = "bills")
data class Bill(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Double,
    val dueDateMillis: Long,
    val recurrence: Recurrence = Recurrence.MONTHLY,
    val paid: Boolean = false
)
