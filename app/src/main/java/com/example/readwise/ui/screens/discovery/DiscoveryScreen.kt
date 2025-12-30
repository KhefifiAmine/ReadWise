package com.example.readwise.ui.screens.discovery

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.readwise.data.repositories.GoogleBooksRepository
import kotlinx.coroutines.launch

@Composable
fun DiscoveryScreen(
    onBookClick: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val repository = remember { FirebaseRepository() }
    val googleBooksRepository = remember { GoogleBooksRepository() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Book>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    
    var recommendedBooks by remember { mutableStateOf<List<Book>>(emptyList()) }
    var trendingBooks by remember { mutableStateOf<List<Book>>(emptyList()) }
    var scienceBooks by remember { mutableStateOf<List<Book>>(emptyList()) }
    var historyBooks by remember { mutableStateOf<List<Book>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Bottom sheet state
    var selectedBook by remember { mutableStateOf<Book?>(null) }
    var showBookDetails by remember { mutableStateOf(false) }
    var isAddingBook by remember { mutableStateOf(false) }
    var addBookMessage by remember { mutableStateOf<String?>(null) }
    
    val loadDiscoveryData = {
        isLoading = true
        errorMessage = null
        
        scope.launch {
            // Utiliser Google Books pour récupérer des livres par genre
            val fictionResult = googleBooksRepository.searchBooks("subject:fiction")
            val scienceResult = googleBooksRepository.searchBooks("subject:science")
            val historyResult = googleBooksRepository.searchBooks("subject:history")
            
            fictionResult.onSuccess { trendingBooks = it }
            scienceResult.onSuccess { scienceBooks = it }
            historyResult.onSuccess { historyBooks = it }
                .onFailure { errorMessage = it.message ?: "Erreur de chargement" }
            
            // On garde quand même les recommandations locales si l'utilisateur est connecté
            val userId = sessionManager.getUserId()
            if (userId != null) {
                val localRecs = repository.getRecommendations(userId)
                localRecs.onSuccess { 
                    if (it.isNotEmpty()) recommendedBooks = it 
                }
            }
            
            isLoading = false
        }
    }
    
    // Initial data load
    LaunchedEffect(Unit) {
        loadDiscoveryData()
    }
    
    // Search logic avec Google Books API
    LaunchedEffect(searchQuery) {
        if (searchQuery.length >= 2) {
            isSearching = true
            scope.launch {
                val result = googleBooksRepository.searchBooks(searchQuery)
                result.onSuccess { searchResults = it }
                isSearching = false
            }
        } else {
            searchResults = emptyList()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 16.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            placeholder = { Text("Rechercher un livre, un auteur...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        if (searchQuery.length >= 2) {
            // Search Results - Vertical List
            if (isSearching) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (searchResults.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Aucun résultat trouvé",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Essayez une autre recherche",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                // Vertical list of search results
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(searchResults) { book ->
                        SearchResultCard(
                            book = book,
                            onClick = {
                                // Show book details in bottom sheet
                                selectedBook = book
                                showBookDetails = true
                            }
                        )
                    }
                }
            }
        } else {
            // Discovery Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Hero Section - Surprise Me
                SurpriseMeSection()
        
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (errorMessage != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp).fillMaxWidth(),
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
                                onClick = { loadDiscoveryData() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onErrorContainer,
                                    contentColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Réessayer")
                            }
                        }
                    }
                } else {
                    // Recommendations
                    if (recommendedBooks.isNotEmpty()) {
                        SectionHeader(title = "Recommandé pour vous", onSeeAllClick = {})
                        BookListRow(
                            books = recommendedBooks,
                            onBookClick = { book ->
                                selectedBook = book
                                showBookDetails = true
                            }
                        )
                    }
        
                    // Trends (Fiction)
                    if (trendingBooks.isNotEmpty()) {
                        SectionHeader(title = "Fiction populaire", onSeeAllClick = {})
                        BookListRow(
                            books = trendingBooks,
                            onBookClick = { book ->
                                selectedBook = book
                                showBookDetails = true
                            }
                        )
                    }

                    // Science
                    if (scienceBooks.isNotEmpty()) {
                        SectionHeader(title = "Science & Nature", onSeeAllClick = {})
                        BookListRow(
                            books = scienceBooks,
                            onBookClick = { book ->
                                selectedBook = book
                                showBookDetails = true
                            }
                        )
                    }

                    // History
                    if (historyBooks.isNotEmpty()) {
                        SectionHeader(title = "Histoire", onSeeAllClick = {})
                        BookListRow(
                            books = historyBooks,
                            onBookClick = { book ->
                                selectedBook = book
                                showBookDetails = true
                            }
                        )
                    }
                }
        

            }
        }
        
        // Bottom Sheet for Book Details
        if (showBookDetails && selectedBook != null) {
            BookDetailsBottomSheet(
                book = selectedBook!!,
                onDismiss = { 
                    showBookDetails = false
                    addBookMessage = null
                },
                onAddToLibrary = { book ->
                    isAddingBook = true
                    scope.launch {
                        val userId = sessionManager.getUserId()
                        
                        if (userId != null) {
                            val result = repository.addBook(
                                userId = userId,
                                title = book.title,
                                author = book.author,
                                isbn = book.isbn,
                                coverUrl = book.cover_url,
                                pageCount = book.page_count,
                                genre = book.genre,
                                status = "to_read"
                            )
                            
                            result.onSuccess {
                                addBookMessage = "✓ Livre ajouté à votre bibliothèque !"
                                isAddingBook = false
                                kotlinx.coroutines.delay(2000)
                                showBookDetails = false
                                addBookMessage = null
                            }.onFailure {
                                addBookMessage = it.message
                                isAddingBook = false
                            }
                        } else {
                            addBookMessage = "Veuillez vous connecter"
                            isAddingBook = false
                        }
                    }
                },
                isAdding = isAddingBook,
                message = addBookMessage
            )
        }
    }
}

