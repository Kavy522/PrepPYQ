package testapp.preppyq.test.dto;

import java.time.Instant;
import java.util.List;
import testapp.preppyq.test.entity.TestSessionStatus;
import testapp.preppyq.test.entity.TestType;

public record TestSessionResponse(
        Long sessionId,
        Long userId,
        Long subjectId,
        Long chapterId,
        TestType testType,
        Integer questionCount,
        Integer durationSec,
        Long remainingSeconds,
        TestSessionStatus status,
        Instant startedAt,
        Instant submittedAt,
        List<TestQuestionResponse> questions
) {
}
