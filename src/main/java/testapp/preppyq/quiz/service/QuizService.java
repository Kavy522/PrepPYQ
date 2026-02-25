package testapp.preppyq.quiz.service;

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
import testapp.preppyq.question.entity.QuestionExplanation;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.question.repository.McqOptionRepository;
import testapp.preppyq.question.repository.QuestionExplanationRepository;
import testapp.preppyq.question.service.QuestionService;
import testapp.preppyq.quiz.dto.CreateQuizSessionRequest;
import testapp.preppyq.quiz.dto.QuizQuestionResponse;
import testapp.preppyq.quiz.dto.QuizSessionResponse;
import testapp.preppyq.quiz.dto.QuizSummaryResponse;
import testapp.preppyq.quiz.dto.SubmitQuizAnswerRequest;
import testapp.preppyq.quiz.dto.SubmitQuizAnswerResponse;
import testapp.preppyq.quiz.entity.QuizAttempt;
import testapp.preppyq.quiz.entity.QuizSession;
import testapp.preppyq.quiz.entity.QuizSessionStatus;
import testapp.preppyq.quiz.repository.QuizAttemptRepository;
import testapp.preppyq.quiz.repository.QuizSessionRepository;

import testapp.preppyq.question.repository.ChapterRepository;
import testapp.preppyq.quiz.dto.UserStatsResponse;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuizService {

    private static final int DEFAULT_QUESTION_COUNT = 10;

    private final QuizSessionRepository quizSessionRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final QuestionService questionService;
    private final McqOptionRepository mcqOptionRepository;
    private final QuestionExplanationRepository questionExplanationRepository;
    private final ChapterRepository chapterRepository;

    public UserStatsResponse getUserStats(Long userId) {
        long totalSolved = quizAttemptRepository.countBySessionUserIdAndSelectedOptionIdIsNotNull(userId);
        long totalCorrect = quizAttemptRepository.countBySessionUserIdAndCorrectTrue(userId);
        double accuracy = totalSolved == 0 ? 0.0 : roundTwoDecimals((totalCorrect * 100.0) / totalSolved);

        // Mock streak for now
        int streak = totalSolved > 0 ? 3 : 0;

        // Find latest active or paused session
        var latestSession = quizSessionRepository.findTopByUserIdAndStatusInOrderByIdDesc(
                userId, List.of(QuizSessionStatus.ACTIVE, QuizSessionStatus.PAUSED)
        );

        UserStatsResponse.ActiveSessionResponse activeSessionDto = null;
        if (latestSession.isPresent()) {
            QuizSession session = latestSession.get();
            String chapterName = "Mixed Quiz";
            if (session.getChapterId() != null) {
                chapterName = chapterRepository.findById(session.getChapterId())
                        .map(testapp.preppyq.question.entity.Chapter::getName)
                        .orElse("Unknown Chapter");
            }

            long answeredCount = quizAttemptRepository.findBySessionIdOrderByQuestionOrderAsc(session.getId())
                    .stream().filter(a -> a.getSelectedOptionId() != null).count();

            activeSessionDto = UserStatsResponse.ActiveSessionResponse.builder()
                    .sessionId(session.getId())
                    .chapterName(chapterName)
                    .currentQuestionIndex((int) answeredCount)
                    .totalQuestions(session.getQuestionCount())
                    .build();
        }

        return UserStatsResponse.builder()
                .streakDays(streak)
                .totalSolved(totalSolved)
                .overallAccuracy(accuracy)
                .activeSession(activeSessionDto)
                .build();
    }

    @Transactional
    public QuizSessionResponse createSession(CreateQuizSessionRequest request) {
        int questionCount = request.questionCount() == null ? DEFAULT_QUESTION_COUNT : request.questionCount();
        List<Question> questions = questionService.findQuestionsForSession(
                request.subjectId(),
                request.chapterId(),
                Set.of(QuestionType.MCQ),
                questionCount
        );

        QuizSession session = quizSessionRepository.save(QuizSession.builder()
                .userId(request.userId())
                .subjectId(request.subjectId())
                .chapterId(request.chapterId())
                .questionCount(questionCount)
                .status(QuizSessionStatus.ACTIVE)
                .build());

        List<QuizAttempt> attempts = IntStream.range(0, questions.size())
                .mapToObj(index -> QuizAttempt.builder()
                        .session(session)
                        .question(questions.get(index))
                        .questionOrder(index + 1)
                        .build())
                .toList();

        quizAttemptRepository.saveAll(attempts);
        return mapSession(session, attempts);
    }

    public QuizSessionResponse getSession(Long sessionId) {
        QuizSession session = getSessionOrThrow(sessionId);
        List<QuizAttempt> attempts = quizAttemptRepository.findBySessionIdOrderByQuestionOrderAsc(sessionId);
        return mapSession(session, attempts);
    }

    @Transactional
    public SubmitQuizAnswerResponse submitAnswer(Long sessionId, SubmitQuizAnswerRequest request) {
        QuizSession session = requireSessionInStatus(sessionId, QuizSessionStatus.ACTIVE);

        QuizAttempt attempt = quizAttemptRepository.findBySessionIdAndQuestionId(sessionId, request.questionId())
                .orElseThrow(() -> new BadRequestException("Question does not belong to this quiz session"));

        if (attempt.getSelectedOptionId() != null) {
            throw new BadRequestException("Question already answered in this quiz session");
        }

        if (!mcqOptionRepository.existsByIdAndQuestionId(request.selectedOptionId(), request.questionId())) {
            throw new BadRequestException("Selected option does not belong to this question");
        }

        Long correctOptionId = mcqOptionRepository.findByQuestionIdAndIsCorrectTrue(request.questionId())
                .map(McqOption::getId)
                .orElseThrow(() -> new BadRequestException("Question has no correct option configured"));

        boolean correct = request.selectedOptionId().equals(correctOptionId);

        attempt.setSelectedOptionId(request.selectedOptionId());
        attempt.setCorrect(correct);
        attempt.setAnsweredAt(Instant.now());
        quizAttemptRepository.save(attempt);

        List<QuizAttempt> attempts = quizAttemptRepository.findBySessionIdOrderByQuestionOrderAsc(sessionId);
        int answeredCount = (int) attempts.stream().filter(item -> item.getSelectedOptionId() != null).count();
        int correctCount = (int) attempts.stream().filter(item -> Boolean.TRUE.equals(item.getCorrect())).count();

        String explanation = questionExplanationRepository.findByQuestionId(request.questionId())
                .map(QuestionExplanation::getExplanationText)
                .orElse(null);

        return new SubmitQuizAnswerResponse(
                session.getId(),
                request.questionId(),
                request.selectedOptionId(),
                correct,
                correctOptionId,
                explanation,
                answeredCount,
                correctCount
        );
    }

    @Transactional
    public QuizSessionResponse pauseSession(Long sessionId) {
        QuizSession session = requireSessionInStatus(sessionId, QuizSessionStatus.ACTIVE);
        session.setStatus(QuizSessionStatus.PAUSED);
        quizSessionRepository.save(session);
        return getSession(sessionId);
    }

    @Transactional
    public QuizSessionResponse resumeSession(Long sessionId) {
        QuizSession session = requireSessionInStatus(sessionId, QuizSessionStatus.PAUSED);
        session.setStatus(QuizSessionStatus.ACTIVE);
        quizSessionRepository.save(session);
        return getSession(sessionId);
    }

    @Transactional
    public QuizSummaryResponse completeSession(Long sessionId) {
        QuizSession session = getSessionOrThrow(sessionId);
        if (session.getStatus() != QuizSessionStatus.COMPLETED) {
            session.setStatus(QuizSessionStatus.COMPLETED);
            session.setCompletedAt(Instant.now());
            quizSessionRepository.save(session);
        }

        List<QuizAttempt> attempts = quizAttemptRepository.findBySessionIdOrderByQuestionOrderAsc(sessionId);

        int total = attempts.size();
        int answered = (int) attempts.stream().filter(item -> item.getSelectedOptionId() != null).count();
        int correct = (int) attempts.stream().filter(item -> Boolean.TRUE.equals(item.getCorrect())).count();
        int wrong = answered - correct;
        double accuracy = answered == 0 ? 0.0 : roundTwoDecimals((correct * 100.0) / answered);

        return new QuizSummaryResponse(
                sessionId,
                total,
                answered,
                correct,
                wrong,
                accuracy
        );
    }

    private QuizSession getSessionOrThrow(Long sessionId) {
        return quizSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz session not found: " + sessionId));
    }

    private QuizSession requireSessionInStatus(Long sessionId, QuizSessionStatus expectedStatus) {
        QuizSession session = getSessionOrThrow(sessionId);
        if (session.getStatus() != expectedStatus) {
            throw new BadRequestException("Quiz session must be in " + expectedStatus + " state");
        }
        return session;
    }

    private QuizSessionResponse mapSession(QuizSession session, List<QuizAttempt> attempts) {
        int answeredCount = (int) attempts.stream().filter(item -> item.getSelectedOptionId() != null).count();
        int correctCount = (int) attempts.stream().filter(item -> Boolean.TRUE.equals(item.getCorrect())).count();
        double accuracy = answeredCount == 0 ? 0.0 : roundTwoDecimals((correctCount * 100.0) / answeredCount);

        String chapterName = "Mixed Quiz";
        if (session.getChapterId() != null) {
            chapterName = chapterRepository.findById(session.getChapterId())
                    .map(testapp.preppyq.question.entity.Chapter::getName)
                    .orElse("Unknown Chapter");
        }

        List<QuizQuestionResponse> questions = attempts.stream()
                .map(attempt -> new QuizQuestionResponse(
                        attempt.getQuestion().getId(),
                        attempt.getQuestion().getQuestionText(),
                        attempt.getQuestion().getDifficulty(),
                        mcqOptionRepository.findByQuestionIdOrderByIdAsc(attempt.getQuestion().getId()).stream()
                                .map(option -> new McqOptionResponse(option.getId(), option.getOptionText()))
                                .toList(),
                        attempt.getSelectedOptionId(),
                        attempt.getCorrect()
                ))
                .toList();

        return new QuizSessionResponse(
                session.getId(),
                session.getUserId(),
                session.getSubjectId(),
                session.getChapterId(),
                chapterName,
                session.getQuestionCount(),
                session.getStatus(),
                answeredCount,
                correctCount,
                accuracy,
                session.getStartedAt(),
                session.getCompletedAt(),
                questions
        );
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
