package testapp.preppyq.question.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.question.entity.QuestionExplanation;

public interface QuestionExplanationRepository extends JpaRepository<QuestionExplanation, Long> {

    Optional<QuestionExplanation> findByQuestionId(Long questionId);
}
