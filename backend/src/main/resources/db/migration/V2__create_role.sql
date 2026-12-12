create table roles (
    id uuid primary key,
    name varchar(16) not null,
    constraint uk_roles_name unique (name),
    constraint chk_roles_name check (name in ('USER', 'PRODUCT_MANAGER', 'ADMIN'))
);

create table user_roles (
    user_id uuid not null,
    role_id uuid not null,
    created_at timestamptz not null default now(),
    constraint pk_user_roles primary key (user_id, role_id),
    constraint fk_user_roles_user foreign key (user_id) references users (id),
    constraint fk_user_roles_role foreign key (role_id) references roles (id)
);

create index idx_user_roles_role_id on user_roles (role_id);

insert into roles (id, name) values
    (gen_random_uuid(), 'USER'),
    (gen_random_uuid(), 'PRODUCT_MANAGER'),
    (gen_random_uuid(), 'ADMIN');
