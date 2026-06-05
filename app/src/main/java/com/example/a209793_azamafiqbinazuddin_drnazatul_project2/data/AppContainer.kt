package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import android.content.Context

/**
 * AppContainer is a simple Dependency Injection (DI) container.
 *
 * Think of it as a BOX that holds shared objects (like the repository)
 * that the rest of the app needs to use.
 *
 * Why?
 *   - We only want ONE repository instance for the whole app.
 *   - The ViewModel can ask the container for its repository
 *     instead of building one itself.
 */
interface AppContainer {
    val studyBoardRepository: StudyBoardRepository
    val focusSessionRepository: FocusSessionRepository
    val profilePreferences: ProfilePreferences
}
/**
 * AppDataContainer is the actual implementation of AppContainer.
 *
 * It is created once in GroveApplication.onCreate() and lives for the whole app session.
 */
class AppDataContainer(private val context: Context) : AppContainer {

    /**
     * 'by lazy' = only build the repository the first time someone asks for it,
     * then cache it. Saves memory and startup time.
     *
     * Build chain:
     *   GroveDatabase  →  StudyBoardDao  →  OfflineStudyBoardRepository
     */
    override val studyBoardRepository: StudyBoardRepository by lazy {
        OfflineStudyBoardRepository(
            GroveDatabase.getDatabase(context).studyBoardDao()
        )
    }

    override val focusSessionRepository: FocusSessionRepository by lazy {
        OfflineFocusSessionRepository(
            GroveDatabase.getDatabase(context).focusSessionDao()
        )
    }

    override val profilePreferences: ProfilePreferences by lazy {
        ProfilePreferences(context)
    }
}