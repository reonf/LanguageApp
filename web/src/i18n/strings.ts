// All user-facing UI text lives here, so translating the UI later means adding one file per language
// instead of hunting through components. English only for now.
export const strings = {
  appTitle: "LanguageApp",
  loading: "Loading…",
  logIn: "Log in",
  logOut: "Log out",
  signedInAs: (email: string) => `Signed in as ${email}`,
  checkToken: "Check access token",
  tokenAudience: "Audience",
  tokenExpires: "Expires",
  tokenError: (message: string) => `Could not get an access token: ${message}`,
  authError: (message: string) => `Login problem: ${message}`,
  accountLoading: "Loading your account…",
  accountError: (message: string) => `Could not load your account: ${message}`,
  plan: "Plan",
  features: "Features",
} as const;
