package testapp.preppyq.question.dto;

import java.util.List;
import testapp.preppyq.question.entity.QuestionType;

public record QuestionResponse(
        Long id,
        Long subjectId,
        String subjectName,
        Long chapterId,
        String chapterName,
        Integer year,
        QuestionType type,
        Integer marks,
        String questionText,
        List<McqOptionResponse> options
) {
}
