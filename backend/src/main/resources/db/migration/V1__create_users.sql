create table users (
    id uuid primary key,
    email varchar(254) not null,
    username varchar(50) not null,
    password_hash varchar(255) not null,
    full_name varchar(100) not null,
    active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint uk_users_email unique (email),
    constraint uk_users_username unique (username)
);
