// Loads GET /api/me (the user's plan and features) once the user is signed in.
// Temporary home: the offline-first data layer (M2/M5) will cache this so it works without a network.
import { useAuth0 } from "@auth0/auth0-react";
import type { MeResponse } from "@languageapp/core";
import { useEffect, useMemo, useState } from "react";
import { createApiClient, readApiBaseUrl } from "./apiClient";

export type MeState =
  | { status: "loading" }
  | { status: "loaded"; me: MeResponse }
  | { status: "error"; message: string };

export function useMe(): MeState {
  const { getAccessTokenSilently } = useAuth0();
  const client = useMemo(
    () =>
      createApiClient({
        baseUrl: readApiBaseUrl(import.meta.env),
        getAccessToken: async () => {
          const token = await getAccessTokenSilently();
          if (!token) {
            throw new Error("Auth0 returned no access token");
          }
          return token;
        },
      }),
    [getAccessTokenSilently],
  );
  const [state, setState] = useState<MeState>({ status: "loading" });

  useEffect(() => {
    // Ignore a late answer if the component unmounted (or React re-ran the effect) meanwhile.
    let cancelled = false;
    client
      .GET("/api/me")
      .then(({ data, response }) => {
        if (cancelled) return;
        setState(
          data
            ? { status: "loaded", me: data }
            : { status: "error", message: `HTTP ${response.status}` },
        );
      })
      .catch((e: unknown) => {
        if (cancelled) return;
        setState({
          status: "error",
          message: e instanceof Error ? e.message : String(e),
        });
      });
    return () => {
      cancelled = true;
    };
  }, [client]);

  return state;
}
