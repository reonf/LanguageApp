package io.github.reonf.languageapp.openapi;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.reonf.languageapp.TestcontainersConfiguration;
import io.github.reonf.languageapp.auth.TestJwtDecoderConfiguration;
import io.github.reonf.languageapp.auth.TestJwts;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/**
 * Keeps the committed OpenAPI spec ({@code packages/core/openapi.json}) identical to what the code produces, so the
 * TypeScript client can never silently drift from the API. Regenerate with {@code npm run api:update} from the repo
 * root.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestJwtDecoderConfiguration.class})
class OpenApiSpecTests {

    /** Maven runs tests from the backend folder. */
    private static final Path SPEC_FILE = Path.of("../packages/core/openapi.json");

    @Autowired
    private MockMvcTester mvc;

    @Test
    void specRequiresAToken() {
        assertThat(mvc.get().uri("/v3/api-docs")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void committedSpecMatchesTheCode() throws IOException {
        MvcTestResult result = mvc.get()
                .uri("/v3/api-docs")
                .header(HttpHeaders.AUTHORIZATION, TestJwts.bearer("auth0|openapi"))
                .exchange();
        assertThat(result).hasStatus(HttpStatus.OK);
        String generated = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8)
                        .replace("\r\n", "\n")
                        .strip()
                + "\n";

        if ("true".equals(System.getenv("UPDATE_OPENAPI"))) {
            Files.writeString(SPEC_FILE, generated, StandardCharsets.UTF_8);
        }
        String committed = Files.exists(SPEC_FILE) ? Files.readString(SPEC_FILE, StandardCharsets.UTF_8) : "";
        assertThat(committed)
                .as("packages/core/openapi.json is out of date: run `npm run api:update` and commit the result")
                .isEqualTo(generated);
    }
}
