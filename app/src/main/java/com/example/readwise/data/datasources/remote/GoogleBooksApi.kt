package com.example.readwise.data.datasources.remote

import com.example.readwise.data.repositories.model.GoogleBooksResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface GoogleBooksApi {
    
    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 20,
        @Query("langRestrict") language: String = "fr"
    ): GoogleBooksResponse
    
    @GET("volumes")
    suspend fun searchByISBN(
        @Query("q") isbn: String
    ): GoogleBooksResponse
}
