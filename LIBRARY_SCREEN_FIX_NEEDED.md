# ⚠️ LibraryScreen.kt - Fichier corrompu

Le fichier `LibraryScreen.kt` a été partiellement corrompu lors de la migration.

## 🔧 Action requise

Le fichier doit être restauré manuellement ou réécrit.

## 📝 Changements nécessaires

### Import à changer :

```kotlin
// AVANT
import com.example.readwise.data.repository.BooksRepository

// APRÈS
import com.example.readwise.data.repository.FirebaseRepository
```

### Repository à changer :

```kotlin
// AVANT
val repository = remember { BooksRepository() }

// APRÈS
val repository = remember { FirebaseRepository() }
```

### Fonction loadBooks à modifier :

```kotlin
// AVANT
val userId = sessionManager.getUserId()
val token = sessionManager.getAuthToken()

if (userId != null && token != null) {
    val result = repository.getUserBooks(userId, token)
    // ...
}

// APRÈS
val userId = sessionManager.getUserId()

if (userId != null) {
    val result = repository.getUserBooks(userId) // Plus de token !
    // ...
}
```

### Fonction deleteBook à modifier :

```kotlin
// AVANT
val userId = sessionManager.getUserId()
val token = sessionManager.getAuthToken()

if (userId != null && token != null) {
    val result = repository.deleteUserBook(userId, book.id.toString(), token)
    // ...
}

// APRÈS
val userId = sessionManager.getUserId()

if (userId != null) {
    val result = repository.deleteUserBook(userId, book.id.toString()) // Plus de token !
    // ...
}
```

## 🚀 Solution

Je vais d'abord migrer les autres écrans plus simples, puis revenir à LibraryScreen.
