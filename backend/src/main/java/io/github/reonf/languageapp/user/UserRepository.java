package io.github.reonf.languageapp.user;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface UserRepository extends JpaRepository<AppUser, UUID> {

    Optional<AppUser> findByAuth0Subject(String auth0Subject);

    /**
     * Creates the user unless one with this subject exists. {@code ON CONFLICT DO NOTHING} makes this safe when two
     * first requests (phone and laptop) arrive at the same moment: one inserts, the other does nothing.
     *
     * @return 1 if a row was inserted, 0 if it already existed
     */
    @Modifying
    @Query(
            value = "INSERT INTO users (auth0_subject) VALUES (:subject) ON CONFLICT (auth0_subject) DO NOTHING",
            nativeQuery = true)
    int insertIfAbsent(@Param("subject") String auth0Subject);
}
