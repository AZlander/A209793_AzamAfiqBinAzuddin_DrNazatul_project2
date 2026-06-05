package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

/**
 * BookRepository hides the Open Library API from the ViewModel.
 *
 * The ViewModel calls searchBooks("...") and gets back a clean List<Book>.
 * It never deals with the raw nested JSON structure (OpenLibraryResponse/OpenLibraryBook).
 */
class BookRepository {

    /**
     * SEARCH — fetch books from Open Library matching the query,
     * then flatten each result into a simple Book for the UI.
     *
     * suspend = network call, must run inside a coroutine.
     */
    suspend fun searchBooks(query: String): List<Book> {
        val response = BookApi.service.searchBooks(query)

        // response.docs can be null (no results) — default to empty list.
        return response.docs.orEmpty().map { item ->
            Book(
                title = item.title,
                // authorName is a list; join into one string, or show a fallback.
                author = item.authorName?.joinToString(", ") ?: "Unknown author",
                // Build the cover image URL from the cover ID integer.
                // If coverId is null, thumbnailUrl is null (no cover available).
                thumbnailUrl = item.coverId?.let {
                    "https://covers.openlibrary.org/b/id/$it-M.jpg"
                }
            )
        }
    }
}