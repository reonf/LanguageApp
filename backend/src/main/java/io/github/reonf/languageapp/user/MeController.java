package io.github.reonf.languageapp.user;

import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the signed-in user who they are to the API. The first call creates their user record. */
@RestController
class MeController {

    /** Response body. A DTO, not the entity: the Auth0 subject and internal fields stay on the server. */
    record MeResponse(UUID id, Plan plan) {}

    @GetMapping("/api/me")
    MeResponse me(CurrentUser user) {
        return new MeResponse(user.id(), user.plan());
    }
}
