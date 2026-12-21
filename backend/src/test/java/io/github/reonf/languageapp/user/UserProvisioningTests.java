package io.github.reonf.languageapp.user;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import io.github.reonf.languageapp.TestcontainersConfiguration;
import io.github.reonf.languageapp.auth.TestJwtDecoderConfiguration;
import io.github.reonf.languageapp.auth.TestJwts;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/**
 * Just-in-time provisioning and per-user identity. Each test uses fresh random subjects, so tests never share users.
 *
 * <p>Pattern for every user-owned endpoint (threat model B2): act as two users, alice and bob, from their tokens only;
 * create data as alice; request it as bob; expect 404.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TestJwtDecoderConfiguration.class})
class UserProvisioningTests {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private UserProvisioningService provisioning;

    private static String newSubject() {
        return "auth0|" + UUID.randomUUID();
    }

    private MvcTestResult getMeAs(String subject) {
        return mvc.get()
                .uri("/api/me")
                .header(HttpHeaders.AUTHORIZATION, TestJwts.bearer(subject))
                .exchange();
    }

    private String idOf(MvcTestResult result) {
        assertThat(result).hasStatus(HttpStatus.OK);
        return JsonPath.read(new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8), "$.id");
    }

    private int rowsFor(String subject) {
        Integer count =
                jdbc.queryForObject("SELECT count(*) FROM users WHERE auth0_subject = ?", Integer.class, subject);
        return count == null ? 0 : count;
    }

    @Test
    void firstRequestCreatesUserOnFreePlan() {
        String alice = newSubject();
        assertThat(rowsFor(alice)).isZero();

        assertThat(getMeAs(alice))
                .hasStatus(HttpStatus.OK)
                .bodyJson()
                .extractingPath("$.plan")
                .isEqualTo("FREE");
        assertThat(rowsFor(alice)).isOne();
    }

    @Test
    void meListsThePlansFeatures() {
        assertThat(getMeAs(newSubject()))
                .bodyJson()
                .extractingPath("$.features")
                .asArray()
                .containsExactly("EXTRA_SESSIONS", "HIGHER_NEW_CARD_LIMIT", "PHOTO_IMPORT");
    }

    @Test
    void laterRequestsReturnTheSameUser() {
        String alice = newSubject();
        assertThat(idOf(getMeAs(alice))).isEqualTo(idOf(getMeAs(alice)));
        assertThat(rowsFor(alice)).isOne();
    }

    @Test
    void eachSubjectGetsItsOwnUser() {
        assertThat(idOf(getMeAs(newSubject()))).isNotEqualTo(idOf(getMeAs(newSubject())));
    }

    @Test
    void responseDoesNotExposeTheAuth0Subject() {
        String alice = newSubject();
        assertThat(getMeAs(alice)).bodyJson().doesNotHavePath("$.auth0Subject").doesNotHavePath("$.subject");
    }

    @Test
    void simultaneousFirstRequestsCreateExactlyOneUser() throws Exception {
        String alice = newSubject();
        int threads = 8;
        CountDownLatch start = new CountDownLatch(1);
        Callable<UUID> firstRequest = () -> {
            start.await();
            return provisioning.provision(alice).id();
        };

        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            List<Future<UUID>> results = IntStream.range(0, threads)
                    .mapToObj(i -> pool.submit(firstRequest))
                    .toList();
            start.countDown();

            List<UUID> ids = results.stream()
                    .map(future -> {
                        try {
                            return future.get();
                        } catch (Exception e) {
                            throw new AssertionError(e);
                        }
                    })
                    .distinct()
                    .toList();
            assertThat(ids).hasSize(1);
        }
        assertThat(rowsFor(alice)).isOne();
    }
}
