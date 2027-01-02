-- Migration 003 : changement atomique de l'adresse principale
-- Évite toute erreur de doublon sur l'index unique idx_addresses_one_default_per_user.
-- Script idempotent : peut être relancé sans erreur et ne supprime aucune donnée.
-- SQL non encore exécuté sur Supabase : à lancer dans le SQL Editor.

begin;

-- Change l'adresse principale de l'utilisateur connecté dans une seule transaction.
-- security invoker : les règles RLS et droits par colonne restent pleinement appliqués.
create or replace function public.set_default_address(target_address_id uuid)
returns void
language plpgsql
security invoker
set search_path = ''
as $$
declare
    current_user_id uuid := (select auth.uid());
begin
    if current_user_id is null then
        raise exception 'Authentification requise' using errcode = '42501';
    end if;

    -- Vérifie que l'adresse cible existe bien et appartient à l'utilisateur connecté
    if not exists (
        select 1
        from public.addresses
        where id = target_address_id
          and user_id = current_user_id
    ) then
        raise exception 'Adresse introuvable' using errcode = 'P0002';
    end if;

    -- 1. Retire le statut principal des autres adresses de cet utilisateur
    update public.addresses
    set is_default = false
    where user_id = current_user_id
      and is_default = true
      and id <> target_address_id;

    -- 2. Définit la nouvelle adresse principale
    update public.addresses
    set is_default = true
    where id = target_address_id
      and user_id = current_user_id;
end;
$$;

-- Sécurité : anon et public n'ont aucun droit d'exécution ; seul authenticated peut l'appeler
revoke all on function public.set_default_address(uuid) from public, anon, authenticated;
grant execute on function public.set_default_address(uuid) to authenticated;

commit;
