// Login spike UI (M1 step 1): log in and out, show who is signed in, and check that an access token for
// our API can be obtained. Replaced by the real app shell once screens exist.
import { useAuth0 } from "@auth0/auth0-react";
import { useState } from "react";
import { AccountInfo } from "../api/AccountInfo";
import { strings } from "../i18n/strings";
import { decodeJwtClaims, type DisplayClaims } from "./decodeJwtClaims";

export function AuthStatus() {
  const {
    isLoading,
    isAuthenticated,
    user,
    error,
    loginWithRedirect,
    logout,
    getAccessTokenSilently,
  } = useAuth0();
  const [claims, setClaims] = useState<DisplayClaims | null>(null);
  const [tokenError, setTokenError] = useState<string | null>(null);

  async function checkToken() {
    setTokenError(null);
    try {
      const token = await getAccessTokenSilently();
      if (!token) {
        throw new Error("Auth0 returned no access token");
      }
      setClaims(decodeJwtClaims(token));
    } catch (e) {
      setClaims(null);
      setTokenError(e instanceof Error ? e.message : String(e));
    }
  }

  if (isLoading) {
    return <p>{strings.loading}</p>;
  }

  if (!isAuthenticated) {
    return (
      <section>
        {error && <p role="alert">{strings.authError(error.message)}</p>}
        <button type="button" onClick={() => void loginWithRedirect()}>
          {strings.logIn}
        </button>
      </section>
    );
  }

  return (
    <section>
      <p>{strings.signedInAs(user?.email ?? "?")}</p>
      <AccountInfo />
      <button type="button" onClick={() => void checkToken()}>
        {strings.checkToken}
      </button>{" "}
      <button
        type="button"
        onClick={() =>
          void logout({ logoutParams: { returnTo: window.location.origin } })
        }
      >
        {strings.logOut}
      </button>
      {claims && (
        <dl>
          <dt>{strings.tokenAudience}</dt>
          <dd>
            {Array.isArray(claims.aud) ? claims.aud.join(", ") : claims.aud}
          </dd>
          <dt>{strings.tokenExpires}</dt>
          <dd>
            {claims.exp ? new Date(claims.exp * 1000).toLocaleString() : "?"}
          </dd>
        </dl>
      )}
      {tokenError && <p role="alert">{strings.tokenError(tokenError)}</p>}
    </section>
  );
}
