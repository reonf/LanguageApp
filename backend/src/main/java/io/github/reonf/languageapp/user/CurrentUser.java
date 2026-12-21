package io.github.reonf.languageapp.user;

import java.util.UUID;

/**
 * The authenticated caller, derived only from the verified access token. Controllers take it as a method parameter
 * (see {@link CurrentUserArgumentResolver}) and scope every query by {@link #id()}. A user ID in a request body or
 * path is never trusted (threat model B2).
 */
public record CurrentUser(UUID id, Plan plan) {}
