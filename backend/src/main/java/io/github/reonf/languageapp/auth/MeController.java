package io.github.reonf.languageapp.auth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Tells the caller who the API thinks they are. Extended with the user record and plan in the next step. */
@RestController
class MeController {

    /** Response body: the Auth0 subject of the verified token. */
    record MeResponse(String subject) {}

    @GetMapping("/api/me")
    MeResponse me(@AuthenticationPrincipal Jwt token) {
        // The identity comes only from the verified token, never from the request (threat model B2).
        return new MeResponse(token.getSubject());
    }
}
