package testapp.preppyq.quiz.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record SubmitQuizAnswerRequest(
        @NotNull(message = "questionId is required")
        @Positive(message = "questionId must be positive")
        Long questionId,
        @NotNull(message = "selectedOptionId is required")
        @Positive(message = "selectedOptionId must be positive")
        Long selectedOptionId
) {
}
