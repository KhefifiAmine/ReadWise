package com.example.readwise.domain.model

import java.time.LocalDate

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val isbn: String? = null,
    val description: String? = null,
    val coverUrl: String? = null,
    val pages: Int = 0,
    val publishedDate: LocalDate? = null,
    val publisher: String? = null,
    val genres: List<String> = emptyList(),
    val rating: Float? = null,
    val currentPage: Int = 0,
    val totalReadingTime: Long = 0,
    val isFinished: Boolean = false,
    val addedDate: LocalDate = LocalDate.now(),
    val collections: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val filePath: String? = null,
    val fileType: FileType? = null
) {
    val progress: Float
        get() = if (pages > 0) currentPage.toFloat() / pages else 0f
}

enum class FileType {
    EPUB, PDF, NONE
}