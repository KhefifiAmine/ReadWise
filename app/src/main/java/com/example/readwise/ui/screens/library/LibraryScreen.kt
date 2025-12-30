package com.example.readwise.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.readwise.data.datasources.local.SessionManager
import com.example.readwise.data.repositories.model.Book
import com.example.readwise.data.repositories.FirebaseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    onBookClick: (String) -> Unit,
    onAddBookClick: () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()

    var allBooks by remember { mutableStateOf<List<Book>>(emptyList()) }
    var filteredBooks by remember { mutableStateOf<List<Book>>(emptyList()) }
    var selectedFilter by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var bookToDelete by remember { mutableStateOf<Book?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Fonction pour charger les livres
    val loadBooks = {
        scope.launch {
            isLoading = true
            errorMessage = null
            val userId = sessionManager.getUserId()

            if (userId != null) {
                val result = repository.getUserBooks(userId)
                isLoading = false

                result.onSuccess { books ->
                    allBooks = books
                    errorMessage = null
                }.onFailure { error ->
                    errorMessage = error.message ?: "Erreur de chargement"
                    allBooks = emptyList()
                    filteredBooks = emptyList()
                }
            } else {
                isLoading = false
                errorMessage = "Veuillez vous connecter"
            }
        }
    }

    // Fonction pour supprimer un livre
    val deleteBook: (Book) -> Unit = { book ->
        scope.launch {
            val userId = sessionManager.getUserId()

            if (userId != null) {
                val result = repository.deleteUserBook(userId, book.firestore_id ?: book.id.toString())
                result.onSuccess {
                    loadBooks()
                    successMessage = "\"${book.title}\" a été supprimé avec succès"
                    scope.launch {
                        delay(3000)
                        successMessage = null
                    }
                }.onFailure { error ->
                    errorMessage = "Erreur lors de la suppression: ${error.message}"
                }
            } else {
                errorMessage = "Veuillez vous connecter"
            }
        }
    }

    // Charger les livres au démarrage
    LaunchedEffect(Unit) {
        loadBooks()
    }

    // Filtrer les livres quand le filtre ou la recherche change
    LaunchedEffect(selectedFilter, allBooks, searchQuery) {
        filteredBooks = allBooks.filter { book ->
            // Filtre par statut
            val statusMatch = when (selectedFilter) {
                "reading" -> book.status == "reading"
                "completed" -> book.status == "completed"
                "to_read" -> book.status == "to_read"
                else -> true
            }
            
            // Filtre par recherche
            val searchMatch = if (searchQuery.isBlank()) {
                true
            } else {
                book.title.contains(searchQuery, ignoreCase = true) ||
                book.author.contains(searchQuery, ignoreCase = true) ||
                (book.genre?.contains(searchQuery, ignoreCase = true) == true)
            }
            
            statusMatch && searchMatch
        }
    }

    // Dialog de confirmation de suppression
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                bookToDelete = null
            },
            title = { Text("Supprimer le livre") },
            text = {
                bookToDelete?.let { book ->
                    Text("Êtes-vous sûr de vouloir supprimer \"${book.title}\" de votre bibliothèque ? Cette action est irréversible.")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        bookToDelete?.let { deleteBook(it) }
                        showDeleteDialog = false
                        bookToDelete = null
                    }
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        bookToDelete = null
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Ma Bibliothèque",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${filteredBooks.size} livre${if (filteredBooks.size > 1) "s" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddBookClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Ajouter") },
                containerColor = MaterialTheme.colorScheme.primary
            )
        }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Barre de recherche
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .height(50.dp),
                placeholder = { 
                    Text(
                        "Rechercher...", 
                        style = MaterialTheme.typography.bodyMedium
                    ) 
                },
                textStyle = MaterialTheme.typography.bodyMedium,
                leadingIcon = { 
                    Icon(
                        Icons.Default.Search, 
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    ) 
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                Icons.Default.Close, 
                                contentDescription = "Effacer",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(25.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )

            // Message de succès
            successMessage?.let { message ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Filtres
            FilterChips(
                selectedFilter = selectedFilter,
                onFilterSelected = { selectedFilter = it },
                bookCounts = mapOf(
                    "all" to allBooks.size,
                    "reading" to allBooks.count { it.status == "reading" },
                    "completed" to allBooks.count { it.status == "completed" },
                    "to_read" to allBooks.count { it.status == "to_read" }
                ),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Error,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMessage ?: "Erreur",
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { loadBooks() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onErrorContainer,
                                    contentColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Réessayer")
                            }
                        }
                    }
                }
                filteredBooks.isEmpty() -> {
                    EmptyLibraryState(
                        filter = selectedFilter,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredBooks) { book ->
                            LibraryBookCard(
                                book = book,
                                onClick = { onBookClick(book.firestore_id ?: book.id.toString()) },
                                onDelete = {
                                    bookToDelete = book
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChips(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    bookCounts: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = selectedFilter == "all",
                onClick = { onFilterSelected("all") },
                label = { Text("Tous (${bookCounts["all"] ?: 0})") }
            )
        }
        item {
            FilterChip(
                selected = selectedFilter == "reading",
                onClick = { onFilterSelected("reading") },
                label = { Text("En cours (${bookCounts["reading"] ?: 0})") }
            )
        }
        item {
            FilterChip(
                selected = selectedFilter == "to_read",
                onClick = { onFilterSelected("to_read") },
                label = { Text("À lire (${bookCounts["to_read"] ?: 0})") }
            )
        }
        item {
            FilterChip(
                selected = selectedFilter == "completed",
                onClick = { onFilterSelected("completed") },
                label = { Text("Terminés (${bookCounts["completed"] ?: 0})") }
            )
        }
    }
}

@Composable
fun LibraryBookCard(
    book: Book,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                if (book.cover_url != null) {
                    AsyncImage(
                        model = book.cover_url,
                        contentDescription = "Couverture de ${book.title}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Status badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = when(book.status) {
                        "reading" -> MaterialTheme.colorScheme.primary
                        "completed" -> MaterialTheme.colorScheme.secondary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = when(book.status) {
                            "reading" -> "En cours"
                            "completed" -> "Terminé"
                            else -> "À lire"
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = when(book.status) {
                            "reading", "completed" -> Color.White
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
            
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = book.author,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Supprimer",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryState(
    filter: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.LibraryBooks,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = when(filter) {
                "reading" -> "Aucun livre en cours de lecture"
                "completed" -> "Aucun livre terminé"
                "to_read" -> "Aucun livre à lire"
                else -> "Votre bibliothèque est vide"
            },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (filter == "all") {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Ajoutez des livres pour commencer !",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}