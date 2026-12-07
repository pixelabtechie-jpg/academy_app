package com.academymanager.app.domain.usecase

import com.academymanager.app.domain.model.AttendanceSession
import com.academymanager.app.domain.repository.AttendanceRepository
import javax.inject.Inject

class MarkAttendanceUseCase @Inject constructor(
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
