# 🔍 Intégration API Google Books - ReadWise

## ✅ Fichiers créés

### 1. **Modèles de données** (`GoogleBooksModels.kt`)

- `GoogleBooksResponse` : Réponse de l'API
- `GoogleBookItem` : Un livre Google Books
- `VolumeInfo` : Informations détaillées
- `ImageLinks` : URLs des images
- `IndustryIdentifier` : ISBN
- **Fonction helper** : `toBook()` pour convertir en `Book`

### 2. **Interface API** (`GoogleBooksApi.kt`)

- `searchBooks(query)` : Recherche par texte
- `searchByISBN(isbn)` : Recherche par ISBN

### 3. **Client Retrofit** (`GoogleBooksClient.kt`)

- Base URL : `https://www.googleapis.com/books/v1/`
- Pas de clé API nécessaire pour les recherches basiques

### 4. **Repository** (`GoogleBooksRepository.kt`)

- `searchBooks(query)` : Recherche de livres
- `searchByISBN(isbn)` : Recherche par ISBN
- Retourne des objets `Book` compatibles avec votre app

---

## 🔧 Intégration dans DiscoveryScreen

### Étape 1 : Ajouter le repository

Dans `DiscoveryScreen.kt`, ajoutez après la ligne 48 :

```kotlin
val googleBooksRepository = remember { GoogleBooksRepository() }
```

### Étape 2 : Modifier la logique de recherche

Remplacez le `LaunchedEffect(searchQuery)` (lignes ~95-108) par :

```kotlin
// Search logic avec Google Books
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
```

---

## 📚 Ajouter un livre depuis Google Books

### Dans le Bottom Sheet (BookDetailsBottomSheet)

Trouvez la fonction `addBook` (ligne ~650) et modifiez-la :

```kotlin
val addBook = {
    isAddingBook = true
    addBookMessage = null
    val userId = sessionManager.getUserId()

    if (userId != null && selectedBook != null) {
        scope.launch {
            val result = repository.addBook(
                userId = userId,
                title = selectedBook!!.title,
                author = selectedBook!!.author,
                isbn = selectedBook!!.isbn,
                coverUrl = selectedBook!!.cover_url,
                pageCount = selectedBook!!.page_count,
                genre = selectedBook!!.genre,
                status = "to_read"
            )

            isAddingBook = false

            result.onSuccess {
                addBookMessage = "✓ Livre ajouté à votre bibliothèque !"
                scope.launch {
                    kotlinx.coroutines.delay(2000)
                    showBookDetails = false
                    selectedBook = null
                }
            }.onFailure {
                addBookMessage = "Erreur: ${it.message}"
            }
        }
    }
}
```

---

## 🎯 Fonctionnalités disponibles

### Recherche Google Books

- ✅ Recherche par titre, auteur, mot-clé
- ✅ Résultats en français prioritaires
- ✅ Maximum 20 résultats
- ✅ Images de couverture
- ✅ Informations complètes (ISBN, pages, genre, description)

### Ajout à la bibliothèque

- ✅ Cliquer sur un livre dans les résultats
- ✅ Voir les détails dans le bottom sheet
- ✅ Bouton "Ajouter à ma bibliothèque"
- ✅ Sauvegarde dans Firestore
- ✅ Message de confirmation

---

## 📝 Exemple d'utilisation

1. **Rechercher** : Tapez "Harry Potter" dans la barre de recherche
2. **Résultats** : Liste de livres Google Books s'affiche
3. **Détails** : Cliquez sur un livre pour voir les détails
4. **Ajouter** : Cliquez sur "Ajouter à ma bibliothèque"
5. **Confirmation** : Message de succès et fermeture automatique

---

## 🔒 Pas de clé API nécessaire

L'API Google Books permet **1000 requêtes/jour** sans clé API pour les recherches basiques.

Si vous voulez plus de requêtes ou des fonctionnalités avancées :

1. Allez sur [Google Cloud Console](https://console.cloud.google.com/)
2. Créez un projet
3. Activez "Books API"
4. Générez une clé API
5. Ajoutez `@Query("key") apiKey: String` dans `GoogleBooksApi.kt`

---

## ✨ Avantages

- 📚 **Catalogue immense** : Des millions de livres
- 🌍 **Multilingue** : Livres en français, anglais, etc.
- 📖 **Informations riches** : Couvertures, descriptions, ISBN
- 🆓 **Gratuit** : Pas de coût pour usage basique
- ⚡ **Rapide** : API performante de Google

---

## 🚀 Prochaines étapes

1. **Tester** la recherche dans l'app
2. **Ajouter** des livres depuis Google Books
3. **Améliorer** l'UI du bottom sheet
4. **Ajouter** la recherche par ISBN dans AddBookScreen

**L'intégration Google Books est prête !** 🎉
