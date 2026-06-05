package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * GroveDatabase is the main Room database for our app.
 *
 * @Database tells Room:
 *   - entities = which tables exist (we only have StudyBoard for now)
 *   - version  = the database schema version (start at 1, bump when schema changes)
 *   - exportSchema = false because we don't need to export schema files for this lab
 */
@Database(entities = [StudyBoard::class, FocusSession::class], version = 2, exportSchema = false) abstract class GroveDatabase : RoomDatabase() {

    // Room will provide the implementation of this DAO at runtime.
    abstract fun studyBoardDao(): StudyBoardDao
    abstract fun focusSessionDao(): FocusSessionDao

    /**
     * The companion object holds a SINGLETON instance of the database.
     *
     * Why singleton?
     *   - Creating a database is expensive.
     *   - We want only ONE database instance for the whole app,
     *     otherwise we'd waste memory and could get conflicting writes.
     */
    companion object {
        // @Volatile makes sure all threads see the latest value of Instance.
        @Volatile
        private var Instance: GroveDatabase? = null

        fun getDatabase(context: Context): GroveDatabase {
            // If Instance already exists, return it.
            // Otherwise build a new one inside a synchronized block
            // so two threads can't create two databases at the same time.
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    GroveDatabase::class.java,
                    "grove_database" // physical file name on the device
                )
                    // If we change the schema later without writing a migration,
                    // Room will just wipe the data and rebuild. Safe for a student lab.
                    .fallbackToDestructiveMigration(false)
                    .build()
                    .also { Instance = it } // save it for next time
            }
        }
    }
}