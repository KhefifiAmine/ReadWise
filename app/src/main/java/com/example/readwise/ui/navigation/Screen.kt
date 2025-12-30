package com.example.readwise.ui.navigation

sealed class Screen(val route: String) {
    // Écrans principaux (avec bottom navigation)
    object Home : Screen("home")
    object Library : Screen("library")
    object Discovery : Screen("discovery")
    object Stats : Screen("stats")
    object Profile : Screen("profile")

    // Écrans secondaires (sans bottom navigation)

    object AddBook : Screen("add_book")
    object EditProfile : Screen("edit_profile")
    object Settings : Screen("settings")
    object Friends : Screen("friends")
    
    // Écrans d'authentification
    object Login : Screen("login")
    object Register : Screen("register")

    // Écrans avec paramètres
    object BookDetail : Screen("book_detail/{bookId}") {
        fun createRoute(bookId: String) = "book_detail/$bookId"
    }

    object EditBook : Screen("edit_book/{bookId}") {
        fun createRoute(bookId: String) = "edit_book/$bookId"
    }

    object StatsDetail : Screen("stats_detail/{statType}") {
        fun createRoute(statType: String) = "stats_detail/$statType"
    }

    object AuthorDetail : Screen("author/{authorId}") {
        fun createRoute(authorId: String) = "author/$authorId"
    }
}