import { useEffect, useState } from "react";

export function Invite() {
  const [code, setCode] = useState("");
  useEffect(() => {
    const match = window.location.pathname.match(/^\/i\/([A-Za-z0-9_-]{1,64})\/?$/);
    if (match) setCode(match[1] ?? "");
  }, []);

  return (
    <>
      <h1>You have been invited to Evenly.</h1>
      {code ? (
        <p className="lead">
          Invite code: <code>{code}</code>
        </p>
      ) : null}
      <p className="status">Evenly is in development, so invites cannot be accepted yet.</p>
    </>
  );
}
