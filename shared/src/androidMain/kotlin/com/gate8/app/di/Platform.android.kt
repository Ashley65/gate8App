package com.gate8.app.di

import com.gate8.app.database.DatabaseDriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    // Inject Android Context directly into our driver factory
    single { DatabaseDriverFactory(context = androidContext()) }
}