@Composable
fun SurpriseMeSection() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(150.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = "Besoin d'inspiration ?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { /* TODO: Implement Surprise Me Logic */ },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Surprenez-moi !")
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    onSeeAllClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        TextButton(onClick = onSeeAllClick) {
            Text("Voir tout")
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Voir tout",
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun BookListRow(
    books: List<Book>,
    onBookClick: (Book) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(books) { book ->
            BookCard(book = book, onClick = { onBookClick(book) })
        }
    }
}

@Composable
fun BookCard(
    book: Book,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(120.dp)
            .clickable(onClick = onClick)
    ) {
        Card(
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .height(180.dp)
                .fillMaxWidth()
        ) {
            if (book.cover_url != null) {
                AsyncImage(
                    model = book.cover_url,
                    contentDescription = book.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(book.title.take(1), style = MaterialTheme.typography.headlineLarge)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = book.title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = book.author,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        book.rating?.let { rating ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Rating",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", rating),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun AuthorsListRow(
    authors: List<String>,
    onAuthorClick: (String) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(authors) { author ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onAuthorClick(author) }
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = author.take(2).uppercase(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = author,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SearchResultCard(
    book: Book,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Book Cover
            Card(
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .width(80.dp)
                    .height(120.dp)
            ) {
                if (book.cover_url != null) {
                    AsyncImage(
                        model = book.cover_url,
                        contentDescription = book.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = book.title.take(1),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Book Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column {
                    // Genre badge if available
                    book.genre?.let { genre ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Text(
                                text = genre,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Page count if available
                    if (book.page_count != null && book.page_count > 0) {
                        Text(
                            text = "${book.page_count} pages",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsBottomSheet(
    book: Book,
    onDismiss: () -> Unit,
    onAddToLibrary: (Book) -> Unit,
    isAdding: Boolean,
    message: String?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header with Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Fermer")
                }
            }
            
            // Book Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Cover
                Card(
                    modifier = Modifier
                        .width(100.dp)
                        .height(150.dp),
                    shape = RoundedCornerShape(8.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    if (book.cover_url != null) {
                        AsyncImage(
                            model = book.cover_url,
                            contentDescription = book.title,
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
                            Text(
                                text = book.title.take(1),
                                style = MaterialTheme.typography.headlineLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                // Details
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = book.author,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Tags
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        book.genre?.let { genre ->
                            SuggestionChip(
                                onClick = { },
                                label = { Text(genre) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    labelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        
                        if (book.page_count != null && book.page_count > 0) {
                            SuggestionChip(
                                onClick = { },
                                label = { Text("${book.page_count} pages") }
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Description
            if (!book.description.isNullOrBlank()) {
                Text(
                    text = "Résumé",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = book.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            // Message area
            if (message != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (message.startsWith("✓")) 
                            MaterialTheme.colorScheme.primaryContainer 
                        else 
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (message.startsWith("✓"))
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else
                            MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            // Add Button
            Button(
                onClick = { onAddToLibrary(book) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = !isAdding && (message == null || !message.startsWith("✓"))
            ) {
                if (isAdding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Ajouter à ma bibliothèque")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

