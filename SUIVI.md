# Suivi du projet MaliFood

Journal partagé entre les agents. À mettre à jour avant et après chaque tâche.

## Où on en est
- Étape : 6
- Tâche en cours : aucune
- Prochaine tâche : 6.2
- Branche : `etape-6-commandes`

## Tâches de l'étape 1
| Tâche | Contenu | Statut |
|---|---|---|
| 1.1 | Créer les dossiers, avec un petit `README.md` dans chacun | Fait |
| 1.2 | Thème : couleurs et polices dans `core/theme` (y déplacer `ui/theme`) | Fait |
| 1.3 | Quatre écrans vides : Accueil, Panier, Favoris, Profil | Fait |
| 1.4 | Barre de navigation reliant les quatre écrans | Fait |
| 1.5 | Composants communs : chargement, liste vide, erreur | Fait |
| 1.6 | Vérification complète et `README.md` du projet | Fait |

## Tâches de l'étape 2
| Tâche | Contenu | Statut |
|---|---|---|
| 2.1 | Modèles, données de démonstration, photos | Fait |
| 2.2 | Accueil : fil des plats et catégories | Fait |
| 2.3 | Recherche | Fait |
| 2.4 | Fiche restaurant et menu | Fait |
| 2.5 | Favoris | Fait |
| 2.6 | Vérification de l'étape 2 | Fait |

## Tâches de l'étape 3
| Tâche | Contenu | Statut |
|---|---|---|
| 3.1 | Logique du panier et bouton « Ajouter » | Fait |
| 3.2 | Écran Panier | Fait |
| 3.3 | Vérification de l'étape 3 | Fait |

## Tâches de l'étape 4
| Tâche | Contenu | Statut |
|---|---|---|
| 4.1 | Tables, règles d'accès, données (SQL) | Fait |
| 4.2 | Connexion de l'application à Supabase (lecture) | Fait |
| 4.3 | Vérification de l'étape 4 | Fait |

## Tâches de l'étape 5
| Tâche | Contenu | Statut |
|---|---|---|
| 5.1 | Profils et adresses (SQL) | Fait |
| 5.2 | Inscription, connexion, déconnexion, session | Fait |
| 5.3 | Profil et adresses dans l'application | Fait |
| 5.4 | Vérification de l'étape 5 | Fait |

## Tâches de l'étape 6
| Tâche | Contenu | Statut |
|---|---|---|
| 6.1 | Commandes (SQL) | Fait |
| 6.2 | Passer la commande depuis le panier | À faire |
| 6.3 | Suivi et historique | À faire |
| 6.4 | Vérification de l'étape 6 | À faire |

Statuts possibles : À faire, En cours, Fait.

## Notes de relais
Une entrée par tâche : date, agent, fichiers touchés, ce qui reste, problèmes.

