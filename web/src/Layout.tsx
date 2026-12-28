import type { ReactNode } from "react";
import { site } from "./config";

export function Layout({ children }: { children: ReactNode }) {
  return (
    <div className="shell">
      <header>
        <a className="brand" href="/">
          <img src="/icon.svg" alt="" width="36" height="36" />
          <span>evenly</span>
        </a>
      </header>
      <main>{children}</main>
      <footer>
        <a href="/privacy">Privacy</a>
        <a href={site.repository}>Source code</a>
      </footer>
    </div>
  );
}
