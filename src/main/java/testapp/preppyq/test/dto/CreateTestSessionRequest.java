package testapp.preppyq.test.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.Set;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.test.entity.TestType;

public record CreateTestSessionRequest(
        Long userId,
        Long subjectId,
        Long chapterId,
        TestType testType,
        @Min(value = 1, message = "questionCount must be at least 1")
        @Max(value = 100, message = "questionCount must be at most 100")
        Integer questionCount,
        @Min(value = 1, message = "durationMinutes must be at least 1")
        @Max(value = 180, message = "durationMinutes must be at most 180")
        Integer durationMinutes,
        Set<QuestionType> questionTypes
) {
}
