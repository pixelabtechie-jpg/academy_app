package com.academymanager.domain.usecase

import com.academymanager.domain.model.AttendanceSession
import com.academymanager.domain.repository.AttendanceRepository

class MarkAttendanceUseCase(
    private val attendanceRepository: AttendanceRepository
) {
    suspend operator fun invoke(academyId: String, session: AttendanceSession): Result<String> {
        return if (session.id.isEmpty()) {
            attendanceRepository.saveSession(academyId, session)
        } else {
            attendanceRepository.updateSession(academyId, session).map { session.id }
        }
    }
}
