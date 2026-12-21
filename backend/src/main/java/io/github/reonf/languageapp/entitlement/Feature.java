package io.github.reonf.languageapp.entitlement;

/**
 * Capabilities that a plan may or may not include. Code asks "does this user have feature X?" and never checks the plan
 * directly, so the pricing model can change in one place ({@link EntitlementService}).
 *
 * <p>Deliberately absent: studying due reviews. Due reviews are never gated, because blocking them makes users forget
 * what they learned.
 */
public enum Feature {
    /** More than one "Due today" session per day. */
    EXTRA_SESSIONS,
    /** A daily new-card limit above the free default. */
    HIGHER_NEW_CARD_LIMIT,
    /** Creating cards from a photo (phase 2). */
    PHOTO_IMPORT
}
