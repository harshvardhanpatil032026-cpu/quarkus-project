-- DEMO-80: optional phone number on users. Nullable, so existing rows stay valid with phone = null.
alter table users add column if not exists phone varchar(32);
