package testapp.preppyq.quiz.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.quiz.entity.QuizAttempt;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {

    List<QuizAttempt> findBySessionIdOrderByQuestionOrderAsc(Long sessionId);

    Optional<QuizAttempt> findBySessionIdAndQuestionId(Long sessionId, Long questionId);

    long countBySessionUserIdAndCorrectTrue(Long userId);

    long countBySessionUserIdAndSelectedOptionIdIsNotNull(Long userId);
}
