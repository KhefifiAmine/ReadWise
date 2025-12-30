package com.example.readwise.data.repositories.model

data class AddBookRequest(
    val title: String,
    val author: String,
    val isbn: String? = null,
    val cover_url: String? = null,
    val page_count: Int? = null,
    val genre: String? = null,
    val status: String = "to_read" // 'to_read', 'reading', 'completed'
)

data class AddBookResponse(
    val success: Boolean,
    val message: String,
    val book_id: Int? = null
)
