create table stock_adjustments (
    id uuid primary key,
    product_id uuid not null,
    delta integer not null,
    reason varchar(200) not null,
    actor_id uuid not null,
    created_at timestamptz not null default now(),
    constraint fk_stock_adjustments_product foreign key (product_id) references products (id),
    constraint chk_adjustments_delta check (delta <> 0),
    constraint chk_adjustments_reason check (btrim(reason) <> '')
);

create index idx_stock_adjustments_product_created_at_id
    on stock_adjustments (product_id, created_at, id);
