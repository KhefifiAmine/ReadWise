package com.example.readwise.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.readwise.data.datasources.local.SessionManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val auth = remember { FirebaseAuth.getInstance() }
    val storage = remember { FirebaseStorage.getInstance() }
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var currentPhotoUrl by remember { mutableStateOf<Uri?>(null) }
    
    LaunchedEffect(Unit) {
        name = sessionManager.getUserName() ?: ""
        bio = sessionManager.getUserBio() ?: ""
        auth.currentUser?.photoUrl?.let {
            currentPhotoUrl = it
        }
    }
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
        }
    }
    
    val handleSave: () -> Unit = {
        scope.launch {
            if (name.isBlank()) {
                errorMessage = "Le nom ne peut pas être vide"
            } else {
                isLoading = true
                errorMessage = null
                
                val user = auth.currentUser
                if (user != null) {
                    try {
                        var photoUrl = user.photoUrl


                        
                        // Using a nested approach for simplicity without extra coroutine extensions
                        if (selectedImageUri != null) {
                            val storageRef = storage.reference.child("profile_images/${user.uid}/${UUID.randomUUID()}.jpg")
                            storageRef.putFile(selectedImageUri!!)
                                .addOnSuccessListener { _ ->
                                    storageRef.downloadUrl.addOnSuccessListener { uri ->
                                        updateProfile(user, name, bio, uri, sessionManager, onSave) { isLoading = false }
                                    }.addOnFailureListener { e ->
                                        errorMessage = "Erreur lors de l'obtention de l'URL: ${e.message}"
                                        isLoading = false
                                    }
                                }
                                .addOnFailureListener { e ->
                                    errorMessage = "Erreur lors de l'upload de l'image: ${e.message}"
                                    isLoading = false
                                }
                        } else {
                            updateProfile(user, name, bio, photoUrl, sessionManager, onSave) { isLoading = false }
                        }

                    } catch (e: Exception) {
                        errorMessage = e.message
                        isLoading = false
                    }
                } else {
                    errorMessage = "Session expirée"
                    isLoading = false
                }
            }
        }
    }
    
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modifier le profil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(
                        onClick = handleSave,
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Default.Check, contentDescription = "Enregistrer")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { imagePickerLauncher.launch("image/*") },
                contentAlignment = Alignment.Center
            ) {
                if (selectedImageUri != null) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Photo de profil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (currentPhotoUrl != null) {
                    AsyncImage(
                        model = currentPhotoUrl,
                        contentDescription = "Photo de profil",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = if (name.isNotEmpty()) name.take(2).uppercase() else "??",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            TextButton(onClick = { imagePickerLauncher.launch("image/*") }) {
                Text("Changer la photo")
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            // Error message
            if (errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Name Field
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom complet") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Bio Field
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                placeholder = { Text("Ajouter votre bio") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                )
            )
        }
    }
}

private fun updateProfile(
    user: com.google.firebase.auth.FirebaseUser,
    name: String,
    bio: String,
    photoUrl: Uri?,
    sessionManager: SessionManager,
    onSave: (String, String) -> Unit,
    onComplete: () -> Unit
) {
    val profileUpdates = UserProfileChangeRequest.Builder()
        .setDisplayName(name)
        .setPhotoUri(photoUrl)
        .build()

    user.updateProfile(profileUpdates)
        .addOnCompleteListener { task ->
            if (task.isSuccessful) {
                sessionManager.saveUserName(name)
                sessionManager.saveUserBio(bio)
                sessionManager.saveUserPhotoUrl(photoUrl?.toString())
                onSave(name, bio)
            }
            onComplete()
        }
}
