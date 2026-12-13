create table invalidated_tokens (
    id varchar(36) primary key,
    expires_at timestamptz not null
);

create index idx_invalidated_tokens_expires_at on invalidated_tokens (expires_at);
