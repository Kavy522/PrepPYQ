package testapp.preppyq.question.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.question.entity.Chapter;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findBySubjectIdOrderByDisplayOrderAsc(Long subjectId);
}
