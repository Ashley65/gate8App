package com.gate8.app.di

import com.gate8.app.database.AppDatabase
import com.gate8.app.database.DatabaseDriverFactory
import com.gate8.app.network.Gate8ApiClient
import com.gate8.app.repository.BatchRepository
import org.koin.dsl.module

val commonModule = module {
    // Single instance of your Ktor API Client
    single { Gate8ApiClient() }

    // Instantiate AppDatabase using the injected platform-specific DriverFactory
    single {
        val driverFactory: DatabaseDriverFactory = get()
        AppDatabase(driverFactory.createDriver())
    }

    // Inject AppDatabase into the Repository
    single { BatchRepository(database = get()) }
}