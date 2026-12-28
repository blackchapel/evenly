# Security and privacy

Financial data is private by default. Others see it only when it is in a household or group they belong to.

| Area | Control |
| --- | --- |
| Access | Row level security on every table: owner, or member of the row's group. Tests prove outsiders see nothing |
| Email tokens | Kept in Vault; readable only by server functions; never sent to the phone |
| Secrets | Provider client secrets and the Supabase secret key live only on the server and in GitHub secrets |
| Email content | Read in memory and discarded; only parsed fields and message IDs are stored |
| Sender trust | Only mail with a DMARC pass from a known sender domain is parsed |
| Logs | No amounts, merchant names, email text or tokens |
| Phone | Session tokens encrypted with a Keystore key; cache wiped on sign-out; excluded from Android backup |
| Forwarding | Only `auth`, `rest` and `functions` are passed to Supabase, over HTTPS, never cached. Access rules still decide what anyone can read |
| Invites | Long random codes, 7-day expiry, limited attempts |
| Deletion | Disconnecting a mailbox revokes its token; deleting an account removes personal data |
| Public repository | No secrets or real data in git; CI rejects key and email files; backups never go to GitHub |

A public launch needs Google's verification and a yearly security assessment (`gmail.readonly` is a restricted scope).
