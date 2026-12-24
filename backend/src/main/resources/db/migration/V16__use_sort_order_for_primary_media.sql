drop index if exists uk_product_media_one_primary;
alter table product_media drop column if exists is_primary;
