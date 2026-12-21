package io.github.reonf.languageapp.user;

import io.github.reonf.languageapp.entitlement.EntitlementService;
import io.github.reonf.languageapp.entitlement.Feature;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.media.Schema.RequiredMode;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the signed-in user who they are to the API and what their plan includes. The first call creates the user. */
@RestController
class MeController {

    private final EntitlementService entitlements;

    MeController(EntitlementService entitlements) {
        this.entitlements = entitlements;
    }

    /**
     * Response body. A DTO, not the entity: the Auth0 subject and internal fields stay on the server. REQUIRED tells
     * the generated TypeScript types that these fields are always present.
     */
    record MeResponse(
            @Schema(requiredMode = RequiredMode.REQUIRED) UUID id,
            @Schema(requiredMode = RequiredMode.REQUIRED) Plan plan,
            @Schema(requiredMode = RequiredMode.REQUIRED) List<Feature> features) {}

    @Operation(
            operationId = "getMe",
            summary = "The signed-in user's id, plan and features; creates the user on first call")
    @GetMapping("/api/me")
    MeResponse me(CurrentUser user) {
        List<Feature> features =
                entitlements.featuresFor(user.plan()).stream().sorted().toList();
        return new MeResponse(user.id(), user.plan(), features);
    }
}
