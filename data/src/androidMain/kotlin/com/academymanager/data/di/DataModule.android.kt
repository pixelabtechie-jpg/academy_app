package com.academymanager.data.di

import androidx.room.Room
import com.academymanager.data.local.AcademyDatabase
import com.academymanager.data.remote.TokenStore
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
    single { TokenStore(androidContext()) }

    single {
        Room.databaseBuilder(
            androidContext(),
            AcademyDatabase::class.java,
            AcademyDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }
    single { get<AcademyDatabase>().studentDao() }
    single { get<AcademyDatabase>().batchDao() }
    single { get<AcademyDatabase>().feeInvoiceDao() }
}
