package com.example.readwise.data.repositories.model

import com.google.firebase.firestore.Exclude

data class BookDetailResponse(
    val success: Boolean,
    val book: BookDetail? = null,
    val message: String? = null
)

data class BookDetail(
    val id: Int = 0,
    val title: String = "",
    val author: String = "",
    val isbn: String? = null,
    val cover_url: String? = null,
    val page_count: Int = 0,
    val genre: String? = null,
    val description: String? = null,
    val publisher: String? = null,
    val published_date: String? = null,
    val status: String = "to_read",
    val current_page: Int = 0,
    val rating: Float? = null,
    val review: String? = null,
    @get:Exclude val started_at: String? = null,
    @get:Exclude val completed_at: String? = null,
    @get:Exclude val added_at: String? = null
) {
    val progress: Float
        get() = if (page_count > 0) current_page.toFloat() / page_count.toFloat() else 0f
}
