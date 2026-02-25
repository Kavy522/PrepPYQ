package testapp.preppyq.test.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.test.entity.TestSession;

public interface TestSessionRepository extends JpaRepository<TestSession, Long> {
}
