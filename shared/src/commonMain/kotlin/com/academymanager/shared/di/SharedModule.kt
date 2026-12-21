package com.academymanager.shared.di

import com.academymanager.data.di.commonDataModule
import com.academymanager.data.di.platformDataModule
import com.academymanager.domain.usecase.GetCurrentUserProfileUseCase
import com.academymanager.domain.usecase.GetDashboardStatsUseCase
import com.academymanager.domain.usecase.MarkAttendanceUseCase
import com.academymanager.domain.usecase.RecordFeePaymentUseCase
import com.academymanager.shared.presentation.attendance.AttendanceViewModel
import com.academymanager.shared.presentation.attendance.StaffAttendanceViewModel
import com.academymanager.shared.presentation.auth.AuthViewModel
import com.academymanager.shared.presentation.batches.BatchViewModel
import com.academymanager.shared.presentation.coaches.CoachManagementViewModel
import com.academymanager.shared.presentation.dashboard.DashboardViewModel
import com.academymanager.shared.presentation.enquiries.EnquiryViewModel
import com.academymanager.shared.presentation.enquiries.EnquiriesListViewModel
import com.academymanager.shared.presentation.fees.FeeViewModel
import com.academymanager.shared.presentation.locations.LocationViewModel
import com.academymanager.shared.presentation.managers.OperationsManagersViewModel
import com.academymanager.shared.presentation.notifications.NotificationViewModel
import com.academymanager.shared.presentation.settings.AcademySettingsViewModel
import com.academymanager.shared.presentation.students.StudentViewModel
import com.academymanager.shared.presentation.uniforms.UniformsViewModel
import com.academymanager.shared.presentation.updates.AcademyUpdatesViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

val sharedModule = module {
    factoryOf(::GetCurrentUserProfileUseCase)
    factoryOf(::GetDashboardStatsUseCase)
    factoryOf(::MarkAttendanceUseCase)
    factoryOf(::RecordFeePaymentUseCase)

    viewModelOf(::AuthViewModel)
    viewModelOf(::DashboardViewModel)
    viewModelOf(::StudentViewModel)
    viewModelOf(::BatchViewModel)
    viewModelOf(::AttendanceViewModel)
    viewModelOf(::StaffAttendanceViewModel)
    viewModelOf(::CoachManagementViewModel)
    viewModelOf(::FeeViewModel)
    viewModelOf(::NotificationViewModel)
    viewModelOf(::EnquiryViewModel)
    viewModelOf(::EnquiriesListViewModel)
    viewModelOf(::LocationViewModel)
    viewModelOf(::OperationsManagersViewModel)
    viewModelOf(::AcademySettingsViewModel)
    viewModelOf(::AcademyUpdatesViewModel)
    viewModelOf(::UniformsViewModel)
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(commonDataModule, platformDataModule(), sharedModule)
}
