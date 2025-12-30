# 🔐 Guide de Gestion des Erreurs - Authentification

## 📱 Messages d'Erreur Implémentés

### **LoginScreen (Connexion)**

#### Validation Côté Client

- ❌ **Email vide** : "Veuillez entrer votre email"
- ❌ **Email invalide** : "Format d'email invalide"
- ❌ **Mot de passe vide** : "Veuillez entrer votre mot de passe"
- ❌ **Mot de passe trop court** : "Le mot de passe doit contenir au moins 6 caractères"

#### Erreurs Serveur (HTTP)

- **400** : "Veuillez remplir tous les champs"
- **401** : "Email ou mot de passe incorrect"
- **404** : "Compte introuvable"
- **500** : "Erreur serveur. Veuillez réessayer plus tard"

#### Erreurs Réseau

- **Timeout** : "Délai d'attente dépassé. Vérifiez votre connexion"
- **Connexion refusée** : "Impossible de se connecter au serveur. Vérifiez que le backend est démarré"

---

### **RegisterScreen (Inscription)**

#### Validation Côté Client

- ❌ **Nom vide** : "Veuillez entrer votre nom complet"
- ❌ **Nom trop court** : "Le nom doit contenir au moins 3 caractères"
- ❌ **Email vide** : "Veuillez entrer votre email"
- ❌ **Email invalide** : "Format d'email invalide"
- ❌ **Mot de passe vide** : "Veuillez entrer un mot de passe"
- ❌ **Mot de passe trop court** : "Le mot de passe doit contenir au moins 6 caractères"
- ❌ **Confirmation vide** : "Veuillez confirmer votre mot de passe"
- ❌ **Mots de passe différents** : "Les mots de passe ne correspondent pas"
- ❌ **Conditions non acceptées** : "Veuillez accepter les conditions d'utilisation"

#### Erreurs Serveur (HTTP)

- **400** : "Veuillez remplir tous les champs correctement"
- **409** : "Cet email est déjà utilisé. Veuillez vous connecter ou utiliser un autre email"
- **422** : "Format d'email invalide"
- **500** : "Erreur serveur. Veuillez réessayer plus tard"

#### Erreurs Réseau

- **Timeout** : "Délai d'attente dépassé. Vérifiez votre connexion"
- **Connexion refusée** : "Impossible de se connecter au serveur. Vérifiez que le backend est démarré"

---

## 🎯 Cas d'Usage Couverts

### ✅ Scénarios de Succès

1. **Inscription réussie** → Navigation vers l'écran d'accueil
2. **Connexion réussie** → Navigation vers l'écran d'accueil
3. **Token JWT généré** → Stockage pour les futures requêtes

### ❌ Scénarios d'Erreur

#### 1. **Champs Vides**

```
Utilisateur : Clique sur "Se connecter" sans remplir les champs
Résultat : Message spécifique pour chaque champ manquant
```

#### 2. **Format Invalide**

```
Email : "test@" (invalide)
Résultat : "Format d'email invalide"
```

#### 3. **Email Déjà Utilisé**

```
Inscription avec : amine@example.com (déjà existant)
Résultat : "Cet email est déjà utilisé. Veuillez vous connecter ou utiliser un autre email"
```

#### 4. **Identifiants Incorrects**

```
Email : test@example.com
Mot de passe : mauvais_mdp
Résultat : "Email ou mot de passe incorrect"
```

#### 5. **Backend Non Démarré**

```
Backend : Arrêté
Résultat : "Impossible de se connecter au serveur. Vérifiez que le backend est démarré"
```

#### 6. **Connexion Internet Lente**

```
Timeout après 30 secondes
Résultat : "Délai d'attente dépassé. Vérifiez votre connexion"
```

---

## 🛠️ Améliorations Techniques

### AuthRepository

- ✅ Gestion des exceptions HTTP avec `HttpException`
- ✅ Gestion des timeouts avec `SocketTimeoutException`
- ✅ Gestion des erreurs réseau avec `IOException`
- ✅ Messages personnalisés pour chaque code HTTP

### Validation Côté Client

- ✅ Validation d'email avec `Patterns.EMAIL_ADDRESS`
- ✅ Vérification de longueur minimale (nom, mot de passe)
- ✅ Comparaison des mots de passe
- ✅ Trim automatique des espaces (email, nom)

### UI/UX

- ✅ Affichage des erreurs en rouge sous les champs
- ✅ Indicateur de chargement (CircularProgressIndicator)
- ✅ Désactivation du bouton pendant le chargement
- ✅ Messages clairs et en français

---

## 📝 Exemple de Flux Utilisateur

### Inscription Réussie

1. Utilisateur remplit : Nom, Email, Mot de passe, Confirmation
2. Accepte les conditions
3. Clique sur "S'inscrire"
4. ⏳ Indicateur de chargement
5. ✅ Compte créé → Navigation vers l'accueil

### Inscription Échouée (Email Existant)

1. Utilisateur remplit : amine@example.com (déjà utilisé)
2. Clique sur "S'inscrire"
3. ⏳ Indicateur de chargement
4. ❌ Message : "Cet email est déjà utilisé. Veuillez vous connecter ou utiliser un autre email"
5. Utilisateur peut cliquer sur "Se connecter"

---

## 🔄 Prochaines Améliorations Possibles

- [ ] Stockage du token JWT dans SharedPreferences
- [ ] Gestion de la session utilisateur
- [ ] Bouton "Mot de passe oublié"
- [ ] Validation en temps réel (pendant la saisie)
- [ ] Indicateur de force du mot de passe
- [ ] Authentification biométrique
- [ ] Connexion avec Google/Facebook
