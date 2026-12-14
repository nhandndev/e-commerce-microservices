create table cancelled_order_items (
    id uuid primary key,
    source_order_id uuid not null,
    product_id uuid not null,
    sku_snapshot varchar(64) not null,
    name_snapshot varchar(200) not null,
    unit_price_vnd bigint not null,
    quantity integer not null,
    cancelled_at timestamptz not null default now(),
    constraint uk_cancelled_order_items_order_product unique (source_order_id, product_id),
    constraint chk_cancelled_order_items_unit_price check (unit_price_vnd > 0),
    constraint chk_cancelled_order_items_quantity check (quantity between 1 and 99)
);
