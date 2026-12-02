package com.arenaflow.academy.domain.usecase

import com.arenaflow.academy.domain.model.AttendanceSession
import com.arenaflow.academy.domain.repository.AttendanceRepository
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
