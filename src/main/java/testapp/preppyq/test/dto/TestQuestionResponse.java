package testapp.preppyq.test.dto;

import java.util.List;
import testapp.preppyq.question.dto.McqOptionResponse;
import testapp.preppyq.question.entity.QuestionType;

public record TestQuestionResponse(
        Long questionId,
        QuestionType questionType,
        Integer marks,
        String questionText,
        List<McqOptionResponse> options,
        Long selectedOptionId,
        String typedAnswer,
        boolean markedForReview
) {
}
