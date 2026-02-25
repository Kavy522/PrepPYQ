package testapp.preppyq.quiz.dto;

public record QuizSummaryResponse(
        Long sessionId,
        Integer totalQuestions,
        Integer answeredQuestions,
        Integer correctAnswers,
        Integer wrongAnswers,
        Double accuracy
) {
}
