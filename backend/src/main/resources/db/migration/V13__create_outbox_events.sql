create table outbox_events (
    id uuid primary key,
    order_id uuid not null,
    user_id uuid not null,
    event_type varchar(32) not null,
    payload jsonb not null,
    status varchar(16) not null default 'PENDING',
    attempt_count integer not null default 0,
    created_at timestamptz not null default now(),
    published_at timestamptz,
    constraint uk_outbox_order_event unique (order_id, event_type),
    constraint chk_outbox_event_type check (event_type in ('ORDER_CREATED', 'ORDER_CANCELLED')),
    constraint chk_outbox_status check (status in ('PENDING', 'PUBLISHED')),
    constraint chk_outbox_attempt_count check (attempt_count >= 0)
);

create index idx_outbox_status_created_at_id on outbox_events (status, created_at, id);
