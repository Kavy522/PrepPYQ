package testapp.preppyq.question.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.question.entity.McqOption;

public interface McqOptionRepository extends JpaRepository<McqOption, Long> {

    List<McqOption> findByQuestionIdOrderByIdAsc(Long questionId);

    Optional<McqOption> findByQuestionIdAndIsCorrectTrue(Long questionId);

    boolean existsByIdAndQuestionId(Long id, Long questionId);
}
