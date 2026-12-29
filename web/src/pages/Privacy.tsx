import { site } from "../config";

export function Privacy() {
  return (
    <article>
      <h1>Privacy policy</h1>
      <p className="status">Last updated {site.policyUpdated}. Evenly is in development and not yet available.
        This is how it is designed to handle data; the policy will be checked against the app before release.</p>

      <h2>What Evenly reads</h2>
      <p>You sign in with Google, which gives Evenly your name and email address. Separately, and only if you choose,
        you can connect a Gmail account with read-only access. Evenly looks for transaction emails from banks and card
        issuers. It cannot send, change or delete your mail.</p>

      <h2>What is stored</h2>
      <p>The amount, currency, date, merchant, category and account ending of each transaction, the ID of the email it
        came from, and the access token for your mailbox, kept encrypted. Email text is read, used and discarded; it is
        not stored. Data is kept with Supabase in Mumbai, India, with encrypted backups held by the operator. The
        app reaches Supabase through this domain, so its requests, including sign-in tokens, pass through our host,
        Vercel, which forwards them and keeps ordinary request logs.</p>

      <h2>Who can see it</h2>
      <p>Your data is private to you. An expense you place in a household or group is visible to its members.
        Notifications are triggered through Google Firebase Cloud Messaging, which receives a signal to refresh and no
        financial details.</p>

      <h2>What Evenly does not do</h2>
      <p>No advertising, no selling or renting of data, no analytics trackers, and no AI services on your financial
        data. This website sets no cookies; its host, Vercel, keeps ordinary request logs.</p>

      <h2>Google user data</h2>
      <p>Evenly's use of information received from Google APIs adheres to the{" "}
        <a href="https://developers.google.com/terms/api-services-user-data-policy">Google API Services User Data
        Policy</a>, including the Limited Use requirements.</p>

      <h2>Your choices</h2>
      <p>Disconnect a mailbox at any time; its access is revoked. Delete your account to remove your personal data.
        Shared expenses stay for other members under a neutral name.</p>

      <h2>Contact</h2>
      <p><a href={site.issues}>Open an issue on GitHub</a>. Issues are public, so do not include personal or
        financial details. A private contact will be added before release.</p>
    </article>
  );
}
