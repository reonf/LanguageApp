package io.github.reonf.languageapp.entitlement;

import io.github.reonf.languageapp.user.CurrentUser;
import io.github.reonf.languageapp.user.Plan;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.stereotype.Service;

/**
 * The single place that maps a plan to its features. The server is the authority: the web app only displays what this
 * service decides (threat model B4).
 *
 * <p>v1 has no payments and no limits, so every plan gets every feature. Introducing a paid tier means changing
 * {@link #featuresFor(Plan)} and nothing else.
 */
@Service
public class EntitlementService {

    public Set<Feature> featuresFor(Plan plan) {
        // An exhaustive switch: adding a Plan value fails compilation here until its features are decided.
        return switch (plan) {
            case FREE, PRO -> EnumSet.allOf(Feature.class);
        };
    }

    public boolean has(CurrentUser user, Feature feature) {
        return featuresFor(user.plan()).contains(feature);
    }
}
