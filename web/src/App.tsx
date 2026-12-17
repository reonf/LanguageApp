// Placeholder root component until the first real screens (M2). It imports from
// @languageapp/core to prove the workspace link between web and core works.
import { CORE_PACKAGE_NAME } from "@languageapp/core";

export function App() {
  return (
    <main>
      <h1>LanguageApp</h1>
      <p>Powered by {CORE_PACKAGE_NAME}</p>
    </main>
  );
}
