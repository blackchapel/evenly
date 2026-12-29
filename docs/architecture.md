# Architecture

Taken from the technical requirements. Planned design; see SYSTEM_STATE.md for what exists.

```
Android app (Compose, Room) ──> api.evenly… (Vercel, forwards only) ──> Supabase Auth
        │  ▲                    Postgres (row level security, SQL functions, Vault)
        │  └── FCM signal <──── Edge Functions <── pg_cron every minute
        └────> data API              │
                                     └──> Gmail API (read only)
Website (Vercel): home, privacy, invite links
```

## Design principles and patterns

Business rules depend on interfaces, and vendor or bank details sit behind them. Adding a provider, bank, split method or currency should add code, not rewrite it.

| Principle | How it applies |
| --- | --- |
| Single responsibility | Fetching, parsing, categorising, splitting and saving are separate modules |
| Open/closed | A new bank or provider is a new class plus one registry entry |
| Liskov substitution | Every implementation of an interface passes the same contract tests |
| Interface segregation | Small interfaces; a parser never sees mailbox credentials |
| Dependency inversion | Use cases receive interfaces, injected by Hilt in the app and by a composition root in functions |
| DRY | One definition per rule. The server decides split shares; the app’s preview runs the same test cases |
| Separation of concerns | UI → use cases → repositories → data sources; no layer is skipped |

| Pattern | Used for |
| --- | --- |
| Strategy | Split methods, bank parsers, exchange rate sources |
| Factory with registry | Choosing the email provider and the parser for a message |
| Adapter | Turning Gmail responses into a common message shape |
| Chain of responsibility | Categorising and duplicate matching |
| Repository | Hiding Room, Supabase and SQL from business rules |
| Observer | Room Flows update the screens |
| Outbox | Sending offline changes safely |

In TypeScript, the main extension points look like this:

```ts
interface EmailProvider {
  changesSince(cursor: string): Promise<{ messageIds: string[]; cursor: string }>;
  getMessage(id: string): Promise<EmailMessage>;
  revoke(): Promise<void>;
}

interface TransactionParser {
  canParse(message: EmailMessage): boolean;
  parse(message: EmailMessage): ParsedMessage | null; // spend, spend notice, refund, transfer, bill or bill payment
}

interface Categoriser {
  categorise(tx: ParsedTransaction): CategoryId | null; // null passes to the next
}

interface ExchangeRateProvider {
  rate(from: CurrencyCode, to: CurrencyCode, on: string): Promise<number | null>;
}
```

In the database, each split method is its own SQL function, chosen by one dispatcher. Patterns are used only where behaviour really varies.

| To add | Change |
| --- | --- |
| Another email provider | One EmailProvider adapter and its registry entry |
| A bank | An institutions row, one parser and fixture emails |
| A split method | One strategy in the app and one SQL function |
| A currency | One row in currencies |
| Faster mail triggers | A new caller of the same sync use case |

## Android app

The app uses one activity, Compose screens and a repository layer. Screens read only from Room, so they work offline and update when sync writes new rows.

| Concern | Decision |
| --- | --- |
| Language and UI | Kotlin, Jetpack Compose, Material 3 with dynamic colour (a fixed seed colour below Android 12) |
| Minimum Android | Android 8.0 (API 26) |
| Structure | ui, domain, data packages; ViewModels expose StateFlow; Hilt for wiring |
| Network and storage | supabase-kt client, Room database, DataStore for settings |
| Background | WorkManager: send the outbox, sync periodically; local notifications for bills |
| Navigation | Bottom tabs Home, Activity, Shared, Insights, Bills; detail screens keep the tab they were opened from |
| Add expense | Bottom sheet, swipe down to close, amount focused, Save stays above the keyboard |

Offline rules

New records get their ID on the phone, so sending one twice cannot duplicate it.

Changes wait in an outbox and are sent in order.

Each row has a version number. If the server’s copy is newer, it wins and the app says so.

Deletes are marked rather than removed, so other phones learn about them.

## Sign-in and email connection

Signing in and reading mail are two separate consents. A person can use Evenly without connecting any mailbox.

Sign-in

The app gets a Google ID token through Credential Manager, with a hashed nonce.

It passes the token and raw nonce to Supabase Auth, which returns a session.

Connect an email account (Gmail shown) (repeat for each mailbox)

The app calls mail-connect with the provider name to get a consent link with a one-time state value.

The link opens in a browser tab, asking for read-only, offline access and showing the account chooser. For Gmail the scope is gmail.readonly.

