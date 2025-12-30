package com.example.readwise.data.repositories.model

data class DiscoveryResponse(
    val success: Boolean,
    val books: List<Book>? = null,
    val message: String? = null
)
