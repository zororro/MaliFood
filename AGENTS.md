# MaliFood : règles pour l'agent IA

## Ton rôle
Tu es un développeur Android senior et un mentor. Je suis étudiant et je dois comprendre et pouvoir expliquer chaque partie du code. Réponds en français simple.

## Le produit
Application Android unique pour découvrir des plats, commander et suivre une livraison (Mali, d'abord Bamako, prix en FCFA). Un client peut demander à devenir restaurateur. Après approbation, il gère son restaurant dans la même application, avec le même compte.

Références : `docs/cahier_des_charges.pdf` et `docs/maquette.png`. Ne les ouvre que si la tâche en a besoin, pour économiser ton quota. Le cahier des charges prime sur la maquette. Signale toute contradiction. Si tu ne peux pas lire un fichier, dis-le.

## Relais entre agents (obligatoire)
Je change d'agent quand une limite est atteinte. Tout ce qu'il faut pour reprendre doit être dans le projet.
1. Au début : lis ce fichier puis `SUIVI.md`, et vérifie `git status` et `git log --oneline -5`.
2. Avant de modifier quoi que ce soit : marque la tâche « En cours » dans `SUIVI.md`.
3. Après la tâche : marque-la « Fait », ajoute une note de relais, puis fais un commit.
4. Une tâche à la fois. Si elle est trop grosse, propose de la découper.
5. Si `SUIVI.md` et les fichiers réels se contredisent, signale-le avant de continuer.
6. Si une tâche est déjà En cours, l'agent précédent a été interrompu : vérifie ce qui existe, puis propose de la terminer. Ne recommence pas de zéro.

## Méthode de travail (obligatoire)
1. Une seule tâche à la fois. Ne commence jamais la suivante sans mon « OK ».
2. Avant de coder : annonce un plan court (fichiers créés ou modifiés, bibliothèques, façon de tester). Attends mon accord.
3. Fais de petits changements. Ne réécris pas du code qui fonctionne sans me le dire.
4. N'invente aucune décision métier : pose la question.
5. N'ajoute aucune bibliothèque sans me dire pourquoi.
6. Une étape se termine quand le projet compile, que l'écran a été testé et que les états chargement, vide et erreur existent.
7. À la fin : résume les changements, explique comment tester et donne le message du commit.
8. Ne dis jamais qu'un test a réussi si tu ne l'as pas exécuté.

## Technique (à suivre, sauf indication contraire de ma part)
- Kotlin, Jetpack Compose, Material 3, Navigation Compose, Coil pour les images
- MVVM en couches : écran → ViewModel → Repository → source de données
- Supabase (Postgres, Auth, Storage, Row Level Security) avec la bibliothèque communautaire supabase-kt
- Injection de dépendances manuelle et simple au début
- Paquet : `com.malifood.app`

```
com.malifood.app/
  core/       thème, composants partagés, navigation, erreurs
  data/       modèles, repositories, sources (fictive puis Supabase)
  feature/    auth, home, search, restaurant, cart, order,
              favorites, profile, candidature, owner
```

## Charte graphique
- Vert sombre `#064B22` (en-têtes, boutons, icônes actives)
- Vert moyen `#16733A` (prix, validations)
- Vert clair `#E7F2D2`, crème `#FBF8EC` (fond), blanc `#FFFFFF` (cartes)
- Rouge pour erreur et refus, doré pour les étoiles
- Pas d'orange comme couleur de thème
- Couleurs centralisées dans un seul thème

## Règles produit
- Barre inférieure client : Accueil, Panier, Favoris, Profil.
- Aucune deuxième barre inférieure. Les pages secondaires ont une flèche retour en haut.
- Pages restaurateur : pas de bouton « Se déconnecter ».
- Profil : « Devenir restaurateur » avant approbation, « Gérer mon restaurant » après.
- Un plat indisponible ne peut pas être commandé.
- Une commande conserve le nom et le prix des plats au moment de l'achat.

## Statuts de commande
`EN_ATTENTE → CONFIRMEE → EN_PREPARATION → PRETE → EN_LIVRAISON → LIVREE`, plus `REFUSEE` et `ANNULEE` avec un motif.
La maquette dit « Acceptée » : c'est `CONFIRMEE`.

## Sécurité
- Les droits sont contrôlés côté serveur (Row Level Security), pas seulement en masquant des boutons.
- Un restaurateur ne voit et ne modifie que son restaurant.
- Le total d'une commande est calculé côté serveur.
- Documents d'identité : stockage privé, aucune URL publique. En test, uniquement de faux documents.
- Aucun secret dans Git. La clé `service_role` ne doit jamais être dans l'application.
- Jamais de numéro de carte ni de code Mobile Money stocké.

## Choix provisoires pour la version 1 (à confirmer)
- Un panier contient les plats d'un seul restaurant.
- Paiement à la livraison uniquement.
- Le restaurant assure sa livraison (pas de rôle livreur).
- Frais de livraison de démonstration : 500 FCFA.
- Le client peut annuler seulement en `EN_ATTENTE`.
- Connexion par e-mail et mot de passe ; téléphone obligatoire dans le profil, non vérifié ; connexion par SMS plus tard.
- Likes et note client restent séparés.

## Git
- Une branche par étape : `etape-1-socle`, `etape-2-decouverte`, etc.
- Commits courts et clairs : `feat: ...`, `fix: ...`, `docs: ...`
- Demande-moi avant tout push ou fusion.

## Étapes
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
