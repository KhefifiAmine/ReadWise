# 📚 Gestion de Bibliothèque - ReadWise

## Vue d'ensemble

L'application ReadWise offre une gestion complète de votre bibliothèque personnelle de livres avec Firebase Firestore comme base de données.

---

## 🎯 Fonctionnalités principales

### 1. **Ajouter un livre** 📖

**Écran :** `AddBookScreen.kt`

**Informations saisies :**

- ✅ Titre (obligatoire)
- ✅ Auteur (obligatoire)
- ✅ ISBN (optionnel)
- ✅ URL de couverture (optionnel)
- ✅ Nombre de pages (optionnel)
- ✅ Genre (optionnel)
- ✅ Statut initial : À lire / En cours / Terminé

**Code clé :**

```kotlin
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
```

**Validation :**

- Le titre doit contenir au moins 2 caractères
- L'auteur doit contenir au moins 2 caractères

---

### 2. **Afficher la bibliothèque** 📚

**Écran :** `LibraryScreen.kt`

**Fonctionnalités :**

- Affichage de tous les livres de l'utilisateur
- Tri par date d'ajout (les plus récents en premier)
- Compteur de livres
- Grille responsive avec cartes

**Filtres disponibles :**

- 🔵 **Tous** : Affiche tous les livres
- 📖 **En cours** : Livres avec `status = "reading"`
- ✅ **Terminés** : Livres avec `status = "completed"`
- 📌 **À lire** : Livres avec `status = "to_read"`

**Code clé :**

```kotlin
val result = repository.getUserBooks(userId)
```

**Affichage :**

