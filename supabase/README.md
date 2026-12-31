# Base de données Supabase — MaliFood

Ce dossier contient les scripts SQL pour créer le catalogue MaliFood dans **Supabase (PostgreSQL)**.

> **Statut actuel** : SQL non encore exécuté sur un projet Supabase. Aucune clé ni aucun mot de passe n'est présent dans ce dépôt.

## Fichiers
- `migrations/001_catalogue.sql` : crée les tables `categories`, `restaurants` et `dishes`, les clés étrangères, les contraintes (prix entier en FCFA strictement positif, notes entre 0 et 5, etc.), active **Row Level Security (RLS)** et autorise uniquement la lecture (`SELECT`) aux rôles `anon` et `authenticated`.
- `seed.sql` : insère les mêmes données de démonstration que `FakeCatalogDataSource.kt` (**6 catégories**, **2 restaurants**, **7 plats**). Il peut être relancé plusieurs fois sans créer de doublons.

Les colonnes `cover_image_name` et `image_name` stockent pour l'instant le nom de l'image locale sans extension (ex. `plat_tacos`, `plat_poulet_braise`, `plat_remplacement`). Le stockage distant des photos viendra dans une étape ultérieure.

## Comment exécuter les scripts dans le SQL Editor de Supabase
1. Ouvre ton projet dans le tableau de bord Supabase.
2. Dans le menu de gauche, clique sur **SQL Editor** puis **New query**.
3. Copie-colle tout le contenu de `supabase/migrations/001_catalogue.sql` et clique sur **Run**.
4. Ouvre une nouvelle requête (**New query**), copie-colle tout le contenu de `supabase/seed.sql` et clique sur **Run**.

*(Si tu relances `seed.sql` plus tard, aucun doublon ne sera créé grâce à `on conflict (id) do update`.)*

## Requêtes de vérification
Exécute ces requêtes dans le **SQL Editor** après les deux scripts.

### 1. Vérifier le nombre de lignes
Résultat attendu : `categories = 6`, `restaurants = 2`, `dishes = 7`.

```sql
select 'categories' as table_name, count(*) as row_count from public.categories
union all
select 'restaurants', count(*) from public.restaurants
union all
select 'dishes', count(*) from public.dishes;
```

### 2. Vérifier que RLS est activée sur les trois tables
Résultat attendu : `rowsecurity = true` pour `categories`, `restaurants` et `dishes`.

```sql
select schemaname, tablename, rowsecurity
from pg_tables
where schemaname = 'public'
  and tablename in ('categories', 'restaurants', 'dishes')
order by tablename;
```

### 3. Vérifier les règles RLS actives
Résultat attendu : uniquement des règles `SELECT` pour les rôles `{anon,authenticated}` (aucune règle `INSERT`, `UPDATE` ou `DELETE`).

```sql
select tablename, policyname, cmd, roles
from pg_policies
where schemaname = 'public'
  and tablename in ('categories', 'restaurants', 'dishes')
order by tablename, policyname;
```

### 4. Vérifier les droits SQL accordés
Résultat attendu : uniquement `SELECT` pour `anon` et `authenticated` sur les trois tables.

```sql
select table_name, grantee, privilege_type
from information_schema.role_table_grants
where table_schema = 'public'
  and table_name in ('categories', 'restaurants', 'dishes')
  and grantee in ('anon', 'authenticated', 'PUBLIC')
order by table_name, grantee, privilege_type;
```
