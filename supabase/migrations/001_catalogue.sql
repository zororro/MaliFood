-- Migration 001 : catalogue MaliFood (catégories, restaurants, plats)
-- Alignée sur les modèles Kotlin de app/src/main/java/com/malifood/app/data/model/
-- SQL non encore exécuté sur Supabase : à lancer dans le SQL Editor.

begin;

-- 1. Catégories (modèle Category)
create table if not exists public.categories (
    id text primary key check (length(trim(id)) > 0),
    name text not null check (length(trim(name)) > 0)
);

-- 2. Restaurants (modèle Restaurant)
create table if not exists public.restaurants (
    id text primary key check (length(trim(id)) > 0),
    name text not null check (length(trim(name)) > 0),
    city text not null check (length(trim(city)) > 0),
    neighborhood text,
    description text not null default '',
    address text not null check (length(trim(address)) > 0),
    phone text not null,
    rating numeric(2, 1) not null default 0.0 check (rating >= 0 and rating <= 5),
    review_count integer not null default 0 check (review_count >= 0),
    opening_hours text not null,
    -- Nom de l'image locale dans res/drawable-nodpi (sans extension).
    -- Le stockage distant des photos (Supabase Storage) viendra plus tard.
    cover_image_name text not null check (length(trim(cover_image_name)) > 0)
);

-- 3. Plats (modèle Dish)
create table if not exists public.dishes (
    id text primary key check (length(trim(id)) > 0),
    restaurant_id text not null references public.restaurants(id) on delete restrict,
    category_id text not null references public.categories(id) on delete restrict,
    name text not null check (length(trim(name)) > 0),
    -- Prix entier en FCFA, strictement positif
    price_fcfa integer not null check (price_fcfa > 0),
    -- Nom de l'image locale dans res/drawable-nodpi (sans extension).
    image_name text not null check (length(trim(image_name)) > 0),
    is_available boolean not null default true,
    rating numeric(2, 1) not null default 0.0 check (rating >= 0 and rating <= 5),
    likes_count integer not null default 0 check (likes_count >= 0)
);

-- Index sur les clés étrangères pour accélérer les filtres par restaurant et catégorie
create index if not exists idx_dishes_restaurant_id on public.dishes(restaurant_id);
create index if not exists idx_dishes_category_id on public.dishes(category_id);

-- 4. Sécurité : Row Level Security (RLS) activée sur les trois tables
alter table public.categories enable row level security;
alter table public.restaurants enable row level security;
alter table public.dishes enable row level security;

-- Droits SQL : uniquement SELECT pour anon et authenticated (retrait de tous les autres droits)
revoke all privileges on table public.categories, public.restaurants, public.dishes from public, anon, authenticated;
grant select on table public.categories, public.restaurants, public.dishes to anon, authenticated;

-- Règles RLS : lecture seule pour anon et authenticated
-- Aucune règle INSERT, UPDATE ou DELETE (toute écriture est donc refusée par défaut).
drop policy if exists "Lecture publique des catégories" on public.categories;
create policy "Lecture publique des catégories"
    on public.categories
    for select
    to anon, authenticated
    using (true);

drop policy if exists "Lecture publique des restaurants" on public.restaurants;
create policy "Lecture publique des restaurants"
    on public.restaurants
    for select
    to anon, authenticated
    using (true);

drop policy if exists "Lecture publique des plats" on public.dishes;
create policy "Lecture publique des plats"
    on public.dishes
    for select
    to anon, authenticated
    using (true);

commit;
