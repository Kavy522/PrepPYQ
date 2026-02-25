package testapp.preppyq.quiz.dto;

import java.util.List;
import testapp.preppyq.question.dto.McqOptionResponse;

public record QuizQuestionResponse(
        Long questionId,
        String questionText,
        String difficulty,
        List<McqOptionResponse> options,
        Long selectedOptionId,
        Boolean correct
) {
}
