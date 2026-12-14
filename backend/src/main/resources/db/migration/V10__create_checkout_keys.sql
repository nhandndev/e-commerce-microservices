create table checkout_keys (
    id uuid primary key,
    customer_id uuid not null,
    idem_key varchar(128) not null,
    intent_hash bytea not null,
    order_id uuid not null,
    created_at timestamptz not null default now(),
    constraint uk_checkout_keys_customer_key unique (customer_id, idem_key),
    constraint uk_checkout_keys_order unique (order_id),
    constraint fk_checkout_keys_order foreign key (order_id) references orders (id),
    constraint chk_checkout_intent_digest check (octet_length(intent_hash) = 32)
);
