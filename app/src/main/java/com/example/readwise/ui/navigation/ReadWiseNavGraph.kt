package com.example.readwise.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.readwise.ui.screens.addbook.AddBookScreen
import com.example.readwise.ui.screens.editbook.EditBookScreen
import com.example.readwise.ui.screens.bookdetail.BookDetailScreen
import com.example.readwise.ui.screens.auth.LoginScreen
import com.example.readwise.ui.screens.auth.RegisterScreen
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.readwise.ui.screens.discovery.DiscoveryScreen
import com.example.readwise.ui.screens.home.HomeScreen
import com.example.readwise.ui.screens.library.LibraryScreen
import com.example.readwise.ui.screens.profile.ProfileScreen

import com.example.readwise.ui.screens.stats.StatsScreen
import com.example.readwise.ui.screens.profile.EditProfileScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ReadWiseNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStack?.destination

    var showBottomBar by rememberSaveable { mutableStateOf(true) }

    // Cacher la bottom bar sur certains écrans si nécessaire
    val routesWithBottomBar = listOf(
        Screen.Home.route,
        Screen.Library.route,
        Screen.Discovery.route,
        Screen.Stats.route,
        Screen.Profile.route
    )

    showBottomBar = currentDestination?.route in routesWithBottomBar

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                ReadWiseBottomNavigation(
                    navController = navController,
                    currentDestination = currentDestination
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Login.route,
            modifier = modifier.padding(padding)
        ) {
            // Écrans d'authentification
            composable(Screen.Login.route) {
                LoginScreen(
                    onLoginClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onRegisterClick = {
                        navController.navigate(Screen.Register.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            
            composable(Screen.Register.route) {
                RegisterScreen(
                    onRegisterClick = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onLoginClick = {
                        navController.popBackStack()
                    }
                )
            }
            
            // Écran Accueil
            composable(Screen.Home.route) {
                HomeScreen(
                    onBookClick = { bookId ->
                        navController.navigate(Screen.BookDetail.createRoute(bookId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Écran Bibliothèque
            composable(Screen.Library.route) {
                LibraryScreen(
                    onBookClick = { bookId ->
                        navController.navigate(Screen.BookDetail.createRoute(bookId)) {
                            launchSingleTop = true
                        }
                    },
                    onAddBookClick = {
                        navController.navigate(Screen.AddBook.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Écran Découverte
            composable(Screen.Discovery.route) {
                DiscoveryScreen(
                    onBookClick = { bookId ->
                        navController.navigate(Screen.BookDetail.createRoute(bookId)) {
                            launchSingleTop = true
                        }
                    },
                    onAuthorClick = { authorId ->
                        navController.navigate(Screen.AuthorDetail.createRoute(authorId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Écran Statistiques
            composable(Screen.Stats.route) {
                StatsScreen()
            }

            // Écran Profil
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onEditProfile = {
                        navController.navigate(Screen.EditProfile.route) {
                            launchSingleTop = true
                        }
                    },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true } // Clear back stack
                        }
                    }
                )
            }

            composable(Screen.EditProfile.route) {
                EditProfileScreen(
                    onBack = { navController.popBackStack() },
                    onSave = { name, bio ->
                        // TODO: Sauvegarder les modifications
                        navController.popBackStack()
                    }
                )
            }



            composable(Screen.AddBook.route) {
                AddBookScreen(
                    onBack = { navController.popBackStack() },
                    onBookAdded = { bookId ->
                        navController.navigate(Screen.BookDetail.createRoute(bookId)) {
                            popUpTo(Screen.Library.route) { inclusive = false }
                        }
                    }
                )
            }

            composable(Screen.BookDetail.route) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
                BookDetailScreen(
                    bookId = bookId,
                    onBack = { navController.popBackStack() },
                    onEditBook = { bookId ->
                        navController.navigate(Screen.EditBook.createRoute(bookId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.EditBook.route) { backStackEntry ->
                val bookId = backStackEntry.arguments?.getString("bookId") ?: ""
                EditBookScreen(
                    bookId = bookId,
                    onBack = { navController.popBackStack() },
                    onBookUpdated = { navController.popBackStack() }
                )
            }
        }
    }
}

@Composable
fun ReadWiseBottomNavigation(
    navController: NavHostController,
    currentDestination: NavDestination?
) {
    NavigationBar {
        val navigationItems = listOf(
            NavigationItem(
                route = Screen.Home.route,
                label = "Accueil",
                icon = Icons.Default.Home,
                selectedIcon = Icons.Filled.Home
            ),
            NavigationItem(
                route = Screen.Library.route,
                label = "Bibliothèque",
                icon = Icons.Default.Book,
                selectedIcon = Icons.Filled.Book
            ),
            NavigationItem(
                route = Screen.Discovery.route,
                label = "Découverte",
                icon = Icons.Default.Explore,
                selectedIcon = Icons.Filled.Explore
            ),
            NavigationItem(
                route = Screen.Stats.route,
                label = "Statistiques",
                icon = Icons.Default.BarChart,
                selectedIcon = Icons.Filled.BarChart
            ),
            NavigationItem(
                route = Screen.Profile.route,
                label = "Profil",
                icon = Icons.Default.Person,
                selectedIcon = Icons.Filled.Person
            )
        )

        navigationItems.forEach { item ->
            val selected = currentDestination?.route == item.route

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.icon,
                        contentDescription = item.label
                    )
                },
                label = { 
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        softWrap = false,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Visible
                    ) 
                }
            )
        }
    }
}
