package io.github.reonf.languageapp.auth;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.PlainJWT;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Date;
import java.util.List;

/**
 * Creates access tokens for tests, signed with a throwaway RSA key instead of Auth0's. Tests never contact the real
 * tenant.
 */
public final class TestJwts {

    public static final String ISSUER = "https://languageapp-dev.eu.auth0.com/";
    public static final String AUDIENCE = "https://api.languageapp";

    /** The key the test JwtDecoder trusts (stands in for Auth0's published key). */
    public static final RSAKey TRUSTED_KEY = generateKey("trusted");

    /** A key the API does not trust (stands in for an attacker's key). */
    public static final RSAKey UNTRUSTED_KEY = generateKey("attacker");

    private TestJwts() {}

    /** Claims of a token that passes every check, for {@code subject}. */
    public static JWTClaimsSet.Builder validClaims(String subject) {
        Instant now = Instant.now();
        return new JWTClaimsSet.Builder()
                .issuer(ISSUER)
                .audience(List.of(AUDIENCE, ISSUER + "userinfo"))
                .subject(subject)
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(3600)));
    }

    public static String sign(JWTClaimsSet claims, RSAKey key) {
        try {
            SignedJWT jwt = new SignedJWT(
                    new JWSHeader.Builder(JWSAlgorithm.RS256)
                            .keyID(key.getKeyID())
                            .build(),
                    claims);
            jwt.sign(new RSASSASigner(key));
            return jwt.serialize();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }

    /** An {@code Authorization} header value with a valid token for {@code subject}. */
    public static String bearer(String subject) {
        return "Bearer " + signedValid(subject);
    }

    public static String signedValid(String subject) {
        return sign(validClaims(subject).build(), TRUSTED_KEY);
    }

    /** An unsigned token ({@code "alg": "none"}), the classic JWT forgery. */
    public static String unsigned(JWTClaimsSet claims) {
        return new PlainJWT(claims).serialize();
    }

    private static RSAKey generateKey(String keyId) {
        try {
            return new RSAKeyGenerator(2048).keyID(keyId).generate();
        } catch (JOSEException e) {
            throw new IllegalStateException(e);
        }
    }
}
