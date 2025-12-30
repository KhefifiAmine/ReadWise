package com.example.readwise.ui.screens.bookdetail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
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
import com.example.readwise.data.repositories.model.BookDetail
import com.example.readwise.data.repositories.FirebaseRepository
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailScreen(
    bookId: String,
    onBack: () -> Unit,
    onEditBook: (String) -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()
    
    var book by remember { mutableStateOf<BookDetail?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(bookId) {
        val userId = sessionManager.getUserId()
        
        if (userId != null) {
            scope.launch {
                val result = repository.getBookDetails(userId, bookId)
                result.onSuccess { 
                    book = it
                    isLoading = false
                }.onFailure { 
                    errorMessage = it.message
                    isLoading = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        book?.title ?: "Détails du livre",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    if (book != null) {
                        IconButton(onClick = { onEditBook(bookId) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Modifier")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                errorMessage != null -> {
                    Text(
                        text = errorMessage ?: "Erreur inconnue",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                book != null -> {
                    val currentBook = book!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        // Cover image
                        AsyncImage(
                            model = currentBook.cover_url ?: "https://via.placeholder.com/300x400/2196F3/FFFFFF?text=Livre",
                            contentDescription = "${currentBook.title} couverture",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(300.dp)
                                .padding(bottom = 16.dp),
                            contentScale = ContentScale.Fit
                        )

                        // Progress card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Progression", style = MaterialTheme.typography.titleMedium)
                                    
                                    // Status Badge
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = when (currentBook.status) {
                                            "reading" -> Color(0xFF4CAF50)
                                            "completed" -> Color(0xFF2196F3)
                                            "to_read" -> Color(0xFFFF9800)
                                            else -> MaterialTheme.colorScheme.secondary
                                        }
                                    ) {
                                        Text(
                                            text = when (currentBook.status) {
                                                "reading" -> "En cours"
                                                "completed" -> "Terminé"
                                                "to_read" -> "À lire"
                                                else -> currentBook.status
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                
                                LinearProgressIndicator(
                                    progress = currentBook.progress,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "${currentBook.current_page}/${currentBook.page_count} pages (${String.format("%.1f", currentBook.progress * 100)}%)",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Info grid
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            InfoRow("Auteur", currentBook.author)
                            currentBook.genre?.let { InfoRow("Genre", it) }
                            currentBook.isbn?.let { InfoRow("ISBN", it) }
                            currentBook.publisher?.let { InfoRow("Éditeur", it) }
                            currentBook.published_date?.let {
                                InfoRow("Publié le", it)
                            }
                            
                            // Rating
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Note", fontWeight = FontWeight.Medium)
                                if (currentBook.rating != null && currentBook.rating > 0) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${currentBook.rating}/5", style = MaterialTheme.typography.bodyLarge)
                                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFC107))
                                    }
                                } else {
                                    Text("Non noté", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        
                        // Description
                        if (!currentBook.description.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Text("Résumé", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentBook.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}
