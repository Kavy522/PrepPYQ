package testapp.preppyq.quiz.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CreateQuizSessionRequest(
        Long userId,
        Long subjectId,
        Long chapterId,
        @Min(value = 1, message = "questionCount must be at least 1")
        @Max(value = 100, message = "questionCount must be at most 100")
        Integer questionCount
) {
}
