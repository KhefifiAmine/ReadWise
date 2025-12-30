package com.example.readwise.data.datasources.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object GoogleBooksClient {
    
    private const val BASE_URL = "https://www.googleapis.com/books/v1/"
    
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    val api: GoogleBooksApi by lazy {
        retrofit.create(GoogleBooksApi::class.java)
    }
}
