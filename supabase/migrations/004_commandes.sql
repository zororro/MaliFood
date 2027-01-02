-- Migration 004 : commandes, lignes de commande et historique des statuts MaliFood
-- Script idempotent : peut être relancé sans erreur et ne supprime aucune donnée.
-- SQL non encore exécuté sur Supabase : à lancer dans le SQL Editor.

begin;

-- 1. Table des commandes
create table if not exists public.orders (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references auth.users(id) on delete cascade,
    restaurant_id text not null references public.restaurants(id) on delete restrict,
    -- Copie figée de l'adresse et du téléphone au moment de la commande
    delivery_label text not null check (length(trim(delivery_label)) > 0),
    delivery_address text not null check (length(trim(delivery_address)) > 0),
    delivery_neighborhood text,
    delivery_phone text not null check (length(trim(delivery_phone)) > 0),
    -- Montants entiers en FCFA calculés exclusivement côté serveur
    subtotal_fcfa integer not null check (subtotal_fcfa > 0),
    delivery_fee_fcfa integer not null default 500 check (delivery_fee_fcfa >= 0),
    total_fcfa integer not null check (total_fcfa = subtotal_fcfa + delivery_fee_fcfa),
    payment_method text not null default 'A_LA_LIVRAISON' check (payment_method = 'A_LA_LIVRAISON'),
    status text not null default 'EN_ATTENTE' check (
        status in (
            'EN_ATTENTE',
            'CONFIRMEE',
            'EN_PREPARATION',
            'PRETE',
            'EN_LIVRAISON',
            'LIVREE',
            'REFUSEE',
            'ANNULEE'
        )
    ),
    status_reason text,
    -- Identifiant de requête unique par utilisateur (empêche les doublons de commande)
    client_request_id uuid not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint uq_orders_user_request unique (user_id, client_request_id),
    constraint chk_orders_reason_required check (
        status not in ('REFUSEE', 'ANNULEE')
        or length(trim(coalesce(status_reason, ''))) > 0
    )
);

