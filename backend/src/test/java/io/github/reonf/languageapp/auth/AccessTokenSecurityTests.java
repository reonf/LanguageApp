package io.github.reonf.languageapp.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.nimbusds.jwt.JWTClaimsSet;
import io.github.reonf.languageapp.TestcontainersConfiguration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** Threat model B1: only valid Auth0 access tokens for our API are accepted. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestJwtDecoderConfiguration.class})
class AccessTokenSecurityTests {

    @Autowired
    private MockMvcTester mvc;

    private MvcTestResult getMe(String token) {
        return mvc.get()
                .uri("/api/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange();
    }

    @Test
    void validTokenIsAccepted() {
        assertThat(getMe(TestJwts.signedValid("auth0|alice"))).hasStatus(HttpStatus.OK);
    }

    @Test
    void tokenWithoutSubjectIsRejected() {
        JWTClaimsSet claims = TestJwts.validClaims("auth0|alice").subject(null).build();
        assertThat(getMe(TestJwts.sign(claims, TestJwts.TRUSTED_KEY))).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void tokenWithOversizedSubjectIsRejected() {
        assertThat(getMe(TestJwts.signedValid("auth0|" + "x".repeat(250)))).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void requestWithoutTokenIsRejected() {
        assertThat(mvc.get().uri("/api/me")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void expiredTokenIsRejected() {
        Instant past = Instant.now().minusSeconds(7200);
        JWTClaimsSet claims = TestJwts.validClaims("auth0|alice")
                .issueTime(Date.from(past))
                .expirationTime(Date.from(past.plusSeconds(3600)))
                .build();
        assertThat(getMe(TestJwts.sign(claims, TestJwts.TRUSTED_KEY))).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void tokenForAnotherApiIsRejected() {
        JWTClaimsSet claims = TestJwts.validClaims("auth0|alice")
                .audience(List.of("https://some-other-api"))
                .build();
        assertThat(getMe(TestJwts.sign(claims, TestJwts.TRUSTED_KEY))).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void tokenFromAnotherIssuerIsRejected() {
        JWTClaimsSet claims = TestJwts.validClaims("auth0|alice")
                .issuer("https://attacker.eu.auth0.com/")
                .build();
        assertThat(getMe(TestJwts.sign(claims, TestJwts.TRUSTED_KEY))).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void tokenSignedWithUntrustedKeyIsRejected() {
        String forged = TestJwts.sign(TestJwts.validClaims("auth0|alice").build(), TestJwts.UNTRUSTED_KEY);
        assertThat(getMe(forged)).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void unsignedTokenIsRejected() {
        String unsigned = TestJwts.unsigned(TestJwts.validClaims("auth0|alice").build());
        assertThat(getMe(unsigned)).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void tamperedPayloadIsRejected() {
        String token = TestJwts.signedValid("auth0|alice");
        String bobsToken = TestJwts.signedValid("auth0|bob");
        // Alice's header and signature with Bob's claims: the signature no longer matches.
        String[] alice = token.split("\\.");
        String[] bob = bobsToken.split("\\.");
        assertThat(getMe(alice[0] + "." + bob[1] + "." + alice[2])).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void healthCheckStaysPublic() {
        assertThat(mvc.get().uri("/actuator/health")).hasStatus(HttpStatus.OK);
    }
}
