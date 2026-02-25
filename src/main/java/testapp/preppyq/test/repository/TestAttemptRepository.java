package testapp.preppyq.test.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.test.entity.TestAttempt;

public interface TestAttemptRepository extends JpaRepository<TestAttempt, Long> {

    List<TestAttempt> findBySessionIdOrderByQuestionOrderAsc(Long sessionId);

    Optional<TestAttempt> findBySessionIdAndQuestionId(Long sessionId, Long questionId);
}
