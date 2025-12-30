# 🧪 Guide de Test - StatsScreen Dynamique

## 📋 Prérequis

Avant de tester, assurez-vous que :

1. ✅ Le backend Node.js est démarré (`npm run dev`)
2. ✅ La base de données MySQL est configurée et accessible
3. ✅ Le fichier `.env` contient les bonnes informations
4. ✅ La table `readwise_db` existe avec le schéma importé

---

## 🧪 **Étapes de Test**

### **Étape 1 : Créer un Compte de Test**

1. **Lancez l'application Android**
2. **Cliquez sur "S'inscrire"**
3. **Remplissez le formulaire :**
   - Nom : `Test User`
   - Email : `test@example.com`
   - Mot de passe : `test123`
   - Confirmer : `test123`
   - ✅ Accepter les conditions
4. **Cliquez sur "S'inscrire"**
5. ✅ Vous devriez être redirigé vers l'écran d'accueil

---

### **Étape 2 : Ajouter des Données de Test dans la Base**

Pour que les statistiques s'affichent, vous devez avoir des données. Exécutez ce SQL dans phpMyAdmin :

```sql
-- Récupérer l'ID de votre utilisateur
SELECT id FROM users WHERE email = 'test@example.com';
-- Notez l'ID (par exemple: 1)

-- Ajouter des livres dans la bibliothèque de l'utilisateur
INSERT INTO user_books (user_id, book_id, status, rating, created_at) VALUES
(1, 1, 'completed', 5, NOW()),
(1, 2, 'completed', 4, NOW()),
(1, 3, 'reading', NULL, NOW()),
(1, 4, 'to_read', NULL, NOW());

-- Ajouter des sessions de lecture
INSERT INTO reading_sessions (user_id, book_id, session_date, pages_read, duration_minutes) VALUES
(1, 1, '2024-11-01', 50, 60),
(1, 1, '2024-11-02', 45, 55),
(1, 2, '2024-11-10', 30, 40),
(1, 2, '2024-11-15', 40, 50),
(1, 3, '2024-11-20', 25, 30),
(1, 3, '2024-11-25', 35, 45);
```

**⚠️ Remplacez `1` par l'ID réel de votre utilisateur !**

---

### **Étape 3 : Tester l'API Backend**

Avant de tester dans l'app, vérifiez que l'API fonctionne :

#### **A. Connectez-vous pour obtenir un token**

```bash
curl -X POST http://localhost:3000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "test123"
  }'
```

**Résultat attendu :**

```json
{
  "success": true,
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "name": "Test User",
    "email": "test@example.com"
  }
}
```

**Copiez le token !**

#### **B. Testez l'endpoint des statistiques**

```bash
curl -X GET http://localhost:3000/api/stats/user/1 \
  -H "Authorization: Bearer VOTRE_TOKEN_ICI"
```

**Résultat attendu :**

```json
{
  "success": true,
  "stats": {
    "user_id": 1,
    "total_books": 4,
    "books_reading": 1,
    "books_completed": 2,
    "books_to_read": 1,
    "total_pages_read": 225,
    "total_reading_time_hours": 4.67,
    "avg_rating": 4.5
  }
}
```

---

### **Étape 4 : Vérifier dans l'Application Android**

**ACTUELLEMENT, LE STATSCREEN N'EST PAS ENCORE CONNECTÉ AU BACKEND.**

Pour le moment, il affiche encore des données statiques. Voulez-vous que je termine l'intégration pour que StatsScreen charge les vraies données ?

---

## ✅ **Checklist de Vérification**

- [ ] Backend démarré et accessible
- [ ] Base de données configurée
- [ ] Compte utilisateur créé
- [ ] Données de test ajoutées (livres, sessions)
- [ ] API testée avec curl (retourne les bonnes stats)
- [ ] StatsScreen mis à jour pour charger les données dynamiques
- [ ] Application Android affiche les vraies statistiques

---

## 🔍 **Comment Savoir si c'est Dynamique ?**

### **Données Statiques (Actuellement) :**

- Livres lus : **12**
- Pages : **3,450**
- Heures : **48h**

### **Données Dynamiques (Après intégration) :**

- Les chiffres correspondent à vos données dans la base
- Si vous ajoutez un livre, les stats changent
- Si vous supprimez des sessions, les stats diminuent

---

## 🚀 **Prochaine Étape**

Voulez-vous que je **termine l'intégration du StatsScreen** pour qu'il charge les vraies données depuis le backend ?

Cela implique :

1. ✅ Mettre à jour StatsScreen pour utiliser StatsRepository
2. ✅ Ajouter un état de chargement
3. ✅ Gérer les erreurs
4. ✅ Afficher les vraies statistiques de l'utilisateur connecté
