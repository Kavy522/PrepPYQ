package testapp.preppyq.quiz;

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
import testapp.preppyq.question.entity.QuestionExplanation;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.question.entity.Subject;
import testapp.preppyq.question.repository.ChapterRepository;
import testapp.preppyq.question.repository.McqOptionRepository;
import testapp.preppyq.question.repository.QuestionExplanationRepository;
import testapp.preppyq.question.repository.QuestionRepository;
import testapp.preppyq.question.repository.SubjectRepository;
import testapp.preppyq.quiz.repository.QuizAttemptRepository;
import testapp.preppyq.quiz.repository.QuizSessionRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuizControllerTests {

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
    private QuestionExplanationRepository questionExplanationRepository;

    @Autowired
    private QuizAttemptRepository quizAttemptRepository;

    @Autowired
    private QuizSessionRepository quizSessionRepository;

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
        quizAttemptRepository.deleteAll();
        quizSessionRepository.deleteAll();
        questionExplanationRepository.deleteAll();
        mcqOptionRepository.deleteAll();
        questionRepository.deleteAll();
        chapterRepository.deleteAll();
        subjectRepository.deleteAll();
        userRepository.deleteAll();

        Subject subject = subjectRepository.save(Subject.builder()
                .name("Science")
                .displayOrder(2)
                .build());

        chapter = chapterRepository.save(Chapter.builder()
                .subject(subject)
                .name("Electricity")
                .displayOrder(1)
                .build());

        Question q1 = questionRepository.save(Question.builder()
                .chapter(chapter)
                .year(2023)
                .type(QuestionType.MCQ)
                .questionText("Unit of current?")
                .marks(1)
                .difficulty("EASY")
                .build());

        mcqOptionRepository.save(McqOption.builder().question(q1).optionText("Volt").isCorrect(false).build());
        mcqOptionRepository.save(McqOption.builder().question(q1).optionText("Ampere").isCorrect(true).build());
        mcqOptionRepository.save(McqOption.builder().question(q1).optionText("Watt").isCorrect(false).build());
        mcqOptionRepository.save(McqOption.builder().question(q1).optionText("Ohm").isCorrect(false).build());

        questionExplanationRepository.save(QuestionExplanation.builder()
                .question(q1)
                .explanationText("Current is measured in ampere.")
                .build());

        Question q2 = questionRepository.save(Question.builder()
                .chapter(chapter)
                .year(2022)
                .type(QuestionType.MCQ)
                .questionText("SI unit of resistance?")
                .marks(1)
                .difficulty("EASY")
                .build());

        mcqOptionRepository.save(McqOption.builder().question(q2).optionText("Newton").isCorrect(false).build());
        mcqOptionRepository.save(McqOption.builder().question(q2).optionText("Pascal").isCorrect(false).build());
        mcqOptionRepository.save(McqOption.builder().question(q2).optionText("Ohm").isCorrect(true).build());
        mcqOptionRepository.save(McqOption.builder().question(q2).optionText("Joule").isCorrect(false).build());

        questionExplanationRepository.save(QuestionExplanation.builder()
                .question(q2)
                .explanationText("Resistance is measured in ohm.")
                .build());

        User user = userRepository.save(User.builder()
                .email("quizuser@example.com")
                .fullName("Quiz User")
                .password(passwordEncoder.encode("password"))
                .role("ROLE_USER")
                .build());
        bearerToken = "Bearer " + jwtService.generateToken(user.getEmail());
    }

    @Test
    void shouldCreateAnswerAndCompleteQuizSession() throws Exception {
        String createPayload = objectMapper.writeValueAsString(Map.of(
                "chapterId", chapter.getId(),
                "questionCount", 2
        ));

        MvcResult createResult = mockMvc.perform(post("/api/v1/quizzes/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", bearerToken)
                        .content(createPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.questionCount").value(2))
                .andReturn();

        JsonNode createJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long sessionId = createJson.get("sessionId").asLong();
        long firstQuestionId = createJson.get("questions").get(0).get("questionId").asLong();
        long correctOptionId = mcqOptionRepository.findByQuestionIdAndIsCorrectTrue(firstQuestionId)
                .orElseThrow()
                .getId();

        String answerPayload = objectMapper.writeValueAsString(Map.of(
                "questionId", firstQuestionId,
                "selectedOptionId", correctOptionId
        ));

        mockMvc.perform(post("/api/v1/quizzes/sessions/{sessionId}/answers", sessionId)
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", bearerToken)
                .content(answerPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.answeredCount").value(1))
                .andExpect(jsonPath("$.correctCount").value(1));

        mockMvc.perform(post("/api/v1/quizzes/sessions/{sessionId}/complete", sessionId)
                .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalQuestions").value(2))
                .andExpect(jsonPath("$.answeredQuestions").value(1))
                .andExpect(jsonPath("$.correctAnswers").value(1));
    }
}
