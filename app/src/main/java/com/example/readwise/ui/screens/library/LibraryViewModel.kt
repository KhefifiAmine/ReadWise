package com.example.readwise.ui.screens.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.readwise.data.datasources.local.SessionManager
import com.example.readwise.data.repositories.model.Book
import com.example.readwise.data.repositories.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LibraryUiState(
    val books: List<Book> = emptyList(),
    val filteredBooks: List<Book> = emptyList(),
    val selectedFilter: String = "all",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class LibraryViewModel(
    private val sessionManager: SessionManager,
    private val booksRepository: FirebaseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        loadUserBooks()
    }

    fun loadUserBooks() {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            try {
                val userId = sessionManager.getUserId()

                if (userId != null) {
                    val result = booksRepository.getUserBooks(userId)
                    result.onSuccess { books ->
                        _uiState.value = _uiState.value.copy(
                            books = books,
                            filteredBooks = books, // TODO: Appliquer le filtre actuel
                            isLoading = false,
                            errorMessage = null
                        )
                        // Réappliquer le filtre si nécessaire
                        setFilter(_uiState.value.selectedFilter)
                    }.onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Erreur lors du chargement des livres"
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Veuillez vous connecter"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erreur: ${e.message}"
                )
            }
        }
    }

    fun setFilter(filter: String) {
        val filteredBooks = when (filter) {
            "reading" -> _uiState.value.books.filter { it.status == "reading" }
            "completed" -> _uiState.value.books.filter { it.status == "completed" }
            "to_read" -> _uiState.value.books.filter { it.status == "to_read" }
            else -> _uiState.value.books
        }

        _uiState.value = _uiState.value.copy(
            selectedFilter = filter,
            filteredBooks = filteredBooks
        )
    }

    fun deleteBook(bookId: String) {
        viewModelScope.launch {
            try {
                val userId = sessionManager.getUserId()

                if (userId != null) {
                    val result = booksRepository.deleteUserBook(userId, bookId)
                    result.onSuccess {
                        // Recharger la liste après suppression
                        loadUserBooks()
                        _uiState.value = _uiState.value.copy(
                            successMessage = "Livre supprimé avec succès"
                        )
                        // Effacer le message de succès après 3 secondes
                        viewModelScope.launch {
                            kotlinx.coroutines.delay(3000)
                            _uiState.value = _uiState.value.copy(
                                successMessage = null
                            )
                        }
                    }.onFailure { error ->
                        _uiState.value = _uiState.value.copy(
                            errorMessage = "Erreur lors de la suppression: ${error.message}"
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Veuillez vous connecter"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Erreur: ${e.message}"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null
        )
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(
            successMessage = null
        )
    }
}