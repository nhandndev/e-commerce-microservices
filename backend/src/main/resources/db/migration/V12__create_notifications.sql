create table notifications (
    id uuid primary key,
    customer_id uuid not null,
    order_id uuid not null,
    type varchar(32) not null,
    message text not null,
    created_at timestamptz not null default now(),
    constraint uk_notifications_order_type unique (order_id, type),
    constraint chk_notification_type check (type in ('ORDER_CREATED', 'ORDER_CANCELLED'))
);

create index idx_notifications_customer_created_at_id on notifications (customer_id, created_at, id);
