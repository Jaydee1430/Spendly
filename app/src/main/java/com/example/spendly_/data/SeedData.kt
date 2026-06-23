package com.example.spendly_.data

object SeedData {
    // Default categories: name, type, colorArgb, iconKey
    private val defaultCategories = listOf(
        Triple("Food & Drink", CategoryType.EXPENSE, 0xFFE5484D),
        Triple("Groceries", CategoryType.EXPENSE, 0xFF2BA84A),
        Triple("Transport", CategoryType.EXPENSE, 0xFF2A6FDB),
        Triple("Shopping", CategoryType.EXPENSE, 0xFF9B5DE5),
        Triple("Bills & Utilities", CategoryType.EXPENSE, 0xFFF5A524),
        Triple("Entertainment", CategoryType.EXPENSE, 0xFFEC4899),
        Triple("Health", CategoryType.EXPENSE, 0xFF06B6D4),
        Triple("Education", CategoryType.EXPENSE, 0xFF6366F1),
        Triple("Salary", CategoryType.INCOME, 0xFF2BA84A),
        Triple("Business", CategoryType.INCOME, 0xFF2A6FDB),
        Triple("Gifts", CategoryType.INCOME, 0xFFEC4899),
        Triple("Other Income", CategoryType.INCOME, 0xFF64748B)
    )

    private val categoryIcons = mapOf(
        "Food & Drink" to "restaurant",
        "Groceries" to "cart",
        "Transport" to "car",
        "Shopping" to "bag",
        "Bills & Utilities" to "receipt",
        "Entertainment" to "movie",
        "Health" to "health",
        "Education" to "school",
        "Salary" to "wallet",
        "Business" to "work",
        "Gifts" to "gift",
        "Other Income" to "money"
    )

    suspend fun seed(db: SpendlyDatabase) {
        try {
            val catDao = db.categoryDao()
            defaultCategories.forEach { (name, type, color) ->
                catDao.upsert(
                    Category(
                        name = name,
                        type = type,
                        colorArgb = color,
                        iconKey = categoryIcons[name] ?: "money",
                        isCustom = false
                    )
                )
            }

            val accDao = db.accountDao()
            accDao.upsert(Account(name = "Cash", type = AccountType.CASH, balance = 2500.0, colorArgb = 0xFF2BA84A, iconKey = "cash"))
            accDao.upsert(Account(name = "Bank Account", type = AccountType.BANK, balance = 18250.0, colorArgb = 0xFF2A6FDB, iconKey = "bank"))
            accDao.upsert(Account(name = "GCash", type = AccountType.EWALLET, balance = 1340.0, colorArgb = 0xFF06B6D4, iconKey = "wallet"))
        } catch (e: Exception) {
            android.util.Log.e("SeedData", "Failed to seed database", e)
        }
    }
}