- **2026-12-30 — Antigravity (Gemini Helium)** : tâche 1.1 terminée sur la branche `etape-1-socle`.
  - Préparation : `AGENTS.md` et `SUIVI.md` extraits de `files.zip` à la racine ; `docs/cahier_des_charges.pdf` et `docs/maquette.png` copiés depuis Downloads ; dépôt Git initialisé (commit `chore: projet initial`) et branche `etape-1-socle` créée.
  - Fichiers créés : 17 `README.md` dans `app/src/main/java/com/malifood/app/` (`core/{theme,components,navigation,error}`, `data/{model,repository,source}`, `feature/{auth,home,search,restaurant,cart,order,favorites,profile,candidature,owner}`).
  - Fichiers non modifiés : `MainActivity.kt`, `ui/theme/`, fichiers Gradle (aucune bibliothèque ajoutée).
  - Vérifications : 17 `README.md` présents et conformes ; `.\gradlew.bat assembleDebug --no-daemon` réussi (`BUILD SUCCESSFUL`).
  - Ce qui reste : tâche 1.2 (thème dans `core/theme`).
  - Problèmes : aucun (à noter que `AGENTS.md` et `SUIVI.md` n'étaient pas seuls dans Downloads, ils ont été pris dans `files.zip` comme prévu ; avertissement mineur de strip sur `libandroidx.graphics.path.so` sans blocage).

- **2026-12-30 — Antigravity (Gemini Helium)** : tâche 1.2 terminée sur la branche `etape-1-socle`.
  - Fichiers touchés : `AGENTS.md` (ajout règle 6 de relais), `SUIVI.md`, déplacement via `git mv` de `Color.kt`, `Theme.kt`, `Type.kt` de `ui/theme/` vers `core/theme/` (paquet `com.malifood.app.core.theme`), suppression du dossier vide `ui/`, mise à jour de l'import dans `MainActivity.kt`.
  - Contenu : palette MaliFood dans `Color.kt` (`VertSombre`, `VertMoyen`, `VertClair`, `Creme`, `Blanc`, `RougeErreur`, `DoreEtoile`, `TexteSombre`) ; `MaliFoodTheme` clair unique dans `Theme.kt` sans thème sombre ni `dynamicColor`, avec `surface` et tous les `surfaceContainer*` en `Blanc` ; `Type.kt` conservé avec `FontFamily.Default`.
  - Vérifications : `.\gradlew.bat assembleDebug` réussi (`BUILD SUCCESSFUL in 51s`). Aucun écran créé, aucun fichier Gradle modifié, aucune bibliothèque ajoutée.
  - Ce qui reste : tâche 1.3 (quatre écrans vides : Accueil, Panier, Favoris, Profil).
  - Problèmes : un premier refus de permission sur `AGENTS.md` (relancé après accord utilisateur).

- **2026-12-30 — Antigravity (Gemini Helium)** : tâche 1.3 terminée sur la branche `etape-1-socle`.
  - Fichiers touchés : `SUIVI.md`, `app/src/main/res/values/strings.xml` (ajout de `title_home`, `title_cart`, `title_favorites`, `title_profile`), `MainActivity.kt` (remplacement de `Greeting` par `HomeScreen` dans `MaliFoodTheme` et `Scaffold` avec `innerPadding`).
  - Fichiers créés : `feature/home/HomeScreen.kt`, `feature/cart/CartScreen.kt`, `feature/favorites/FavoritesScreen.kt`, `feature/profile/ProfileScreen.kt` (chacun avec sa fonction Composable recevant `modifier: Modifier = Modifier` et son `@Preview` avec `MaliFoodTheme` et fond visible).
  - Vérifications : `.\gradlew.bat assembleDebug` réussi (`BUILD SUCCESSFUL in 13s`). Aucune barre de navigation, aucun ViewModel, aucune donnée, aucune bibliothèque ajoutée.
  - Ce qui reste : tâche 1.4 (barre de navigation reliant les quatre écrans).
  - Problèmes : aucun.

- **2026-12-30 — Antigravity (Gemini Helium)** : tâche 1.4 terminée sur la branche `etape-1-socle`.
  - Bibliothèques ajoutées via `gradle/libs.versions.toml` et `app/build.gradle.kts` : `androidx.navigation:navigation-compose:2.10.2` (navigation entre écrans) et `androidx.compose.material:material-icons-core` (icônes standard, version gérée par la BOM Compose).
  - Fichiers créés : `core/navigation/Destinations.kt` (enum `MaliFoodDestination` : `HOME`, `CART`, `FAVORITES`, `PROFILE` avec route, `labelRes`, icônes filled/outlined) et `core/navigation/MaliFoodNavigation.kt` (`Scaffold` + `NavigationBar` + `NavHost`, `launchSingleTop`, `saveState`, `restoreState`, retour vers Accueil, couleurs issues uniquement du thème).
  - Fichiers modifiés : `MainActivity.kt` (appelle uniquement `MaliFoodNavigation()` dans `MaliFoodTheme`), `SUIVI.md`.
  - Vérifications : `.\gradlew.bat assembleDebug` réussi (0 avertissement Kotlin après passage à `@param:StringRes`). Note : le comportement tactile des onglets/bouton Retour devra être vérifié sur émulateur ou appareil.
  - Ce qui reste : tâche 1.5 (composants communs : chargement, liste vide, erreur).
  - Problèmes : aucun (premier téléchargement Gradle un peu long : ~6 min, puis 8 s en cache).

- **2026-12-30 — Antigravity (Gemini Helium)** : tâche 1.5 terminée sur la branche `etape-1-socle`.
  - Fichiers créés : `core/components/LoadingState.kt`, `core/components/EmptyState.kt`, `core/components/ErrorState.kt` (chacun accepte `modifier: Modifier = Modifier`, utilise uniquement `MaterialTheme`, sans couleur en dur, et possède un `@Preview` avec `MaliFoodTheme`).
  - Fichiers modifiés : `app/src/main/res/values/strings.xml` (ajout de `action_retry`, `empty_cart`, `empty_favorites`, `error_generic`), `feature/cart/CartScreen.kt` (utilise `EmptyState` avec `empty_cart`), `feature/favorites/FavoritesScreen.kt` (utilise `EmptyState` avec `empty_favorites`), `SUIVI.md`.
  - Vérifications : `.\gradlew.bat assembleDebug` réussi (`BUILD SUCCESSFUL in 14s`, 0 avertissement). Aucune donnée, aucun ViewModel, aucune bibliothèque ajoutée.
  - Ce qui reste : tâche 1.6 (vérification complète et `README.md` du projet).
  - Problèmes : aucun.

- **2026-12-30 — Antigravity (Gemini Helium)** : tâche 1.6 terminée sur la branche `etape-1-socle` (fin de l'étape 1).
  - Fichiers créés/modifiés : `README.md` à la racine du projet, `SUIVI.md`.
  - Vérifications exécutées :
    - `.\gradlew.bat clean assembleDebug lintDebug` : `BUILD SUCCESSFUL in 4m 8s`, 0 erreur Lint, 15 avertissements préexistants du modèle Android Studio (1 `RedundantLabel` dans `AndroidManifest.xml`, 6 `GradleDependency` + 1 `NewerVersionAvailable` dans `gradle/libs.versions.toml`, 7 `UnusedResources` dans `app/src/main/res/values/colors.xml`). Avertissements listés sans modification.
    - Couleurs en dur hors `core/theme` : aucune dans les fichiers `.kt` (`colors.xml` inutilisé du modèle signalé).
    - Textes visibles en dur hors `strings.xml` : aucun dans les fichiers `.kt`.
    - Secrets ou `local.properties` suivis par Git : aucun.
  - Ce qui reste : tests manuels sur téléphone/émulateur par l'utilisateur, fusion éventuelle de `etape-1-socle` (non faite), puis définition des tâches de l'étape 2.
  - Problèmes : aucun.

- **2026-12-30 — Antigravity (Gemini Helium)** : fusion de `etape-1-socle` dans `master` (après accord utilisateur) et tâche 2.1 terminée sur la branche `etape-2-decouverte`.
  - Git : `etape-1-socle` fusionnée en fast-forward dans `master` et poussée sur `origin/master` (`0a381ba`) ; branche `etape-2-decouverte` créée depuis `master`.
  - Ressources créées dans `app/src/main/res/drawable-nodpi/` (sources trouvées dans `Downloads\Image de plat\` et racine `Downloads\` au lieu de `Downloads\photos_plats\`) : `plat_smoothie.jpg` (736×1104), `plat_gateau_chocolat.jpg` (682×1024), `plat_tacos.jpg` (736×736), `logo_malifood.png` (redimensionné de 1254×1254 à 1200×1200, original intact), `plat_remplacement.xml` (vecteur aux couleurs du thème). Les 4 images sources ont été ouvertes et vérifiées visuellement.
  - Fichiers créés : `data/model/{Category,Restaurant,Dish}.kt`, `data/source/FakeCatalogDataSource.kt`, `data/repository/{CatalogRepository,FakeCatalogRepository}.kt`.
  - Fichiers modifiés : `SUIVI.md` (ajout du tableau de l'étape 2, tâche 2.1 « Fait », note de relais).
  - Aucun écran modifié, aucune bibliothèque ajoutée.
  - Vérifications : `.\gradlew.bat assembleDebug` réussi (`BUILD SUCCESSFUL in 43s`, 0 avertissement Kotlin).
  - Ce qui reste : tâche 2.2 (Accueil : fil des plats et catégories).
  - Problèmes : dossier source nommé `Image de plat` (et logo PNG à la racine de `Downloads`) au lieu de `photos_plats`, signalé dans la réponse.

- **2026-12-31 — Antigravity (Gemini Helium)** : reprise après interruption et clôture de la tâche 2.2 sur la branche `etape-2-decouverte`.
  - État constaté à la reprise : `SUIVI.md` marquait déjà 2.2 « Fait » mais aucun commit n'avait été créé après `52b0154`. Tout le code existant a été conservé sans reset/suppression.
  - Bibliothèque ajoutée (déjà présente) via `gradle/libs.versions.toml` et `app/build.gradle.kts` : `androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1` (ViewModel dans Compose). Aucune autre bibliothèque.
  - Photos vérifiées dans `Downloads\Image de plat` : `brohette.jpg` (736×736, poulet rôti/braisé découpé) copiée vers `app/src/main/res/drawable-nodpi/plat_poulet_braise.jpg` (original intact) et associée à « Poulet braisé ». Vérification visuelle confirmant qu'aucun autre `.jpg` ne montre de riz gras ni de lasagnes (`Lazayne.jpg` est un wrap/tacos, `spaghetti.jpg` des spaghetti, `Takos.jpg` un tacos, `dessert.jpg` des smoothies) ; les deux fichiers `.jfif` n'ont pas été ouverts. `plat_remplacement.xml` conservée pour « Riz gras » et « Lasagnes maison ».
  - Code vérifié : `Dish.kt` (`rating: Double`, `likesCount: Int` séparés), `FakeCatalogDataSource.kt` (6 plats renseignés ; catégorie « Cuisine malienne » vide pour tester `EmptyState`), `feature/home/HomeViewModel.kt` (états `Loading`, `Content`, `Empty`, `Error`, lit uniquement `CatalogRepository`), `feature/home/HomeScreen.kt` (logo + MaliFood + Bamako, catégories avec « Tout », cartes plats avec photo recadrée, prix en FCFA en vert moyen, restaurant + quartier, note avec étoile dorée, « j'aime », mention « Indisponible », réutilisation de `LoadingState`, `EmptyState`, `ErrorState`, aucune couleur ni texte d'interface en dur), `app/src/main/res/values/strings.xml`.
  - Vérifications exécutées : `.\gradlew.bat assembleDebug --no-daemon` réussi (`BUILD SUCCESSFUL in 18s`, 36 tâches `up-to-date`, 0 erreur). Note : les tests interactifs sur émulateur/téléphone n'ont pas été exécutés ici.
  - Git : commit `feat: accueil avec fil des plats (tâche 2.2)` (sans `.idea/`) et push normal de `etape-2-decouverte` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 2.3 (Recherche).
  - Problèmes : dossier `.idea/` non suivi laissé intact et non commité.

- **2026-12-31 — Antigravity (Gemini Helium)** : tâche 2.3 terminée sur la branche `etape-2-decouverte`.
  - `.gitignore` : ajout de `.idea/` (aucun fichier `.idea/` n'était suivi par Git).
  - Photos (`Downloads\Image de plat`, originaux intacts) : `spaghetti.jpg` (736×1308) redimensionné à 675×1200 et enregistré dans `app/src/main/res/drawable-nodpi/plat_spaghetti.jpg`. Les deux fichiers `.jfif` ont été convertis temporairement dans le dossier scratch et inspectés visuellement : `brohette.jfif` montre des brochettes de viande et `People Are Sharing...jfif` montre du poisson braisé (ni riz gras ni lasagnes), donc non ajoutés au projet. `plat_remplacement.xml` conservée pour « Riz gras » et « Lasagnes maison ».
  - Données : `FakeCatalogDataSource.kt` complété avec « Spaghetti maison » (2000 FCFA, catégorie `cat_pates`, « Chez Djénéba », `R.drawable.plat_spaghetti`, note 4.6, 112 j'aime).
  - Navigation : constante `SEARCH_ROUTE` ajoutée dans `core/navigation/Destinations.kt` et route ajoutée dans `core/navigation/MaliFoodNavigation.kt` ; la barre inférieure conserve strictement les 4 onglets (`HOME`, `CART`, `FAVORITES`, `PROFILE`), avec `HOME` actif pendant la recherche.
  - Accueil : barre cliquable « Rechercher un plat ou un restaurant » ajoutée sous l'en-tête dans `feature/home/HomeScreen.kt`.
  - Recherche : création de `feature/search/SearchViewModel.kt` (lit uniquement `CatalogRepository`, normalisation `Normalizer.Form.NFD` ignorant majuscules et accents, suggestions de noms de plats et restaurants, états `Loading`, `Content`, `Empty`, `Error`) et `feature/search/SearchScreen.kt` (flèche retour, champ actif avec focus initial, bouton effacer, suggestions cliquables, cartes de résultats avec photo/nom/prix FCFA/restaurant/note/badge « Indisponible », réutilisation de `LoadingState`, `EmptyState`, `ErrorState`). Pas de recherche vocale, pas de distance, aucune bibliothèque ajoutée.
  - Ressources : `app/src/main/res/values/strings.xml` complété (aucun texte d'interface ni couleur écrite en dur).
  - Vérifications exécutées : `.\gradlew.bat assembleDebug --no-daemon` réussi (`BUILD SUCCESSFUL in 1m 20s`, 13 exécutées, 23 `up-to-date`, 0 erreur, 0 avertissement Kotlin). Note : les tests interactifs sur émulateur/téléphone n'ont pas été exécutés ici.
  - Git : commit `feat: recherche de plats et restaurants (tâche 2.3)` et push normal de `etape-2-decouverte` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 2.4 (Fiche restaurant et menu).
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : tâche 2.4 terminée sur la branche `etape-2-decouverte`.
  - Modèle et données : `data/model/Restaurant.kt` enrichi (`description`, `address`, `phone`, `rating`, `reviewCount`, `openingHours`, `coverImageRes`). `data/source/FakeCatalogDataSource.kt` complété pour « Chez Maman Fatou » (`ACI 2000`, couverture `plat_poulet_braise`) et « Chez Djénéba » (`Hippodrome`, couverture `plat_spaghetti`). Aucun vrai numéro : `"Numéro de démonstration"`.
  - Écran et logique restaurant : création de `feature/restaurant/RestaurantViewModel.kt` (lit uniquement `CatalogRepository`, filtre les plats du restaurant, états `Loading`, `Content`, `Empty` pour menu vide, `Error`) et `feature/restaurant/RestaurantScreen.kt` (flèche retour, photo de couverture, nom, description, adresse et quartier, horaires, téléphone de démonstration, note étoile dorée et nombre d'avis, bouton « Suivre » / « Suivi », cartes de menu avec photo/nom/prix FCFA/disponibilité, réutilisation de `LoadingState`, `EmptyState`, `ErrorState`).
  - Point important : le bouton « Suivre » / « Suivi » est géré **en mémoire uniquement** dans `RestaurantViewModel` (non persisté ; sera perdu en fermant l'application ou en quittant la pile de navigation).
  - Navigation : ajout de `RESTAURANT_ROUTE` et `restaurantRoute(restaurantId)` dans `core/navigation/Destinations.kt` et route typée `NavType.StringType` dans `core/navigation/MaliFoodNavigation.kt` ; ouverture possible depuis `HomeScreen` et `SearchScreen` en touchant une carte plat ou le nom du restaurant ; retour vers l'écran précédent via `popBackStack()`. Barre du bas conservée à 4 onglets.
  - Périmètre respecté : pas de panier, pas de bouton « Ajouter » ni « Commander », pas d'onglets Avis/Photos, aucune bibliothèque ajoutée, aucune couleur ni texte d'interface en dur (`strings.xml` complété).
  - Vérifications exécutées : `.\gradlew.bat assembleDebug --no-daemon` réussi (`BUILD SUCCESSFUL in 1m 9s`, 13 exécutées, 23 `up-to-date`, 0 erreur, 0 avertissement Kotlin). Note : les tests interactifs sur émulateur/téléphone n'ont pas été exécutés ici.
  - Git : commit `feat: fiche restaurant et menu (tâche 2.4)` et push normal de `etape-2-decouverte` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 2.5 (Favoris).
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : tâche 2.5 terminée sur la branche `etape-2-decouverte`.
  - Dépôt partagé : création de `data/repository/FavoritesRepository.kt` (interface `FavoritesRepository` + singleton `InMemoryFavoritesRepository` avec `StateFlow<Set<String>>`, méthodes `add`, `remove`, `toggle`, `clear`).
  - Point important : les favoris sont conservés **en mémoire uniquement** (perdus à la fermeture de l'application).
  - Synchronisation entre écrans : `HomeViewModel`, `SearchViewModel` et `RestaurantViewModel` injectent `InMemoryFavoritesRepository` par défaut, exposent `favoriteDishIds` et `toggleFavorite`. Bouton cœur ajouté sur `HomeScreen`, `SearchScreen` et `RestaurantScreen` (distinct du compteur de « j'aime » sur l'accueil), avec descriptions d'accessibilité dynamiques (`cd_add_favorite`, `cd_remove_favorite`).
  - Écran Favoris : création de `feature/favorites/FavoritesViewModel.kt` (collecte `favoriteDishIds`, lit le catalogue via `CatalogRepository`, états `Loading`, `Content`, `Empty`, `Error`) et refonte de `feature/favorites/FavoritesScreen.kt` (cartes avec photo/nom/prix FCFA vert/restaurant, cœur qui retire le plat, clic sur plat ou restaurant qui ouvre la fiche restaurant, bouton « Tout supprimer » avec boîte de confirmation `AlertDialog`, `EmptyState` quand la liste est vide).
  - Navigation : `FavoritesScreen` branché sur `restaurantRoute(restaurantId)` dans `core/navigation/MaliFoodNavigation.kt`.
  - Ressources : `app/src/main/res/values/strings.xml` complété (aucune couleur ni texte d'interface en dur, aucune nouvelle bibliothèque).
  - Vérifications exécutées : `.\gradlew.bat assembleDebug --no-daemon` réussi (`BUILD SUCCESSFUL in 1m 3s`, 12 exécutées, 24 `up-to-date`, 0 erreur, 0 avertissement Kotlin). Note : les tests interactifs sur émulateur/téléphone n'ont pas été exécutés ici.
  - Git : commit `feat: favoris (tâche 2.5)` et push normal de `etape-2-decouverte` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 2.6 (Vérification de l'étape 2).
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : tâche 2.6 terminée sur la branche `etape-2-decouverte` (fin de l'étape 2).
  - Relecture du code de l'étape 2 : aucune couleur ni texte en dur hors `core/theme/Color.kt` et `strings.xml`, aucun `!!` ni risque de plantage détecté, favoris synchronisés via l'instance unique `InMemoryFavoritesRepository`.
  - Correction ciblée : ajout du badge « Indisponible » (`R.string.label_unavailable`) sur les cartes de `feature/favorites/FavoritesScreen.kt` quand `!dish.isAvailable`.
  - Vérifications Gradle exécutées :
    - `.\gradlew.bat clean assembleDebug lintDebug --no-daemon` : `BUILD SUCCESSFUL in 3m 11s`, **0 erreur**, **14 avertissements** Lint (non modifiés : `RedundantLabel` dans `AndroidManifest.xml`, `VectorRaster` sur `plat_remplacement.xml`, 4 `GradleDependency` dans `libs.versions.toml`, `PluralsCandidate` sur `reviews_count` dans `strings.xml`, 7 `UnusedResources` dans `colors.xml`).
    - Après correction de `FavoritesScreen.kt` : `.\gradlew.bat assembleDebug lintDebug --no-daemon` → `BUILD SUCCESSFUL in 2m 4s`, **0 erreur**.
  - Test sur émulateur (`emulator-5554`) : APK installée, parcours complet exécuté (**Accueil** → **Recherche** `djeneba` → ajout de *Gâteau au chocolat* et *Lasagnes maison* aux favoris → **Fiche restaurant** *Chez Djénéba* → **Favoris** → réouverture de *Chez Djénéba* depuis Favoris). Captures enregistrées et inspectées visuellement dans `docs/captures/{accueil,recherche,restaurant,favoris}.png`.
  - Point mineur noté (non corrigé, hors périmètre strict) : en passant directement de la recherche au restaurant, la barre de suggestions du clavier peut rester brièvement affichée pendant sa fermeture animée.
  - Documentation : `README.md` mis à jour avec l'état réel (données fictives, favoris et « Suivre » en mémoire uniquement, pas encore de panier ni de compte) et les 4 captures d'écran.
  - Git : commit `docs: vérification de l'étape 2 (tâche 2.6)` et push normal de `etape-2-decouverte` vers `origin` (autorisé par l'utilisateur). Aucune fusion effectuée.
  - Ce qui reste : définir les tâches de l'étape 3 (panier et quantités) et fusionner `etape-2-decouverte` après accord utilisateur.
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : fusion de `etape-2-decouverte` dans `master` (`daaeffa`, `--no-ff`, poussée sur `origin/master`, aucune branche supprimée) puis tâche 3.1 terminée sur la branche `etape-3-panier`.
  - Modèle et dépôt : création de `data/model/CartItem.kt` (`CartItem`, `CartState`, `DELIVERY_FEE_FCFA = 500`, montants entiers en FCFA ; panier vide : livraison `0`, total `0`) et `data/repository/CartRepository.kt` (`AddToCartResult`, `CartRepository`, `DefaultCartRepository`, instance unique partagée `InMemoryCartRepository` en mémoire avec `StateFlow`).
  - Règles appliquées : plat indisponible refusé ; un seul restaurant par panier (demande « Vider le panier et ajouter ce plat ? ») ; sous-total = somme prix × quantités, livraison 500 FCFA, total = sous-total + livraison (0 si vide).
  - Fiche restaurant : `feature/restaurant/RestaurantViewModel.kt` et `feature/restaurant/RestaurantScreen.kt` complétés avec bouton « Ajouter au panier » (désactivé si indisponible), confirmation `Snackbar`, boîte de dialogue de remplacement de restaurant.
  - Pastille Panier : `core/navigation/MaliFoodNavigation.kt` affiche le nombre d'articles en pastille (`BadgedBox` / `Badge`) sur l'onglet Panier quand le panier n'est pas vide.
  - Écran Panier non modifié (prévu en 3.2). Aucune bibliothèque ajoutée. Aucune couleur ni texte d'interface en dur (`strings.xml` complété).
  - Tests unitaires : création de `app/src/test/java/com/malifood/app/data/repository/CartRepositoryTest.kt` (`CartRepositoryTest` : 7 tests réussis, 0 échec, 0 erreur ; `ExampleUnitTest` : 1 test réussi). `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` : `BUILD SUCCESSFUL in 1m 32s`. Note : les tests interactifs sur émulateur/téléphone n'ont pas été exécutés pour 3.1.
  - Git : commit `feat: logique du panier (tâche 3.1)` et push normal de `etape-3-panier` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 3.2 (Écran Panier).
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : tâche 3.2 terminée sur la branche `etape-3-panier`.
  - ViewModel et écran : création de `feature/cart/CartViewModel.kt` (lit `CartRepository` et résout le nom du restaurant via `CatalogRepository`, garde `decrement` à ≥ 1, expose `Loading`, `Content`, `Empty`, `Error`) et refonte de `feature/cart/CartScreen.kt` (titre « Mon panier », nom du restaurant, « Vider le panier » avec `AlertDialog` de confirmation, liste défilante `LazyColumn(weight(1f))` avec cartes photo/nom/prix unitaire/boutons `−` et `+` avec `−` désactivé à 1/total de ligne/corbeille, résumé et bouton « Passer la commande » fixés en bas et accessibles même sur petit écran, `Snackbar` « La commande sera disponible dans une prochaine version » sans créer de commande, `EmptyState` si vide).
  - Ressources : `app/src/main/res/values/strings.xml` complété (aucune nouvelle bibliothèque, aucune couleur ni texte en dur).
  - Tests unitaires et compilation : `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → `BUILD SUCCESSFUL in 1m 2s` (`CartRepositoryTest` : 7/7, `ExampleUnitTest` : 1/1, 0 erreur).
  - Test sur émulateur (`emulator-5554`) : ajout de 3 plats depuis *Chez Maman Fatou* (`5 500` / `6 000 FCFA`), `+` (`7 500` / `8 000 FCFA`), `−` (`5 500` / `6 000 FCFA`), corbeille (`4 500` / `5 000 FCFA`), clic sur « Passer la commande » (message de version future affiché), « Vider le panier » + confirmation (`Votre panier est vide`). Capture enregistrée et vérifiée visuellement dans `docs/captures/panier.png` (Tacos ×2 + Poulet ×1, `−` désactivé à 1, sous-total `6 500`, livraison `500`, total `7 000 FCFA`, pastille `3`).
  - Git : commit `feat: écran panier (tâche 3.2)` et push normal de `etape-3-panier` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 3.3 (Vérification de l'étape 3).
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : reprise après interruption et tâche 3.3 terminée sur la branche `etape-3-panier` (fin de l'étape 3).
  - État repris : branche `etape-3-panier` alignée sur `origin/etape-3-panier` (3.1 `ea7d24f` et 3.2 `b68f788` commitées et poussées), seul `SUIVI.md` modifié (3.3 « En cours »), `clean testDebugUnitTest assembleDebug lintDebug` déjà réussi avant interruption (`BUILD SUCCESSFUL in 2m 2s`, 0 erreur Lint).
  - Audit du code : aucune couleur en dur hors `core/theme/Color.kt`, aucun texte d'interface en dur hors `strings.xml`. Règles vérifiées (totaux en FCFA entiers, double appui sur « Ajouter », confirmation de changement de restaurant, refus des plats indisponibles).
  - Défaut réel trouvé et corrigé dans `feature/cart/CartScreen.kt` : sur hauteur réduite (paysage et petit écran `720x1280` à `420dpi`), l'en-tête fixe, le résumé `CartSummaryFooter` fixé en bas et la barre de navigation masquaient la liste des articles. Correction via `BoxWithConstraints` : lorsque `maxHeight < 520.dp`, l'en-tête (`CartHeader`), les cartes d'articles et le résumé défilent ensemble dans un seul `LazyColumn` ; en portrait normal, le résumé reste fixé en bas.
  - Vérifications après correction :
    - `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug --no-daemon` : `BUILD SUCCESSFUL in 2m 7s` (`CartRepositoryTest` : 7/7, `ExampleUnitTest` : 1/1, Lint : **0 erreur**, 17 avertissements préexistants inchangés : `RedundantLabel` dans `AndroidManifest.xml`, `VectorRaster` sur `plat_remplacement.xml`, 6 `GradleDependency` + 1 `NewerVersionAvailable` dans `libs.versions.toml`, `PluralsCandidate` dans `strings.xml`, 7 `UnusedResources` dans `colors.xml` ; 0 avertissement sur `CartScreen.kt`).
    - Émulateur (`emulator-5554`) avec 4 articles ajoutés depuis *Chez Maman Fatou* (double appui *Tacos croustillant* → 2, *Smoothie aux fruits* → 1, *Poulet braisé* → 1 ; sous-total `7 500`, livraison `500`, total `8 000 FCFA`, pastille `4`) : vérifié visuellement en **portrait normal** (`1080x2400`), **paysage** (haut avec en-tête + cartes et bas jusqu'au total et bouton « Passer la commande » complets), **petit écran `720x1280`** (haut et bas avec `−`/`+`, totaux et bouton complets) et **texte agrandi `font_scale = 1.5`** (lisible sans chevauchement). Tous les réglages remis à l'origine (`1080x2400`, densité `420`, `font_scale = 1.0`, portrait).
  - Documentation : `README.md` mis à jour (étape 3, panier en mémoire perdu à la fermeture, pas encore de commande/compte/serveur, capture `docs/captures/panier.png`).
  - Git : commit `docs: vérification de l'étape 3 (tâche 3.3)` et push normal de `etape-3-panier` vers `origin` (autorisé par l'utilisateur). Aucune fusion effectuée, étape 4 non commencée.
  - Ce qui reste : définir les tâches de l'étape 4 et fusionner `etape-3-panier` après accord utilisateur.
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : fusion de `etape-3-panier` dans `master` (`68e55d1`, `--no-ff`, poussée sur `origin/master`, aucune branche supprimée) puis tâche 4.1 terminée sur la branche `etape-4-serveur`.
  - Préparation : `.\gradlew.bat assembleDebug --no-daemon` vérifié avant fusion (`BUILD SUCCESSFUL in 26s`, 36 tâches `up-to-date`), `etape-3-panier` propre et alignée `0/0` sur `origin/etape-3-panier`. Branche `etape-4-serveur` créée depuis `master`.
  - Fichiers créés :
    - `supabase/migrations/001_catalogue.sql` : tables `categories`, `restaurants`, `dishes` alignées sur `data/model/`, clés étrangères `on delete restrict`, index FK, contraintes (`price_fcfa > 0`, `rating` 0–5, entiers ≥ 0), colonnes texte `cover_image_name` / `image_name` (noms des drawables locaux sans extension), RLS activée sur les 3 tables, `revoke all` sur `public, anon, authenticated` puis `grant select` uniquement à `anon, authenticated`, règles RLS `SELECT` uniquement (aucune règle d'ajout, modification ou suppression).
    - `supabase/seed.sql` : mêmes données que `FakeCatalogDataSource.kt` (6 catégories, 2 restaurants, 7 plats), relançable sans doublons (`on conflict (id) do update`).
    - `supabase/README.md` : procédure d'exécution dans le SQL Editor de Supabase et requêtes de vérification (lignes, RLS activée, règles actives, droits SQL).
  - Fichiers non modifiés : aucun fichier de l'application Android touché, aucune clé ni aucun mot de passe ajoutés, aucune connexion à Supabase.
  - **Statut d'exécution** : **SQL non encore exécuté** (aucun test sur une instance PostgreSQL/Supabase effectué ici).
  - Git : commit `feat: schéma du catalogue Supabase (tâche 4.1)` et push normal de `etape-4-serveur` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 4.2 (Connexion de l'application à Supabase en lecture).
  - Problèmes : aucun.

- **2026-12-31 — Antigravity (Gemini Helium)** : tâche 4.2 terminée sur la branche `etape-4-serveur`.
  - Sécurité / configuration : `local.properties` confirmé ignoré par Git (`.gitignore:16`), contenant `SUPABASE_URL` (format `https://`) et `SUPABASE_PUBLISHABLE_KEY` commençant par `sb_publishable_` (non `sb_secret_`). Valeurs transmises via `BuildConfig` dans `app/build.gradle.kts` (`buildConfig = true`), défaut `""` si absent ; permission `INTERNET` ajoutée dans `AndroidManifest.xml`. Aucune valeur secrète dans Git.
  - Bibliothèques ajoutées (compatibles Kotlin `2.2.10` vérifiées dans les POM Maven Central) via `gradle/libs.versions.toml`, `build.gradle.kts` et `app/build.gradle.kts` :
    - `org.jetbrains.kotlin.plugin.serialization` (`2.2.10`) : génération des sérialiseurs `@Serializable`.
    - `io.github.jan-tennert.supabase:bom:3.2.2` + `postgrest-kt` : client Supabase et lecture des tables Postgrest (version choisie car `3.3+` exige Kotlin `2.3+` et `3.9.0` exige Kotlin `2.4.21`).
    - `io.ktor:ktor-client-android:3.2.2` : moteur HTTP Android requis par supabase-kt.
    - `org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0` : désérialisation JSON des réponses Supabase.
  - Fichiers créés :
    - `data/source/CatalogDtos.kt` : `CategoryDto`, `RestaurantDto`, `DishDto`, mapping vers les modèles métier et `resolveLocalImageRes()` (repli sur `R.drawable.plat_remplacement`).
    - `data/source/SupabaseClientProvider.kt` : `SupabaseConfigException` et singleton `SupabaseClientProvider` (`Android.create()`, `requestTimeout = 10.seconds`, `Postgrest`), refuse les valeurs vides ou commençant par `sb_secret_`.
    - `data/repository/SupabaseCatalogRepository.kt` : implémentation de `CatalogRepository` sans retour silencieux aux données fictives, et singleton partagé `AppCatalogRepository`.
    - `core/error/CatalogError.kt` : `Throwable.toCatalogErrorMessageRes()` (`error_supabase_not_configured` / `error_network_catalog`).
    - `app/src/test/java/com/malifood/app/data/source/CatalogDtosTest.kt` : 5 tests unitaires (mapping DTO, repli image, mapping des erreurs).
  - Fichiers modifiés : `data/repository/{CatalogRepository,FakeCatalogRepository}.kt` (méthodes passées en `suspend`), `feature/{home,search,restaurant,favorites,cart}/*ViewModel.kt` (tous branchés sur `AppCatalogRepository` avec `viewModelScope.launch` et propagation de `CancellationException`), `feature/{home,search,restaurant,favorites,cart}/*Screen.kt` (affichage de `messageRes`), `app/src/main/res/values/strings.xml`, `SUIVI.md`.
  - Tests unitaires et compilation : `.\gradlew.bat testDebugUnitTest assembleDebug --no-daemon` → **`BUILD SUCCESSFUL in 7m 12s`** (`CartRepositoryTest` : 7/7, `CatalogDtosTest` : 5/5, `ExampleUnitTest` : 1/1, 0 erreur).
  - Test API Supabase depuis le PC (`sb_publishable_`, sans afficher la clé) : `categories` (`200 OK`, 267 o), `restaurants` (`200 OK`, 765 o), `dishes` (`200 OK`, 1 503 o).
  - Test sur émulateur (`emulator-5554`, redémarré en daemon avec `-dns-server 8.8.8.8,1.1.1.1` car le DNS proxy `10.0.2.3` ne résolvait pas sur ce partage de connexion) :
    - **Accueil** : catégories (`Tout`, `Grillades`, `Riz et sauces`, `Pâtes`, `Cuisine malienne`) et plats (*Tacos croustillant* `2 000 FCFA`, *Gâteau au chocolat* `1 500 FCFA`) chargés depuis Supabase avec les bonnes photos locales.
    - **Recherche** : `braise` → suggestion et résultat *Poulet braisé* (*Chez Maman Fatou*, `2 500 FCFA`, `4,7`).
    - **Fiche restaurant** : *Chez Djénéba* (*Gâteau au chocolat* disponible, *Lasagnes maison* indisponible avec `plat_remplacement` et bouton désactivé, *Spaghetti maison* disponible).
    - **Favoris** : ajout de *Gâteau au chocolat* → affiché dans l'onglet Favoris.
    - **Panier** : ajout de *Gâteau au chocolat* → sous-total `1 500`, livraison `500`, total `2 000 FCFA`, pastille `1`.
    - **Hors ligne** (Wi-Fi et données mobiles coupés, relance à froid) : `ErrorState` affiché (*« Impossible de charger le catalogue. Vérifiez votre connexion Internet puis réessayez. »*) avec bouton **Réessayer**, aucun plantage ni retour aux données fictives.
    - **Retour réseau + Réessayer** (`wifi_on = 1`, `mobile_data = 1`) : rechargement réussi du catalogue Supabase.
  - Git : commit `feat: catalogue lu depuis Supabase (tâche 4.2)` et push normal de `etape-4-serveur` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 4.3 (Vérification de l'étape 4).
  - Problèmes : DNS par défaut de l'émulateur non fonctionnel sur partage de connexion (contourné en relançant l'AVD avec `-dns-server 8.8.8.8,1.1.1.1`).

- **2026-12-31 — Antigravity (Gemini Helium)** : tâche 4.3 terminée sur la branche `etape-4-serveur` (fin de l'étape 4).
  - Vérifications de départ : branche `etape-4-serveur` alignée sur `origin/etape-4-serveur` (4.2 `3e4a1f4` commitée et poussée), `git status` propre.
  - Pas de nouveau parcours sur émulateur (déjà effectué en tâche 4.2, pour économiser le quota).
  - Vérifications Gradle : `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug` → **`BUILD SUCCESSFUL in 4m 7s`** (`54 actionable tasks: 9 executed, 45 up-to-date`).
    - Tests unitaires (`testDebugUnitTest`, `UP-TO-DATE`) : `CartRepositoryTest` `7/7`, `CatalogDtosTest` `5/5`, `ExampleUnitTest` `1/1` (`0` échec, `0` erreur, `0` ignoré).
    - Compilation (`assembleDebug`, `UP-TO-DATE`) : réussie, `0` erreur.
    - Analyse statique (`lintDebug`) : **`0` erreur**, **`21` avertissements** (6 `GradleDependency` + 5 `NewerVersionAvailable` dans `libs.versions.toml`, 1 `PluralsCandidate` dans `strings.xml`, 1 `RedundantLabel` dans `AndroidManifest.xml`, 7 `UnusedResources` dans `colors.xml`, 1 `VectorRaster` sur `plat_remplacement.xml`).
  - Vérification des secrets dans Git : `local.properties` absent de l'index et de l'historique Git (ignoré par `.gitignore:16`). Recherche par motifs sur tous les fichiers suivis (sans afficher aucune valeur) : `0` vraie clé (`sb_publishable_*`, `sb_secret_*` avec suffixe, `sbp_*`, `service_role`, JWT `eyJ*`, URL `*.supabase.co`, mot de passe, etc.). Seule la chaîne littérale de préfixe `sb_secret_` (longueur 10) apparaît dans `SupabaseClientProvider.kt` et `SUIVI.md`.
  - Documentation : `README.md` mis à jour (catalogue lu depuis Supabase, panier/favoris/« Suivre » encore en mémoire, pas de compte ni de commande, bibliothèques `supabase-kt` / Ktor / Serialization ajoutées, procédure d'exécution des deux fichiers SQL, noms des deux lignes `SUPABASE_URL` et `SUPABASE_PUBLISHABLE_KEY` à ajouter dans `local.properties` sans vraies valeurs, rappel sur la mise en pause des projets Supabase gratuits).
  - Git : commit `docs: vérification de l'étape 4 (tâche 4.3)` et push normal (sans forcer) de `etape-4-serveur` vers `origin` (autorisé par l'utilisateur). Aucune fusion effectuée.
  - Ce qui reste : fusion éventuelle de `etape-4-serveur` après accord utilisateur et définition des tâches de l'étape 5.
  - Problèmes : aucun.

- **2027-01-01 — Antigravity (Gemini Helium)** : tâche 5.1 terminée sur la branche `etape-5-comptes`.
  - Préparation : `master` confirmé avec la fusion de l'étape 4 (`5664ac0 Merge branch 'etape-4-serveur'`). Un fichier vide `supabase/migrations/002_comptes.sql` (0 octet, non suivi) était présent dans le dépôt au démarrage ; il a été remplacé par la migration demandée. Branche `etape-5-comptes` créée depuis `master`.
  - Décision documentée dans `AGENTS.md`, `SUIVI.md` et `README.md` : version 1 avec e-mail et mot de passe ; téléphone obligatoire dans le profil, non vérifié ; connexion par SMS plus tard.
  - Fichiers créés/modifiés :
    - `supabase/migrations/002_comptes.sql` : tables `profiles` (`id` lié à `auth.users` en cascade, `full_name`, `phone`, `role` défaut `'client'` parmi `client`/`restaurateur`/`admin`, `created_at`) et `addresses` (`id`, `user_id` lié à `auth.users` en cascade, `label`, `address`, `neighborhood`, `is_default`, `created_at`), index `idx_addresses_user_id` et index unique partiel `idx_addresses_one_default_per_user` (une seule adresse principale par utilisateur), fonction `handle_new_user()` (`security definer`, `set search_path = ''`, rôle toujours forcé à `'client'`, `revoke all` sur la fonction) et déclencheur `on_auth_user_created`. RLS activée sur les deux tables ; aucun droit pour `anon` ; `authenticated` lit son profil et ne modifie que `full_name` et `phone` (droits par colonne) ; `authenticated` lit, ajoute, supprime et modifie (`label`, `address`, `neighborhood`, `is_default`) uniquement ses propres adresses. Script idempotent (relançable sans erreur, ne supprime aucune donnée).
    - `supabase/README.md` : procédure d'exécution et requêtes de vérification (RLS, règles `pg_policies`, droits de table et de colonne, déclencheur et index unique).
    - `AGENTS.md`, `README.md`, `SUIVI.md` (ajout du tableau de l'étape 5, décision d'authentification, 5.1 « Fait »).
  - Aucune connexion à Supabase, aucun fichier Android modifié.
  - **Statut d'exécution** : **SQL non encore exécuté**.
  - Git : commit `feat: profils et adresses (tâche 5.1)` et push normal (sans forcer) de `etape-5-comptes` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : tâche 5.2 (Inscription, connexion, déconnexion, session) et exécution de `002_comptes.sql` dans Supabase par l'utilisateur.
  - Problèmes : fichier vide non suivi `supabase/migrations/002_comptes.sql` présent avant démarrage (signalé).

- **2027-01-02 — Antigravity (Gemini Helium)** : tâche 5.2 terminée sur la branche `etape-5-comptes`.
  - Bibliothèque ajoutée : `io.github.jan-tennert.supabase:auth-kt` (version `3.2.2` gérée par `supabase-bom`) via `gradle/libs.versions.toml` et `app/build.gradle.kts` ; `install(Auth)` ajouté dans `SupabaseClientProvider.kt`. Aucune autre bibliothèque.
  - Fichiers créés/modifiés : `data/repository/AuthRepository.kt` (`signUp` envoie uniquement `full_name` et `phone`, jamais `role` ; `signIn`, `signOut`, `sessionState`, aucun mot de passe ni jeton journalisé), `core/error/AuthError.kt` (messages français dont `email_address_invalid`), `feature/auth/{AuthValidation,AuthViewModels,WelcomeScreen,SignUpScreen,SignInScreen}.kt`, `core/navigation/{Destinations,MaliFoodNavigation}.kt` (`NavHost` auth séparé sans barre du bas, démonté après connexion), `feature/profile/{ProfileScreen,ProfileViewModel}.kt` (bouton « Se déconnecter » avec confirmation, vide panier et favoris en mémoire), `app/src/main/res/values/strings.xml`, `app/src/test/java/com/malifood/app/feature/auth/AuthValidationTest.kt`, `SUIVI.md`.
  - Vérifications : `.\gradlew.bat testDebugUnitTest assembleDebug` → **`BUILD SUCCESSFUL in 9s`** (`AuthValidationTest` `7/7`, `CartRepositoryTest` `7/7`, `CatalogDtosTest` `5/5`, `ExampleUnitTest` `1/1`, `0` échec).
  - Tests manuels : création de compte et connexion testées à la main sur téléphone par le porteur du projet. Mauvais mot de passe vérifié sur émulateur (`E-mail ou mot de passe incorrect`). **À vérifier en 5.4** : persistance de la session après fermeture complète et déconnexion complète.
  - Note : fichier non suivi `application.backup` laissé intact (non commité).
  - Git : commit `feat: inscription et connexion (tâche 5.2)` sur `etape-5-comptes`.
  - Ce qui reste : tâche 5.3 (Profil et adresses dans l'application).
  - Problèmes : aucun bloquant.

- **2027-01-02 — Antigravity (Gemini Helium)** : tâche 5.3 terminée sur la branche `etape-5-comptes`.
  - Migration SQL ajoutée (**non encore exécutée**) : `supabase/migrations/003_adresses.sql` crée la fonction transactionnelle `public.set_default_address(target_address_id uuid)` (`security invoker`, `set search_path = ''`, `revoke all` de `public, anon`, `grant execute` uniquement à `authenticated`) pour changer l'adresse principale sans jamais provoquer d'erreur de doublon sur `idx_addresses_one_default_per_user`. Documentée dans `supabase/README.md`.
  - Modèles, DTOs et dépôts créés : `data/model/{UserProfile,DeliveryAddress}.kt`, `data/source/AccountDtos.kt` (`ProfileUpdateDto` limité à `full_name` et `phone` ; `AddressUpdateDto` limité à `label`, `address`, `neighborhood`), `core/error/AccountError.kt`, `data/repository/{ProfileRepository,AddressRepository}.kt`.
  - Validation réutilisée et étendue dans `feature/auth/AuthValidation.kt` (`stripMalianCountryCode`, `validateProfileInfoForm`, `validateAddressForm`).
  - Écrans et ViewModels créés/modifiés :
    - `feature/profile/{ProfileScreen,ProfileViewModel}.kt` : nom, e-mail, téléphone, « Mes informations », « Mes adresses », « Se déconnecter » (aucune autre ligne inactive ; la déconnexion vide profil en cache, panier et favoris).
    - `feature/profile/{ProfileInfoScreen,ProfileInfoViewModel}.kt` : modification du nom et du téléphone uniquement, flèche retour, états chargement/vide/erreur/contenu.
    - `feature/profile/{AddressesScreen,AddressesViewModel}.kt` : lister, ajouter, modifier, supprimer avec confirmation, définir comme principale (via RPC `set_default_address` ; première adresse créée directement principale), flèche retour, états chargement/vide/erreur/contenu.
    - `core/navigation/{Destinations,MaliFoodNavigation}.kt` : routes `MY_INFO_ROUTE` et `ADDRESSES_ROUTE` (onglet Profil actif).
    - `app/src/main/res/values/strings.xml`, `app/src/test/java/com/malifood/app/feature/profile/ProfileAndAddressTest.kt`.
  - Vérifications : `.\gradlew.bat testDebugUnitTest assembleDebug` → **`BUILD SUCCESSFUL in 2m`** (`45 actionable tasks: 18 executed, 27 up-to-date`). Tests unitaires : `AuthValidationTest` `7/7`, `CartRepositoryTest` `7/7`, `CatalogDtosTest` `5/5`, `ProfileAndAddressTest` `4/4`, `ExampleUnitTest` `1/1` (`0` échec). Aucune nouvelle bibliothèque ajoutée.
  - Pas de long parcours sur émulateur (pour économiser le quota) : tests manuels prévus sur le téléphone du porteur.
  - Note pour l'étape 10 ajoutée dans `SUIVI.md` (commentaires et avis ; administration web sécurisée séparée utilisant le même Supabase).
  - Fichier non suivi `application.backup` laissé intact (non commité).
  - Git : commit `feat: profil et adresses (tâche 5.3)` et push normal (sans forcer) de `etape-5-comptes` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : exécuter `supabase/migrations/003_adresses.sql` dans Supabase, tester sur téléphone, puis tâche 5.4 (Vérification de l'étape 5).
  - Problèmes : aucun.

- **2027-01-02 — Antigravity (Gemini Helium)** : tâche 5.4 terminée sur la branche `etape-5-comptes` (fin de l'étape 5).
  - Vérifications de départ : branche `etape-5-comptes` alignée sur `origin/etape-5-comptes` (5.3 `6391407` et correctif bouton adresse `9eb4309` commités et poussés).
  - Fichier `application.backup` : archive ZIP de `1 908` octets (créé le `2027-01-01 09:36:21`), contenant 6 entrées (`restore_token_file`, `pm_backup`, `app_backup`, `auth_backup`, `metadata.txt`, `permissions`) — origine probable : sauvegarde Android Auto Backup / Android Studio pendant un test. Laissé intact, non commité et ajouté à `.gitignore`.
  - Correctif d'isolation trouvé lors de l'audit : dans `core/navigation/MaliFoodNavigation.kt`, ajout d'un `LaunchedEffect(Unit)` dans `AuthNavigation()` appelant `AppProfileRepository.clear()`, `InMemoryCartRepository.clear()` et `InMemoryFavoritesRepository.clear()` pour éviter toute condition de course si `ProfileViewModel` est annulé avant le nettoyage lors de la déconnexion.
  - **Tests automatiques** : `.\gradlew.bat testDebugUnitTest assembleDebug lintDebug --no-daemon` → **`BUILD SUCCESSFUL in 4m 1s`** (`54 actionable tasks: 17 executed, 37 up-to-date`).
    - Tests unitaires : `AuthValidationTest` `7/7`, `CartRepositoryTest` `7/7`, `CatalogDtosTest` `5/5`, `ProfileAndAddressTest` `4/4`, `ExampleUnitTest` `1/1` (`0` échec, `0` erreur, `0` ignoré).
    - Lint : **`0` erreur**, **`21` avertissements** préexistants (6 `GradleDependency` + 5 `NewerVersionAvailable` dans `libs.versions.toml`, 1 `PluralsCandidate` dans `strings.xml`, 1 `RedundantLabel` dans `AndroidManifest.xml`, 7 `UnusedResources` dans `colors.xml`, 1 `VectorRaster` sur `plat_remplacement.xml`).
  - **Tests manuels** (effectués par le porteur du projet sur son téléphone, retour « ça marche ») : création de compte, connexion, profil, ajout et gestion des adresses. Pas de nouveau parcours sur émulateur (économie de quota).
  - Audit sécurité : aucun `Log.*`, `println` ni `printStackTrace` dans `app/src/main` ; `role` jamais envoyé ni modifié par l'application (lu uniquement dans `ProfileDto`) ; adresses filtrées par `user_id` et protégées par RLS + RPC `set_default_address` ; nettoyage mémoire garanti à l'état `Unauthenticated` ; `local.properties` et `application.backup` absents de Git et ignorés ; `0` vraie clé/mot de passe/JWT/URL dans les fichiers suivis (uniquement la chaîne littérale `sb_secret_` de longueur 10 et des mentions textuelles dans `SUIVI.md`).
  - Documentation : `README.md` mis à jour (comptes par e-mail et mot de passe, « Confirm email » désactivé pour la démonstration / e-mails non vérifiés, ordre d'exécution des 4 fichiers SQL, pas encore de commande ni d'espace restaurateur).
  - Git : commit `docs: vérification de l'étape 5 (tâche 5.4)` et push normal (sans forcer) de `etape-5-comptes` vers `origin` (autorisé par l'utilisateur). Aucune fusion effectuée.
  - Ce qui reste : fusion éventuelle de `etape-5-comptes` après accord utilisateur et définition des tâches de l'étape 6.
  - Problèmes : une première exécution de `lintAnalyzeDebug` avec le daemon a stagné (arrêtée puis relancée avec `--no-daemon`, réussie en 4 min 1 s).

- **2027-01-02 — Antigravity (Gemini Helium)** : fusion de `etape-5-comptes` dans `master` (`9ec53fd`, `--no-ff`, poussée sur `origin/master`, aucune branche supprimée) puis tâche 6.1 terminée sur la branche `etape-6-commandes`.
  - Préparation : `etape-5-comptes` confirmée propre et alignée `0/0` sur `origin/etape-5-comptes` (`286725f`), `.\gradlew.bat assembleDebug` réussi (`BUILD SUCCESSFUL in 30s`, 38 tâches `up-to-date`). Branche `etape-6-commandes` créée depuis `master`.
  - Fichiers créés/modifiés :
    - `supabase/migrations/004_commandes.sql` : tables `orders` (copies figées adresse/téléphone, sous-total, frais 500 FCFA, total, paiement `A_LA_LIVRAISON`, statut initial `EN_ATTENTE`, motif obligatoire pour `REFUSEE`/`ANNULEE`, `unique (user_id, client_request_id)`, `created_at`, `updated_at`), `order_items` (copies figées nom et prix unitaire, quantité 1–20, total de ligne) et `order_status_events` (historique horodaté). Déclencheurs `enforce_order_status_transition` (transitions logiques uniquement + motif obligatoire) et `log_order_status_event` (y compris changements manuels dans Supabase). Fonctions `create_order` (calcul serveur des prix, vérification adresse/disponibilité/restaurant unique/quantités 1–20, verrou transactionnel `pg_advisory_xact_lock` anti-doublon) et `cancel_order` (seulement sa commande en `EN_ATTENTE`, motif obligatoire), `security definer` + `set search_path = ''`, exécutables uniquement par `authenticated`. RLS activée en lecture seule sur les 3 tables (`anon` sans droit, aucune écriture directe). Script idempotent.
    - `supabase/README.md` : procédure d'exécution, requêtes de vérification (RLS, droits tables/fonctions, règles et déclencheurs) et commandes SQL pour changer un statut à la main.
    - `SUIVI.md` : tableau de l'étape 6 ajouté, 6.1 « Fait », « Prochaine tâche : 6.2 ».
  - Aucune connexion à Supabase, aucun code Android modifié.
  - **Statut d'exécution** : **SQL non encore exécuté**.
  - Git : commit `feat: commandes côté serveur (tâche 6.1)` et push normal (sans forcer) de `etape-6-commandes` vers `origin` (autorisé par l'utilisateur).
  - Ce qui reste : exécuter `supabase/migrations/004_commandes.sql` dans Supabase, puis tâche 6.2 (Passer la commande depuis le panier).
  - Problèmes : aucun.

## Décisions prises
- **2027-01-01 — Authentification (version 1)** : connexion par e-mail et mot de passe ; téléphone obligatoire dans le profil, non vérifié ; connexion par SMS plus tard.
- **2027-01-02 — Notes pour l'étape 10** : commentaires et avis ; administration sous forme de site web sécurisé, séparé de l'application Android, utilisant le même Supabase.
