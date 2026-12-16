create table service_clients (
    id uuid primary key,
    client_id varchar(100) not null,
    client_secret_hash varchar(255) not null,
    scopes varchar(500) not null,
    active boolean not null default true,
    created_at timestamptz not null default now(),
    constraint uk_service_clients_client_id unique (client_id)
);
