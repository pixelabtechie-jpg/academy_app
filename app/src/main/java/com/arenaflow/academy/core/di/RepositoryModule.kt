package com.arenaflow.academy.core.di

import com.arenaflow.academy.data.repository.AttendanceRepositoryImpl
import com.arenaflow.academy.data.repository.AuthRepositoryImpl
import com.arenaflow.academy.data.repository.BatchRepositoryImpl
import com.arenaflow.academy.data.repository.CoachRepositoryImpl
import com.arenaflow.academy.data.repository.FeeRepositoryImpl
import com.arenaflow.academy.data.repository.NotificationRepositoryImpl
import com.arenaflow.academy.data.repository.StudentRepositoryImpl
import com.arenaflow.academy.domain.repository.AttendanceRepository
import com.arenaflow.academy.domain.repository.AuthRepository
import com.arenaflow.academy.domain.repository.BatchRepository
import com.arenaflow.academy.domain.repository.CoachRepository
import com.arenaflow.academy.domain.repository.FeeRepository
import com.arenaflow.academy.domain.repository.NotificationRepository
import com.arenaflow.academy.domain.repository.StudentRepository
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
