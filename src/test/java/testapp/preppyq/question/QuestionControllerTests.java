package testapp.preppyq.question;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import testapp.preppyq.auth.entity.User;
import testapp.preppyq.auth.repository.UserRepository;
import testapp.preppyq.auth.security.JwtService;
import testapp.preppyq.question.entity.Chapter;
import testapp.preppyq.question.entity.McqOption;
import testapp.preppyq.question.entity.ModelAnswer;
import testapp.preppyq.question.entity.Question;
import testapp.preppyq.question.entity.QuestionExplanation;
import testapp.preppyq.question.entity.QuestionType;
import testapp.preppyq.question.entity.Subject;
import testapp.preppyq.question.repository.ChapterRepository;
import testapp.preppyq.question.repository.FlaggedQuestionRepository;
import testapp.preppyq.question.repository.McqOptionRepository;
import testapp.preppyq.question.repository.ModelAnswerRepository;
import testapp.preppyq.question.repository.QuestionExplanationRepository;
import testapp.preppyq.question.repository.QuestionRepository;
import testapp.preppyq.question.repository.SubjectRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class QuestionControllerTests {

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
    private ModelAnswerRepository modelAnswerRepository;

    @Autowired
    private FlaggedQuestionRepository flaggedQuestionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private Question question;
    private String bearerToken;

    @BeforeEach
    void setUp() {
        flaggedQuestionRepository.deleteAll();
        modelAnswerRepository.deleteAll();
        questionExplanationRepository.deleteAll();
        mcqOptionRepository.deleteAll();
        questionRepository.deleteAll();
        chapterRepository.deleteAll();
        subjectRepository.deleteAll();
        userRepository.deleteAll();

        Subject subject = subjectRepository.save(Subject.builder()
                .name("Mathematics")
                .displayOrder(1)
                .build());

        Chapter chapter = chapterRepository.save(Chapter.builder()
                .subject(subject)
                .name("Real Numbers")
                .displayOrder(1)
                .build());

        question = questionRepository.save(Question.builder()
                .chapter(chapter)
                .year(2024)
                .type(QuestionType.MCQ)
                .questionText("2 + 2 = ?")
                .marks(1)
                .difficulty("EASY")
                .build());

        mcqOptionRepository.save(McqOption.builder().question(question).optionText("3").isCorrect(false).build());
        McqOption correctOption = mcqOptionRepository.save(McqOption.builder().question(question).optionText("4").isCorrect(true).build());
        mcqOptionRepository.save(McqOption.builder().question(question).optionText("5").isCorrect(false).build());
        mcqOptionRepository.save(McqOption.builder().question(question).optionText("6").isCorrect(false).build());

        questionExplanationRepository.save(QuestionExplanation.builder()
                .question(question)
                .explanationText("2 added to 2 is 4.")
                .build());

        modelAnswerRepository.save(ModelAnswer.builder()
                .question(question)
                .answerText("4")
                .keyPoints("Addition basics")
                .build());

        if (correctOption.getId() == null) {
            throw new IllegalStateException("Correct option was not saved");
        }

        User user = userRepository.save(User.builder()
                .email("student@example.com")
                .fullName("Student Test")
                .password(passwordEncoder.encode("password"))
                .role("ROLE_USER")
                .build());
        bearerToken = "Bearer " + jwtService.generateToken(user.getEmail());
    }

    @Test
    void shouldFetchQuestionsByChapter() throws Exception {
        mockMvc.perform(get("/api/v1/questions")
                        .header("Authorization", bearerToken)
                        .param("chapterId", question.getChapter().getId().toString())
                        .param("type", "MCQ")
                        .param("limit", "5")
                        .param("randomize", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(question.getId()))
                .andExpect(jsonPath("$[0].subjectName").value("Mathematics"))
                .andExpect(jsonPath("$[0].options.length()").value(4));
    }

    @Test
    void shouldReturnAnswerKey() throws Exception {
        Long correctOptionId = mcqOptionRepository.findByQuestionIdAndIsCorrectTrue(question.getId())
                .orElseThrow()
                .getId();

        mockMvc.perform(get("/api/v1/questions/{questionId}/answer-key", question.getId())
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questionId").value(question.getId()))
                .andExpect(jsonPath("$.correctOptionId").value(correctOptionId))
                .andExpect(jsonPath("$.explanation").value("2 added to 2 is 4."))
                .andExpect(jsonPath("$.modelAnswer").value("4"));
    }

    @Test
    void shouldReportQuestion() throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "userId", 1001,
                "reason", "Option wording is confusing"
        ));

        mockMvc.perform(post("/api/v1/questions/{questionId}/report", question.getId())
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNoContent());

        if (flaggedQuestionRepository.count() != 1L) {
            throw new AssertionError("Expected one flagged question record");
        }
    }
}
