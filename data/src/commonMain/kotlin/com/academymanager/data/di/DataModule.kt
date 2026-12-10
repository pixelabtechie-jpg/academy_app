package com.academymanager.data.di

import com.academymanager.data.remote.AcademyApiClient
import com.academymanager.data.remote.defaultApiBaseUrl
import com.academymanager.data.repository.ApiAttendanceRepository
import com.academymanager.data.repository.ApiAuthRepository
import com.academymanager.data.repository.ApiBatchRepository
import com.academymanager.data.repository.ApiCoachRepository
import com.academymanager.data.repository.ApiFeeRepository
import com.academymanager.data.repository.ApiNotificationRepository
import com.academymanager.data.repository.ApiOperationsRepository
import com.academymanager.data.repository.ApiStudentRepository
import com.academymanager.domain.repository.AttendanceRepository
import com.academymanager.domain.repository.AuthRepository
import com.academymanager.domain.repository.BatchRepository
import com.academymanager.domain.repository.CoachRepository
import com.academymanager.domain.repository.FeeRepository
import com.academymanager.domain.repository.NotificationRepository
import com.academymanager.domain.repository.OperationsRepository
import com.academymanager.domain.repository.StudentRepository
import org.koin.core.module.Module
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

expect fun platformDataModule(): Module

val commonDataModule: Module = module {
    single { AcademyApiClient(tokenStore = get(), baseUrl = defaultApiBaseUrl()) }

    singleOf(::ApiAuthRepository) { bind<AuthRepository>() }
    singleOf(::ApiStudentRepository) { bind<StudentRepository>() }
    singleOf(::ApiBatchRepository) { bind<BatchRepository>() }
    singleOf(::ApiAttendanceRepository) { bind<AttendanceRepository>() }
    singleOf(::ApiFeeRepository) { bind<FeeRepository>() }
    singleOf(::ApiCoachRepository) { bind<CoachRepository>() }
    singleOf(::ApiNotificationRepository) { bind<NotificationRepository>() }
    singleOf(::ApiOperationsRepository) { bind<OperationsRepository>() }
}
