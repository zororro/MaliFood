# MaliFood

Application Android unique pour découvrir des plats, commander et suivre une livraison de repas au Mali (d'abord à Bamako, prix en FCFA).

## Public visé
- **Clients** : découvrir des plats et des restaurants, gérer un panier et des favoris, passer commande et suivre la livraison.
- **Restaurateurs** : un client peut demander à devenir restaurateur. Après approbation, il gère son restaurant dans la **même application**, avec le **même compte**.

## État actuel du projet
Les **étapes 1 (socle)**, **2 (découverte)**, **3 (panier)**, **4 (serveur Supabase)** et **5 (comptes, profil et adresses)** sont terminées :
- Structure de dossiers `core`, `data`, `feature` en place.
- Thème clair centralisé `MaliFoodTheme` (palette verte, fond crème, cartes blanches).
- Barre de navigation inférieure à 4 onglets : **Accueil**, **Panier**, **Favoris**, **Profil** (avec pastille du nombre d'articles sur l'onglet Panier).
- Composants communs d'état : chargement (`LoadingState`), écran vide (`EmptyState`), erreur avec bouton « Réessayer » (`ErrorState`).
- **Catalogue lu depuis Supabase** : les catégories, restaurants et plats sont lus en lecture seule depuis PostgreSQL / Postgrest (`supabase-kt`), avec contrôle d'accès par **Row Level Security (RLS)**. Les photos sont encore des ressources locales (`drawable-nodpi`).
- **Comptes, profil et adresses** : écrans **Bienvenue**, **Créer un compte** et **Se connecter** (e-mail et mot de passe, sans barre du bas) ; onglet **Profil** (nom, e-mail, téléphone, **Mes informations**, **Mes adresses**, **Se déconnecter** avec confirmation vidant profil en mémoire, panier et favoris) ; gestion complète des adresses de livraison (ajout, modification, suppression avec confirmation, choix d'une seule adresse principale via la fonction SQL transactionnelle `set_default_address`).
- **Accueil** : en-tête (logo, MaliFood, Bamako), barre de recherche, catégories horizontales avec filtrage (« Tout » + 6 catégories), grandes cartes de plats avec photo, prix en FCFA, restaurant et quartier, note étoile dorée, compteur de « j'aime » et badge « Indisponible ».
- **Recherche** : insensible aux majuscules et aux accents (`braise` trouve `braisé`), suggestions pendant la saisie (plats et restaurants), résultats avec prix, note et disponibilité, état « Aucun résultat ».
- **Fiche restaurant et menu** : photo de couverture, description, adresse et quartier, horaires, `Numéro de démonstration`, note et avis, bouton **Suivre / Suivi**, menu en cartes avec disponibilité et bouton **Ajouter au panier** (désactivé si indisponible).
- **Favoris** : bouton cœur synchronisé sur l'accueil, la recherche, le menu restaurant et l'onglet Favoris (distinct du compteur de « j'aime »), bouton **Tout supprimer** avec boîte de confirmation, mention **Indisponible** sur les plats concernés.
- **Panier** : un seul restaurant par panier (boîte de confirmation avant de vider et remplacer), quantités `−` (désactivé à `1`) et `+`, suppression d'une ligne, **Vider le panier** avec confirmation, calcul du sous-total, des frais de livraison (`500 FCFA` si non vide) et du total en FCFA ; le bouton **Passer la commande** affiche un message indiquant que la commande arrivera dans une prochaine version. Sur écran de faible hauteur (paysage ou petit écran), l'en-tête, les articles et le résumé défilent ensemble pour rester accessibles.

Limitations actuelles :
- **Panier, favoris et état « Suivre » sont encore conservés uniquement en mémoire** : ils sont perdus à la fermeture de l'application (et vidés à la déconnexion).
- **Comptes non vérifiés pour la démonstration** : l'option **Confirm email** est désactivée dans Supabase (e-mails non vérifiés) ; le numéro de téléphone est obligatoire dans le profil mais non vérifié. Connexion par SMS prévue plus tard.
- Il n'y a **pas encore de commande ni d'espace restaurateur**.
- La lecture du catalogue nécessite une connexion Internet (en cas d'absence de réseau ou d'erreur serveur, un écran d'erreur avec **Réessayer** s'affiche, sans retour silencieux aux données fictives).
- Les images des plats restent stockées localement dans l'application (pas encore dans Supabase Storage).

## Captures d'écran (étapes 2 et 3)
| Accueil | Recherche | Fiche restaurant | Favoris | Panier |
|---|---|---|---|---|
| ![Accueil](docs/captures/accueil.png) | ![Recherche](docs/captures/recherche.png) | ![Fiche restaurant](docs/captures/restaurant.png) | ![Favoris](docs/captures/favoris.png) | ![Panier](docs/captures/panier.png) |

## Technologies

### Utilisées aujourd'hui
- **Kotlin** (`2.2.10`) et **Jetpack Compose** (BOM `2026.02.01`)
- **Material 3** et **Material Icons Core** (icônes standard)
- **Navigation Compose** (`2.10.2`)
- **Lifecycle ViewModel Compose** (`2.11.1`)
- **Supabase (`supabase-kt`)** : BOM `3.2.2`, `postgrest-kt` (catalogue, profils, adresses) et `auth-kt` (authentification et session)
- **Ktor Client Android** (`3.2.2`) et **kotlinx-serialization-json** (`1.9.0`)
- **Gradle / AGP** (`9.5.3`), Java `11`, `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`

### Prévues pour les prochaines étapes (non installées)
- **Coil** pour le chargement des images distantes
- **Supabase Storage** (stockage distant et documents privés)
- Architecture **MVVM** en couches (Écran → ViewModel → Repository → source de données), avec injection de dépendances manuelle au début

## Configuration Supabase (base de données et clés locales)

### 1. Exécuter les fichiers SQL dans Supabase, dans l'ordre
1. Ouvre ton projet dans le tableau de bord Supabase → **SQL Editor → New query**.
2. Exécute ces scripts **un par un, dans cet ordre** (copier-coller tout le contenu puis cliquer sur **Run**) :
   1. [`supabase/migrations/001_catalogue.sql`](supabase/migrations/001_catalogue.sql) : tables `categories`, `restaurants`, `dishes` (RLS en lecture seule).
   2. [`supabase/seed.sql`](supabase/seed.sql) : données de démonstration (6 catégories, 2 restaurants, 7 plats ; relançable sans doublons).
   3. [`supabase/migrations/002_comptes.sql`](supabase/migrations/002_comptes.sql) : tables `profiles` et `addresses`, déclencheur `on_auth_user_created`, RLS et droits par colonne (`anon` sans droit).
   4. [`supabase/migrations/003_adresses.sql`](supabase/migrations/003_adresses.sql) : fonction transactionnelle `set_default_address` (changement d'adresse principale sans erreur de doublon).
3. Pour la démonstration, dans **Authentication → Sign In / Providers → Email**, désactive **Confirm email** et clique sur **Save** (les e-mails ne sont donc pas vérifiés).

Les requêtes de vérification (lignes, RLS, règles, droits de table/colonne et fonction RPC) sont détaillées dans [`supabase/README.md`](supabase/README.md).

### 2. Renseigner `local.properties` (sans jamais le commiter)
`local.properties` est ignoré par Git. Ajoute à la racine du projet les deux lignes suivantes avec les valeurs de ton projet Supabase (**n'utilise jamais de clé secrète ni `service_role`**) :

```properties
SUPABASE_URL=
SUPABASE_PUBLISHABLE_KEY=
```

### 3. Projet Supabase gratuit en pause
> **Attention** : un projet Supabase gratuit peut être mis en pause automatiquement après une période d'inactivité. Pense à le **réactiver depuis le tableau de bord Supabase** avant une démonstration ou un test.

## Installation et lancement (Windows + Android Studio)
1. **Prérequis** : Android Studio récent, JDK 21 (ou celui fourni avec Android Studio), SDK Android installé, et un émulateur ou un téléphone Android (Android 7.0 / API 24 minimum).
2. **Cloner le dépôt** :
   ```powershell
   git clone https://github.com/zororro/MaliFood.git
   cd MaliFood
   ```
3. **Ouvrir le projet** dans Android Studio (**File → Open** puis sélectionner le dossier `MaliFood`).
4. Laisser Android Studio synchroniser Gradle (`local.properties` est généré automatiquement et ignoré par Git), puis ajouter les deux lignes Supabase indiquées ci-dessus.
5. **Lancer l'application** avec le bouton **Run** (icône verte) sur un émulateur ou un téléphone branché en USB.
6. **Vérifier en ligne de commande** (facultatif, depuis PowerShell à la racine) :
   ```powershell
   .\gradlew.bat testDebugUnitTest assembleDebug lintDebug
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
│   └── error/             # Traduction commune des erreurs (CatalogError, AuthError, AccountError)
├── data/                  # Couche données (Supabase pour catalogue/auth/profil/adresses ; panier/favoris en mémoire)
│   ├── model/             # Modèles métier (Category, Restaurant, Dish, CartItem, UserProfile, DeliveryAddress)
│   ├── repository/        # CatalogRepository, AuthRepository, ProfileRepository, AddressRepository, FavoritesRepository, CartRepository
│   └── source/            # SupabaseClientProvider, CatalogDtos, AccountDtos, FakeCatalogDataSource
└── feature/               # Écrans découpés par fonctionnalité
    ├── auth/              # Bienvenue, inscription et connexion (WelcomeScreen, SignUpScreen, SignInScreen, AuthValidation)
    ├── home/              # Accueil (HomeScreen.kt, HomeViewModel.kt)
    ├── search/            # Recherche (SearchScreen.kt, SearchViewModel.kt)
    ├── restaurant/        # Fiche restaurant et menu (RestaurantScreen.kt, RestaurantViewModel.kt)
    ├── cart/              # Panier (CartScreen.kt, CartViewModel.kt)
    ├── order/             # Commande, suivi et historique (à venir)
    ├── favorites/         # Plats favoris (FavoritesScreen.kt, FavoritesViewModel.kt)
    ├── profile/           # Profil, Mes informations, Mes adresses et déconnexion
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
- **Une branche par étape** : `etape-1-socle`, `etape-2-decouverte`, `etape-3-panier`, `etape-4-serveur`, `etape-5-comptes`, etc. Chaque étape est développée et commitée sur sa propre branche avant d'être relue et fusionnée dans `master` après accord.

Le suivi détaillé des tâches et les notes de relais entre sessions sont dans [SUIVI.md](SUIVI.md). Les règles de développement sont dans [AGENTS.md](AGENTS.md).
