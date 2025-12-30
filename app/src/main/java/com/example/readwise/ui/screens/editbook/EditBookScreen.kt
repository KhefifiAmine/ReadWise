package com.example.readwise.ui.screens.editbook

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.readwise.data.datasources.local.SessionManager
import com.example.readwise.data.repositories.FirebaseRepository

import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBookScreen(
    bookId: String,
    onBack: () -> Unit,
    onBookUpdated: () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // Liste des genres disponibles
    val genres = listOf(
        "Fiction",
        "Science-Fiction",
        "Fantasy",
        "Romance",
        "Thriller",
        "Policier",
        "Horreur",
        "Biographie",
        "Histoire",
        "Philosophie",
        "Science",
        "Développement personnel",
        "Jeunesse",
        "Bande dessinée",
        "Poésie",
        "Théâtre",
        "Autre"
    )
    
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf("Fiction") }
    var genreExpanded by remember { mutableStateOf(false) }
    var pageCount by remember { mutableStateOf("") }
    var currentPage by remember { mutableStateOf("") }
    var maxPages by remember { mutableStateOf(0) }
    var rating by remember { mutableStateOf(0f) }
    var selectedStatus by remember { mutableStateOf("to_read") }
    var review by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    // Charger les données du livre
    LaunchedEffect(bookId) {
        val userId = sessionManager.getUserId()
        
        if (userId != null) {
            scope.launch {
                val result = repository.getBookDetails(userId, bookId)
                result.onSuccess { book ->
                    title = book.title
                    author = book.author
                    selectedGenre = book.genre ?: "Fiction"
                    pageCount = (book.page_count ?: 0).toString()
                    currentPage = book.current_page.toString()
                    maxPages = book.page_count ?: 0
                    rating = book.rating?.toFloat() ?: 0f
                    selectedStatus = book.status ?: "to_read"
                    review = book.review ?: ""
                    isLoading = false
                }.onFailure { 
                    errorMessage = "Impossible de charger le livre"
                    isLoading = false
                }
            }
        }
    }
    
    fun saveChanges() {
        val userId = sessionManager.getUserId()
        
        if (userId != null) {
            isSaving = true
            scope.launch {
                // Déterminer le statut final
                val currentPageInt = currentPage.toIntOrNull() ?: 0
                val totalPages = pageCount.toIntOrNull() ?: 0
                
                // Si la page actuelle atteint le total de pages, marquer comme terminé
                val finalStatus = if (totalPages > 0 && currentPageInt >= totalPages) {
                    "completed"
                } else {
                    selectedStatus
                }
                
                val result = repository.updateBook(
                    userId = userId,
                    bookId = bookId,
                    status = finalStatus,
                    rating = rating,
                    currentPage = currentPageInt,
                    review = review,
                    title = title,
                    author = author,
                    genre = selectedGenre,
                    pageCount = totalPages
                )
                
                isSaving = false
                
                result.onSuccess {
                    val message = if (finalStatus == "completed" && selectedStatus != "completed") {
                        "✓ Livre terminé ! Félicitations 🎉"
                    } else {
                        "✓ Modifications enregistrées"
                    }
                    snackbarHostState.showSnackbar(message)
                    kotlinx.coroutines.delay(1000)
                    onBookUpdated()
                }.onFailure {
                    snackbarHostState.showSnackbar("Erreur: ${it.message}")
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modifier le livre") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                        .padding(bottom = 80.dp)
                ) {
                    // Titre (Éditable)
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titre du livre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Auteur (Éditable)
                    OutlinedTextField(
                        value = author,
                        onValueChange = { author = it },
                        label = { Text("Auteur") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Genre (Liste déroulante)
                    ExposedDropdownMenuBox(
                        expanded = genreExpanded,
                        onExpandedChange = { genreExpanded = !genreExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedGenre,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Genre") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = genreExpanded,
                            onDismissRequest = { genreExpanded = false }
                        ) {
                            genres.forEach { genre ->
                                DropdownMenuItem(
                                    text = { Text(genre) },
                                    onClick = {
                                        selectedGenre = genre
                                        genreExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Nombre de pages (Éditable)
                    OutlinedTextField(
                        value = pageCount,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() }) {
                                pageCount = it
                                maxPages = it.toIntOrNull() ?: 0
                                // Ajuster currentPage si nécessaire
                                val current = currentPage.toIntOrNull() ?: 0
                                if (current > maxPages) {
                                    currentPage = maxPages.toString()
                                }
                            }
                        },
                        label = { Text("Nombre total de pages") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Statut
                    Text("Statut", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Vérifier si toutes les pages sont lues
                    val isBookCompleted = (currentPage.toIntOrNull() ?: 0) >= maxPages && maxPages > 0
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedStatus == "to_read",
                            onClick = { selectedStatus = "to_read" },
                            label = { Text("À lire") }
                        )
                        FilterChip(
                            selected = selectedStatus == "reading",
                            onClick = { selectedStatus = "reading" },
                            label = { Text("En cours") }
                        )
                        FilterChip(
                            selected = selectedStatus == "completed",
                            onClick = { 
                                if (isBookCompleted) {
                                    selectedStatus = "completed"
                                }
                            },
                            label = { Text("Terminé") },
                            enabled = isBookCompleted
                        )
                    }
                    
                    // Message d'information si le livre n'est pas terminé
                    if (!isBookCompleted && selectedStatus == "completed") {
                        // Auto-changer le statut si l'utilisateur n'a pas fini
                        selectedStatus = "reading"
                    }
                    
                    if (!isBookCompleted && maxPages > 0) {
                        Text(
                            text = "Lisez toutes les pages pour marquer comme terminé",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Progression
                    Text("Progression", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = currentPage,
                        onValueChange = { 
                            if (it.all { char -> char.isDigit() }) {
                                val pageNum = it.toIntOrNull() ?: 0
                                // Limiter à maxPages
                                if (pageNum <= maxPages) {
                                    currentPage = it
                                }
                            }
                        },
                        label = { Text("Page actuelle (sur $maxPages)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            if (maxPages > 0) {
                                val currentPageNum = currentPage.toIntOrNull() ?: 0
                                val progress = (currentPageNum.toFloat() / maxPages).coerceIn(0f, 1f)
                                Text("${(progress * 100).toInt()}%", modifier = Modifier.padding(end = 8.dp))
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Note
                    Text("Votre note", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star.toFloat() }) {
                                Icon(
                                    imageVector = if (star <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$star étoiles",
                                    tint = if (star <= rating) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (rating > 0) "${rating.toInt()}/5" else "Non noté",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Avis (Review)
                    Text("Votre avis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = review,
                        onValueChange = { review = it },
                        label = { Text("Écrivez votre avis personnel...") },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        maxLines = 5
                    )
                }
                
                // Bouton Enregistrer
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                    tonalElevation = 3.dp,
                    shadowElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Button(
                            onClick = { saveChanges() },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            enabled = !isSaving
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                            } else {
                                Icon(Icons.Default.Save, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Enregistrer les modifications")
                            }
                        }
                    }
                }
            }
        }
    }
}
