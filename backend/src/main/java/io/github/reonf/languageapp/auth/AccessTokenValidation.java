package io.github.reonf.languageapp.auth;

import java.util.List;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;

/**
 * The checks every access token must pass after its signature is verified. Shared by the production decoder and the
 * tests, so the tests exercise exactly these rules (threat model B1).
 */
public final class AccessTokenValidation {

    /** Length of users.auth0_subject. Auth0 subjects are far shorter (e.g. "auth0|" plus 24 hex characters). */
    static final int MAX_SUBJECT_LENGTH = 255;

    private AccessTokenValidation() {}

    /**
     * @return a validator checking expiry and not-before (with Spring's default clock skew), the issuer, and that the
     *     audience contains our API identifier, and that a subject (our user key) is present and fits the users table
     */
    public static OAuth2TokenValidator<Jwt> validator(AuthProperties properties) {
        OAuth2TokenValidator<Jwt> timestampsAndIssuer = JwtValidators.createDefaultWithIssuer(properties.issuerUri());
        OAuth2TokenValidator<Jwt> audience = new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD, aud -> aud != null && aud.contains(properties.audience()));
        OAuth2TokenValidator<Jwt> subject = new JwtClaimValidator<String>(
                JwtClaimNames.SUB, sub -> sub != null && !sub.isBlank() && sub.length() <= MAX_SUBJECT_LENGTH);
        return new DelegatingOAuth2TokenValidator<>(timestampsAndIssuer, audience, subject);
    }
}
