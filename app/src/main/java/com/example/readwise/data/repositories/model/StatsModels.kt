package com.example.readwise.data.repositories.model

data class UserStats(
    val user_id: Int,
    val total_books: Int,
    val books_reading: Int,
    val books_completed: Int,
    val books_to_read: Int,
    val total_pages_read: Int,
    val total_reading_time_hours: Double,
    val avg_rating: Double?
)

data class ReadingActivity(
    val month: String,
    val books_read: Int,
    val total_pages: Int,
    val total_minutes: Int
)

data class GenreDistribution(
    val genre: String,
    val count: Int,
    val percentage: Double
)

data class ReadingStreak(
    val current_streak: Int,
    val last_reading_date: String?
)

data class StatsResponse(
    val success: Boolean,
    val stats: UserStats? = null,
    val activity: List<ReadingActivity>? = null,
    val genres: List<GenreDistribution>? = null,
    val streak: ReadingStreak? = null,
    val message: String? = null
)
