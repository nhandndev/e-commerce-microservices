create table products (
    id uuid primary key,
    category_id uuid not null,
    sku varchar(64) not null,
    name varchar(200) not null,
    description varchar(2000),
    price_vnd bigint not null,
    stock integer not null default 0,
    active boolean not null default true,
    version bigint not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint fk_products_category foreign key (category_id) references categories (id),
    constraint uk_products_sku unique (sku),
    constraint chk_products_price check (price_vnd > 0),
    constraint chk_products_stock check (stock >= 0),
    constraint chk_products_version check (version >= 0)
);

create index idx_products_category_active on products (category_id, active);
