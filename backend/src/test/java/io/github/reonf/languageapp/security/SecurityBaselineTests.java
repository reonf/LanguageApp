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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Security headers, CORS and the error format (threat model B9, B11). */
@SpringBootTest
@AutoConfigureMockMvc
@Import({
    TestcontainersConfiguration.class,
    TestJwtDecoderConfiguration.class,
    SecurityBaselineTests.FailingController.class
})
class SecurityBaselineTests {

    private static final String WEB_APP_ORIGIN = "http://localhost:5173";

    /** Test-only endpoint that fails with a message that must never reach the client. */
    @RestController
    static class FailingController {
        @GetMapping("/api/test/fail")
        String fail() {
            throw new IllegalStateException("db password is hunter2");
        }
    }

    @Autowired
    private MockMvcTester mvc;

    private MvcTestResult getWithToken(String path) {
        return mvc.get()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, TestJwts.bearer("auth0|" + UUID.randomUUID()))
                .exchange();
    }

    @Test
    void responsesCarrySecurityHeaders() {
        assertThat(mvc.get().uri("/actuator/health"))
                .headers()
                .hasValue("X-Content-Type-Options", "nosniff")
                .hasValue("X-Frame-Options", "DENY")
                .hasValue("Content-Security-Policy", "default-src 'none'; frame-ancestors 'none'")
                .hasValue("Referrer-Policy", "no-referrer");
    }

    @Test
    void apiResponsesAreNotCached() {
        assertThat(getWithToken("/api/me"))
                .headers()
                .hasHeaderSatisfying(
                        HttpHeaders.CACHE_CONTROL,
                        values -> assertThat(values)
                                .anySatisfy(value -> assertThat(value).contains("no-store")));
    }

    @Test
    void httpsResponsesCarryHsts() {
        assertThat(mvc.get().uri("/actuator/health").secure(true))
                .headers()
                .containsHeader("Strict-Transport-Security");
    }

    @Test
    void corsPreflightFromTheWebAppIsAllowed() {
        assertThat(mvc.options()
                        .uri("/api/me")
                        .header(HttpHeaders.ORIGIN, WEB_APP_ORIGIN)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization"))
                .hasStatus(HttpStatus.OK)
                .headers()
                .hasValue(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, WEB_APP_ORIGIN);
    }

    @Test
    void corsPreflightFromAnotherOriginIsRejected() {
        assertThat(mvc.options()
                        .uri("/api/me")
                        .header(HttpHeaders.ORIGIN, "https://evil.example")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .hasStatus(HttpStatus.FORBIDDEN)
                .headers()
                .doesNotContainHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN);
    }

    @Test
    void unknownPathReturnsProblemDetails() {
        assertThat(getWithToken("/api/does-not-exist"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo(404);
    }

    @Test
    void unexpectedErrorsRevealNoDetails() {
        MvcTestResult result = getWithToken("/api/test/fail");
        assertThat(result)
                .hasStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson()
                .extractingPath("$.detail")
                .isEqualTo("An unexpected error occurred.");
        assertThat(result).bodyText().doesNotContain("hunter2").doesNotContain("IllegalStateException");
    }
}
