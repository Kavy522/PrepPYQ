package testapp.preppyq.test.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SubmitTestAnswerRequest(
        @Positive(message = "questionId must be positive")
        Long questionId,
        @Positive(message = "selectedOptionId must be positive")
        Long selectedOptionId,
        @Size(max = 5000, message = "typedAnswer must be at most 5000 characters")
        String typedAnswer,
        Boolean markedForReview
) {
}
