package testapp.preppyq.auth.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Index;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "otp_sessions", indexes = {
        @Index(name = "idx_otp_mobile", columnList = "mobile"),
        @Index(name = "idx_otp_session_id", columnList = "sessionId"),
        @Index(name = "idx_otp_expires_at", columnList = "expiresAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String mobile;

    @Column(nullable = false, length = 10)
    private String otp;

    @Column(nullable = false, unique = true, length = 100)
    private String sessionId;

    @Column(nullable = false)
    private Integer attempts = 0;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Boolean verified = false;

    @Column(nullable = false)
    private Boolean blocked = false;
}
