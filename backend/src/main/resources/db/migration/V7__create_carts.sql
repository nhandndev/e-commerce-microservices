create table carts (
    id uuid primary key,
    user_id uuid not null,
    version uuid not null default gen_random_uuid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint fk_carts_user foreign key (user_id) references users (id),
    constraint uk_carts_user unique (user_id)
);

create table cart_items (
    id uuid primary key,
    cart_id uuid not null,
    product_id uuid not null,
    quantity integer not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint fk_cart_items_cart foreign key (cart_id) references carts (id) on delete cascade,
    constraint fk_cart_items_product foreign key (product_id) references products (id),
    constraint uk_cart_items_cart_product unique (cart_id, product_id),
    constraint chk_cart_items_quantity check (quantity between 1 and 99)
);
