package testapp.preppyq.question.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import testapp.preppyq.question.entity.Subject;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findAllByOrderByDisplayOrderAsc();
}
