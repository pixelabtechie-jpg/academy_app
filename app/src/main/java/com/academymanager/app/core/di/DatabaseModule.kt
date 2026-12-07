package com.academymanager.app.core.di

import android.content.Context
import androidx.room.Room
import com.academymanager.app.data.local.AcademyDatabase
import com.academymanager.app.data.local.dao.BatchDao
import com.academymanager.app.data.local.dao.FeeInvoiceDao
import com.academymanager.app.data.local.dao.StudentDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAcademyDatabase(@ApplicationContext context: Context): AcademyDatabase {
        return Room.databaseBuilder(
            context,
            AcademyDatabase::class.java,
            AcademyDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideStudentDao(database: AcademyDatabase): StudentDao = database.studentDao()

    @Provides
    fun provideBatchDao(database: AcademyDatabase): BatchDao = database.batchDao()

    @Provides
    fun provideFeeInvoiceDao(database: AcademyDatabase): FeeInvoiceDao = database.feeInvoiceDao()
}
