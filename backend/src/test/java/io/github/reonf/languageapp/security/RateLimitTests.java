package io.github.reonf.languageapp.security;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.reonf.languageapp.TestcontainersConfiguration;
import io.github.reonf.languageapp.auth.TestJwtDecoderConfiguration;
import io.github.reonf.languageapp.auth.TestJwts;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** Threat model B8: one caller cannot flood the API. A tiny limit keeps the tests fast. */
@SpringBootTest(properties = "languageapp.rate-limit.requests-per-minute=3")
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestJwtDecoderConfiguration.class})
class RateLimitTests {

    @Autowired
    private MockMvcTester mvc;

    private MvcTestResult getMeAs(String subject) {
        return mvc.get()
                .uri("/api/me")
                .header(HttpHeaders.AUTHORIZATION, TestJwts.bearer(subject))
                .exchange();
    }

    private static String newSubject() {
        return "auth0|" + UUID.randomUUID();
    }

    @Test
    void requestsOverTheLimitGet429WithRetryAfter() {
        String alice = newSubject();
        for (int i = 0; i < 3; i++) {
            assertThat(getMeAs(alice)).hasStatus(HttpStatus.OK);
        }
        assertThat(getMeAs(alice))
                .hasStatus(HttpStatus.TOO_MANY_REQUESTS)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .headers()
                .containsHeader(HttpHeaders.RETRY_AFTER);
    }

    @Test
    void eachUserHasTheirOwnLimit() {
        String alice = newSubject();
        for (int i = 0; i < 4; i++) {
            getMeAs(alice);
        }
        assertThat(getMeAs(newSubject())).hasStatus(HttpStatus.OK);
    }

    @Test
    void requestsWithoutTokenAreLimitedByIp() {
        for (int i = 0; i < 3; i++) {
            assertThat(mvc.get().uri("/api/me")).hasStatus(HttpStatus.UNAUTHORIZED);
        }
        assertThat(mvc.get().uri("/api/me")).hasStatus(HttpStatus.TOO_MANY_REQUESTS);
    }

    @Test
    void healthCheckIsNeverLimited() {
        for (int i = 0; i < 5; i++) {
            assertThat(mvc.get().uri("/actuator/health")).hasStatus(HttpStatus.OK);
        }
    }
}
