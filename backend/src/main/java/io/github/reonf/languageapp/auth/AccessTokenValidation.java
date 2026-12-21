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

    private AccessTokenValidation() {}

    /**
     * @return a validator checking expiry and not-before (with Spring's default clock skew), the issuer, and that the
     *     audience contains our API identifier
     */
    public static OAuth2TokenValidator<Jwt> validator(AuthProperties properties) {
        OAuth2TokenValidator<Jwt> timestampsAndIssuer = JwtValidators.createDefaultWithIssuer(properties.issuerUri());
        OAuth2TokenValidator<Jwt> audience = new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD, aud -> aud != null && aud.contains(properties.audience()));
        return new DelegatingOAuth2TokenValidator<>(timestampsAndIssuer, audience);
    }
}
