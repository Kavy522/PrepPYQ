package testapp.preppyq.test.dto;

import testapp.preppyq.test.entity.TestSessionStatus;

public record SubmitTestResponse(
        Long sessionId,
        TestSessionStatus status,
        boolean autoSubmitted,
        Integer totalQuestions,
        Integer mcqAttempted,
        Integer mcqCorrect,
        Integer descriptiveAttempted,
        Integer totalMarks,
        Integer scoredMarks,
        Double percentage
) {
}
