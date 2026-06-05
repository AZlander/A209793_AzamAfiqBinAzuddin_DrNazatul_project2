package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

// Import Room annotations so we can mark StudyBoard as a database table
import androidx.room.Entity
import androidx.room.PrimaryKey

// UserProfile stays the same — it's only used in-memory by the ViewModel,
// not stored in Room. We only need Room for the study boards.
data class UserProfile(
    val username: String = "Grove Explorer",
    val bio: String = "Planting new ideas."
)

/**
 * StudyBoard is now a Room Entity.
 *
 * @Entity(tableName = "study_boards") tells Room:
 *   "Create a database table called 'study_boards' for this class."
 *
 * Each StudyBoard object = one row in that table.
 */
@Entity(tableName = "study_boards")
data class StudyBoard(
    // @PrimaryKey(autoGenerate = true) lets Room automatically assign
    // a unique id (1, 2, 3, ...) every time we insert a new board.
    // We no longer manually compute id in the ViewModel.
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,
    val subject: String,
    val goal: String
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Which board the session belonged to (optional — could be 0 if not tied).
    val boardId: Int = 0,

    // How many seconds the phone stayed face-down during this session.
    val durationSeconds: Int,

    // When the session ENDED, as Unix milliseconds. We derive the calendar day
    // from this for the streak calculation.
    val endedAt: Long
)