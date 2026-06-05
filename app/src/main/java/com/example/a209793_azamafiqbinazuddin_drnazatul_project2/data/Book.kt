package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import com.squareup.moshi.Json

/**
 * These data classes mirror the JSON that the Open Library API returns.
 * No API key needed — completely free and open.
 *
 * Response structure:
 *   OpenLibraryResponse
 *     docs[]           → list of book results
 *
 * We only declare fields we need; Moshi ignores everything else.
 */

/** Top-level response — "docs" holds the list of results. */
data class OpenLibraryResponse(
    val docs: List<OpenLibraryBook>? = null
)

/**
 * One book result from Open Library.
 *
 * @Json(name = ...) maps JSON field names that use underscores
 * (e.g. "author_name") to clean Kotlin property names ("authorName").
 * cover_i is an integer ID used to build the cover image URL.
 */
data class OpenLibraryBook(
    val title: String = "",

    @param:Json(name = "author_name")
    val authorName: List<String>? = null,

    @param:Json(name = "cover_i")
    val coverId: Long? = null          // null means no cover available
)

/**
 * A clean, flat book object for the UI.
 *
 * The repository converts OpenLibraryBook → Book so screens never
 * deal with the raw nested API structure.
 */
data class Book(
    val title: String,
    val author: String,
    val thumbnailUrl: String?          // null if the book has no cover
)