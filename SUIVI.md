# Suivi du projet MaliFood

Journal partagé entre les agents. À mettre à jour avant et après chaque tâche.

## Où on en est
- Étape : 2
- Tâche en cours : aucune
- Prochaine tâche : à définir
- Branche : `etape-1-socle`

## Tâches de l'étape 1
| Tâche | Contenu | Statut |
|---|---|---|
| 1.1 | Créer les dossiers, avec un petit `README.md` dans chacun | Fait |
| 1.2 | Thème : couleurs et polices dans `core/theme` (y déplacer `ui/theme`) | Fait |
| 1.3 | Quatre écrans vides : Accueil, Panier, Favoris, Profil | Fait |
| 1.4 | Barre de navigation reliant les quatre écrans | Fait |
| 1.5 | Composants communs : chargement, liste vide, erreur | Fait |
| 1.6 | Vérification complète et `README.md` du projet | Fait |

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

## Décisions prises
Aucune pour l'instant.
