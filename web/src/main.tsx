import { StrictMode } from "react";
import { createRoot, hydrateRoot } from "react-dom/client";
import { App } from "./App";
import { routeFor } from "./routes";
import "./styles.css";

const root = document.getElementById("root");
if (root) {
  const route = routeFor(window.location.pathname);
  const app = (
    <StrictMode>
      <App route={route} />
    </StrictMode>
  );
  // Built pages arrive already rendered; the dev server sends an empty shell.
  if (root.firstElementChild) hydrateRoot(root, app);
  else {
    document.title = route.title;
    createRoot(root).render(app);
  }
}
