package io.github.reonf.languageapp.user;

/** A user's subscription plan. Only stored in v1; the entitlements service will read it. Never set by the client. */
public enum Plan {
    FREE,
    PRO
}
