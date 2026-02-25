package testapp.preppyq.auth.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.auth.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByMobile(String mobile);

    Optional<User> findByGoogleId(String googleId);

    boolean existsByEmail(String email);

    boolean existsByMobile(String mobile);

    boolean existsByGoogleId(String googleId);
}
