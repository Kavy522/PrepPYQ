package testapp.preppyq.question.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import testapp.preppyq.question.dto.ChapterResponse;
import testapp.preppyq.question.dto.QuestionAnswerKeyResponse;
import testapp.preppyq.question.dto.QuestionResponse;
import testapp.preppyq.question.dto.ReportQuestionRequest;
import testapp.preppyq.question.dto.SubjectResponse;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.question.service.QuestionService;

@RestController
@RequestMapping("/api/v1")
@Validated
@RequiredArgsConstructor
public class QuestionController {

    private final QuestionService questionService;

    @GetMapping("/subjects")
    public List<SubjectResponse> getSubjects() {
        return questionService.listSubjects();
    }

    @GetMapping("/subjects/{subjectId}/chapters")
    public List<ChapterResponse> getChapters(@PathVariable @Positive Long subjectId) {
        return questionService.listChapters(subjectId);
    }

    @GetMapping("/questions")
    public List<QuestionResponse> getQuestions(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) Long chapterId,
            @RequestParam(required = false) QuestionType type,
            @RequestParam(required = false) Integer year,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int limit,
            @RequestParam(defaultValue = "true") boolean randomize
    ) {
        return questionService.searchQuestions(subjectId, chapterId, type, year, limit, randomize);
    }

    @GetMapping("/questions/{questionId}/answer-key")
    public QuestionAnswerKeyResponse getAnswerKey(@PathVariable @Positive Long questionId) {
        return questionService.getAnswerKey(questionId);
    }

    @PostMapping("/questions/{questionId}/report")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reportQuestion(
            @PathVariable @Positive Long questionId,
            @Valid @RequestBody ReportQuestionRequest request
    ) {
        questionService.reportQuestion(questionId, request);
    }
}
