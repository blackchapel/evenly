# 0004 Push messages carry no financial data
**Decision.** Firebase Cloud Messaging sends only a signal to sync; the phone writes the notification from fetched rows.
**Why.** Amounts and merchants never pass through a third party.
**Consequences.** A notification needs a short network fetch first. Daily and monthly summaries are built on the phone.
