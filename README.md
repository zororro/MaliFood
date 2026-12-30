# MaliFood

Application Android unique pour découvrir des plats, commander et suivre une livraison de repas au Mali (d'abord à Bamako, prix en FCFA).

## Public visé
- **Clients** : découvrir des plats et des restaurants, gérer un panier et des favoris, passer commande et suivre la livraison.
- **Restaurateurs** : un client peut demander à devenir restaurateur. Après approbation, il gère son restaurant dans la **même application**, avec le **même compte**.

## État actuel du projet
Seule **l'étape 1 (socle)** est terminée :
- Structure de dossiers `core`, `data`, `feature` en place.
- Thème clair centralisé `MaliFoodTheme` (palette verte, fond crème, cartes blanches).
- Barre de navigation inférieure à 4 onglets : **Accueil**, **Panier**, **Favoris**, **Profil**.
- Composants communs d'état : chargement (`LoadingState`), écran vide (`EmptyState`), erreur avec bouton « Réessayer » (`ErrorState`).

Il n'y a **encore ni données, ni compte utilisateur, ni recherche, ni commande, ni serveur Supabase**. Les écrans Accueil et Profil affichent seulement leur titre ; Panier et Favoris affichent `EmptyState`.

## Technologies

### Utilisées aujourd'hui
- **Kotlin** (`2.2.10`) et **Jetpack Compose** (BOM `2026.02.01`)
- **Material 3** et **Material Icons Core** (icônes standard)
- **Navigation Compose** (`2.10.2`)
- **Gradle / AGP** (`9.5.3`), Java `11`, `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`

### Prévues pour les prochaines étapes (non installées)
- **Coil** pour le chargement des images
- **Supabase** avec **supabase-kt** (base Postgres, Auth, Storage, règles de sécurité Row Level Security)
- Architecture **MVVM** en couches (Écran → ViewModel → Repository → source de données), avec injection de dépendances manuelle au début

## Installation et lancement (Windows + Android Studio)
1. **Prérequis** : Android Studio récent, JDK 21 (ou celui fourni avec Android Studio), SDK Android installé, et un émulateur ou un téléphone Android (Android 7.0 / API 24 minimum).
2. **Cloner le dépôt** :
   ```powershell
   git clone https://github.com/zororro/MaliFood.git
   cd MaliFood
   ```
3. **Ouvrir le projet** dans Android Studio (**File → Open** puis sélectionner le dossier `MaliFood`).
4. Laisser Android Studio synchroniser Gradle (`local.properties` est généré automatiquement et ignoré par Git).
5. **Lancer l'application** avec le bouton **Run** (icône verte) sur un émulateur ou un téléphone branché en USB.
6. **Compiler en ligne de commande** (facultatif, depuis PowerShell à la racine) :
   ```powershell
   .\gradlew.bat assembleDebug
   ```
   Pour lancer aussi l'analyse statique :
   ```powershell
   .\gradlew.bat lintDebug
   ```

## Structure des dossiers
Le code source se trouve dans `app/src/main/java/com/malifood/app/` :

```text
com.malifood.app/
├── MainActivity.kt        # Point d'entrée : MaliFoodTheme + MaliFoodNavigation
├── core/                  # Éléments transverses partagés
│   ├── theme/             # Couleurs (Color.kt), thème (Theme.kt), typographie (Type.kt)
│   ├── components/        # Composants réutilisables (LoadingState, EmptyState, ErrorState)
│   ├── navigation/        # Routes (Destinations.kt) et barre inférieure (MaliFoodNavigation.kt)
│   └── error/             # Gestion commune des erreurs (à venir)
├── data/                  # Couche données (à venir)
│   ├── model/             # Modèles métier (plat, restaurant, commande)
│   ├── repository/        # Accès aux données utilisé par les ViewModels
│   └── source/            # Sources fictives, puis Supabase
└── feature/               # Écrans découpés par fonctionnalité
    ├── auth/              # Inscription et connexion (à venir)
    ├── home/              # Accueil (HomeScreen.kt)
    ├── search/            # Recherche (à venir)
    ├── restaurant/        # Fiche restaurant et menu côté client (à venir)
    ├── cart/              # Panier (CartScreen.kt)
    ├── order/             # Commande, suivi et historique (à venir)
    ├── favorites/         # Plats favoris (FavoritesScreen.kt)
    ├── profile/           # Profil client (ProfileScreen.kt)
    ├── candidature/       # Demande pour devenir restaurateur (à venir)
    └── owner/             # Espace du restaurateur approuvé (à venir)
```

## Étapes du projet
| Étape | Contenu | Validée quand |
|---|---|---|
| 1 | Projet, thème, navigation à 4 onglets | L'application démarre et navigue |
| 2 | Accueil, recherche, restaurant, menu, favoris (données fictives) | Parcours de découverte complet |
| 3 | Panier et quantités | Totaux corrects |
| 4 | Base Supabase, règles d'accès, données de démonstration | Les écrans lisent le serveur |
| 5 | Inscription, connexion, profil, adresses | La session reste ouverte |
| 6 | Commande, suivi, historique (statuts changés à la main dans Supabase) | Pas de doublon |
| 7 | Candidature, documents, validation minimale dans Supabase | Droits seulement après approbation |
| 8 | Espace restaurateur : plats et commandes | Données isolées par restaurant |
| 9 | Tests, README, captures d'écran | Scénarios du §16 réussis (hors paiements) |
| 10 | Ventes, clients, notifications, avis, Mobile Money, administration | Étape par étape |

## Branches Git
- **`master`** : branche principale stable contenant l'état validé du projet.
- **Une branche par étape** : `etape-1-socle`, puis `etape-2-decouverte`, etc. Chaque étape est développée et commitée sur sa propre branche avant d'être relue et fusionnée dans `master` après accord.

Le suivi détaillé des tâches et les notes de relais entre sessions sont dans [SUIVI.md](SUIVI.md). Les règles de développement sont dans [AGENTS.md](AGENTS.md).
