package io.github.reonf.languageapp.user;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Just-in-time provisioning: maps a verified Auth0 subject to our user row, creating it on first contact. */
@Service
public class UserProvisioningService {

    private final UserRepository users;

    UserProvisioningService(UserRepository users) {
        this.users = users;
    }

    /** Returns the user for this subject, creating it with the FREE plan if this is their first request. */
    @Transactional
    public CurrentUser provision(String auth0Subject) {
        AppUser user = users.findByAuth0Subject(auth0Subject).orElseGet(() -> {
            users.insertIfAbsent(auth0Subject);
            // Read again: either our insert or a concurrent request's committed row.
            return users.findByAuth0Subject(auth0Subject).orElseThrow();
        });
        return new CurrentUser(user.getId(), user.getPlan());
    }
}
