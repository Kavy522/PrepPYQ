package testapp.preppyq.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Mono;
import testapp.preppyq.auth.entity.OtpSession;
import testapp.preppyq.auth.repository.OtpSessionRepository;

@ExtendWith(MockitoExtension.class)
class OtpServiceTest {

    private static final String MOBILE = "9081161012";

    @Mock
    private OtpSessionRepository otpSessionRepository;

    @Mock
    private Msg91Service msg91Service;

    @InjectMocks
    private OtpService otpService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(otpService, "otpExpireMinutes", 15);
        ReflectionTestUtils.setField(otpService, "maxOtpAttempts", 3);
        ReflectionTestUtils.setField(otpService, "resendCooldownSeconds", 60);
        ReflectionTestUtils.setField(otpService, "msg91RequestTimeoutSeconds", 5);
    }

    @Test
    void generateAndSendOtp_sendsOtpAndReturnsSessionId() {
        when(otpSessionRepository.existsByMobileAndCreatedAtAfter(eq(MOBILE), any(Instant.class)))
                .thenReturn(false);
        when(msg91Service.sendOtp(eq(MOBILE), anyString()))
                .thenReturn(Mono.just("{\"type\":\"success\"}"));

        String sessionId = otpService.generateAndSendOtp(MOBILE);

        assertNotNull(sessionId);

        ArgumentCaptor<OtpSession> otpSessionCaptor = ArgumentCaptor.forClass(OtpSession.class);
        verify(otpSessionRepository).save(otpSessionCaptor.capture());
        OtpSession persistedSession = otpSessionCaptor.getValue();

        assertEquals(MOBILE, persistedSession.getMobile());
        assertEquals(sessionId, persistedSession.getSessionId());
        assertTrue(persistedSession.getOtp().matches("^\\d{6}$"));
        verify(msg91Service).sendOtp(MOBILE, persistedSession.getOtp());
    }

    @Test
    void generateAndSendOtp_throwsWhenCooldownIsActive() {
        when(otpSessionRepository.existsByMobileAndCreatedAtAfter(eq(MOBILE), any(Instant.class)))
                .thenReturn(true);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> otpService.generateAndSendOtp(MOBILE));

        assertEquals("Please wait before requesting another OTP", exception.getMessage());
        verify(msg91Service, never()).sendOtp(anyString(), anyString());
    }

    @Test
    void generateAndSendOtp_throwsWhenSmsProviderFails() {
        when(otpSessionRepository.existsByMobileAndCreatedAtAfter(eq(MOBILE), any(Instant.class)))
                .thenReturn(false);
        when(msg91Service.sendOtp(eq(MOBILE), anyString()))
                .thenReturn(Mono.error(new RuntimeException("provider down")));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> otpService.generateAndSendOtp(MOBILE));

        assertTrue(exception.getMessage().contains("Failed to send OTP"));
        verify(otpSessionRepository).save(any(OtpSession.class));
    }
}
