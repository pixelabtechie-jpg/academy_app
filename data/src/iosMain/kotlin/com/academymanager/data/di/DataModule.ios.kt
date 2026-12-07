package com.academymanager.data.di

import com.academymanager.data.repository.IosAttendanceRepository
import com.academymanager.data.repository.IosAuthRepository
import com.academymanager.data.repository.IosBatchRepository
import com.academymanager.data.repository.IosCoachRepository
import com.academymanager.data.repository.IosFeeRepository
import com.academymanager.data.repository.IosNotificationRepository
import com.academymanager.data.repository.IosOperationsRepository
import com.academymanager.data.repository.IosStudentRepository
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

actual fun platformDataModule(): Module = module {
    singleOf(::IosAuthRepository) { bind<AuthRepository>() }
    singleOf(::IosStudentRepository) { bind<StudentRepository>() }
    singleOf(::IosBatchRepository) { bind<BatchRepository>() }
    singleOf(::IosAttendanceRepository) { bind<AttendanceRepository>() }
    singleOf(::IosFeeRepository) { bind<FeeRepository>() }
    singleOf(::IosCoachRepository) { bind<CoachRepository>() }
    singleOf(::IosNotificationRepository) { bind<NotificationRepository>() }
    singleOf(::IosOperationsRepository) { bind<OperationsRepository>() }
}
