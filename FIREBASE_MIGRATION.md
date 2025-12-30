# Migration vers Firebase - État d'avancement

## ✅ Étapes complétées

### 1. Configuration Gradle

- ✅ Ajout de `google-services.json` dans `app/`
- ✅ Mise à jour de `libs.versions.toml` avec les dépendances Firebase
- ✅ Ajout du plugin `google-services` dans `build.gradle.kts` (racine)
- ✅ Application du plugin et ajout des dépendances Firebase dans `app/build.gradle.kts`

### 2. Adaptation de SessionManager

- ✅ Changement de `userId` de `Int` à `String` pour supporter les UIDs Firebase
- ✅ Mise à jour de `isLoggedIn()` pour vérifier `!= null` au lieu de `!= -1`

### 3. Adaptation de BooksRepository

- ✅ Tous les paramètres `userId: Int` changés en `userId: String`

### 4. Adaptation partielle des écrans

- ✅ `LibraryScreen.kt` : Mise à jour des vérifications `userId != -1` → `userId != null`

## 🔄 Étapes en cours / À faire

### 5. Corriger les autres écrans (vérifications userId)

Les fichiers suivants utilisent encore `getUserId()` et doivent être mis à jour pour vérifier `!= null` au lieu de `!= -1`:

- `HomeScreen.kt` (ligne 52)
- `StatsScreen.kt` (ligne 42)
- `ProfileScreen.kt` (ligne 46)
- `LibraryViewModel.kt` (lignes 42, 92)
- `EditBookScreen.kt` (lignes 77, 106)
- `DiscoveryScreen.kt` (ligne 266)
- `BookDetailScreen.kt` (ligne 47)
- `AddBookScreen.kt` (ligne 72)

### 6. Implémenter Firebase Authentication

- Modifier `LoginScreen.kt` pour utiliser `FirebaseAuth.signInWithEmailAndPassword()`
- Modifier `RegisterScreen.kt` pour utiliser `FirebaseAuth.createUserWithEmailAndPassword()`
- Stocker l'UID Firebase dans `SessionManager`

### 7. Créer FirebaseRepository

Créer une nouvelle classe `FirebaseRepository` qui remplacera `BooksRepository` avec :

- Firestore pour stocker les livres (collection `users/{uid}/books`)
- Méthodes équivalentes à `BooksRepository` mais utilisant Firestore

### 8. Migrer les écrans vers FirebaseRepository

Remplacer progressivement l'utilisation de `BooksRepository` par `FirebaseRepository` dans :

- `HomeScreen`
- `LibraryScreen`
- `DiscoveryScreen`
- `BookDetailScreen`
- `AddBookScreen`
- `EditBookScreen`
- etc.

### 9. Structure Firestore proposée

```
users/
  {userId}/
    profile/
      name: string
      email: string
      createdAt: timestamp
    books/
      {bookId}/
        title: string
        author: string
        isbn: string?
        cover_url: string?
        page_count: int?
        genre: string?
        status: string (to_read, reading, completed)
        rating: float?
        current_page: int?
        review: string?
        added_at: timestamp
        updated_at: timestamp
```

### 10. Supprimer l'ancien backend

Une fois la migration terminée :

- Supprimer le dossier `backend/`
- Supprimer Retrofit et les dépendances associées
- Supprimer `RetrofitClient.kt` et `AuthRepository.kt`

## 📝 Notes importantes

- **Synchronisation Gradle** : Vous devez synchroniser le projet dans Android Studio (Sync Now) pour télécharger les dépendances Firebase.
- **Firebase Console** : Activez **Authentication** (Email/Password) et **Firestore Database** dans la console Firebase.
- **Mode hors ligne** : Firebase Firestore offre automatiquement un cache hors ligne.
- **Sécurité** : Il faudra configurer les règles de sécurité Firestore pour protéger les données utilisateur.

## 🎯 Prochaine étape recommandée

Je suggère de continuer avec :

1. **Corriger tous les écrans** pour les vérifications `userId != null`
2. **Implémenter Firebase Auth** dans `LoginScreen` et `RegisterScreen`
3. **Créer `FirebaseRepository`** avec les fonctions de base
4. **Tester l'authentification** et la création de compte

Voulez-vous que je continue avec ces étapes ?
