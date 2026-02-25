package testapp.preppyq.quiz.dto;

import java.time.Instant;
import java.util.List;
import testapp.preppyq.quiz.entity.QuizSessionStatus;

public record QuizSessionResponse(
        Long sessionId,
        Long userId,
        Long subjectId,
        Long chapterId,
        String chapterName,
        Integer questionCount,
        QuizSessionStatus status,
        Integer answeredCount,
        Integer correctCount,
        Double accuracy,
        Instant startedAt,
        Instant completedAt,
        List<QuizQuestionResponse> questions
) {
}
