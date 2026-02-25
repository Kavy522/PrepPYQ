package testapp.preppyq.quiz.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.quiz.entity.QuizSession;
import testapp.preppyq.quiz.entity.QuizSessionStatus;

public interface QuizSessionRepository extends JpaRepository<QuizSession, Long> {

    Optional<QuizSession> findTopByUserIdAndStatusInOrderByIdDesc(Long userId, java.util.Collection<QuizSessionStatus> statuses);

    long countByUserIdAndStatus(Long userId, QuizSessionStatus status);
}
