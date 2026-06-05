package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository INTERFACE.
 *
 * Why have a repository at all?
 *   - It hides the data source from the ViewModel.
 *   - The ViewModel doesn't care if data comes from Room, a server, or a file —
 *     it just calls these methods.
 *   - This makes testing and swapping data sources much easier.
 */
interface StudyBoardRepository {
    fun getAllBoardsStream(): Flow<List<StudyBoard>>
    fun getBoardStream(id: Int): Flow<StudyBoard?>
    suspend fun insertBoard(board: StudyBoard)
    suspend fun updateBoard(board: StudyBoard)
    suspend fun deleteBoard(board: StudyBoard)
}

/**
 * OfflineStudyBoardRepository = the actual implementation that uses Room (offline / on-device).
 *
 * It takes a StudyBoardDao in its constructor and just forwards every call to the DAO.
 * Later you could add an OnlineRepository (e.g. Firebase) without changing the ViewModel.
 */
class OfflineStudyBoardRepository(
    private val studyBoardDao: StudyBoardDao
) : StudyBoardRepository {

    // Read all boards as a Flow stream — auto-updates UI on any change.
    override fun getAllBoardsStream(): Flow<List<StudyBoard>> =
        studyBoardDao.getAllBoards()

    // Read a single board by id.
    override fun getBoardStream(id: Int): Flow<StudyBoard?> =
        studyBoardDao.getBoard(id)

    // Write operations are suspend functions because they touch the database.
    override suspend fun insertBoard(board: StudyBoard) { studyBoardDao.insert(board) }
    override suspend fun updateBoard(board: StudyBoard) { studyBoardDao.update(board) }
    override suspend fun deleteBoard(board: StudyBoard) { studyBoardDao.delete(board) }
}