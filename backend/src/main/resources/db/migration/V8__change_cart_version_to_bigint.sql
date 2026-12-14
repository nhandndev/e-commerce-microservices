alter table carts alter column version drop default;
alter table carts alter column version type bigint using 0::bigint;
alter table carts alter column version set default 0;
