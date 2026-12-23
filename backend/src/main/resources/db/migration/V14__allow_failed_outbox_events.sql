alter table outbox_events drop constraint chk_outbox_status;

alter table outbox_events add constraint chk_outbox_status
    check (status in ('PENDING', 'PUBLISHED', 'FAILED'));
