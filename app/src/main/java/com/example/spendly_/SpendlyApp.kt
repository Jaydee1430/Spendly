package com.example.spendly_

import android.app.Application
import android.util.Log
import com.example.spendly_.data.SpendlyDatabase
import com.example.spendly_.data.SpendlyRepository
import com.example.spendly_.data.UserPrefs
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class SpendlyApp : Application() {

    // A failure in a background coroutine must never crash the whole app.
    private val errorHandler = CoroutineExceptionHandler { _, e ->
        Log.e("SpendlyApp", "Uncaught coroutine error", e)
    }

    val applicationScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default + errorHandler)

    val database by lazy { SpendlyDatabase.get(this, applicationScope) }
    val repository by lazy { SpendlyRepository(database) }
    val userPrefs by lazy { UserPrefs(this) }
}
