package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for focus sessions.
 *
 * Same pattern as StudyBoardRepository — it hides the DAO from the ViewModel,
 * so the ViewModel doesn't care whether sessions come from Room, the cloud,
 * or anywhere else.
 */
interface FocusSessionRepository {
    fun getAllSessionsStream(): Flow<List<FocusSession>>
    suspend fun insertSession(session: FocusSession)
}

/**
 * Offline implementation backed by Room (via FocusSessionDao).
 */
class OfflineFocusSessionRepository(
    private val dao: FocusSessionDao
) : FocusSessionRepository {

    override fun getAllSessionsStream(): Flow<List<FocusSession>> =
        dao.getAllSessions()

    override suspend fun insertSession(session: FocusSession) {
        dao.insert(session)
    }
}