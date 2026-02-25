package testapp.preppyq.test.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import testapp.preppyq.common.error.BadRequestException;
import testapp.preppyq.common.error.ResourceNotFoundException;
import testapp.preppyq.question.dto.McqOptionResponse;
import testapp.preppyq.question.entity.McqOption;
import testapp.preppyq.question.entity.Question;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.question.repository.McqOptionRepository;
import testapp.preppyq.question.service.QuestionService;
import testapp.preppyq.test.dto.CreateTestSessionRequest;
import testapp.preppyq.test.dto.SubmitTestAnswerRequest;
import testapp.preppyq.test.dto.SubmitTestResponse;
import testapp.preppyq.test.dto.TestQuestionResponse;
import testapp.preppyq.test.dto.TestSessionResponse;
import testapp.preppyq.test.entity.TestAttempt;
import testapp.preppyq.test.entity.TestSession;
import testapp.preppyq.test.entity.TestSessionStatus;
import testapp.preppyq.test.entity.TestType;
import testapp.preppyq.test.repository.TestAttemptRepository;
import testapp.preppyq.test.repository.TestSessionRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TestService {

    private final TestSessionRepository testSessionRepository;
    private final TestAttemptRepository testAttemptRepository;
    private final QuestionService questionService;
    private final McqOptionRepository mcqOptionRepository;

    @Transactional
    public TestSessionResponse createSession(CreateTestSessionRequest request) {
        TestType testType = request.testType() == null ? TestType.QUICK : request.testType();
        int questionCount = request.questionCount() == null ? defaultQuestionCount(testType) : request.questionCount();
        int durationMinutes = request.durationMinutes() == null ? defaultDurationMinutes(testType) : request.durationMinutes();
        Set<QuestionType> questionTypes = resolveQuestionTypes(request.questionTypes(), testType);

        List<Question> questions = questionService.findQuestionsForSession(
                request.subjectId(),
                request.chapterId(),
                questionTypes,
                questionCount
        );

        TestSession session = testSessionRepository.save(TestSession.builder()
                .userId(request.userId())
                .subjectId(request.subjectId())
                .chapterId(request.chapterId())
                .testType(testType)
                .questionCount(questionCount)
                .durationSec(durationMinutes * 60)
                .status(TestSessionStatus.ACTIVE)
                .build());

        List<TestAttempt> attempts = IntStream.range(0, questions.size())
                .mapToObj(index -> TestAttempt.builder()
                        .session(session)
                        .question(questions.get(index))
                        .questionOrder(index + 1)
                        .markedForReview(false)
                        .build())
                .toList();

        testAttemptRepository.saveAll(attempts);
        return mapSession(session, attempts);
    }

    public TestSessionResponse getSession(Long sessionId) {
        TestSession session = getSessionOrThrow(sessionId);
        maybeAutoSubmit(session);
        List<TestAttempt> attempts = testAttemptRepository.findBySessionIdOrderByQuestionOrderAsc(sessionId);
        return mapSession(session, attempts);
    }

    @Transactional
    public TestSessionResponse submitAnswer(Long sessionId, SubmitTestAnswerRequest request) {
        if (request.questionId() == null) {
            throw new BadRequestException("questionId is required");
        }

        TestSession session = getSessionOrThrow(sessionId);
        maybeAutoSubmit(session);

        if (session.getStatus() != TestSessionStatus.ACTIVE) {
            throw new BadRequestException("Test session is no longer active");
        }

        TestAttempt attempt = testAttemptRepository.findBySessionIdAndQuestionId(sessionId, request.questionId())
                .orElseThrow(() -> new BadRequestException("Question does not belong to this test session"));

        boolean hasSelectedOption = request.selectedOptionId() != null;
        boolean hasTypedAnswer = request.typedAnswer() != null && !request.typedAnswer().isBlank();

        if (!hasSelectedOption && !hasTypedAnswer && request.markedForReview() == null) {
            throw new BadRequestException("Provide answer data or markForReview");
        }

        if (attempt.getQuestion().getType() == QuestionType.MCQ) {
            if (hasTypedAnswer) {
                throw new BadRequestException("typedAnswer is not allowed for MCQ questions");
            }
            if (hasSelectedOption && !mcqOptionRepository.existsByIdAndQuestionId(request.selectedOptionId(), request.questionId())) {
                throw new BadRequestException("Selected option does not belong to this question");
            }
            attempt.setSelectedOptionId(request.selectedOptionId());
            if (hasSelectedOption) {
                attempt.setAnsweredAt(Instant.now());
            }
        } else {
            if (hasSelectedOption) {
                throw new BadRequestException("selectedOptionId is only allowed for MCQ questions");
            }
            if (hasTypedAnswer) {
                attempt.setTypedAnswer(request.typedAnswer().trim());
                attempt.setAnsweredAt(Instant.now());
            }
        }

        if (request.markedForReview() != null) {
            attempt.setMarkedForReview(request.markedForReview());
        }

        testAttemptRepository.save(attempt);
        return getSession(sessionId);
    }

    @Transactional
    public SubmitTestResponse submitSession(Long sessionId) {
        TestSession session = getSessionOrThrow(sessionId);
        maybeAutoSubmit(session);

        if (session.getStatus() == TestSessionStatus.ACTIVE) {
            session.setStatus(TestSessionStatus.SUBMITTED);
            session.setSubmittedAt(Instant.now());
            testSessionRepository.save(session);
        }

        List<TestAttempt> attempts = testAttemptRepository.findBySessionIdOrderByQuestionOrderAsc(sessionId);
        return buildSubmissionSummary(session, attempts);
    }

    private TestSession getSessionOrThrow(Long sessionId) {
        return testSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Test session not found: " + sessionId));
    }

    private void maybeAutoSubmit(TestSession session) {
        if (session.getStatus() != TestSessionStatus.ACTIVE) {
            return;
        }

        if (getRemainingSeconds(session) <= 0) {
            session.setStatus(TestSessionStatus.AUTO_SUBMITTED);
            session.setSubmittedAt(Instant.now());
            testSessionRepository.save(session);
        }
    }

    private TestSessionResponse mapSession(TestSession session, List<TestAttempt> attempts) {
        long remainingSeconds = session.getStatus() == TestSessionStatus.ACTIVE ? getRemainingSeconds(session) : 0;

        List<TestQuestionResponse> questions = attempts.stream()
                .map(attempt -> new TestQuestionResponse(
                        attempt.getQuestion().getId(),
                        attempt.getQuestion().getType(),
                        attempt.getQuestion().getMarks(),
                        attempt.getQuestion().getQuestionText(),
                        attempt.getQuestion().getType() == QuestionType.MCQ
                                ? mcqOptionRepository.findByQuestionIdOrderByIdAsc(attempt.getQuestion().getId()).stream()
                                .map(option -> new McqOptionResponse(option.getId(), option.getOptionText()))
                                .toList()
                                : List.of(),
                        attempt.getSelectedOptionId(),
                        attempt.getTypedAnswer(),
                        attempt.isMarkedForReview()
                ))
                .toList();

        return new TestSessionResponse(
                session.getId(),
                session.getUserId(),
                session.getSubjectId(),
                session.getChapterId(),
                session.getTestType(),
                session.getQuestionCount(),
                session.getDurationSec(),
                remainingSeconds,
                session.getStatus(),
                session.getStartedAt(),
                session.getSubmittedAt(),
                questions
        );
    }

    private SubmitTestResponse buildSubmissionSummary(TestSession session, List<TestAttempt> attempts) {
        int totalQuestions = attempts.size();
        int totalMarks = attempts.stream().mapToInt(attempt -> attempt.getQuestion().getMarks()).sum();

        int mcqAttempted = 0;
        int mcqCorrect = 0;
        int descriptiveAttempted = 0;
        int scoredMarks = 0;

        for (TestAttempt attempt : attempts) {
            if (attempt.getQuestion().getType() == QuestionType.MCQ) {
                if (attempt.getSelectedOptionId() != null) {
                    mcqAttempted++;
                    Long correctOptionId = mcqOptionRepository.findByQuestionIdAndIsCorrectTrue(attempt.getQuestion().getId())
                            .map(McqOption::getId)
                            .orElse(null);
                    if (correctOptionId != null && correctOptionId.equals(attempt.getSelectedOptionId())) {
                        mcqCorrect++;
                        scoredMarks += attempt.getQuestion().getMarks();
                    }
                }
            } else if (attempt.getTypedAnswer() != null && !attempt.getTypedAnswer().isBlank()) {
                descriptiveAttempted++;
            }
        }

        double percentage = totalMarks == 0 ? 0.0 : roundTwoDecimals((scoredMarks * 100.0) / totalMarks);

        return new SubmitTestResponse(
                session.getId(),
                session.getStatus(),
                session.getStatus() == TestSessionStatus.AUTO_SUBMITTED,
                totalQuestions,
                mcqAttempted,
                mcqCorrect,
                descriptiveAttempted,
                totalMarks,
                scoredMarks,
                percentage
        );
    }

    private long getRemainingSeconds(TestSession session) {
        long elapsedSeconds = Duration.between(session.getStartedAt(), Instant.now()).getSeconds();
        long remaining = session.getDurationSec() - elapsedSeconds;
        return Math.max(remaining, 0);
    }

    private int defaultQuestionCount(TestType testType) {
        return switch (testType) {
            case QUICK -> 10;
            case CHAPTER -> 20;
            case FULL_SUBJECT -> 40;
            case CUSTOM -> 20;
        };
    }

    private int defaultDurationMinutes(TestType testType) {
        return switch (testType) {
            case QUICK -> 15;
            case CHAPTER -> 45;
            case FULL_SUBJECT -> 180;
            case CUSTOM -> 60;
        };
    }

    private Set<QuestionType> resolveQuestionTypes(Set<QuestionType> requestTypes, TestType testType) {
        if (requestTypes != null && !requestTypes.isEmpty()) {
            return requestTypes;
        }

        if (testType == TestType.QUICK) {
            return Set.of(QuestionType.MCQ);
        }

        return Set.of(QuestionType.MCQ, QuestionType.VSA, QuestionType.SA, QuestionType.LA);
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
