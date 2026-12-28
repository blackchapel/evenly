import type { ComponentType } from "react";
import { Home } from "./pages/Home";
import { Invite } from "./pages/Invite";
import { NotFound } from "./pages/NotFound";
import { Privacy } from "./pages/Privacy";

export interface Route {
  path: string;
  file: string;
  title: string;
  Page: ComponentType;
}

export const notFound: Route = { path: "/404", file: "404.html", title: "Page not found · Evenly", Page: NotFound };

export const routes: Route[] = [
  { path: "/", file: "index.html", title: "Evenly: expenses that split themselves", Page: Home },
  { path: "/privacy", file: "privacy.html", title: "Privacy · Evenly", Page: Privacy },
  { path: "/invite", file: "invite.html", title: "Invite · Evenly", Page: Invite },
  notFound,
];

export function routeFor(pathname: string): Route {
  if (pathname.startsWith("/i/")) return routes.find((r) => r.path === "/invite") ?? notFound;
  const path = pathname.replace(/\/+$/, "") || "/";
  return routes.find((r) => r.path === path) ?? notFound;
}
