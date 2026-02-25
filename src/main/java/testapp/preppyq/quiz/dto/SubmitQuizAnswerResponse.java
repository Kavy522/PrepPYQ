package testapp.preppyq.quiz.dto;

public record SubmitQuizAnswerResponse(
        Long sessionId,
        Long questionId,
        Long selectedOptionId,
        boolean correct,
        Long correctOptionId,
        String explanation,
        Integer answeredCount,
        Integer correctCount
) {
}
