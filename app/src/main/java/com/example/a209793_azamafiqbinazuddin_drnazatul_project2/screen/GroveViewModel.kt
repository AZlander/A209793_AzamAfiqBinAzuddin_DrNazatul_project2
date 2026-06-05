package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.GroveApplication
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.Book
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.BookRepository
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.CommunityBoard
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.FirebaseRepository
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.FocusSession
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.FocusSessionRepository
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.ProfilePreferences
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.StudyBoard
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.StudyBoardRepository
import com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data.UserProfile
import retrofit2.HttpException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import java.util.Calendar

/**
 * GroveViewModel is the single source of truth for the UI.
 *
 * It talks to TWO data sources:
 *   - StudyBoardRepository  → Room (local, on-device) for personal study boards
 *   - FirebaseRepository    → Firestore (cloud) for shared Community Boards
 *
 * Local study boards support FULL CRUD:
 *   C - Create  (addBoard)
 *   R - Read    (boards list + getBoardStream for one board)
 *   U - Update  (updateBoard)
 *   D - Delete  (deleteBoard)
 */
class GroveViewModel(
    private val repository: StudyBoardRepository,
    private val firebaseRepository: FirebaseRepository,
    private val bookRepository: BookRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val profilePreferences: ProfilePreferences
) : ViewModel() {

    // ---------- USER PROFILE (still in-memory only) ----------
    private val _userProfile = MutableStateFlow(profilePreferences.load())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    fun updateProfile(newName: String, newBio: String) {
        val updated = UserProfile(username = newName, bio = newBio)
        _userProfile.value = updated
        profilePreferences.save(updated)    // persist immediately
    }

    // ---------- STUDY BOARDS - FULL CRUD via Room ----------

    /**
     * READ ALL — exposes every board as a StateFlow so the UI can observe it.
     * Anytime the database changes, this list updates automatically.
     */
    val boards: StateFlow<List<StudyBoard>> =
        repository.getAllBoardsStream()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    /**
     * CREATE — insert a new board.
     * id = 0 tells Room to auto-generate the real id.
     */
    fun addBoard(title: String, subject: String, goal: String) {
        viewModelScope.launch {
            val newBoard = StudyBoard(
                id = 0,
                title = title,
                subject = subject,
                goal = goal
            )
            repository.insertBoard(newBoard)
        }
    }

    /**
     * UPDATE — modify an existing board.
     * Room matches the row by the board's primary key (id).
     * Use board.copy(title = "...") in the screen to make the edited version.
     */
    fun updateBoard(board: StudyBoard) {
        viewModelScope.launch {
            repository.updateBoard(board)
        }
    }

    /**
     * DELETE — remove a board from the database permanently.
     */
    fun deleteBoard(board: StudyBoard) {
        viewModelScope.launch {
            repository.deleteBoard(board)
        }
    }

    // ---------- COMMUNITY BOARDS (Cloud / Firebase Firestore) ----------

    /**
     * Holds the list of community boards downloaded from Firestore.
     * The UI observes this; we refresh it by calling loadCommunityBoards().
     *
     * Unlike Room (which auto-streams changes), a simple Firestore .get() is a
     * one-time fetch — so we store the result here and reload when needed.
     */
    private val _communityBoards = MutableStateFlow<List<CommunityBoard>>(emptyList())
    val communityBoards: StateFlow<List<CommunityBoard>> = _communityBoards.asStateFlow()

    /**
     * FETCH — download all published boards from the cloud into _communityBoards.
     * Call this when the Community screen opens (or on pull-to-refresh).
     */
    fun loadCommunityBoards() {
        viewModelScope.launch {
            _communityBoards.value = firebaseRepository.getCommunityBoards()
        }
    }

    /**
     * PUBLISH — pushes a local board up to the cloud so everyone can see it.
     * We tag it with the current username and the current time, then reload
     * the list so the newly shared board appears immediately.
     */
    fun publishBoard(board: StudyBoard) {
        viewModelScope.launch {
            val communityBoard = CommunityBoard(
                title = board.title,
                subject = board.subject,
                goal = board.goal,
                publishedBy = _userProfile.value.username,
                timestamp = System.currentTimeMillis()
            )
            firebaseRepository.publishBoard(communityBoard)
            loadCommunityBoards()   // refresh list so the new board shows up
        }
    }

    // ---------- BOOK SEARCH (Google Books REST API) ----------

    /**
     * Holds the latest book search results from Google Books API
     */
    private val _bookResults = MutableStateFlow<List<Book>>(emptyList())
    val bookResults: StateFlow<List<Book>> = _bookResults.asStateFlow()

    /**
     * Tracks whether a search is currently in progress, so UI can show
     * a loading spinner instead of an empty list
     */
    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    /**
     * Holds any error message from the book search.
     */
    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private var searchJob: Job? = null

    /**
     * SEARCH BOOKS ー query the Google Books API and store the results.
     * 
     */
    fun searchBooks(query: String){
        if (query.isBlank()) return
        
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            _searchError.value = null
            
            // Small debounce to avoid spamming if called in rapid succession
            delay(300) 

            try {
                val results = bookRepository.searchBooks(query)
                android.util.Log.d("GROVE_BOOK_SEARCH", "Got ${results.size} books for query: '$query'")
                _bookResults.value = results
            } catch (e: HttpException) {
                val message = if (e.code() == 429) {
                    "Too many requests. Google Books API is rate-limiting you. Please wait a minute and try again."
                } else {
                    "Network error: ${e.code()}"
                }
                _searchError.value = message
                android.util.Log.e("GROVE_BOOK_SEARCH", "Search failed: $message", e)
                _bookResults.value = emptyList()
            } catch (e: Exception) {
                val errorMessage = e.localizedMessage ?: "Unknown error"
                _searchError.value = "Search failed: $errorMessage"
                android.util.Log.e("GROVE_BOOK_SEARCH", "Search failed: $errorMessage", e)
                _bookResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }
    
    fun clearBookResults(){
        _bookResults.value = emptyList()
        _searchError.value = null
    }

    // ---------- FOCUS SESSIONS + STREAK (Room) ----------

    /**
     * Live stream of completed focus sessions from Room. The UI doesn't
     * read this directly — we transform it into 'currentStreak' below.
     */
    private val sessionsFlow: StateFlow<List<FocusSession>> =
        focusSessionRepository.getAllSessionsStream()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    /**
     * The current STREAK: how many consecutive calendar days ending TODAY
     * the user has at least one focus session for.
     *
     * Algorithm:
     *   1. Reduce session timestamps → the set of distinct calendar days.
     *   2. If TODAY has no session, the streak is 0.
     *   3. Walk backwards day-by-day; count while each day is present.
     *   4. Stop on the first missing day.
     */
    val currentStreak: StateFlow<Int> =
        sessionsFlow
            .map { sessions -> calculateStreak(sessions) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = 0
            )

    /**
     * Total number of focus sessions ever completed.
     * Used by ProfileScreen's stats row.
     */
    val totalSessionsCount: StateFlow<Int> =
        sessionsFlow
            .map { it.size }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = 0
            )

    /**
     * Save a completed focus session. Called from FocusModeScreen when the
     * user taps Stop. We ignore very short sessions (< 30 seconds) so the
     * streak only reflects real study, not accidental phone-downs.
     */
    fun saveFocusSession(boardId: Int, durationSeconds: Int) {
        if (durationSeconds < 30) return   // ignore trivial sessions
        viewModelScope.launch {
            focusSessionRepository.insertSession(
                FocusSession(
                    boardId = boardId,
                    durationSeconds = durationSeconds,
                    endedAt = System.currentTimeMillis()
                )
            )
        }
    }

    /**
     * Streak helper — pure function, easy to reason about and test.
     *
     * Returns the number of consecutive past days (including today) for
     * which there is at least one session in [sessions]. Returns 0 if
     * today has no session.
     */
    private fun calculateStreak(sessions: List<FocusSession>): Int {
        if (sessions.isEmpty()) return 0

        // Turn every session's endedAt into a "day key" (yyyy-MM-dd as an Int).
        // Using a Set means duplicates (multiple sessions same day) collapse.
        val daysWithSessions = sessions
            .map { dayKey(it.endedAt) }
            .toSet()

        var streak = 0
        val cal = Calendar.getInstance()   // starts at "now" = today

        // Walk backwards: today, yesterday, day before, ...
        while (dayKey(cal.timeInMillis) in daysWithSessions) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }

        return streak
    }

    /**
     * Converts a timestamp into a comparable "day" integer: yyyymmdd
     * (e.g. 20260530 for May 30, 2026). Same day → same key, regardless
     * of the hour.
     */
    private fun dayKey(timestamp: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = timestamp }
        val y = c.get(Calendar.YEAR)
        val m = c.get(Calendar.MONTH) + 1     // months are 0-indexed in Calendar
        val d = c.get(Calendar.DAY_OF_MONTH)
        return y * 10000 + m * 100 + d
    }
    companion object {
        private const val TIMEOUT_MILLIS = 5_000L

        /**
         * Factory tells the ViewModel system how to construct a GroveViewModel
         * (because the constructor needs a repository).
         *
         * In screens, use:
         *     groveViewModel: GroveViewModel = viewModel(factory = GroveViewModel.Factory)
         */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                val repository = if (application is GroveApplication) {
                    application.container.studyBoardRepository
                } else {
                    // Fallback for Previews: provide a dummy repository to avoid crashes
                    object : StudyBoardRepository {
                        override fun getAllBoardsStream(): Flow<List<StudyBoard>> = flowOf(emptyList())
                        override fun getBoardStream(id: Int): Flow<StudyBoard?> = flowOf(null)
                        override suspend fun insertBoard(board: StudyBoard) {}
                        override suspend fun updateBoard(board: StudyBoard) {}
                        override suspend fun deleteBoard(board: StudyBoard) {}
                    }
                }
                val sessionRepo = if (application is GroveApplication) {
                    application.container.focusSessionRepository
                } else {
                    // Preview fallback: empty in-memory stub
                    object : FocusSessionRepository {
                        override fun getAllSessionsStream(): Flow<List<FocusSession>> = flowOf(emptyList())
                        override suspend fun insertSession(session: FocusSession) {}
                    }
                }
                val profilePrefs = (application as? GroveApplication)?.container?.profilePreferences
                    ?: ProfilePreferences(application as android.content.Context)
                GroveViewModel(repository, FirebaseRepository(), BookRepository(), sessionRepo, profilePrefs)            }
        }
    }
}