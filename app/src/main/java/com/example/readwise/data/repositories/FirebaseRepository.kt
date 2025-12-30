package com.example.readwise.data.repositories

import com.example.readwise.data.repositories.model.Book
import com.example.readwise.data.repositories.model.BookDetail
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirebaseRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Référence à la collection des livres d'un utilisateur
    private fun getUserBooksCollection(userId: String) =
        firestore.collection("users").document(userId).collection("books")

    /**
     * Récupérer tous les livres d'un utilisateur
     */
    suspend fun getUserBooks(userId: String): Result<List<Book>> {
        return try {
            val snapshot = getUserBooksCollection(userId)
                .get()
                .await()

            val books = snapshot.documents.sortedByDescending { 
                it.getTimestamp("added_at") 
            }.mapNotNull { doc ->
                doc.toObject(Book::class.java)?.copy(
                    id = doc.id.toIntOrNull() ?: 0,
                    firestore_id = doc.id
                )
            }

            Result.success(books)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la récupération des livres: ${e.message}"))
        }
    }

    /**
     * Récupérer les livres en cours de lecture
     */
    suspend fun getCurrentlyReading(userId: String): Result<List<Book>> {
        return try {
            val snapshot = getUserBooksCollection(userId)
                .whereEqualTo("status", "reading")
                .get()
                .await()

            val books = snapshot.documents.sortedByDescending { 
                it.getTimestamp("updated_at") 
            }.mapNotNull { doc ->
                doc.toObject(Book::class.java)?.copy(
                    id = doc.id.toIntOrNull() ?: 0,
                    firestore_id = doc.id
                )
            }

            Result.success(books)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la récupération des livres: ${e.message}"))
        }
    }

    /**
     * Ajouter un livre à la bibliothèque
     */
    suspend fun addBook(
        userId: String,
        title: String,
        author: String,
        isbn: String? = null,
        coverUrl: String? = null,
        pageCount: Int? = null,
        genre: String? = null,
        status: String = "to_read"
    ): Result<String> {
        return try {
            val bookData = hashMapOf(
                "title" to title,
                "author" to author,
                "isbn" to isbn,
                "cover_url" to coverUrl,
                "page_count" to pageCount,
                "genre" to genre,
                "status" to status,
                "current_page" to 0,
                "rating" to null,
                "review" to null,
                "added_at" to Timestamp.now(),
                "updated_at" to Timestamp.now()
            )

            val docRef = getUserBooksCollection(userId).add(bookData).await()
            Result.success("Livre ajouté avec succès (ID: ${docRef.id})")
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de l'ajout du livre: ${e.message}"))
        }
    }

    /**
     * Mettre à jour un livre
     */
    suspend fun updateBook(
        userId: String,
        bookId: String,
        status: String? = null,
        rating: Float? = null,
        currentPage: Int? = null,
        review: String? = null,
        title: String? = null,
        author: String? = null,
        genre: String? = null,
        pageCount: Int? = null
    ): Result<String> {
        return try {
            val updates = mutableMapOf<String, Any?>(
                "updated_at" to Timestamp.now()
            )

            status?.let { updates["status"] = it }
            rating?.let { updates["rating"] = it }
            currentPage?.let { updates["current_page"] = it }
            review?.let { updates["review"] = it }
            title?.let { updates["title"] = it }
            author?.let { updates["author"] = it }
            genre?.let { updates["genre"] = it }
            pageCount?.let { updates["page_count"] = it }

            getUserBooksCollection(userId)
                .document(bookId)
                .update(updates)
                .await()

            Result.success("Livre mis à jour avec succès")
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la mise à jour: ${e.message}"))
        }
    }

    /**
     * Supprimer un livre
     */
    suspend fun deleteUserBook(userId: String, bookId: String): Result<Unit> {
        return try {
            getUserBooksCollection(userId)
                .document(bookId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la suppression: ${e.message}"))
        }
    }

    /**
     * Récupérer les détails d'un livre
     */
    suspend fun getBookDetails(userId: String, bookId: String): Result<BookDetail> {
        return try {
            val doc = getUserBooksCollection(userId)
                .document(bookId)
                .get()
                .await()

            val bookDetail = doc.toObject(BookDetail::class.java)
            if (bookDetail != null) {
                Result.success(bookDetail)
            } else {
                Result.failure(Exception("Livre non trouvé"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la récupération: ${e.message}"))
        }
    }

    /**
     * Rechercher des livres dans la bibliothèque de l'utilisateur
     */
    suspend fun searchBooks(userId: String, query: String): Result<List<Book>> {
        return try {
            val snapshot = getUserBooksCollection(userId).get().await()
            
            val books = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Book::class.java)?.copy(
                    id = doc.id.toIntOrNull() ?: 0,
                    firestore_id = doc.id
                )
            }.filter { book ->
                book.title.contains(query, ignoreCase = true) ||
                book.author.contains(query, ignoreCase = true) ||
                (book.genre?.contains(query, ignoreCase = true) == true)
            }

            Result.success(books)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la recherche: ${e.message}"))
        }
    }

    /**
     * Récupérer les recommandations (pour l'instant, retourne des livres populaires)
     * TODO: Implémenter un vrai système de recommandations
     */
    suspend fun getRecommendations(userId: String): Result<List<Book>> {
        return try {
            // Pour l'instant, on retourne les livres les mieux notés de l'utilisateur
            val snapshot = getUserBooksCollection(userId)
                .whereGreaterThan("rating", 3.5)
                .orderBy("rating", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .await()

            val books = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Book::class.java)?.copy(
                    id = doc.id.toIntOrNull() ?: 0,
                    firestore_id = doc.id
                )
            }

            Result.success(books)
        } catch (e: Exception) {
            // Si erreur ou pas de livres notés, retourner une liste vide
            Result.success(emptyList())
        }
    }

    /**
     * Récupérer les livres tendance (pour l'instant, retourne les livres récemment ajoutés)
     * TODO: Implémenter un vrai système de tendances global
     */
    suspend fun getTrending(): Result<List<Book>> {
        return try {
            // Pour l'instant, on retourne une liste vide
            // Dans une vraie implémentation, on aurait une collection globale "trending_books"
            Result.success(emptyList())
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }

    /**
     * Observer les changements en temps réel (Flow)
     */
    fun observeUserBooks(userId: String): Flow<List<Book>> = callbackFlow {
        val listener = getUserBooksCollection(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val books = snapshot.documents.sortedByDescending { 
                        it.getTimestamp("added_at") 
                    }.mapNotNull { doc ->
                        doc.toObject(Book::class.java)?.copy(
                            id = doc.id.toIntOrNull() ?: 0,
                            firestore_id = doc.id
                        )
                    }
                    trySend(books)
                }
            }

        awaitClose { listener.remove() }
    }
}
