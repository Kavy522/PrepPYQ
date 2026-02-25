package testapp.preppyq.auth.repository;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import testapp.preppyq.auth.entity.OtpSession;

@Repository
public interface OtpSessionRepository extends JpaRepository<OtpSession, Long> {

    Optional<OtpSession> findByMobileAndVerifiedFalse(String mobile);

    Optional<OtpSession> findBySessionIdAndVerifiedFalse(String sessionId);

    @Modifying
    @Query("DELETE FROM OtpSession o WHERE o.expiresAt < :now OR o.verified = true")
    void deleteExpiredOrVerifiedSessions(@Param("now") Instant now);

    boolean existsByMobileAndCreatedAtAfter(String mobile, Instant after);

    @Modifying
    @Query("UPDATE OtpSession o SET o.attempts = o.attempts + 1 WHERE o.sessionId = :sessionId")
    void incrementAttempts(@Param("sessionId") String sessionId);
}
