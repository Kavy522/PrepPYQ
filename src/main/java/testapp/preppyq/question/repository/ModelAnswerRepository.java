package testapp.preppyq.question.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.question.entity.ModelAnswer;

public interface ModelAnswerRepository extends JpaRepository<ModelAnswer, Long> {

    Optional<ModelAnswer> findByQuestionId(Long questionId);
}
