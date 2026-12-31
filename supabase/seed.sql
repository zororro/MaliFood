-- Données de démonstration du catalogue MaliFood
-- Identiques à app/src/main/java/com/malifood/app/data/source/FakeCatalogDataSource.kt
-- Script relançable sans créer de doublons (ON CONFLICT ... DO UPDATE).
-- À exécuter après supabase/migrations/001_catalogue.sql.

begin;

-- 1. Catégories (6 lignes)
insert into public.categories (id, name)
values
    ('cat_grillades', 'Grillades'),
    ('cat_riz_sauces', 'Riz et sauces'),
    ('cat_pates', 'Pâtes'),
    ('cat_malienne', 'Cuisine malienne'),
    ('cat_desserts', 'Desserts'),
    ('cat_boissons', 'Boissons')
on conflict (id) do update set
    name = excluded.name;

-- 2. Restaurants (2 lignes)
insert into public.restaurants (
    id,
    name,
    city,
    neighborhood,
    description,
    address,
    phone,
    rating,
    review_count,
    opening_hours,
    cover_image_name
)
values
    (
        'rest_maman_fatou',
        'Chez Maman Fatou',
        'Bamako',
        'ACI 2000',
        'Cuisine généreuse de Bamako, grillades au feu de bois et plats faits maison chaque jour.',
        'Avenue du Mali, près du rond-point',
        'Numéro de démonstration',
        4.6,
        84,
        'Lun – Dim : 11h00 – 22h30',
        'plat_poulet_braise'
    ),
    (
        'rest_djeneba',
        'Chez Djénéba',
        'Bamako',
        'Hippodrome',
        'Pâtes maison, recettes familiales et desserts préparés à la commande.',
        'Rue Nelson Mandela, secteur marché',
        'Numéro de démonstration',
        4.5,
        52,
        'Mar – Dim : 12h00 – 22h00',
        'plat_spaghetti'
    )
on conflict (id) do update set
    name = excluded.name,
    city = excluded.city,
    neighborhood = excluded.neighborhood,
    description = excluded.description,
    address = excluded.address,
    phone = excluded.phone,
    rating = excluded.rating,
    review_count = excluded.review_count,
    opening_hours = excluded.opening_hours,
    cover_image_name = excluded.cover_image_name;

-- 3. Plats (7 lignes)
insert into public.dishes (
    id,
    restaurant_id,
    category_id,
    name,
    price_fcfa,
    image_name,
    is_available,
    rating,
    likes_count
)
values
    ('dish_tacos', 'rest_maman_fatou', 'cat_grillades', 'Tacos croustillant', 2000, 'plat_tacos', true, 4.6, 128),
    ('dish_gateau_chocolat', 'rest_djeneba', 'cat_desserts', 'Gâteau au chocolat', 1500, 'plat_gateau_chocolat', true, 4.8, 94),
    ('dish_smoothie', 'rest_maman_fatou', 'cat_boissons', 'Smoothie aux fruits', 1000, 'plat_smoothie', true, 4.5, 76),
    ('dish_poulet_braise', 'rest_maman_fatou', 'cat_grillades', 'Poulet braisé', 2500, 'plat_poulet_braise', true, 4.7, 215),
    ('dish_riz_gras', 'rest_maman_fatou', 'cat_riz_sauces', 'Riz gras', 2500, 'plat_remplacement', true, 4.4, 163),
    ('dish_lasagnes', 'rest_djeneba', 'cat_pates', 'Lasagnes maison', 2500, 'plat_remplacement', false, 4.2, 41),
    ('dish_spaghetti', 'rest_djeneba', 'cat_pates', 'Spaghetti maison', 2000, 'plat_spaghetti', true, 4.6, 112)
on conflict (id) do update set
    restaurant_id = excluded.restaurant_id,
    category_id = excluded.category_id,
    name = excluded.name,
    price_fcfa = excluded.price_fcfa,
    image_name = excluded.image_name,
    is_available = excluded.is_available,
    rating = excluded.rating,
    likes_count = excluded.likes_count;

commit;
