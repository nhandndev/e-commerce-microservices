create table categories (
    id uuid primary key,
    name varchar(100) not null,
    active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint chk_categories_name check (btrim(name) <> '')
);

create unique index uk_categories_normalized_name on categories (lower(btrim(name)));
