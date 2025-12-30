package com.example.readwise.data.repositories.model

data class Book(
    val id: Int = 0,
    val firestore_id: String? = null, // ID réel du document Firestore
    val google_id: String? = null,
    val title: String = "",
    val author: String = "",
    val cover_url: String? = null,
    val page_count: Int? = null,
    val genre: String? = null,
    val description: String? = null,
    val isbn: String? = null,
    val user_book_id: Int? = null,
    val status: String? = null,
    val current_page: Int? = null,
    val progress_percentage: Int? = null,
    val rating: Double? = null,
    val review: String? = null,
    val started_at: String? = null,
    val completed_at: String? = null
)

data class BooksResponse(
    val success: Boolean,
    val books: List<Book>? = null,
    val message: String? = null
)
