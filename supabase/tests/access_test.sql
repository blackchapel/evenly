begin;
create extension if not exists pgtap with schema extensions;
select plan(25);

select is_empty(
  $$ select c.relname from pg_class c join pg_namespace n on n.oid = c.relnamespace
     where n.nspname = 'public' and c.relkind = 'r' and not c.relrowsecurity $$,
  'every public table has row level security');
select is_empty(
  $$ select table_name from information_schema.column_privileges where table_schema = 'public' and grantee = 'anon' $$,
  'signed-out visitors have no access to any table');
select is_empty(
  $$ select t.tablename from pg_tables t where t.schemaname = 'public' and 5 <> (
       select count(*) from information_schema.columns c where c.table_schema = 'public' and c.table_name = t.tablename
       and c.column_name in ('id', 'created_at', 'updated_at', 'version', 'deleted_at')) $$,
  'every public table has the standard columns');

-- Alice and Bob share a household; Carol is an outsider. Bob is added by email before joining.
insert into auth.users (id, email, email_confirmed_at, raw_user_meta_data)
values ('00000000-0000-0000-0000-00000000000a', 'alice@example.test', now(), '{"full_name":"Alice"}'),
       ('00000000-0000-0000-0000-00000000000c', 'carol@example.test', now(), '{}');

insert into public.groups (id, name, kind) values ('10000000-0000-0000-0000-000000000001', 'Home', 'household');
insert into public.members (group_id, user_id, email, role)
values ('10000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-00000000000a', 'alice@example.test', 'owner');
insert into public.members (group_id, email)
values ('10000000-0000-0000-0000-000000000001', 'bob@example.test');

insert into auth.users (id, email, email_confirmed_at)
values ('00000000-0000-0000-0000-00000000000b', 'Bob@example.test', now());

select is((select display_name from public.profiles where id = '00000000-0000-0000-0000-00000000000a'),
  'Alice', 'a new account gets a profile');
select is((select user_id from public.members where email = 'bob@example.test'),
  '00000000-0000-0000-0000-00000000000b'::uuid, 'a membership added by email links on sign-up');

insert into public.transactions (id, payer_id, group_id, amount_minor, currency_code, occurred_on, source)
values ('20000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-00000000000a', null, 100, 'INR', current_date, 'manual'),
       ('20000000-0000-0000-0000-000000000002', '00000000-0000-0000-0000-00000000000a',
        '10000000-0000-0000-0000-000000000001', 200, 'INR', current_date, 'manual');
insert into public.email_accounts (owner_id, provider, address)
values ('00000000-0000-0000-0000-00000000000a', 'gmail', 'alice@example.test');

update public.groups set name = 'Our home' where id = '10000000-0000-0000-0000-000000000001';
select is((select version from public.groups where id = '10000000-0000-0000-0000-000000000001'),
  2, 'an update raises the version');

set local role authenticated;

set local request.jwt.claims = '{"sub":"00000000-0000-0000-0000-00000000000a","role":"authenticated"}';
select is((select count(*) from public.transactions), 2::bigint, 'the payer sees their own and shared expenses');
select lives_ok($$ update public.profiles set display_name = 'Alice A' $$, 'people can edit their own profile');
select is((select count(*) from public.email_accounts), 1::bigint, 'the owner sees their mailbox');
select throws_ok('select credential_secret_id from public.email_accounts', '42501',
  null, 'the mailbox credential is never readable');
select throws_ok(
  $$ insert into public.transactions (payer_id, amount_minor, currency_code, occurred_on, source)
     values ('00000000-0000-0000-0000-00000000000a', 1, 'INR', current_date, 'manual') $$,
  '42501', null, 'transactions cannot be written directly');

set local request.jwt.claims = '{"sub":"00000000-0000-0000-0000-00000000000b","role":"authenticated"}';
select is((select count(*) from public.transactions), 1::bigint, 'a member sees only the household expense');
select is((select count(*) from public.members), 2::bigint, 'a member sees the other members');
select is((select count(*) from public.email_accounts), 0::bigint, 'a member sees no one else''s mailbox');

set local request.jwt.claims = '{"sub":"00000000-0000-0000-0000-00000000000c","role":"authenticated"}';
select is((select count(*) from public.transactions), 0::bigint, 'an outsider sees no expenses');
select is((select count(*) from public.groups), 0::bigint, 'an outsider sees no groups');
select throws_ok(
  $$ update public.profiles set auto_add_group_id = '10000000-0000-0000-0000-000000000001' $$,
  '42501', null, 'nobody can point auto-add at a group they are not in');
select throws_ok($$ select public.hook_allowlist_signup('{}') $$, '42501',
  null, 'people cannot call the sign-up hook');
select throws_ok('select * from public.signup_allowlist', '42501', null, 'the allowlist is private');

reset role;
update public.members set deleted_at = now() where email = 'bob@example.test';
set local role authenticated;
set local request.jwt.claims = '{"sub":"00000000-0000-0000-0000-00000000000b","role":"authenticated"}';
select is((select count(*) from public.transactions), 0::bigint, 'a removed member loses access');
reset role;

insert into public.signup_allowlist (email) values ('Invited@example.test');
-- The test user cannot become supabase_auth_admin, so check what that role is allowed to do.
select ok(
  has_function_privilege('supabase_auth_admin', 'public.hook_allowlist_signup(jsonb)', 'execute')
  and has_table_privilege('supabase_auth_admin', 'public.signup_allowlist', 'select')
  and exists (select 1 from pg_policies where tablename = 'signup_allowlist' and 'supabase_auth_admin' = any (roles)),
  'the auth service can run the hook and read the list');
select is(public.hook_allowlist_signup('{"user":{"email":"invited@example.test"}}'), '{}'::jsonb,
  'an invited address may sign up, whatever its capitals');
select is(public.hook_allowlist_signup('{"user":{"email":"stranger@example.test"}}') -> 'error' ->> 'http_code',
  '403', 'any other address is refused');
select is(public.hook_allowlist_signup('{"user":{}}') -> 'error' ->> 'http_code',
  '403', 'a sign-up without an email is refused');
update public.signup_allowlist set deleted_at = now();
select is(public.hook_allowlist_signup('{"user":{"email":"invited@example.test"}}') -> 'error' ->> 'http_code',
  '403', 'a removed address is refused');

select * from finish();
rollback;
