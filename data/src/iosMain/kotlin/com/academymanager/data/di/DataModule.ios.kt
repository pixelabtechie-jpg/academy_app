package com.academymanager.data.di

import com.academymanager.data.remote.TokenStore
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
    single { TokenStore() }
}
