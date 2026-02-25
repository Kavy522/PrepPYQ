package testapp.preppyq.quiz.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import testapp.preppyq.quiz.dto.CreateQuizSessionRequest;
import testapp.preppyq.quiz.dto.QuizSessionResponse;
import testapp.preppyq.quiz.dto.QuizSummaryResponse;
import testapp.preppyq.quiz.dto.SubmitQuizAnswerRequest;
import testapp.preppyq.quiz.dto.SubmitQuizAnswerResponse;
import testapp.preppyq.quiz.service.QuizService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import testapp.preppyq.auth.entity.User;
import testapp.preppyq.quiz.dto.UserStatsResponse;

@RestController
@RequestMapping("/api/v1/quizzes/sessions")
@Validated
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;

    @GetMapping("/stats")
    public UserStatsResponse getStats(@AuthenticationPrincipal User user) {
        if (user == null) {
            return UserStatsResponse.builder()
                    .streakDays(0)
                    .totalSolved(0L)
                    .overallAccuracy(0.0)
                    .activeSession(null)
                    .build();
        }
        return quizService.getUserStats(user.getId());
    }

    @PostMapping
    public ResponseEntity<QuizSessionResponse> createSession(@Valid @RequestBody CreateQuizSessionRequest request) {
        QuizSessionResponse response = quizService.createSession(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.sessionId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{sessionId}")
    public QuizSessionResponse getSession(@PathVariable @Positive Long sessionId) {
        return quizService.getSession(sessionId);
    }

    @PostMapping("/{sessionId}/answers")
    public SubmitQuizAnswerResponse submitAnswer(
            @PathVariable @Positive Long sessionId,
            @Valid @RequestBody SubmitQuizAnswerRequest request
    ) {
        return quizService.submitAnswer(sessionId, request);
    }

    @PostMapping("/{sessionId}/pause")
    public QuizSessionResponse pauseSession(@PathVariable @Positive Long sessionId) {
        return quizService.pauseSession(sessionId);
    }

    @PostMapping("/{sessionId}/resume")
    public QuizSessionResponse resumeSession(@PathVariable @Positive Long sessionId) {
        return quizService.resumeSession(sessionId);
    }

    @PostMapping("/{sessionId}/complete")
    public QuizSummaryResponse completeSession(@PathVariable @Positive Long sessionId) {
        return quizService.completeSession(sessionId);
    }
}