- Couverture du livre (ou initiales si pas d'image)
- Titre et auteur
- Barre de progression (pour livres en cours)
- Badge de statut
- Note (étoiles)

---

### 3. **Modifier un livre** ✏️

**Écran :** `EditBookScreen.kt`

**Informations modifiables :**

- ✅ Titre
- ✅ Auteur
- ✅ Genre (menu déroulant avec 17 genres)
- ✅ Nombre total de pages
- ✅ Page actuelle
- ✅ Statut (À lire / En cours / Terminé)
- ✅ Note (0 à 5 étoiles)
- ✅ Avis personnel

**Fonctionnalité automatique :**
🎯 **Passage automatique à "Terminé"** quand `page_actuelle >= total_pages`

**Code clé :**

```kotlin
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
```

**Genres disponibles :**

- Fiction
- Science-Fiction
- Fantasy
- Romance
- Thriller
- Policier
- Horreur
- Biographie
- Histoire
- Philosophie
- Science
- Développement personnel
- Jeunesse
- Bande dessinée
- Poésie
- Théâtre
- Autre

---

### 4. **Voir les détails d'un livre** 🔍

**Écran :** `BookDetailScreen.kt`

**Informations affichées :**

- Couverture
- Titre et auteur
- Genre
- Nombre de pages
- Page actuelle / Total
- Barre de progression
- Note (étoiles)
- Avis personnel
- Date de début
- Date de fin (si terminé)

**Actions disponibles :**

- Modifier le livre (bouton en haut à droite)
- Retour à la bibliothèque

**Code clé :**

```kotlin
val result = repository.getBookDetails(userId, bookId)
```

---

### 5. **Supprimer un livre** 🗑️

**Depuis :** `LibraryScreen.kt`

**Fonctionnement :**

- Bouton de suppression sur chaque carte de livre
- Confirmation avant suppression (dialogue)
- Suppression définitive de Firestore

**Code clé :**

```kotlin
val result = repository.deleteUserBook(userId, bookId)
```

**Message de confirmation :**

```
Êtes-vous sûr de vouloir supprimer ce livre ?
Cette action est irréversible.
```

---

## 🔥 Architecture Firebase

### Structure Firestore

```
users/
  └── {userId}/
      └── books/
          └── {bookId}/
              ├── title: String
              ├── author: String
              ├── isbn: String?
              ├── cover_url: String?
              ├── page_count: Int?
              ├── genre: String?
              ├── status: String
              ├── current_page: Int
              ├── rating: Float?
              ├── review: String?
              ├── added_at: Timestamp
              └── updated_at: Timestamp
```

### Repository : `FirebaseRepository.kt`

**Méthodes disponibles :**

```kotlin
// CRUD de base
suspend fun getUserBooks(userId: String): Result<List<Book>>
suspend fun addBook(userId: String, ...): Result<String>
suspend fun updateBook(userId: String, bookId: String, ...): Result<String>
suspend fun deleteUserBook(userId: String, bookId: String): Result<Unit>
suspend fun getBookDetails(userId: String, bookId: String): Result<BookDetail>

// Fonctionnalités avancées
suspend fun getCurrentlyReading(userId: String): Result<List<Book>>
suspend fun searchBooks(userId: String, query: String): Result<List<Book>>
suspend fun getRecommendations(userId: String): Result<List<Book>>
suspend fun getTrending(): Result<List<Book>>

// Temps réel
fun observeUserBooks(userId: String): Flow<List<Book>>
```

---

## 📊 Statistiques

**Écran :** `StatsScreen.kt`

**Calculées automatiquement :**

- 📚 Nombre total de livres
- 📖 Livres en cours de lecture
- ✅ Livres terminés
- 📌 Livres à lire
- 📄 Total de pages lues
- ⏱️ Temps de lecture estimé (1.5 min/page)
- ⭐ Note moyenne

**Code clé :**

```kotlin
val totalBooks = books.size
val booksReading = books.count { it.status == "reading" }
val booksCompleted = books.count { it.status == "completed" }
val booksToRead = books.count { it.status == "to_read" }

val totalPagesRead = books.sumOf { book ->
    when (book.status) {
        "completed" -> book.page_count ?: 0
        "reading" -> book.current_page ?: 0
        else -> 0
    }
}

val totalReadingTimeHours = (totalPagesRead * 1.5) / 60.0

val ratings = books.mapNotNull { it.rating }.filter { it > 0 }
val avgRating = if (ratings.isNotEmpty()) ratings.average() else 0.0
```

---

## 🎨 Interface utilisateur

### Composants réutilisables

**1. Carte de livre (`LibraryBookCard`)**

```kotlin
@Composable
fun LibraryBookCard(
    book: Book,
    onClick: () -> Unit,
    onDelete: () -> Unit
)
```

**2. État vide (`EmptyLibraryState`)**

```kotlin
@Composable
fun EmptyLibraryState(modifier: Modifier = Modifier)
```

**3. Filtres (`FilterChips`)**

```kotlin
@Composable
fun FilterChips(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit
)
```

---

## 🔒 Sécurité

### Règles Firestore recommandées

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/books/{bookId} {
      // L'utilisateur ne peut accéder qu'à ses propres livres
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

---

## ✨ Fonctionnalités bonus

### 1. Mode hors ligne

- Firestore met automatiquement en cache les données
- L'application fonctionne sans connexion internet
- Synchronisation automatique au retour de la connexion

### 2. Temps réel

- Les modifications sont synchronisées instantanément
- Utilisation de `Flow` pour observer les changements

### 3. Recherche

- Recherche par titre, auteur ou genre
- Filtrage côté client pour éviter les index complexes

---

## 🚀 Utilisation

### Ajouter un livre

1. Cliquez sur le bouton **"+"** (FAB)
2. Remplissez les informations
3. Sélectionnez le statut initial
4. Cliquez sur **"Ajouter"**

### Modifier un livre

1. Ouvrez les détails du livre
2. Cliquez sur l'icône **"Modifier"** (en haut à droite)
3. Modifiez les informations souhaitées
4. Cliquez sur **"Enregistrer"**

### Supprimer un livre

1. Dans la bibliothèque, cliquez sur l'icône **"Poubelle"**
2. Confirmez la suppression

### Filtrer les livres

1. Dans la bibliothèque, cliquez sur un filtre (Tous, En cours, Terminés, À lire)
2. La liste se met à jour automatiquement

---

## 📝 Notes techniques

### Tri des résultats

Pour éviter les index Firestore complexes, le tri est effectué côté client :

```kotlin
val books = snapshot.documents.sortedByDescending {
    it.getTimestamp("added_at")
}.mapNotNull { doc ->
    doc.toObject(Book::class.java)?.copy(id = doc.id.toIntOrNull() ?: 0)
}
```

### Gestion des erreurs

Toutes les opérations retournent un `Result<T>` pour une gestion propre des erreurs :

```kotlin
result.onSuccess { books ->
    // Succès
}.onFailure { error ->
    // Erreur
}
```

---

## 🎯 Améliorations futures possibles

1. **Import de livres** via API Google Books
2. **Partage de bibliothèque** avec d'autres utilisateurs
3. **Objectifs de lecture** (ex: 50 livres par an)
4. **Statistiques avancées** (graphiques, tendances)
5. **Collections personnalisées** (ex: "Mes favoris", "À offrir")
6. **Export de données** (CSV, PDF)
7. **Rappels de lecture**
8. **Intégration réseaux sociaux**

---

**Dernière mise à jour :** 30 novembre 2025
**Version :** 2.0 (Firebase)
