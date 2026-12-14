create table orders (
    id uuid primary key,
    customer_id uuid not null,
    status varchar(16) not null,
    payment_method varchar(16) not null,
    payment_status varchar(16) not null,
    total_vnd bigint not null,
    recipient_name varchar(100) not null,
    phone varchar(20) not null,
    address_line varchar(300) not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint chk_orders_status check (status in ('PENDING', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    constraint chk_orders_total check (total_vnd >= 0),
    constraint chk_orders_cod check (
        payment_method = 'COD'
        and (
            (status = 'DELIVERED' and payment_status = 'PAID')
            or (status <> 'DELIVERED' and payment_status = 'UNPAID')
        )
    )
);

create table order_items (
    id uuid primary key,
    order_id uuid not null,
    product_id uuid not null,
    sku_snapshot varchar(64) not null,
    name_snapshot varchar(200) not null,
    unit_price_vnd bigint not null,
    quantity integer not null,
    constraint fk_order_items_order foreign key (order_id) references orders (id),
    constraint uk_order_items_order_product unique (order_id, product_id),
    constraint chk_order_items_unit_price check (unit_price_vnd > 0),
    constraint chk_order_items_quantity check (quantity between 1 and 99)
);

create index idx_orders_customer_created_at_id on orders (customer_id, created_at, id);
create index idx_orders_status_created_at_id on orders (status, created_at, id);
create index idx_orders_created_at_id on orders (created_at, id);
