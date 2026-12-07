-- DEMO-238: optional city on users.
-- Numbered V5 because V3 is taken by DEMO-80 and V4 by DEMO-228.
-- Nullable: existing users keep working with no city.
alter table users add column if not exists city varchar(100);
