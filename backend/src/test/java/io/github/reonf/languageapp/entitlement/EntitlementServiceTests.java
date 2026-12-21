package io.github.reonf.languageapp.entitlement;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.reonf.languageapp.user.CurrentUser;
import io.github.reonf.languageapp.user.Plan;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Plain unit tests: no Spring context or database needed. */
class EntitlementServiceTests {

    private final EntitlementService service = new EntitlementService();

    @ParameterizedTest
    @EnumSource(Plan.class)
    void inV1EveryPlanGetsEveryFeature(Plan plan) {
        assertThat(service.featuresFor(plan)).containsExactlyInAnyOrder(Feature.values());
    }

    @Test
    void hasChecksTheUsersPlan() {
        CurrentUser freeUser = new CurrentUser(UUID.randomUUID(), Plan.FREE);
        assertThat(service.has(freeUser, Feature.PHOTO_IMPORT)).isTrue();
    }
}
