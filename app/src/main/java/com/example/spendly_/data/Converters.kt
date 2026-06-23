package com.example.spendly_.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter fun accountType(v: AccountType): String = v.name
    @TypeConverter fun toAccountType(v: String): AccountType = AccountType.valueOf(v)

    @TypeConverter fun categoryType(v: CategoryType): String = v.name
    @TypeConverter fun toCategoryType(v: String): CategoryType = CategoryType.valueOf(v)

    @TypeConverter fun txnType(v: TxnType): String = v.name
    @TypeConverter fun toTxnType(v: String): TxnType = TxnType.valueOf(v)

    @TypeConverter fun budgetPeriod(v: BudgetPeriod): String = v.name
    @TypeConverter fun toBudgetPeriod(v: String): BudgetPeriod = BudgetPeriod.valueOf(v)

    @TypeConverter fun recurrence(v: Recurrence): String = v.name
    @TypeConverter fun toRecurrence(v: String): Recurrence = Recurrence.valueOf(v)
}
