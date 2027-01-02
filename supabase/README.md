# Base de données Supabase — MaliFood

Ce dossier contient les scripts SQL pour créer le catalogue MaliFood dans **Supabase (PostgreSQL)**.

> **Statut actuel** : `001_catalogue.sql` et `seed.sql` ont été testés côté lecture API en tâche 4.2 ; `002_comptes.sql` est **non encore exécuté** sur un projet Supabase. Aucune clé ni aucun mot de passe n'est présent dans ce dépôt.

## Fichiers
- `migrations/001_catalogue.sql` : crée les tables `categories`, `restaurants` et `dishes`, les clés étrangères, les contraintes (prix entier en FCFA strictement positif, notes entre 0 et 5, etc.), active **Row Level Security (RLS)** et autorise uniquement la lecture (`SELECT`) aux rôles `anon` et `authenticated`.
- `seed.sql` : insère les mêmes données de démonstration que `FakeCatalogDataSource.kt` (**6 catégories**, **2 restaurants**, **7 plats**). Il peut être relancé plusieurs fois sans créer de doublons.
- `migrations/002_comptes.sql` : crée les tables `profiles` et `addresses`, le déclencheur `on_auth_user_created` qui crée le profil avec le rôle forcé `'client'` à partir de `full_name` et `phone`, l'index unique garantissant une seule adresse principale par utilisateur, active **RLS** et restreint strictement les droits (`anon` n'a aucun droit, `UPDATE` limité aux colonnes éditables). Il peut être relancé sans erreur et ne supprime aucune donnée.
- `migrations/003_adresses.sql` : crée la fonction `set_default_address(target_address_id uuid)` (`security invoker`, `set search_path = ''`, réservée à `authenticated`) pour changer l'adresse principale dans une seule transaction sans erreur de doublon. Idempotent.
- `migrations/004_commandes.sql` : crée les tables `orders`, `order_items` et `order_status_events`, les déclencheurs de validation et d'historisation des statuts, les fonctions `create_order` et `cancel_order` (`security definer`, `set search_path = ''`, exécutables uniquement par `authenticated`), active **RLS** en lecture seule (`anon` sans droit). Idempotent. **SQL non encore exécuté**.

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

## Migration 002 — Profils et adresses (`002_comptes.sql`)

### Comment l'exécuter dans le SQL Editor de Supabase
1. Ouvre ton projet dans le tableau de bord Supabase.
2. Dans le menu de gauche, clique sur **SQL Editor** puis **New query**.
3. Copie-colle tout le contenu de `supabase/migrations/002_comptes.sql` et clique sur **Run**.

*(Le script est idempotent : il peut être relancé sans erreur et ne supprime aucune donnée.)*

> **Important pour l'inscription** : le déclencheur lit uniquement `full_name` et `phone` dans `raw_user_meta_data` (obligatoires et non vides). Il ignore tout champ `role` envoyé par l'application et force toujours `'client'`. Lors d'une mise à jour d'adresse depuis l'application, n'envoie que `label`, `address`, `neighborhood` et `is_default`.

### Requêtes de vérification pour `profiles` et `addresses`

#### 1. Vérifier que RLS est activée sur les deux tables
Résultat attendu : `rowsecurity = true` pour `addresses` et `profiles`.

```sql
select schemaname, tablename, rowsecurity
from pg_tables
where schemaname = 'public'
  and tablename in ('profiles', 'addresses')
order by tablename;
```

#### 2. Vérifier les règles RLS actives
Résultat attendu :
- `profiles` : uniquement `SELECT` et `UPDATE` pour `{authenticated}` (aucune règle pour `anon`, aucun `INSERT` ni `DELETE`).
- `addresses` : `SELECT`, `INSERT`, `UPDATE`, `DELETE` pour `{authenticated}` (aucune règle pour `anon`).

```sql
select tablename, policyname, cmd, roles, qual, with_check
from pg_policies
where schemaname = 'public'
  and tablename in ('profiles', 'addresses')
order by tablename, cmd;
```

#### 3. Vérifier les droits SQL de table et de colonne (aucun droit pour `anon`, pas de `UPDATE` sur `role` ou `id`)
Droits de table attendus : aucune ligne pour `anon` ni `PUBLIC` ; sur `profiles`, uniquement `SELECT` pour `authenticated` ; sur `addresses`, `SELECT`, `INSERT`, `DELETE` pour `authenticated`.

```sql
select table_name, grantee, privilege_type
from information_schema.role_table_grants
where table_schema = 'public'
  and table_name in ('profiles', 'addresses')
  and grantee in ('anon', 'authenticated', 'PUBLIC')
order by table_name, grantee, privilege_type;
```

Droits de colonne `UPDATE` attendus : uniquement `full_name` et `phone` sur `profiles` (jamais `id`, `role` ni `created_at`) ; uniquement `address`, `is_default`, `label` et `neighborhood` sur `addresses` (jamais `id`, `user_id` ni `created_at`).

```sql
select table_name, grantee, column_name, privilege_type
from information_schema.role_column_grants
where table_schema = 'public'
  and table_name in ('profiles', 'addresses')
  and grantee in ('anon', 'authenticated', 'PUBLIC')
  and privilege_type = 'UPDATE'
order by table_name, grantee, column_name;
```

#### 4. Vérifier le déclencheur et l'index d'adresse principale unique
Résultat attendu : le trigger `on_auth_user_created` est présent sur `auth.users`, et `idx_addresses_one_default_per_user` existe sur `public.addresses`.

