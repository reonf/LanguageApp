// Shows what the backend knows about the signed-in user (GET /api/me). Proves the full chain:
// Auth0 token → CORS → token validation → user provisioning → entitlements → typed client.
import { strings } from "../i18n/strings";
import { useMe } from "./useMe";

export function AccountInfo() {
  const state = useMe();

  if (state.status === "loading") {
    return <p>{strings.accountLoading}</p>;
  }
  if (state.status === "error") {
    return <p role="alert">{strings.accountError(state.message)}</p>;
  }
  return (
    <dl>
      <dt>{strings.plan}</dt>
      <dd>{state.me.plan}</dd>
      <dt>{strings.features}</dt>
      <dd>{state.me.features.join(", ")}</dd>
    </dl>
  );
}
