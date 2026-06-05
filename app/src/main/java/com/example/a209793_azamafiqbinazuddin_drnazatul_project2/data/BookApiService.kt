package com.example.a209793_azamafiqbinazuddin_drnazatul_project2.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * BookApiService defines the Open Library search endpoint.
 *
 * No API key required — Open Library is completely free and open.
 * Full docs: https://openlibrary.org/dev/docs/api
 */
interface BookApiService {

    /**
     * SEARCH BOOKS.
     *
     * @GET("search.json") = HTTP GET to .../search.json
     * Full URL example: https://openlibrary.org/search.json?q=android&limit=10
     *
     * @Query("q")     = the search text (?q=android)
     * @Query("limit") = max results to return (keeps the response small)
     *
     * suspend = network call, must run inside a coroutine.
     */
    @GET("search.json")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("limit") limit: Int = 10     // default to 10 results per search
    ): OpenLibraryResponse
}

object BookApi {

    // Base URL for every Open Library request. Trailing slash is required by Retrofit.
    private const val BASE_URL = "https://openlibrary.org/"

    // Moshi converts JSON into our Kotlin data classes.
    // KotlinJsonAdapterFactory handles Kotlin-specific features (nullables, defaults).
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: BookApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(BookApiService::class.java)
    }
}