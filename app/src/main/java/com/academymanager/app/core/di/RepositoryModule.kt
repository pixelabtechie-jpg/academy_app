package com.academymanager.app.core.di

import com.academymanager.app.data.repository.AttendanceRepositoryImpl
import com.academymanager.app.data.repository.AuthRepositoryImpl
import com.academymanager.app.data.repository.BatchRepositoryImpl
import com.academymanager.app.data.repository.CoachRepositoryImpl
import com.academymanager.app.data.repository.FeeRepositoryImpl
import com.academymanager.app.data.repository.NotificationRepositoryImpl
import com.academymanager.app.data.repository.StudentRepositoryImpl
import com.academymanager.app.domain.repository.AttendanceRepository
import com.academymanager.app.domain.repository.AuthRepository
import com.academymanager.app.domain.repository.BatchRepository
import com.academymanager.app.domain.repository.CoachRepository
import com.academymanager.app.domain.repository.FeeRepository
import com.academymanager.app.domain.repository.NotificationRepository
import com.academymanager.app.domain.repository.StudentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindStudentRepository(impl: StudentRepositoryImpl): StudentRepository

    @Binds
    @Singleton
    abstract fun bindBatchRepository(impl: BatchRepositoryImpl): BatchRepository

    @Binds
    @Singleton
    abstract fun bindAttendanceRepository(impl: AttendanceRepositoryImpl): AttendanceRepository

    @Binds
    @Singleton
    abstract fun bindFeeRepository(impl: FeeRepositoryImpl): FeeRepository

    @Binds
    @Singleton
    abstract fun bindCoachRepository(impl: CoachRepositoryImpl): CoachRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
}
