package testapp.preppyq.test.controller;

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
import testapp.preppyq.test.dto.CreateTestSessionRequest;
import testapp.preppyq.test.dto.SubmitTestAnswerRequest;
import testapp.preppyq.test.dto.SubmitTestResponse;
import testapp.preppyq.test.dto.TestSessionResponse;
import testapp.preppyq.test.service.TestService;

@RestController
@RequestMapping("/api/v1/tests/sessions")
@Validated
@RequiredArgsConstructor
public class TestController {

    private final TestService testService;

    @PostMapping
    public ResponseEntity<TestSessionResponse> createSession(@Valid @RequestBody CreateTestSessionRequest request) {
        TestSessionResponse response = testService.createSession(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.sessionId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{sessionId}")
    public TestSessionResponse getSession(@PathVariable @Positive Long sessionId) {
        return testService.getSession(sessionId);
    }

    @PostMapping("/{sessionId}/answers")
    public TestSessionResponse submitAnswer(
            @PathVariable @Positive Long sessionId,
            @Valid @RequestBody SubmitTestAnswerRequest request
    ) {
        return testService.submitAnswer(sessionId, request);
    }

    @PostMapping("/{sessionId}/submit")
    public SubmitTestResponse submitSession(@PathVariable @Positive Long sessionId) {
        return testService.submitSession(sessionId);
    }
}