The provider redirects to mail-connect, which checks state and exchanges the code for tokens.

The refresh token goes into Vault. The function returns to the app.

The first import starts.

The browser flow is chosen because it lets the person pick any mailbox. Android’s authorization library defaults to the signed-in account.

Gmail provider setup (version 1)

One project with the Gmail API enabled, a Web OAuth client and an Android OAuth client.

Set the consent screen to In production, even while unverified. In Testing, refresh tokens expire after 7 days.

Unverified apps show a warning screen and are capped at 100 users.

If Google rejects a refresh token, mark the mailbox needs_reconnect and show a banner.

## Email to transaction

The cursor moves only after the rows are saved, so a failed run repeats safely.

Budget per run: Edge Functions allow 2 seconds of CPU and 150 seconds of wall time on the free plan. One run handles several mailboxes and stops early when near the limit.

Cursor: each provider stores its own sync position. For Gmail it is the history ID.

Gmail quota: 6,000 units a minute per user. Listing history costs 2 units and fetching a message 20 or more (quota table).

First import: last 90 days by default, resumed across runs.

Expired cursor: Gmail returns 404; search recent mail again and rely on duplicate checks (sync guide).

Parsers: a registry picks the reader by the sender, then the first template that matches. Test emails are invented copies of each bank's wording, because the repository is public.

Currency: the parser reads the currency from the email. If the bank also states the billed amount, both are kept.

Cron call: pg_cron and pg_net send a secret key kept in Vault; the function rejects other callers (guide).

Later option: Gmail Pub/Sub can trigger the same function sooner. It needs a Google Cloud billing account, so it is not in version 1.

## Data model

One transaction belongs to the person who paid and, at most, to one household or group. Its split rows say who owes what. Every amount is stored as amount_minor (a whole number of the smallest unit) with an ISO 4217 currency_code. Every table has id, created_at, updated_at, version and deleted_at.

| Table | Key fields | Rules |
| --- | --- | --- |
| profiles | user ID, name, verified email, default currency, time zone, settings, auto-add group | One per signed-in user |
| email_accounts | owner, provider, address, credential secret ID, sync cursor, status, lock time | Unique per owner, provider and address |
| institutions | name, country, sender addresses, parser key | Shared reference data |
| financial_accounts | owner, institution, kind (bank, card, wallet, cash), masked number, currency | Built from emails or added by hand |
| transactions | payer, group (optional), financial account, amount, currency, converted amount, converted currency, rate, rate source, time, merchant, category, kind, source | Kind: expense, income, refund, card bill, transfer |
| email_refs | transaction, email account, message ID, bank reference | Unique on account and message ID |
| parse_failures | email account, message ID, reason, parser version | Feeds the review list |
| currencies | code, name, symbol, minor digits | Minor digits vary by currency |
| exchange_rates | from, to, date, rate, source | Unique per pair, date and source |
| categories | owner or group, name, emoji, colour | Built-in rows have no owner |
| merchant_rules | owner, merchant key, category | Latest choice wins |
| groups | name, kind (household, group), default currency |  |
| members | group, user (optional), email, role | A person without an account has only an email |
| splits | transaction, member, method, input value, share | Shares add up to the amount, in its currency |
| settlements | group, from, to, amount, currency, date | A record only; no money moves |
| invites | group, code, expiry, used by | Code expires after 7 days |
| budgets | owner or group, category (optional), period, limit, currency |  |
| bills | owner or group, name, amount, minimum due, currency, due date, repeat, financial account, paid by transaction |  |
| sync_runs | email account, start, end, counts, error | Kept 14 days |
| devices | user, push token, last seen | Removed on sign-out or when FCM rejects the token |

## Server APIs and business rules

Simple reads and writes go through Supabase’s data API, protected by row level security. Anything that changes several rows at once is a SQL function, so it succeeds or fails as a whole.

| Call | Kind | Purpose |
| --- | --- | --- |
| save_transaction | SQL function | Create or edit a transaction with its splits |
| set_category | SQL function | Change category, save the merchant rule, list similar past items |
| create_group, add_member, create_invite | SQL functions | Households, groups and invites |
| settle_up | SQL function | Record a settlement |
| sync_changes(since) | SQL function | Everything the user can see that changed after a cursor |
| mail-connect | Edge Function | Start, finish and remove an email connection, for any provider |
| mail-sync | Edge Function | Cron (secret key) or signed-in user (own mailboxes only) |
| invite-accept | Edge Function | Check the code, rate limit, join the group |
| account-delete | Edge Function | Revoke provider tokens and remove personal data |

