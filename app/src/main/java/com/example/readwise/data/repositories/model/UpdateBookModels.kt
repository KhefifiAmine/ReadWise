package com.example.readwise.data.repositories.model

data class UpdateBookRequest(
    val status: String? = null,
    val rating: Float? = null,
    val current_page: Int? = null,
    val review: String? = null,
    val title: String? = null,
    val author: String? = null,
    val genre: String? = null,
    val page_count: Int? = null
)

data class UpdateBookResponse(
    val success: Boolean,
    val message: String
)
