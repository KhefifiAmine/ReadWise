package com.example.readwise.data.repositories

import com.example.readwise.data.repositories.model.Book
import com.example.readwise.data.repositories.model.GenreDistribution
import com.example.readwise.data.repositories.model.ReadingActivity
import com.example.readwise.data.repositories.model.UserStats
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class StatsRepository {
    
    private val firestore = FirebaseFirestore.getInstance()
    
    private fun getUserBooksCollection(userId: String) =
        firestore.collection("users").document(userId).collection("books")
    
    suspend fun getUserStats(userId: String): Result<UserStats> {
        return try {
            val snapshot = getUserBooksCollection(userId).get().await()
            val books = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Book::class.java)
            }
            
            val totalBooks = books.size
            val booksReading = books.count { it.status == "reading" }
            val booksCompleted = books.count { it.status == "completed" }
            val booksToRead = books.count { it.status == "to_read" }
            
            // Calcul approximatif des pages lues
            // Pour les livres terminés : page_count
            // Pour les livres en cours : current_page
            val totalPagesRead = books.sumOf { book ->
                when (book.status) {
                    "completed" -> book.page_count ?: 0
                    "reading" -> book.current_page ?: 0
                    else -> 0
                }
            }
            
            // Estimation du temps de lecture (2 min par page par exemple, ou 0 si pas de donnée)
            // L'ancien backend utilisait probablement des sessions de lecture.
            // Ici on va faire une estimation simple : 1 page = 1.5 minutes
            val totalReadingTimeHours = (totalPagesRead * 1.5) / 60.0
            
            val ratings = books.mapNotNull { it.rating }.filter { it > 0 }
            val avgRating = if (ratings.isNotEmpty()) ratings.average() else 0.0
            
            val stats = UserStats(
                user_id = 0, // Placeholder car Int requis
                total_books = totalBooks,
                books_reading = booksReading,
                books_completed = booksCompleted,
                books_to_read = booksToRead,
                total_pages_read = totalPagesRead,
                total_reading_time_hours = totalReadingTimeHours,
                avg_rating = avgRating
            )
            
            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors du calcul des statistiques: ${e.message}"))
        }
    }
    
    suspend fun getReadingActivity(userId: String): Result<List<ReadingActivity>> {
        // Pour l'instant, on retourne une liste vide ou des données simulées
        // car on n'a pas encore migré l'historique de lecture (sessions)
        return Result.success(emptyList())
    }
    
    suspend fun getGenreDistribution(userId: String): Result<List<GenreDistribution>> {
        return try {
            val snapshot = getUserBooksCollection(userId).get().await()
            val books = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Book::class.java)
            }
            
            val totalBooks = books.size.toDouble()
            if (totalBooks == 0.0) return Result.success(emptyList())
            
            val distribution = books
                .groupingBy { it.genre ?: "Autre" }
                .eachCount()
                .map { (genre, count) ->
                    GenreDistribution(
                        genre = genre,
                        count = count,
                        percentage = (count / totalBooks) * 100.0
                    )
                }
                .sortedByDescending { it.count }
            
            Result.success(distribution)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
