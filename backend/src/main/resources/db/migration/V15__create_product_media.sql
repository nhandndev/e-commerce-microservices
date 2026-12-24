create table product_media (
    id uuid primary key,
    product_id uuid not null,
    object_key varchar(500) not null,
    content_type varchar(32) not null,
    size_bytes bigint not null,
    sort_order integer not null,
    is_primary boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint fk_product_media_product foreign key (product_id) references products (id),
    constraint uk_product_media_object_key unique (object_key),
    constraint chk_product_media_content_type check (content_type in ('image/jpeg', 'image/png', 'image/webp')),
    constraint chk_product_media_size check (size_bytes > 0 and size_bytes <= 5242880),
    constraint chk_product_media_sort_order check (sort_order >= 0)
);

create index idx_product_media_product_sort on product_media (product_id, sort_order, id);
create unique index uk_product_media_one_primary on product_media (product_id) where is_primary = true;
