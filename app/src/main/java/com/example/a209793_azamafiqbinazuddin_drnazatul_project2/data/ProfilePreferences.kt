package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * Tiny key-value store for the user profile.
 *
 * SharedPreferences is Android's built-in key-value persistence — perfect
 * for a small, flat structure like a user profile (one username, one bio).
 * No tables, no schema, no migrations. Survives app restarts and reboots.
 *
 * We hide it behind a class so the rest of the code never sees raw
 * preferences — they just call save() and load(), same shape as our
 * other repositories.
 */
class ProfilePreferences(context: Context) {

    // The actual SharedPreferences file. "grove_profile" is just a filename
    // Android uses internally; the user never sees it.
    private val prefs: SharedPreferences =
        context.getSharedPreferences("grove_profile", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USERNAME = "username"
        private const val KEY_BIO = "bio"
    }

    /**
     * Read the saved profile, or return defaults if nothing's been saved yet.
     */
    fun load(): UserProfile {
        val username = prefs.getString(KEY_USERNAME, null) ?: "Grove Explorer"
        val bio      = prefs.getString(KEY_BIO, null)      ?: "Planting new ideas."
        return UserProfile(username = username, bio = bio)
    }

    /**
     * Write the profile to disk. .apply() saves asynchronously off the
     * main thread — fast, no blocking.
     */
    fun save(profile: UserProfile) {
        prefs.edit {
            putString(KEY_USERNAME, profile.username)
                .putString(KEY_BIO, profile.bio)
        }
    }
}