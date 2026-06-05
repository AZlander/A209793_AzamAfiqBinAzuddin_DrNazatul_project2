package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

// Room annotations for defining database operations
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
// Flow lets us observe database changes in real time —
// whenever the table updates, the UI automatically refreshes.
import kotlinx.coroutines.flow.Flow

/**
 * DAO = Data Access Object.
 *
 * This interface defines all the ways our app can talk to the
 * "study_boards" table in the Room database.
 *
 * Room will generate the actual SQL implementation for us at compile time.
 */
@Dao
interface StudyBoardDao {

    /**
     * INSERT a new board into the database.
     * suspend = must be called from a coroutine (because it's a long-running task).
     * OnConflictStrategy.IGNORE = if a board with the same id already exists, skip it.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(board: StudyBoard): Long

    /**
     * UPDATE an existing board (matched by primary key id).
     */
    @Update
    suspend fun update(board: StudyBoard): Int

    /**
     * DELETE a board from the database.
     */
    @Delete
    suspend fun delete(board: StudyBoard): Int

    /**
     * GET ONE board by its id.
     * Returns Flow so the UI auto-updates if the row changes.
     */
    @Query("SELECT * FROM study_boards WHERE id = :id")
    fun getBoard(id: Int): Flow<StudyBoard>

    /**
     * GET ALL boards, ordered by title alphabetically.
     * Returns Flow<List<StudyBoard>> — the UI will collect this Flow
     * and automatically redraw whenever the table changes.
     */
    @Query("SELECT * FROM study_boards ORDER BY title ASC")
    fun getAllBoards(): Flow<List<StudyBoard>>
}