// Entry point: index.html loads this file, which mounts the React tree into <div id="root">.
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { App } from "./App";
import { readAuthConfig } from "./auth/authConfig";
import { AuthProvider } from "./auth/AuthProvider";

const rootElement = document.getElementById("root");
if (rootElement === null) {
  throw new Error('index.html is missing <div id="root">');
}

const authConfig = readAuthConfig(import.meta.env);

// StrictMode runs extra development-only checks (e.g. renders twice to expose side effects).
createRoot(rootElement).render(
  <StrictMode>
    <AuthProvider config={authConfig}>
      <App />
    </AuthProvider>
  </StrictMode>,
);
