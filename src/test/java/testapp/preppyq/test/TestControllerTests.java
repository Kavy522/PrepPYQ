package testapp.preppyq.test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import testapp.preppyq.auth.entity.User;
import testapp.preppyq.auth.repository.UserRepository;
import testapp.preppyq.auth.security.JwtService;
import testapp.preppyq.question.entity.Chapter;
import testapp.preppyq.question.entity.McqOption;
import testapp.preppyq.question.entity.Question;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.question.entity.Subject;
import testapp.preppyq.question.repository.ChapterRepository;
import testapp.preppyq.question.repository.McqOptionRepository;
import testapp.preppyq.question.repository.QuestionRepository;
import testapp.preppyq.question.repository.SubjectRepository;
import testapp.preppyq.test.repository.TestAttemptRepository;
import testapp.preppyq.test.repository.TestSessionRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TestControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private McqOptionRepository mcqOptionRepository;

    @Autowired
    private TestAttemptRepository testAttemptRepository;

    @Autowired
    private TestSessionRepository testSessionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private Chapter chapter;
    private String bearerToken;

    @BeforeEach
    void setUp() {
        testAttemptRepository.deleteAll();
        testSessionRepository.deleteAll();
        mcqOptionRepository.deleteAll();
        questionRepository.deleteAll();
        chapterRepository.deleteAll();
        subjectRepository.deleteAll();

        Subject subject = subjectRepository.save(Subject.builder()
                .name("English")
                .displayOrder(3)
                .build());

        chapter = chapterRepository.save(Chapter.builder()
                .subject(subject)
                .name("Grammar")
                .displayOrder(1)
                .build());

        Question question = questionRepository.save(Question.builder()
                .chapter(chapter)
                .year(2025)
                .type(QuestionType.MCQ)
                .questionText("Choose the noun in sentence: 'Rahul runs fast.'")
                .marks(1)
                .difficulty("EASY")
                .build());

        mcqOptionRepository.save(McqOption.builder().question(question).optionText("runs").isCorrect(false).build());
        mcqOptionRepository.save(McqOption.builder().question(question).optionText("fast").isCorrect(false).build());
        mcqOptionRepository.save(McqOption.builder().question(question).optionText("Rahul").isCorrect(true).build());
        mcqOptionRepository.save(McqOption.builder().question(question).optionText("the").isCorrect(false).build());

        userRepository.deleteAll();
        User user = userRepository.save(User.builder()
                .email("testuser@example.com")
                .fullName("Test User")
                .password(passwordEncoder.encode("password"))
                .role("ROLE_USER")
                .build());
        bearerToken = "Bearer " + jwtService.generateToken(user.getEmail());
    }

    @Test
    void shouldCreateAnswerAndSubmitQuickTest() throws Exception {
        String createPayload = objectMapper.writeValueAsString(Map.of(
                "chapterId", chapter.getId(),
                "testType", "QUICK",
                "questionCount", 1
        ));

        MvcResult createResult = mockMvc.perform(post("/api/v1/tests/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", bearerToken)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.testType").value("QUICK"))
                .andExpect(jsonPath("$.questionCount").value(1))
                .andReturn();

        JsonNode createJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long sessionId = createJson.get("sessionId").asLong();
        long questionId = createJson.get("questions").get(0).get("questionId").asLong();
        long correctOptionId = mcqOptionRepository.findByQuestionIdAndIsCorrectTrue(questionId)
                .orElseThrow()
                .getId();

        String answerPayload = objectMapper.writeValueAsString(Map.of(
                "questionId", questionId,
                "selectedOptionId", correctOptionId
        ));

        mockMvc.perform(post("/api/v1/tests/sessions/{sessionId}/answers", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", bearerToken)
                        .content(answerPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.questions[0].selectedOptionId").value(correctOptionId));

        mockMvc.perform(post("/api/v1/tests/sessions/{sessionId}/submit", sessionId)
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.mcqAttempted").value(1))
                .andExpect(jsonPath("$.mcqCorrect").value(1))
                .andExpect(jsonPath("$.scoredMarks").value(1));
    }
}
