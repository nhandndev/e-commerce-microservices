alter table product_media add column if not exists is_primary boolean not null default false;
create unique index if not exists uk_product_media_one_primary
    on product_media (product_id) where is_primary = true;
