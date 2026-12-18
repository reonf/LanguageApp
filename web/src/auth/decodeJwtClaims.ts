// Reads the claims of a JWT for DISPLAY ONLY. It does not verify the signature: the browser must never
// trust a token's contents for decisions. Verification is the backend's job (resource server, ADR 0009).

export interface DisplayClaims {
  aud?: string | string[];
  iss?: string;
  exp?: number;
  scope?: string;
}

export function decodeJwtClaims(token: string): DisplayClaims {
  const payload = token.split(".")[1];
  if (payload === undefined) {
    throw new Error("Not a JWT: expected three dot-separated parts");
  }
  // JWTs use base64url (- and _ instead of + and /, no padding); atob() needs standard base64.
  const base64 = payload.replace(/-/g, "+").replace(/_/g, "/");
  const json = atob(
    base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), "="),
  );
  return JSON.parse(json) as DisplayClaims;
}
