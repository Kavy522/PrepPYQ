package testapp.preppyq.question.service;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import testapp.preppyq.common.error.BadRequestException;
import testapp.preppyq.common.error.ResourceNotFoundException;
import testapp.preppyq.question.dto.ChapterResponse;
import testapp.preppyq.question.dto.McqOptionResponse;
import testapp.preppyq.question.dto.QuestionAnswerKeyResponse;
import testapp.preppyq.question.dto.QuestionResponse;
import testapp.preppyq.question.dto.ReportQuestionRequest;
import testapp.preppyq.question.dto.SubjectResponse;
import testapp.preppyq.question.entity.FlaggedQuestion;
import testapp.preppyq.question.entity.McqOption;
import testapp.preppyq.question.entity.ModelAnswer;
import testapp.preppyq.question.entity.Question;
import testapp.preppyq.question.entity.QuestionExplanation;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.question.repository.ChapterRepository;
import testapp.preppyq.question.repository.FlaggedQuestionRepository;
import testapp.preppyq.question.repository.McqOptionRepository;
import testapp.preppyq.question.repository.ModelAnswerRepository;
import testapp.preppyq.question.repository.QuestionExplanationRepository;
import testapp.preppyq.question.repository.QuestionRepository;
import testapp.preppyq.question.repository.SubjectRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionService {

    private static final int MAX_LIMIT = 100;

    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final QuestionRepository questionRepository;
    private final McqOptionRepository mcqOptionRepository;
    private final QuestionExplanationRepository questionExplanationRepository;
    private final ModelAnswerRepository modelAnswerRepository;
    private final FlaggedQuestionRepository flaggedQuestionRepository;

    public List<SubjectResponse> listSubjects() {
        return subjectRepository.findAllByOrderByDisplayOrderAsc().stream()
                .map(subject -> new SubjectResponse(
                        subject.getId(),
                        subject.getName(),
                        subject.getDisplayOrder(),
                        questionRepository.countByChapterSubjectId(subject.getId())
                ))
                .toList();
    }

    public List<ChapterResponse> listChapters(Long subjectId) {
        if (!subjectRepository.existsById(subjectId)) {
            throw new ResourceNotFoundException("Subject not found: " + subjectId);
        }

        return chapterRepository.findBySubjectIdOrderByDisplayOrderAsc(subjectId).stream()
                .map(chapter -> new ChapterResponse(
                        chapter.getId(),
                        chapter.getSubject().getId(),
                        chapter.getName(),
                        chapter.getDisplayOrder(),
                        questionRepository.countByChapterId(chapter.getId()),
                        "2015-2025" // Placeholder for dynamic year range calculation
                ))
                .toList();
    }

    public List<QuestionResponse> searchQuestions(
            Long subjectId,
            Long chapterId,
            QuestionType type,
            Integer year,
            int limit,
            boolean randomize
    ) {
        int normalizedLimit = Math.max(1, Math.min(limit, MAX_LIMIT));

        Specification<Question> specification = buildSpecification(subjectId, chapterId, year, type == null ? null : Set.of(type));
        Pageable pageable = PageRequest.of(0, normalizedLimit);

        List<Question> questions = questionRepository.findAll(specification, pageable).getContent();
        if (randomize) {
            Collections.shuffle(questions);
        }

        return questions.stream()
                .limit(normalizedLimit)
                .map(this::mapQuestion)
                .toList();
    }

    public QuestionAnswerKeyResponse getAnswerKey(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));

        Long correctOptionId = null;
        if (question.getType() == QuestionType.MCQ) {
            correctOptionId = mcqOptionRepository.findByQuestionIdAndIsCorrectTrue(questionId)
                    .map(McqOption::getId)
                    .orElse(null);
        }

        String explanation = questionExplanationRepository.findByQuestionId(questionId)
                .map(QuestionExplanation::getExplanationText)
                .orElse(null);

        ModelAnswer modelAnswer = modelAnswerRepository.findByQuestionId(questionId).orElse(null);

        return new QuestionAnswerKeyResponse(
                questionId,
                correctOptionId,
                explanation,
                modelAnswer == null ? null : modelAnswer.getAnswerText(),
                modelAnswer == null ? null : modelAnswer.getKeyPoints()
        );
    }

    @Transactional
    public void reportQuestion(Long questionId, ReportQuestionRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + questionId));

        flaggedQuestionRepository.save(FlaggedQuestion.builder()
                .question(question)
                .userId(request.userId())
                .reason(request.reason().trim())
                .build());
    }

    public List<Question> findQuestionsForSession(
            Long subjectId,
            Long chapterId,
            Set<QuestionType> types,
            int count
    ) {
        if (count <= 0) {
            throw new BadRequestException("questionCount must be greater than 0");
        }

        Specification<Question> specification = buildSpecification(subjectId, chapterId, null, types);

        List<Question> candidates = questionRepository.findAll(specification);
        if (candidates.size() < count) {
            throw new BadRequestException("Not enough questions available for the selected filters");
        }

        Collections.shuffle(candidates);
        return candidates.stream().limit(count).toList();
    }

    private Specification<Question> buildSpecification(
            Long subjectId,
            Long chapterId,
            Integer year,
            Set<QuestionType> types
    ) {
        Specification<Question> specification = Specification.where(null);

        if (subjectId != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("chapter").get("subject").get("id"), subjectId));
        }

        if (chapterId != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("chapter").get("id"), chapterId));
        }

        if (year != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("year"), year));
        }

        if (types != null && !types.isEmpty()) {
            specification = specification.and((root, query, cb) ->
                    root.get("type").in(types));
        }

        return specification;
    }

    private QuestionResponse mapQuestion(Question question) {
        List<McqOptionResponse> options = List.of();
        if (question.getType() == QuestionType.MCQ) {
            options = mcqOptionRepository.findByQuestionIdOrderByIdAsc(question.getId()).stream()
                    .map(option -> new McqOptionResponse(option.getId(), option.getOptionText()))
                    .toList();
        }

        return new QuestionResponse(
                question.getId(),
                question.getChapter().getSubject().getId(),
                question.getChapter().getSubject().getName(),
                question.getChapter().getId(),
                question.getChapter().getName(),
                question.getYear(),
                question.getType(),
                question.getMarks(),
                question.getQuestionText(),
                options
        );
    }
}
