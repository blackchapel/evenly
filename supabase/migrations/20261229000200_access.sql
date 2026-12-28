-- Deny by default: row level security everywhere, and only the grants listed here.
-- Changes that touch several rows arrive as SQL functions with their feature.

do $$
declare t text;
begin
  for t in select tablename from pg_tables where schemaname = 'public' loop
    execute format('alter table public.%I enable row level security', t);
  end loop;
end $$;

revoke all on all tables in schema public from anon, authenticated;
alter default privileges in schema public revoke all on tables from anon, authenticated;
grant select, insert, update, delete on all tables in schema public to service_role;

-- Security definer, so that policies can look at memberships without recursing.
create function private.is_member(target_group uuid) returns boolean
language sql stable security definer set search_path = '' as $$
  select exists (
    select 1 from public.members m
    where m.group_id = target_group and m.user_id = (select auth.uid()) and m.deleted_at is null
  )
$$;

create function private.can_see_transaction(target uuid) returns boolean
language sql stable security definer set search_path = '' as $$
  select exists (
    select 1 from public.transactions t
    where t.id = target
      and (t.payer_id = (select auth.uid()) or (t.group_id is not null and private.is_member(t.group_id)))
  )
$$;

create function private.owns_email_account(target uuid) returns boolean
language sql stable security definer set search_path = '' as $$
  select exists (
    select 1 from public.email_accounts a where a.id = target and a.owner_id = (select auth.uid())
  )
$$;

revoke all on all functions in schema private from public;
grant usage on schema private to authenticated;
grant execute on function private.is_member(uuid), private.can_see_transaction(uuid),
  private.owns_email_account(uuid) to authenticated;

-- Reference data
grant select on public.currencies, public.institutions, public.exchange_rates to authenticated;
create policy read on public.currencies for select to authenticated using (true);
create policy read on public.institutions for select to authenticated using (true);
create policy read on public.exchange_rates for select to authenticated using (true);

-- Own profile
grant select on public.profiles to authenticated;
grant update (display_name, default_currency, time_zone, settings, auto_add_group_id)
  on public.profiles to authenticated;
create policy read_own on public.profiles for select to authenticated using (id = (select auth.uid()));
create policy update_own on public.profiles for update to authenticated
  using (id = (select auth.uid()))
  with check (id = (select auth.uid()) and (auto_add_group_id is null or private.is_member(auto_add_group_id)));

-- Own devices, for push
grant select, delete on public.devices to authenticated;
grant insert (user_id, push_token, last_seen_at) on public.devices to authenticated;
grant update (push_token, last_seen_at, deleted_at) on public.devices to authenticated;
create policy own on public.devices for all to authenticated
  using (user_id = (select auth.uid())) with check (user_id = (select auth.uid()));

-- Groups
grant select on public.groups, public.members, public.settlements to authenticated;
create policy read_member on public.groups for select to authenticated using (private.is_member(id));
create policy read_member on public.members for select to authenticated using (private.is_member(group_id));
create policy read_member on public.settlements for select to authenticated using (private.is_member(group_id));

-- Mailboxes: never the credential or the sync position
grant select (id, owner_id, provider, address, status, created_at, updated_at, version, deleted_at)
  on public.email_accounts to authenticated;
create policy read_own on public.email_accounts for select to authenticated using (owner_id = (select auth.uid()));

grant select on public.email_refs, public.parse_failures, public.sync_runs to authenticated;
create policy read_own on public.email_refs for select to authenticated
  using (private.owns_email_account(email_account_id));
create policy read_own on public.parse_failures for select to authenticated
  using (private.owns_email_account(email_account_id));
create policy read_own on public.sync_runs for select to authenticated
  using (private.owns_email_account(email_account_id));

-- Money
grant select on public.financial_accounts, public.merchant_rules, public.categories,
  public.transactions, public.splits, public.budgets, public.bills to authenticated;
create policy read_own on public.financial_accounts for select to authenticated
  using (owner_id = (select auth.uid()));
create policy read_own on public.merchant_rules for select to authenticated
  using (owner_id = (select auth.uid()));
create policy read_visible on public.categories for select to authenticated
  using ((owner_id is null and group_id is null) or owner_id = (select auth.uid()) or private.is_member(group_id));
create policy read_visible on public.transactions for select to authenticated
  using (payer_id = (select auth.uid()) or (group_id is not null and private.is_member(group_id)));
create policy read_visible on public.splits for select to authenticated
  using (private.can_see_transaction(transaction_id));
create policy read_visible on public.budgets for select to authenticated
  using (owner_id = (select auth.uid()) or private.is_member(group_id));
create policy read_visible on public.bills for select to authenticated
  using (owner_id = (select auth.uid()) or private.is_member(group_id));

-- invites: no client access; the invite-accept function handles codes.

-- A new account gets a profile and picks up memberships added by its verified email.
create function private.handle_auth_user() returns trigger
language plpgsql security definer set search_path = '' as $$
declare
  confirmed_email text := case when new.email_confirmed_at is not null then lower(new.email) end;
begin
  insert into public.profiles (id, display_name, verified_email)
  values (new.id, coalesce(new.raw_user_meta_data ->> 'full_name', new.raw_user_meta_data ->> 'name'), confirmed_email)
  on conflict (id) do update set verified_email = excluded.verified_email;

  if confirmed_email is not null then
    update public.members m set user_id = new.id,
      display_name = coalesce(m.display_name, (select p.display_name from public.profiles p where p.id = new.id))
    where m.email = confirmed_email and m.user_id is null and m.deleted_at is null
      and not exists (select 1 from public.members o where o.group_id = m.group_id and o.user_id = new.id);
  end if;
  return new;
end $$;

create trigger evenly_auth_user after insert or update of email, email_confirmed_at on auth.users
  for each row execute function private.handle_auth_user();

-- Sign-up allowlist. The hook is switched on in the dashboard of the develop project only.
create table public.signup_allowlist (
  id uuid primary key default gen_random_uuid(),
  email text not null unique,
  note text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);
create trigger touch before update on public.signup_allowlist
  for each row execute function private.touch_row();
alter table public.signup_allowlist enable row level security;
revoke all on public.signup_allowlist from anon, authenticated;
grant select, insert, update, delete on public.signup_allowlist to service_role;

create function public.hook_allowlist_signup(event jsonb) returns jsonb
language plpgsql stable set search_path = '' as $$
begin
  if exists (
    select 1 from public.signup_allowlist a
    where lower(a.email) = lower(event -> 'user' ->> 'email') and a.deleted_at is null
  ) then
    return '{}'::jsonb;
  end if;
  return jsonb_build_object('error', jsonb_build_object(
    'http_code', 403,
    'message', 'This address is not on the list for the test version.'
  ));
end $$;

grant usage on schema public to supabase_auth_admin;
grant select on public.signup_allowlist to supabase_auth_admin;
create policy auth_reads on public.signup_allowlist for select to supabase_auth_admin using (true);
grant execute on function public.hook_allowlist_signup(jsonb) to supabase_auth_admin;
revoke execute on function public.hook_allowlist_signup(jsonb) from public, anon, authenticated;
