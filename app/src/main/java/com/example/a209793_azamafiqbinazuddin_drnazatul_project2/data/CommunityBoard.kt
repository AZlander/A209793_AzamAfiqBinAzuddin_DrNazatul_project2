package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

/**
 * Q: Why need a separate class?
 * A: Firestone need a plain data class with empty constructor as StudyBoard is a Room entity with @PrimaryKey
 *    means nothing to Firebase. Keeping both Room and Firebase separate means letting both database
 *    evolve independently.
 */
data class CommunityBoard(
    val title: String = "",
    val subject: String = "",
    val goal: String = "",
    val publishedBy: String = "", //username of the profile
    val timestamp: Long = 0L //when it was published
)