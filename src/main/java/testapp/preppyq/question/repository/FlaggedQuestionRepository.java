package testapp.preppyq.question.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.question.entity.FlaggedQuestion;

public interface FlaggedQuestionRepository extends JpaRepository<FlaggedQuestion, Long> {
}
