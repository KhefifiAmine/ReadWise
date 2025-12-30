package com.example.readwise.ui.data

import com.example.readwise.domain.model.Book
import java.time.LocalDate

object MockData {
    val sampleBooks = listOf(
        Book(
            id = "1",
            title = "The Midnight Library",
            author = "Matt Haig",
            coverUrl = "https://images-na.ssl-images-amazon.com/images/I/81J6APjwxlL.jpg",
            rating = 4.5f,
            genres = listOf("Fiction", "Fantasy"),
            description = "Between life and death there is a library, and within that library, the shelves go on forever. Every book provides a chance to try another life you could have lived.",
            pages = 304,
            publishedDate = LocalDate.of(2020, 8, 13)
        ),
        Book(
            id = "2",
            title = "Project Hail Mary",
            author = "Andy Weir",
            coverUrl = "https://images-na.ssl-images-amazon.com/images/I/91Gj6-XpD9L.jpg",
            rating = 4.8f,
            genres = listOf("Sci-Fi", "Adventure"),
            description = "Ryland Grace is the sole survivor on a desperate, last-chance mission—and if he fails, humanity and the earth itself will perish.",
            pages = 496,
            publishedDate = LocalDate.of(2021, 5, 4)
        ),
        Book(
            id = "3",
            title = "Atomic Habits",
            author = "James Clear",
            coverUrl = "https://images-na.ssl-images-amazon.com/images/I/81wgcld4wxL.jpg",
            rating = 4.9f,
            genres = listOf("Self-Help", "Psychology"),
            description = "No matter your goals, Atomic Habits offers a proven framework for improving--every day.",
            pages = 320,
            publishedDate = LocalDate.of(2018, 10, 16)
        ),
        Book(
            id = "4",
            title = "Dune",
            author = "Frank Herbert",
            coverUrl = "https://images-na.ssl-images-amazon.com/images/I/81ym3QUd3KL.jpg",
            rating = 4.7f,
            genres = listOf("Sci-Fi", "Classic"),
            description = "Set on the desert planet Arrakis, Dune is the story of the boy Paul Atreides, heir to a noble family tasked with ruling an inhospitable world where the only thing of value is the 'spice' melange.",
            pages = 412,
            publishedDate = LocalDate.of(1965, 8, 1)
        ),
        Book(
            id = "5",
            title = "The Psychology of Money",
            author = "Morgan Housel",
            coverUrl = "https://images-na.ssl-images-amazon.com/images/I/81cpDaCJJyL.jpg",
            rating = 4.6f,
            genres = listOf("Finance", "Psychology"),
            description = "Doing well with money isn’t necessarily about what you know. It’s about how you behave. And behavior is hard to teach, even to really smart people.",
            pages = 252,
            publishedDate = LocalDate.of(2020, 9, 8)
        )
    )

    val trendingBooks = sampleBooks.shuffled()
    val recommendedBooks = sampleBooks.reversed()

    val authors = listOf(
        "Matt Haig", "Andy Weir", "James Clear", "Frank Herbert", "Morgan Housel", "J.K. Rowling", "Stephen King"
    )

    val news = listOf(
        "Prix Goncourt 2024 : Les finalistes dévoilés",
        "Les meilleures ventes de la semaine",
        "Interview exclusive avec Andy Weir",
        "5 livres à lire absolument cet été"
    )
}
