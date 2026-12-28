import { StrictMode } from "react";
import { renderToString } from "react-dom/server";
import { App } from "./App";
import { routes } from "./routes";

export const pages = routes.map((route) => ({
  file: route.file,
  title: route.title,
  html: renderToString(
    <StrictMode>
      <App route={route} />
    </StrictMode>,
  ),
}));
