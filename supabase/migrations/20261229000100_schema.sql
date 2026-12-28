-- Tables. Access rules are in the next migration.
create schema private;
revoke all on schema private from public;

create function private.touch_row() returns trigger
language plpgsql set search_path = '' as $$
begin
  new.updated_at := now();
  new.version := old.version + 1;
  return new;
end $$;

create table public.currencies (
  id uuid primary key default gen_random_uuid(),
  code text not null unique check (code ~ '^[A-Z]{3}$'),
  name text not null,
  symbol text not null,
  minor_digits smallint not null check (minor_digits between 0 and 4),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

create table public.profiles (
  id uuid primary key references auth.users (id) on delete cascade,
  display_name text,
  verified_email text,
  default_currency text not null default 'INR' references public.currencies (code),
  time_zone text not null default 'Asia/Kolkata',
  settings jsonb not null default '{}',
  auto_add_group_id uuid,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

create table public.groups (
  id uuid primary key default gen_random_uuid(),
  name text not null check (length(trim(name)) between 1 and 80),
  kind text not null check (kind in ('household', 'group')),
  default_currency text not null default 'INR' references public.currencies (code),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

alter table public.profiles
  add foreign key (auto_add_group_id) references public.groups (id) on delete set null;

-- A person without an account has only an email.
create table public.members (
  id uuid primary key default gen_random_uuid(),
  group_id uuid not null references public.groups (id) on delete cascade,
  user_id uuid references public.profiles (id) on delete set null,
  email text not null check (email = lower(email)),
  display_name text,
  role text not null default 'member' check (role in ('owner', 'member')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  unique (group_id, email),
  unique (group_id, user_id)
);

create table public.email_accounts (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles (id) on delete cascade,
  provider text not null check (provider ~ '^[a-z_]+$'),
  address text not null,
  credential_secret_id uuid,
  sync_cursor text,
  status text not null default 'active' check (status in ('active', 'needs_reconnect', 'disconnected')),
  locked_until timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  unique (owner_id, provider, address)
);

create table public.institutions (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  country text not null check (country ~ '^[A-Z]{2}$'),
  sender_addresses text[] not null default '{}',
  parser_key text not null unique,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

create table public.financial_accounts (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles (id) on delete cascade,
  institution_id uuid references public.institutions (id),
  kind text not null check (kind in ('bank', 'card', 'wallet', 'cash')),
  name text not null,
  masked_number text,
  currency_code text not null references public.currencies (code),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

-- Built-in categories have neither an owner nor a group.
create table public.categories (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles (id) on delete cascade,
  group_id uuid references public.groups (id) on delete cascade,
  name text not null check (length(trim(name)) between 1 and 40),
  emoji text not null,
  colour text not null check (colour ~ '^#[0-9a-fA-F]{6}$'),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  check (owner_id is null or group_id is null)
);
create unique index categories_built_in_name on public.categories (lower(name))
  where owner_id is null and group_id is null;

create table public.merchant_rules (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references public.profiles (id) on delete cascade,
  merchant_key text not null,
  category_id uuid not null references public.categories (id) on delete cascade,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  unique (owner_id, merchant_key)
);

create table public.transactions (
  id uuid primary key default gen_random_uuid(),
  payer_id uuid not null references public.profiles (id),
  group_id uuid references public.groups (id),
  financial_account_id uuid references public.financial_accounts (id) on delete set null,
  amount_minor bigint not null check (amount_minor >= 0),
  currency_code text not null references public.currencies (code),
  converted_amount_minor bigint check (converted_amount_minor >= 0),
  converted_currency_code text references public.currencies (code),
  rate numeric(20, 10) check (rate > 0),
  rate_source text,
  occurred_on date not null,
  occurred_at timestamptz, -- null when the email gives only a date
  merchant text,
  merchant_key text,
  category_id uuid references public.categories (id) on delete set null,
  kind text not null default 'expense' check (kind in ('expense', 'income', 'refund', 'card_bill', 'transfer')),
  source text not null check (source in ('email', 'manual')),
  note text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  check ((converted_amount_minor is null) = (converted_currency_code is null))
);
create index on public.transactions (payer_id, occurred_on desc);
create index on public.transactions (group_id, occurred_on desc);

create table public.email_refs (
  id uuid primary key default gen_random_uuid(),
  transaction_id uuid not null references public.transactions (id) on delete cascade,
  email_account_id uuid not null references public.email_accounts (id) on delete cascade,
  message_id text not null,
  bank_reference text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  unique (email_account_id, message_id)
);
create index on public.email_refs (transaction_id);

create table public.parse_failures (
  id uuid primary key default gen_random_uuid(),
  email_account_id uuid not null references public.email_accounts (id) on delete cascade,
  message_id text not null,
  reason text not null,
  parser_version integer not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  unique (email_account_id, message_id)
);

create table public.exchange_rates (
  id uuid primary key default gen_random_uuid(),
  from_currency text not null references public.currencies (code),
  to_currency text not null references public.currencies (code),
  rate_on date not null,
  rate numeric(20, 10) not null check (rate > 0),
  source text not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  unique (from_currency, to_currency, rate_on, source)
);

create table public.splits (
  id uuid primary key default gen_random_uuid(),
  transaction_id uuid not null references public.transactions (id) on delete cascade,
  member_id uuid not null references public.members (id),
  method text not null check (method in ('equal', 'percentage', 'exact', 'shares')),
  input_value numeric,
  share_minor bigint not null check (share_minor >= 0),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  unique (transaction_id, member_id)
);

-- A record only; no money moves.
create table public.settlements (
  id uuid primary key default gen_random_uuid(),
  group_id uuid not null references public.groups (id) on delete cascade,
  from_member_id uuid not null references public.members (id),
  to_member_id uuid not null references public.members (id),
  amount_minor bigint not null check (amount_minor > 0),
  currency_code text not null references public.currencies (code),
  settled_on date not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  check (from_member_id <> to_member_id)
);

create table public.invites (
  id uuid primary key default gen_random_uuid(),
  group_id uuid not null references public.groups (id) on delete cascade,
  code_hash text not null unique,
  expires_at timestamptz not null default now() + interval '7 days',
  used_by uuid references public.profiles (id) on delete set null,
  used_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

create table public.budgets (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles (id) on delete cascade,
  group_id uuid references public.groups (id) on delete cascade,
  category_id uuid references public.categories (id) on delete cascade,
  period text not null default 'month' check (period in ('month')),
  limit_minor bigint not null check (limit_minor > 0),
  currency_code text not null references public.currencies (code),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  check ((owner_id is null) <> (group_id is null))
);

create table public.bills (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid references public.profiles (id) on delete cascade,
  group_id uuid references public.groups (id) on delete cascade,
  name text not null,
  amount_minor bigint not null check (amount_minor >= 0),
  minimum_due_minor bigint check (minimum_due_minor >= 0),
  currency_code text not null references public.currencies (code),
  due_on date not null,
  repeat text not null default 'none' check (repeat in ('none', 'monthly', 'yearly')),
  financial_account_id uuid references public.financial_accounts (id) on delete set null,
  paid_by_transaction_id uuid references public.transactions (id) on delete set null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz,
  check ((owner_id is null) <> (group_id is null))
);

create table public.sync_runs (
  id uuid primary key default gen_random_uuid(),
  email_account_id uuid not null references public.email_accounts (id) on delete cascade,
  started_at timestamptz not null default now(),
  ended_at timestamptz,
  counts jsonb not null default '{}',
  error text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

create table public.devices (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles (id) on delete cascade,
  push_token text not null unique,
  last_seen_at timestamptz not null default now(),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  version integer not null default 1,
  deleted_at timestamptz
);

create index on public.members (user_id);
create index on public.splits (member_id);

do $$
declare t text;
begin
  for t in select tablename from pg_tables where schemaname = 'public' loop
    execute format('create trigger touch before update on public.%I for each row execute function private.touch_row()', t);
  end loop;
end $$;
