package testapp.preppyq.quiz.dto;

import lombok.Builder;

@Builder
public record UserStatsResponse(
    Integer streakDays,
    Long totalSolved,
    Double overallAccuracy,
    ActiveSessionResponse activeSession
) {
    @Builder
    public record ActiveSessionResponse(
        Long sessionId,
        String chapterName,
        Integer currentQuestionIndex,
        Integer totalQuestions
    ) {}
}
