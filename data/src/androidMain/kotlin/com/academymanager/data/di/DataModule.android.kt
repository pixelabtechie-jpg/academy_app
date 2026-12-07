package com.academymanager.data.di

import androidx.room.Room
import com.academymanager.data.local.AcademyDatabase
import com.academymanager.data.remote.FirebaseDataSource
import com.academymanager.data.repository.AttendanceRepositoryImpl
import com.academymanager.data.repository.AuthRepositoryImpl
import com.academymanager.data.repository.BatchRepositoryImpl
import com.academymanager.data.repository.CoachRepositoryImpl
import com.academymanager.data.repository.FeeRepositoryImpl
import com.academymanager.data.repository.NotificationRepositoryImpl
import com.academymanager.data.repository.OperationsRepositoryImpl
import com.academymanager.data.repository.StudentRepositoryImpl
import com.academymanager.domain.repository.AttendanceRepository
import com.academymanager.domain.repository.AuthRepository
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.CoachRepository
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.NotificationRepository
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.repository.StudentRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

actual fun platformDataModule(): Module = module {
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

    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseStorage.getInstance() }
    single { FirebaseMessaging.getInstance() }

    singleOf(::FirebaseDataSource)

    singleOf(::AuthRepositoryImpl) { bind<AuthRepository>() }
    singleOf(::StudentRepositoryImpl) { bind<StudentRepository>() }
    singleOf(::BatchRepositoryImpl) { bind<BatchRepository>() }
    singleOf(::AttendanceRepositoryImpl) { bind<AttendanceRepository>() }
    singleOf(::FeeRepositoryImpl) { bind<FeeRepository>() }
    singleOf(::CoachRepositoryImpl) { bind<CoachRepository>() }
    singleOf(::NotificationRepositoryImpl) { bind<NotificationRepository>() }
    singleOf(::OperationsRepositoryImpl) { bind<OperationsRepository>() }
}
