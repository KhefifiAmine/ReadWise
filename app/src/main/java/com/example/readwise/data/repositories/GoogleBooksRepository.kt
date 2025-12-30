package com.example.readwise.data.repositories

import com.example.readwise.data.repositories.model.Book
import com.example.readwise.data.repositories.model.toBook
import com.example.readwise.data.datasources.remote.GoogleBooksClient

class GoogleBooksRepository {
    
    private val api = GoogleBooksClient.api
    
    /**
     * Rechercher des livres sur Google Books
     */
    suspend fun searchBooks(query: String): Result<List<Book>> {
        return try {
            val response = api.searchBooks(query = query)
            val books = response.items?.map { it.toBook() } ?: emptyList()
            Result.success(books)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la recherche: ${e.message}"))
        }
    }
    
    /**
     * Rechercher un livre par ISBN
     */
    suspend fun searchByISBN(isbn: String): Result<Book?> {
        return try {
            val response = api.searchByISBN("isbn:$isbn")
            val book = response.items?.firstOrNull()?.toBook()
            Result.success(book)
        } catch (e: Exception) {
            Result.failure(Exception("Erreur lors de la recherche par ISBN: ${e.message}"))
        }
    }
}
