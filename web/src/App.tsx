// Placeholder root component until the first real screens (M2). It imports from
// @languageapp/core to prove the workspace link between web and core works.
import { CORE_PACKAGE_NAME } from "@languageapp/core";
import { AuthStatus } from "./auth/AuthStatus";
import { strings } from "./i18n/strings";

export function App() {
  return (
    <main>
      <h1>{strings.appTitle}</h1>
      <AuthStatus />
      <p>
        <small>Powered by {CORE_PACKAGE_NAME}</small>
      </p>
    </main>
  );
}
