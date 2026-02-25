package testapp.preppyq.question.repository;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import testapp.preppyq.question.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {

    List<Question> findByIdIn(Collection<Long> ids);

    long countByChapterId(Long chapterId);

    long countByChapterSubjectId(Long subjectId);
}
