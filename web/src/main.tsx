// Entry point: index.html loads this file, which mounts the React tree into <div id="root">.
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { App } from "./App";

const rootElement = document.getElementById("root");
if (rootElement === null) {
  throw new Error('index.html is missing <div id="root">');
}

// StrictMode runs extra development-only checks (e.g. renders twice to expose side effects).
createRoot(rootElement).render(
  <StrictMode>
    <App />
  </StrictMode>,
);
