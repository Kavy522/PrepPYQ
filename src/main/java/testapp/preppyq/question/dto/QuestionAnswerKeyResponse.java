package testapp.preppyq.question.dto;

public record QuestionAnswerKeyResponse(
        Long questionId,
        Long correctOptionId,
        String explanation,
        String modelAnswer,
        String keyPoints
) {
}