-- 2. Table des articles de commande (nom et prix figés au moment de l'achat)
create table if not exists public.order_items (
    id uuid primary key default gen_random_uuid(),
    order_id uuid not null references public.orders(id) on delete cascade,
    dish_id text not null references public.dishes(id) on delete restrict,
    dish_name text not null check (length(trim(dish_name)) > 0),
    unit_price_fcfa integer not null check (unit_price_fcfa > 0),
    quantity integer not null check (quantity >= 1 and quantity <= 20),
    line_total_fcfa integer not null check (line_total_fcfa = unit_price_fcfa * quantity),
    constraint uq_order_items_order_dish unique (order_id, dish_id)
);

-- 3. Table d'historique horodaté des statuts de commande
create table if not exists public.order_status_events (
    id uuid primary key default gen_random_uuid(),
    order_id uuid not null references public.orders(id) on delete cascade,
    status text not null check (
        status in (
            'EN_ATTENTE',
            'CONFIRMEE',
            'EN_PREPARATION',
            'PRETE',
            'EN_LIVRAISON',
            'LIVREE',
            'REFUSEE',
            'ANNULEE'
        )
    ),
    reason text,
    created_at timestamptz not null default now()
);

-- Index utiles pour la lecture de l'historique et du suivi
create index if not exists idx_orders_user_created_at
    on public.orders(user_id, created_at desc);
create index if not exists idx_orders_restaurant_id
    on public.orders(restaurant_id);
create index if not exists idx_order_items_order_id
    on public.order_items(order_id);
create index if not exists idx_order_status_events_order_created
    on public.order_status_events(order_id, created_at asc);

-- 4. Déclencheur de validation des transitions de statut
create or replace function public.enforce_order_status_transition()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_allowed boolean := false;
begin
    new.updated_at := pg_catalog.now();

    -- Aucune transition si le statut n'a pas changé
    if new.status = old.status then
        return new;
    end if;

    v_allowed := case old.status
        when 'EN_ATTENTE' then new.status in ('CONFIRMEE', 'REFUSEE', 'ANNULEE')
        when 'CONFIRMEE' then new.status = 'EN_PREPARATION'
        when 'EN_PREPARATION' then new.status = 'PRETE'
        when 'PRETE' then new.status = 'EN_LIVRAISON'
        when 'EN_LIVRAISON' then new.status = 'LIVREE'
        else false
    end;

    if not v_allowed then
        raise exception 'Transition de statut invalide : % -> %', old.status, new.status
            using errcode = '22023';
    end if;

    if new.status in ('REFUSEE', 'ANNULEE')
       and length(trim(coalesce(new.status_reason, ''))) = 0 then
        raise exception 'Un motif est obligatoire pour le statut %', new.status
            using errcode = '22023';
    end if;

    new.status_reason := nullif(trim(coalesce(new.status_reason, '')), '');
    return new;
end;
$$;

revoke all on function public.enforce_order_status_transition() from public, anon, authenticated;

drop trigger if exists trg_enforce_order_status_transition on public.orders;
create trigger trg_enforce_order_status_transition
    before update of status, status_reason on public.orders
    for each row
    execute function public.enforce_order_status_transition();

-- 5. Déclencheur d'historisation automatique des statuts (y compris modifications manuelles)
create or replace function public.log_order_status_event()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
    if tg_op = 'INSERT' or old.status is distinct from new.status then
        insert into public.order_status_events (order_id, status, reason)
        values (
            new.id,
            new.status,
            nullif(trim(coalesce(new.status_reason, '')), '')
        );
    end if;
    return new;
end;
$$;

revoke all on function public.log_order_status_event() from public, anon, authenticated;

drop trigger if exists trg_log_order_status_event on public.orders;
create trigger trg_log_order_status_event
    after insert or update of status on public.orders
    for each row
    execute function public.log_order_status_event();

-- 6. Fonction create_order : calcul serveur, atomicité et protection contre les doublons
-- p_items attend un tableau JSON : [{"dish_id": "...", "quantity": 2}, ...]
create or replace function public.create_order(
    p_address_id uuid,
    p_items jsonb,
    p_client_request_id uuid
)
returns uuid
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := (select auth.uid());
    v_existing_order_id uuid;
    v_address record;
    v_phone text;
    v_item jsonb;
    v_dish_id text;
    v_quantity_text text;
    v_quantity integer;
    v_item_count integer := 0;
    v_distinct_dish_count integer := 0;
    v_restaurant_id text;
    v_subtotal_fcfa integer := 0;
    v_delivery_fee_fcfa constant integer := 500;
    v_total_fcfa integer := 0;
    v_order_id uuid;
    v_dish record;
begin
    if v_user_id is null then
        raise exception 'Authentification requise' using errcode = '42501';
    end if;

    if p_client_request_id is null then
        raise exception 'Identifiant de requête obligatoire' using errcode = '22023';
    end if;

    -- Verrou transactionnel par (utilisateur, client_request_id) pour empêcher tout doublon
    -- même si deux requêtes identiques arrivent simultanément.
    perform pg_catalog.pg_advisory_xact_lock(
        pg_catalog.hashtextextended(v_user_id::text || ':' || p_client_request_id::text, 0)
    );

    -- Si la commande existe déjà pour cet identifiant de requête, on la renvoie directement
    select o.id
    into v_existing_order_id
    from public.orders o
    where o.user_id = v_user_id
      and o.client_request_id = p_client_request_id;

    if v_existing_order_id is not null then
        return v_existing_order_id;
    end if;

    -- Vérifie que l'adresse appartient à l'utilisateur connecté
    select a.label, a.address, a.neighborhood
    into v_address
    from public.addresses a
    where a.id = p_address_id
      and a.user_id = v_user_id;

    if not found then
        raise exception 'Adresse introuvable ou non autorisée' using errcode = 'P0002';
    end if;

    -- Copie du téléphone depuis le profil de l'utilisateur
    select p.phone
    into v_phone
    from public.profiles p
    where p.id = v_user_id;

    if v_phone is null or length(trim(v_phone)) = 0 then
        raise exception 'Numéro de téléphone du profil manquant' using errcode = '22023';
    end if;

    -- Validation de la structure JSON des articles
    if p_items is null
       or pg_catalog.jsonb_typeof(p_items) <> 'array'
       or pg_catalog.jsonb_array_length(p_items) = 0 then
        raise exception 'La commande doit contenir au moins un article' using errcode = '22023';
    end if;

    -- Validation de chaque ligne et vérification de l'existence, disponibilité et unicité
    for v_item in select elem from pg_catalog.jsonb_array_elements(p_items) as elem
    loop
        if pg_catalog.jsonb_typeof(v_item) <> 'object' then
            raise exception 'Format d''article invalide' using errcode = '22023';
        end if;

        v_dish_id := nullif(trim(coalesce(v_item ->> 'dish_id', '')), '');
        if v_dish_id is null then
            raise exception 'Identifiant de plat manquant' using errcode = '22023';
        end if;

        if pg_catalog.jsonb_typeof(v_item -> 'quantity') <> 'number' then
            raise exception 'La quantité doit être un entier entre 1 et 20' using errcode = '22023';
        end if;

        v_quantity_text := v_item ->> 'quantity';
        if v_quantity_text !~ '^[0-9]{1,2}$' then
            raise exception 'La quantité doit être un entier entre 1 et 20' using errcode = '22023';
        end if;

        v_quantity := v_quantity_text::integer;
        if v_quantity < 1 or v_quantity > 20 then
            raise exception 'La quantité doit être comprise entre 1 et 20' using errcode = '22023';
        end if;

        select d.id, d.restaurant_id, d.name, d.price_fcfa, d.is_available
        into v_dish
        from public.dishes d
        where d.id = v_dish_id;

        if not found then
            raise exception 'Plat introuvable : %', v_dish_id using errcode = 'P0002';
        end if;

        if not v_dish.is_available then
            raise exception 'Plat indisponible : %', v_dish.name using errcode = '22023';
        end if;

        if v_restaurant_id is null then
            v_restaurant_id := v_dish.restaurant_id;
        elsif v_restaurant_id <> v_dish.restaurant_id then
            raise exception 'Tous les plats doivent provenir du même restaurant' using errcode = '22023';
        end if;

        v_item_count := v_item_count + 1;
        v_subtotal_fcfa := v_subtotal_fcfa + (v_dish.price_fcfa * v_quantity);
    end loop;

    select count(distinct nullif(trim(coalesce(elem ->> 'dish_id', '')), ''))
    into v_distinct_dish_count
    from pg_catalog.jsonb_array_elements(p_items) as elem;

    if v_distinct_dish_count <> v_item_count then
        raise exception 'Un même plat ne peut pas apparaître plusieurs fois dans la commande' using errcode = '22023';
    end if;

    v_total_fcfa := v_subtotal_fcfa + v_delivery_fee_fcfa;

    -- Insertion de la commande (le déclencheur enregistre automatiquement EN_ATTENTE dans l'historique)
    insert into public.orders (
        user_id,
        restaurant_id,
        delivery_label,
        delivery_address,
        delivery_neighborhood,
        delivery_phone,
        subtotal_fcfa,
        delivery_fee_fcfa,
        total_fcfa,
        payment_method,
        status,
        client_request_id
    )
    values (
        v_user_id,
        v_restaurant_id,
        v_address.label,
        v_address.address,
        v_address.neighborhood,
        trim(v_phone),
        v_subtotal_fcfa,
        v_delivery_fee_fcfa,
        v_total_fcfa,
        'A_LA_LIVRAISON',
        'EN_ATTENTE',
        p_client_request_id
    )
    returning id into v_order_id;

    -- Insertion des lignes avec nom et prix copiés depuis public.dishes
    insert into public.order_items (
        order_id,
        dish_id,
        dish_name,
        unit_price_fcfa,
        quantity,
        line_total_fcfa
    )
    select
        v_order_id,
        d.id,
        d.name,
        d.price_fcfa,
        (elem ->> 'quantity')::integer,
        d.price_fcfa * (elem ->> 'quantity')::integer
    from pg_catalog.jsonb_array_elements(p_items) as elem
    join public.dishes d on d.id = trim(elem ->> 'dish_id');

    return v_order_id;
end;
$$;

revoke all on function public.create_order(uuid, jsonb, uuid) from public, anon, authenticated;
grant execute on function public.create_order(uuid, jsonb, uuid) to authenticated;

-- 7. Fonction cancel_order : annulation par le client uniquement en EN_ATTENTE
create or replace function public.cancel_order(
    p_order_id uuid,
    p_reason text
)
returns void
language plpgsql
security definer
set search_path = ''
as $$
declare
    v_user_id uuid := (select auth.uid());
    v_status text;
    v_reason text := nullif(trim(coalesce(p_reason, '')), '');
begin
    if v_user_id is null then
        raise exception 'Authentification requise' using errcode = '42501';
    end if;

    if v_reason is null then
        raise exception 'Un motif d''annulation est obligatoire' using errcode = '22023';
    end if;

    select o.status
    into v_status
    from public.orders o
    where o.id = p_order_id
      and o.user_id = v_user_id
    for update;

    if not found then
        raise exception 'Commande introuvable ou non autorisée' using errcode = 'P0002';
    end if;

    if v_status <> 'EN_ATTENTE' then
        raise exception 'Seule une commande en attente peut être annulée' using errcode = '22023';
    end if;

    update public.orders
    set status = 'ANNULEE',
        status_reason = v_reason
    where id = p_order_id
      and user_id = v_user_id;
end;
$$;

revoke all on function public.cancel_order(uuid, text) from public, anon, authenticated;
grant execute on function public.cancel_order(uuid, text) to authenticated;

-- 8. Sécurité : Row Level Security (RLS) activée sur les trois tables
alter table public.orders enable row level security;
alter table public.order_items enable row level security;
alter table public.order_status_events enable row level security;

-- Aucun droit pour anon/public ; lecture seule pour authenticated (aucune écriture directe)
revoke all privileges on table public.orders, public.order_items, public.order_status_events
    from public, anon, authenticated;
grant select on table public.orders, public.order_items, public.order_status_events
    to authenticated;

drop policy if exists "Lecture de ses propres commandes" on public.orders;
create policy "Lecture de ses propres commandes"
    on public.orders
    for select
    to authenticated
    using ((select auth.uid()) = user_id);

drop policy if exists "Lecture des articles de ses commandes" on public.order_items;
create policy "Lecture des articles de ses commandes"
    on public.order_items
    for select
    to authenticated
    using (
        exists (
            select 1
            from public.orders o
            where o.id = order_id
              and o.user_id = (select auth.uid())
        )
    );

drop policy if exists "Lecture de l'historique de ses commandes" on public.order_status_events;
create policy "Lecture de l'historique de ses commandes"
    on public.order_status_events
    for select
    to authenticated
    using (
        exists (
            select 1
            from public.orders o
            where o.id = order_id
              and o.user_id = (select auth.uid())
        )
    );

commit;
