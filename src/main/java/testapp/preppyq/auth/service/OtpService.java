package testapp.preppyq.auth.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import testapp.preppyq.auth.entity.OtpSession;
import testapp.preppyq.auth.repository.OtpSessionRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class OtpService {

    private final OtpSessionRepository otpSessionRepository;
    private final Msg91Service msg91Service;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${msg91.otp.expire-minutes:5}")
    private int otpExpireMinutes;

    @Value("${app.otp.max-attempts:3}")
    private int maxOtpAttempts;

    @Value("${app.otp.resend-cooldown-seconds:60}")
    private int resendCooldownSeconds;

    @Value("${msg91.request-timeout-seconds:10}")
    private int msg91RequestTimeoutSeconds;

    @Transactional
    public String generateAndSendOtp(String mobile) {
        // Clean up expired sessions first
        otpSessionRepository.deleteExpiredOrVerifiedSessions(Instant.now());

        // Check if there's a recent OTP request (cooldown)
        Instant cooldownThreshold = Instant.now().minusSeconds(resendCooldownSeconds);
        if (otpSessionRepository.existsByMobileAndCreatedAtAfter(mobile, cooldownThreshold)) {
            throw new RuntimeException("Please wait before requesting another OTP");
        }

        // Generate 6-digit OTP
        String otp = String.format("%06d", secureRandom.nextInt(1000000));
        String sessionId = UUID.randomUUID().toString();
        Instant expiresAt = Instant.now().plusSeconds(otpExpireMinutes * 60L);

        // Save OTP session
        OtpSession otpSession = OtpSession.builder()
                .mobile(mobile)
                .otp(otp)
                .sessionId(sessionId)
                .attempts(0)
                .expiresAt(expiresAt)
                .createdAt(Instant.now())
                .verified(false)
                .blocked(false)
                .build();

        otpSessionRepository.save(otpSession);

        // Send OTP via MSG91 and fail the request if provider call fails.
        // This keeps API response consistent with actual provider status.
        try {
            msg91Service.sendOtp(mobile, otp)
                    .block(Duration.ofSeconds(msg91RequestTimeoutSeconds));
            log.info("OTP sent successfully to mobile: {}", maskMobile(mobile));
        } catch (Exception error) {
            log.error("Failed to send OTP to mobile: {}", maskMobile(mobile), error);
            throw new RuntimeException("Failed to send OTP. Please verify SMS provider configuration and try again.");
        }

        log.info("OTP generated for mobile: {}, Session: {}", maskMobile(mobile), sessionId);
        return sessionId;
    }

    @Transactional
    public boolean verifyOtp(String mobile, String otp, String sessionId) {
        OtpSession otpSession = otpSessionRepository.findBySessionIdAndVerifiedFalse(sessionId)
                .orElseThrow(() -> new RuntimeException("Invalid or expired session"));

        // Validate mobile matches
        if (!otpSession.getMobile().equals(mobile)) {
            throw new RuntimeException("Mobile number does not match");
        }

        // Check if expired
        if (otpSession.getExpiresAt().isBefore(Instant.now())) {
            throw new RuntimeException("OTP has expired");
        }

        // Check attempts
        if (otpSession.getAttempts() >= maxOtpAttempts) {
            throw new RuntimeException("Maximum attempts exceeded. Please request a new OTP");
        }

        // Increment attempts
        otpSessionRepository.incrementAttempts(sessionId);
        otpSession.setAttempts(otpSession.getAttempts() + 1);

        // Verify OTP
        if (otpSession.getOtp().equals(otp)) {
            otpSession.setVerified(true);
            otpSessionRepository.save(otpSession);
            log.info("OTP verified successfully for mobile: {}", maskMobile(mobile));
            return true;
        } else {
            log.warn("Invalid OTP attempt for mobile: {}, attempts: {}", 
                    maskMobile(mobile), otpSession.getAttempts());
            return false;
        }
    }

    private String maskMobile(String mobile) {
        if (mobile == null || mobile.length() < 4) {
            return "****";
        }
        return mobile.substring(0, 2) + "****" + mobile.substring(mobile.length() - 2);
    }
}
