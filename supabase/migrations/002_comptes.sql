-- Migration 002 : profils et adresses MaliFood
-- Script idempotent : peut être relancé sans erreur et ne supprime aucune donnée.
-- SQL non encore exécuté sur Supabase : à lancer dans le SQL Editor.

begin;

-- 1. Table des profils utilisateurs (liée à auth.users)
create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    full_name text not null check (length(trim(full_name)) > 0),
    -- Téléphone obligatoire dans le profil, non vérifié en version 1 (SMS plus tard)
    phone text not null check (length(trim(phone)) > 0),
    role text not null default 'client' check (role in ('client', 'restaurateur', 'admin')),
    created_at timestamptz not null default now()
);

-- 2. Table des adresses de livraison
create table if not exists public.addresses (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    label text not null check (length(trim(label)) > 0),
    address text not null check (length(trim(address)) > 0),
    neighborhood text,
    is_default boolean not null default false,
    created_at timestamptz not null default now()
);

-- Index sur l'utilisateur pour accélérer la lecture de ses adresses
create index if not exists idx_addresses_user_id on public.addresses(user_id);

-- Une seule adresse principale (is_default = true) par utilisateur
create unique index if not exists idx_addresses_one_default_per_user
    on public.addresses(user_id)
    where is_default = true;

-- 3. Déclencheur de création automatique du profil à l'inscription
-- Le rôle est toujours forcé à 'client' : il n'est jamais lu depuis les données envoyées par l'application.
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    insert into public.profiles (id, full_name, phone, role)
    values (
        new.id,
        trim(coalesce(new.raw_user_meta_data ->> 'full_name', '')),
        trim(coalesce(new.raw_user_meta_data ->> 'phone', '')),
        'client'
    );
    return new;
end;
$$;

-- Empêche l'appel direct de cette fonction depuis l'API publique ou un utilisateur connecté
revoke all on function public.handle_new_user() from public, anon, authenticated;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row
    execute function public.handle_new_user();

-- 4. Sécurité : Row Level Security (RLS) activée sur les deux tables
alter table public.profiles enable row level security;
alter table public.addresses enable row level security;

-- Droits SQL sur profiles :
-- - anon et public : aucun droit
-- - authenticated : lecture, et modification uniquement des colonnes full_name et phone
--   (jamais id, role ni created_at ; ni insertion, ni suppression directe)
revoke all privileges on table public.profiles from public, anon, authenticated;
grant select on table public.profiles to authenticated;
grant update (full_name, phone) on table public.profiles to authenticated;

drop policy if exists "Lecture de son propre profil" on public.profiles;
create policy "Lecture de son propre profil"
    on public.profiles
    for select
    to authenticated
    using ((select auth.uid()) = id);

drop policy if exists "Modification de son propre profil" on public.profiles;
create policy "Modification de son propre profil"
    on public.profiles
    for update
    to authenticated
    using ((select auth.uid()) = id)
    with check ((select auth.uid()) = id);

-- Droits SQL sur addresses :
-- - anon et public : aucun droit
-- - authenticated : lecture, ajout, suppression et modification des champs éditables
--   (jamais id, user_id ni created_at)
revoke all privileges on table public.addresses from public, anon, authenticated;
grant select, insert, delete on table public.addresses to authenticated;
grant update (label, address, neighborhood, is_default) on table public.addresses to authenticated;

drop policy if exists "Lecture de ses propres adresses" on public.addresses;
create policy "Lecture de ses propres adresses"
    on public.addresses
    for select
    to authenticated
    using ((select auth.uid()) = user_id);

drop policy if exists "Ajout de ses propres adresses" on public.addresses;
create policy "Ajout de ses propres adresses"
    on public.addresses
    for insert
    to authenticated
    with check ((select auth.uid()) = user_id);

drop policy if exists "Modification de ses propres adresses" on public.addresses;
create policy "Modification de ses propres adresses"
    on public.addresses
    for update
    to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);

drop policy if exists "Suppression de ses propres adresses" on public.addresses;
create policy "Suppression de ses propres adresses"
    on public.addresses
    for delete
    to authenticated
    using ((select auth.uid()) = user_id);

commit;
