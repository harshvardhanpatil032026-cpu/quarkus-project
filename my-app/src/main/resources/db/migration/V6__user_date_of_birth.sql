-- DEMO-239: optional date of birth on users. Nullable, so existing rows keep working with no date of birth.
-- Numbered V6 because V5 is taken by DEMO-238 (user city) on its own branch.
alter table users add column if not exists date_of_birth date;