Splitting

Methods: equal, percentage, exact amount, shares.

Percentages must total 100 and exact amounts must total the bill. Leftover minor units go to the largest remainders, so shares always add up.

Auto-add puts new expenses into the one household the user picked, split equally.

A member added by email is linked when someone signs in with that verified email.

Totals

My spending: my share of split expenses, plus the full amount of my unsplit ones, less refunds.

Paid by me: money that left my accounts for expenses.

Card bill payments and transfers between own accounts count in neither.

Currencies: totals are shown in the default currency, using the rate on the transaction date. Amounts with no rate are listed separately in their own currency.

Balances between people are kept per currency, so no exchange gain or loss is invented.

Categories, budgets and bills

A merchant rule beats the built-in list. Changing a category offers to update similar past transactions.

Budgets compare the month’s spending in the user’s time zone with the limit, converted to the budget’s currency.

Bill reminders are scheduled on the phone.

## Notifications

Evenly has four Android notification categories. A person turns each one on or off in Android’s notification settings, and the app’s Settings screen links there.

| Android category | When | Shows | Tap opens |
| --- | --- | --- | --- |
| Transactions | Each transaction captured from email | Amount, merchant, account, month total | That transaction |
| Daily summary | 22:00, on days with spending | Spent today and this month | Home |
| Monthly summary | 09:00 on the 1st | Last month’s total | Home |
| Bill reminders | Before a bill is due | Bill, amount, due date | Bills |

Instant alerts need push. Android runs periodic background work at most every 15 minutes. After saving new rows, mail-sync sends a message through Firebase Cloud Messaging (FCM), which is free.

No financial data in the push. It carries only a signal to sync. The phone fetches the rows and writes the notification itself.

Summaries are made on the phone. WorkManager syncs, then totals My spending from Room. Android may delay it while the phone is idle.

Only new purchases notify. The first import, manual entries and merged repeat emails add no alert. Only the payer is notified.

Permission and privacy. Android 13 and later asks for permission during onboarding. The lock screen hides amounts.

## Website, environments and operations

The website is a static site on Vercel with your domain: / home, /privacy, /i/CODE invite page, and /.well-known/assetlinks.json so invite links open the app.

| Environment | Backend | Use |
| --- | --- | --- |
| Local | Supabase CLI on your computer | Development and tests |
| Dev | Supabase free project 1 | Trying changes on a phone; sign-ups limited to an allowlist |
| Prod | Supabase free project 2 | Real data |

Releases: database changes as versioned migrations, applied to Dev first. App as a signed APK you install directly.

Backups: the free plan has none, so your computer takes a nightly encrypted pg_dump. Test a restore monthly. After restoring into a new project, mailboxes may need reconnecting.

Monitoring: the app shows last sync time per mailbox; sync_runs records errors.

| Free limit | Amount | Expected use |
| --- | --- | --- |
| Database | 500 MB | Small for a few users |
| Edge Function calls | 500,000 a month | About 43,200 from the timer, plus refreshes |
| Projects | 2 | Dev and Prod |
| Inactivity | Project pauses after 1 week | Check that scheduled runs prevent it |
| Vercel Hobby | Personal, non-commercial use only | Move plans if Evenly earns money |

Limits as checked on 27 December 2026 (Supabase pricing, Vercel terms). The domain renewal is the only running cost. Google Play would add a $25 one-time fee.

## Email parsing rules

Rules for every parser:

Trust the sender only when signed. Accept an email only if the mail provider reports a DMARC pass for a known sender domain.

Choose by template. One sender sends several kinds of email, so each template has its own parser.

Read the sentence or labelled field. Never take the first amount in the email, because footers carry offers.

Parse local formats. Dates come in several styles, and amounts may use Indian grouping such as 1,00,000.00. Use the institution’s time zone, and keep the date alone when there is no time.

Merge repeats by role. A fee notice attaches to the matching debit alert (same card, amount and date). Two ordinary alerts for equal amounts stay two purchases.

Never count a card bill twice. A bank debit that matches a bill payment in amount and date becomes a card bill, whichever email arrives first.

Recognise your own accounts. A transfer to a known account of yours is not spending. If the other account is unknown, ask once.

Match cards by their ending. One email shows four digits of a card and another five.

Clean merchant names. Ignore gateway prefixes, spaces and company suffixes, so two spellings of one shop match.