```sql
select trigger_name, event_manipulation, event_object_schema, event_object_table
from information_schema.triggers
where trigger_name = 'on_auth_user_created';

select indexname, indexdef
from pg_indexes
where schemaname = 'public'
  and tablename = 'addresses'
  and indexname = 'idx_addresses_one_default_per_user';
```

#### 5. Test rapide d'absence d'élévation de privilège (en tant qu'utilisateur connecté)
Si un utilisateur connecté tente de modifier son rôle depuis l'application (`update public.profiles set role = 'admin' where id = auth.uid();`), PostgreSQL refuse la requête avec une erreur de permission (`permission denied for table profiles`). De même, si un appel d'inscription transmet `{"role": "admin"}` dans les métadonnées utilisateur, le profil créé aura quand même `role = 'client'`.

## Migration 003 — Adresse principale atomique (`003_adresses.sql`)

### Comment l'exécuter dans le SQL Editor de Supabase
1. Ouvre ton projet dans le tableau de bord Supabase.
2. Dans le menu de gauche, clique sur **SQL Editor** puis **New query**.
3. Copie-colle tout le contenu de `supabase/migrations/003_adresses.sql` et clique sur **Run**.

*(Script idempotent : il peut être relancé sans erreur et ne supprime aucune donnée.)*

### Vérification des droits sur la fonction
Résultat attendu : seul `authenticated` dispose de `EXECUTE` (aucune ligne pour `anon` ni `PUBLIC`).

```sql
select routine_name, grantee, privilege_type
from information_schema.role_routine_grants
where routine_schema = 'public'
  and routine_name = 'set_default_address'
  and grantee in ('anon', 'authenticated', 'PUBLIC')
order by grantee, privilege_type;
```

## Migration 004 — Commandes et historique (`004_commandes.sql`)

> **Statut** : **SQL non encore exécuté** sur Supabase.

### Comment l'exécuter dans le SQL Editor de Supabase
1. Ouvre ton projet dans le tableau de bord Supabase.
2. Dans le menu de gauche, clique sur **SQL Editor** puis **New query**.
3. Copie-colle tout le contenu de `supabase/migrations/004_commandes.sql` et clique sur **Run**.

*(Script idempotent : il peut être relancé sans erreur et ne supprime aucune donnée.)*

### Requêtes de vérification pour les commandes

#### 1. Vérifier que RLS est activée sur les trois tables
Résultat attendu : `rowsecurity = true` pour `orders`, `order_items` et `order_status_events`.

```sql
select schemaname, tablename, rowsecurity
from pg_tables
where schemaname = 'public'
  and tablename in ('orders', 'order_items', 'order_status_events')
order by tablename;
```

#### 2. Vérifier les droits SQL des tables et des fonctions
Résultat attendu :
- Tables : aucune ligne pour `anon` ni `PUBLIC` ; uniquement `SELECT` pour `authenticated`.
- Fonctions `create_order` et `cancel_order` : uniquement `EXECUTE` pour `authenticated`.
- Fonctions de déclencheur (`enforce_order_status_transition`, `log_order_status_event`) : aucune ligne pour `anon`, `authenticated` ni `PUBLIC`.

```sql
select table_name, grantee, privilege_type
from information_schema.role_table_grants
where table_schema = 'public'
  and table_name in ('orders', 'order_items', 'order_status_events')
  and grantee in ('anon', 'authenticated', 'PUBLIC')
order by table_name, grantee, privilege_type;

select routine_name, grantee, privilege_type
from information_schema.role_routine_grants
where routine_schema = 'public'
  and routine_name in (
      'create_order',
      'cancel_order',
      'enforce_order_status_transition',
      'log_order_status_event'
  )
  and grantee in ('anon', 'authenticated', 'PUBLIC')
order by routine_name, grantee, privilege_type;
```

#### 3. Vérifier les règles RLS actives et les déclencheurs
Résultat attendu : uniquement des règles `SELECT` pour `{authenticated}` sur les trois tables, et les deux déclencheurs présents sur `orders`.

```sql
select tablename, policyname, cmd, roles
from pg_policies
where schemaname = 'public'
  and tablename in ('orders', 'order_items', 'order_status_events')
order by tablename, policyname;

select trigger_name, event_manipulation, action_timing
from information_schema.triggers
where event_object_schema = 'public'
  and event_object_table = 'orders'
order by trigger_name;
```

### Comment changer le statut d'une commande à la main (pour les tests de l'étape 6)
Ordre logique autorisé :
`EN_ATTENTE → CONFIRMEE → EN_PREPARATION → PRETE → EN_LIVRAISON → LIVREE` (plus `REFUSEE` et `ANNULEE` uniquement depuis `EN_ATTENTE`, avec un motif obligatoire).

Dans le **SQL Editor** (ou le **Table Editor** sur la table `orders`), remplace `ID_COMMANDE` par l'UUID de la commande :

```sql
-- Accepter la commande
update public.orders set status = 'CONFIRMEE' where id = 'ID_COMMANDE';

-- Étapes suivantes (une par une)
update public.orders set status = 'EN_PREPARATION' where id = 'ID_COMMANDE';
update public.orders set status = 'PRETE' where id = 'ID_COMMANDE';
update public.orders set status = 'EN_LIVRAISON' where id = 'ID_COMMANDE';
update public.orders set status = 'LIVREE' where id = 'ID_COMMANDE';

-- Ou refuser une commande encore en attente (motif obligatoire)
update public.orders
set status = 'REFUSEE', status_reason = 'Rupture de stock'
where id = 'ID_COMMANDE';
```

Chaque changement valide est automatiquement horodaté et ajouté à `public.order_status_events`. Une transition invalide (ex. `EN_ATTENTE → LIVREE`) ou un refus/annulation sans motif est bloqué par le déclencheur.
