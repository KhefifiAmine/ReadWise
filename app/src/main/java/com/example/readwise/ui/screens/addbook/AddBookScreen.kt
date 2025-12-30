package com.example.readwise.ui.screens.addbook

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.readwise.data.datasources.local.SessionManager
import com.example.readwise.data.repositories.FirebaseRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBookScreen(
    onBack: () -> Unit,
    onBookAdded: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val repository = remember { FirebaseRepository() }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var coverUrl by remember { mutableStateOf("") }
    var pageCount by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var genreExpanded by remember { mutableStateOf(false) }
    
    // Liste des genres disponibles
    val genres = listOf(
        "Roman",
        "Science-Fiction",
        "Fantasy",
        "Thriller",
        "Policier",
        "Romance",
        "Biographie",
        "Histoire",
        "Philosophie",
        "Essai",
        "Poésie",
        "Théâtre",
        "Bande Dessinée",
        "Manga",
        "Jeunesse",
        "Développement Personnel",
        "Science",
        "Voyage",
        "Cuisine",
        "Art",
        "Autre"
    )
    var selectedStatus by remember { mutableStateOf("to_read") }
    
    var isLoading by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf<String?>(null) }
    var authorError by remember { mutableStateOf<String?>(null) }
    
    fun validateAndSubmit() {
        // Réinitialiser les erreurs
        titleError = null
        authorError = null
        
        // Validation
        when {
            title.isBlank() -> {
                titleError = "Le titre est obligatoire"
                return
            }
            title.length < 2 -> {
                titleError = "Le titre doit contenir au moins 2 caractères"
                return
            }
            author.isBlank() -> {
                authorError = "L'auteur est obligatoire"
                return
            }
            author.length < 2 -> {
                authorError = "Le nom de l'auteur doit contenir au moins 2 caractères"
                return
            }
        }
        
        // Soumettre
        val userId = sessionManager.getUserId()
        
        if (userId == null) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = "Veuillez vous connecter",
                    duration = SnackbarDuration.Short
                )
            }
            return
        }
        
        isLoading = true
        
        scope.launch {
            val result = repository.addBook(
                userId = userId,
                title = title.trim(),
                author = author.trim(),
                isbn = isbn.trim().takeIf { it.isNotBlank() },
                coverUrl = coverUrl.trim().takeIf { it.isNotBlank() },
                pageCount = pageCount.toIntOrNull(),
                genre = genre.trim().takeIf { it.isNotBlank() },
                status = selectedStatus
            )
            
            isLoading = false
            
            result.onSuccess { message ->
                // Afficher un message de succès professionnel
                snackbarHostState.showSnackbar(
                    message = "✓ $message",
                    duration = SnackbarDuration.Long
                )
                // Attendre un peu puis revenir
                kotlinx.coroutines.delay(1500)
                onBack()
            }.onFailure { error ->
                snackbarHostState.showSnackbar(
                    message = error.message ?: "Erreur lors de l'ajout",
                    duration = SnackbarDuration.Long
                )
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter un livre") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = if (data.visuals.message.startsWith("✓")) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.errorContainer
                    },
                    contentColor = if (data.visuals.message.startsWith("✓")) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .padding(bottom = 80.dp) // Extra padding pour le bouton
            ) {
            // En-tête
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Nouveau livre",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Remplissez les informations ci-dessous",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Formulaire
            Text(
                text = "Informations obligatoires",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Titre
            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = null
                },
                label = { Text("Titre du livre *") },
                leadingIcon = { Icon(Icons.Default.Book, contentDescription = null) },
                isError = titleError != null,
                supportingText = titleError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Auteur
            OutlinedTextField(
                value = author,
                onValueChange = {
                    author = it
                    authorError = null
                },
                label = { Text("Auteur *") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = authorError != null,
                supportingText = authorError?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = "Informations optionnelles",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // ISBN
            OutlinedTextField(
                value = isbn,
                onValueChange = { isbn = it },
                label = { Text("ISBN") },
                leadingIcon = { Icon(Icons.Default.QrCode, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Genre (Dropdown)
            ExposedDropdownMenuBox(
                expanded = genreExpanded,
                onExpandedChange = { genreExpanded = it }
            ) {
                OutlinedTextField(
                    value = genre,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Genre") },
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = genreExpanded)
                    },
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                
                ExposedDropdownMenu(
                    expanded = genreExpanded,
                    onDismissRequest = { genreExpanded = false }
                ) {
                    genres.forEach { genreOption ->
                        DropdownMenuItem(
                            text = { Text(genreOption) },
                            onClick = {
                                genre = genreOption
                                genreExpanded = false
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Nombre de pages
            OutlinedTextField(
                value = pageCount,
                onValueChange = { if (it.all { char -> char.isDigit() }) pageCount = it },
                label = { Text("Nombre de pages") },
                leadingIcon = { Icon(Icons.Default.Numbers, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // URL de la couverture
            OutlinedTextField(
                value = coverUrl,
                onValueChange = { coverUrl = it },
                label = { Text("URL de la couverture") },
                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                placeholder = { Text("https://...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Statut
            Text(
                text = "Statut du livre",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedStatus == "to_read",
                    onClick = { selectedStatus = "to_read" },
                    label = { Text("À lire") },
                    leadingIcon = if (selectedStatus == "to_read") {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
                FilterChip(
                    selected = selectedStatus == "reading",
                    onClick = { selectedStatus = "reading" },
                    label = { Text("En cours") },
                    leadingIcon = if (selectedStatus == "reading") {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
                FilterChip(
                    selected = selectedStatus == "completed",
                    onClick = { selectedStatus = "completed" },
                    label = { Text("Terminé") },
                    leadingIcon = if (selectedStatus == "completed") {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    } else null
                )
            }
            }

            
            // Bouton fixe en bas (hors du scroll)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 3.dp,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Divider(modifier = Modifier.padding(bottom = 16.dp))
                    
                    Button(
                        onClick = { validateAndSubmit() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ajouter à ma bibliothèque", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}
