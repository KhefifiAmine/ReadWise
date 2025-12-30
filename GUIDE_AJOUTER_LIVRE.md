# 📚 Guide d'Utilisation - Ajouter un Livre

## 🎯 Comment accéder au formulaire d'ajout de livre

### **Méthode 1 : Depuis la Bibliothèque (LibraryScreen)**

1. **Ouvrez l'application ReadWise**
2. **Naviguez vers l'onglet "Bibliothèque"** (icône de livre en bas)
3. **Cliquez sur le bouton "Ajouter"** (bouton flottant orange/bleu en bas à droite)
4. **Le formulaire d'ajout s'ouvre !**

---

## 📝 Remplir le Formulaire

### **Champs Obligatoires** ⭐

- **Titre du livre** : Le titre complet (min 2 caractères)
- **Auteur** : Le nom de l'auteur (min 2 caractères)

### **Champs Optionnels**

- **ISBN** : Le code ISBN du livre
- **Genre** : Ex: Science-Fiction, Romance, Thriller...
- **Nombre de pages** : Nombre total de pages
- **URL de la couverture** : Lien vers l'image de couverture

### **Statut du Livre**

Choisissez parmi :

- 📋 **À lire** : Vous prévoyez de le lire
- 📖 **En cours** : Vous êtes en train de le lire
- ✅ **Terminé** : Vous avez fini de le lire

---

## ✅ Ajouter le Livre

1. **Remplissez au minimum le titre et l'auteur**
2. **Sélectionnez le statut** (par défaut : "À lire")
3. **Cliquez sur "Ajouter à ma bibliothèque"**
4. **Un message de succès s'affiche** : "✓ Livre ajouté avec succès à votre bibliothèque"
5. **Vous revenez automatiquement** à la bibliothèque
6. **Votre livre apparaît** dans la liste !

---

## 🎨 Messages que Vous Pouvez Voir

### **Succès** ✓

- Message vert : "✓ Livre ajouté avec succès à votre bibliothèque"
- Retour automatique après 1.5 secondes

### **Erreurs Possibles** ❌

- "Le titre est obligatoire"
- "L'auteur est obligatoire"
- "Le titre doit contenir au moins 2 caractères"
- "Ce livre est déjà dans votre bibliothèque"
- "Impossible de se connecter au serveur"

---

## 🔍 Exemple Complet

```
Titre : Dune
Auteur : Frank Herbert
ISBN : 9780441172719
Genre : Science-Fiction
Pages : 688
Statut : À lire
```

**Cliquez sur "Ajouter à ma bibliothèque"**
→ ✓ Succès !
→ Le livre apparaît dans votre bibliothèque avec un badge orange "À lire"

---

## 🚀 Conseils

1. **Minimum requis** : Seuls le titre et l'auteur sont obligatoires
2. **ISBN utile** : Permet d'éviter les doublons
3. **URL couverture** : Rend votre bibliothèque plus belle
4. **Statut** : Choisissez "En cours" si vous commencez immédiatement

---

## ❓ Problèmes Courants

### **Le bouton "Ajouter" ne fait rien**

- Vérifiez que vous êtes connecté
- Vérifiez que le backend est démarré

### **Message "Ce livre est déjà dans votre bibliothèque"**

- Le livre existe déjà avec le même titre et auteur
- Allez dans votre bibliothèque pour le voir

### **Le livre n'apparaît pas**

- Actualisez la page (fermez et rouvrez l'onglet Bibliothèque)
- Vérifiez le filtre sélectionné (Tous, En cours, etc.)

---

## 📱 Captures d'Écran du Flux

1. **Bibliothèque** → Bouton "Ajouter" (FAB en bas à droite)
2. **Formulaire** → Remplir les champs
3. **Bouton** → "Ajouter à ma bibliothèque"
4. **Message** → Snackbar vert de succès
5. **Retour** → Bibliothèque avec le nouveau livre

Profitez de votre lecture ! 📚✨
