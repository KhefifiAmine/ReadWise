package com.example.readwise.ui.screens.home
import com.example.readwise.domain.model.Book   // or wherever you placed Book
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    private fun loadHomeData() {
        viewModelScope.launch {
            // Données mockées temporairement
            _uiState.value = HomeUiState(
                currentBooks = listOf(
                    Book(
                        id = "1",
                        title = "L'Étranger",
                        author = "Albert Camus",
                        isbn = "9782070360021",
                        pages = 184,
                        currentPage = 92,
                        genres = listOf("Fiction", "Philosophique"),
                        rating = 4.5f
                    ),
                    Book(
                        id = "2",
                        title = "1984",
                        author = "George Orwell",
                        isbn = "9782070368225",
                        pages = 328,
                        currentPage = 150,
                        genres = listOf("Science-Fiction", "Dystopie"),
                        rating = 4.8f
                    )
                ),
                todayStats = DailyStats(
                    readingTime = 45,
                    pagesRead = 23,
                    booksRead = 1
                ),
                readingGoals = ReadingGoals(
                    monthlyBooksGoal = 5,
                    monthlyBooksProgress = 2,
                    monthlyPagesGoal = 1000,
                    monthlyPagesProgress = 450
                )
            )
        }
    }
}

data class HomeUiState(
    val currentBooks: List<Book> = emptyList(),
    val todayStats: DailyStats = DailyStats(),
    val readingGoals: ReadingGoals = ReadingGoals()
)

data class DailyStats(
    val readingTime: Int = 0,
    val pagesRead: Int = 0,
    val booksRead: Int = 0
)

data class ReadingGoals(
    val monthlyBooksGoal: Int = 5,
    val monthlyBooksProgress: Int = 0,
    val monthlyPagesGoal: Int = 1000,
    val monthlyPagesProgress: Int = 0
)