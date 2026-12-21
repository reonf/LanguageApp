package io.github.reonf.languageapp.auth;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Settings for validating Auth0 access tokens ({@code languageapp.auth.*} in application.yml). The app refuses to
 * start if one is missing.
 *
 * @param issuerUri the Auth0 tenant URL; must equal the token's {@code iss} claim (with trailing slash)
 * @param audience our API identifier; must be contained in the token's {@code aud} claim
 */
@Validated
@ConfigurationProperties("languageapp.auth")
public record AuthProperties(
        @NotBlank String issuerUri, @NotBlank String audience) {

    /** Auth0 publishes its public signing keys at this standard location. */
    public String jwkSetUri() {
        return issuerUri + ".well-known/jwks.json";
    }
}
