package io.github.reonf.languageapp;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.reonf.languageapp.auth.TestJwtDecoderConfiguration;
import io.github.reonf.languageapp.auth.TestJwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** Starts the full application context against a real PostgreSQL and checks it is healthy. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestJwtDecoderConfiguration.class})
class LanguageAppApplicationTests {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void healthEndpointReportsUp() {
        assertThat(mvc.get().uri("/actuator/health"))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .extractingPath("$.status")
                .isEqualTo("UP");
    }

    @Test
    void healthEndpointHidesDetails() {
        assertThat(mvc.get().uri("/actuator/health")).bodyJson().doesNotHavePath("$.components");
    }

    @Test
    void otherActuatorEndpointsRequireAToken() {
        assertThat(mvc.get().uri("/actuator/env")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void otherActuatorEndpointsAreNotExposedEvenWithAToken() {
        assertThat(mvc.get()
                        .uri("/actuator/env")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + TestJwts.signedValid("auth0|alice")))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void connectsToPostgres18() {
        String version = jdbc.queryForObject("SHOW server_version", String.class);
        assertThat(version).startsWith("18.");
    }

    @Test
    void flywayHasRun() {
        Integer historyTables = jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.tables WHERE table_name = 'flyway_schema_history'",
                Integer.class);
        assertThat(historyTables).isEqualTo(1);
    }
}
