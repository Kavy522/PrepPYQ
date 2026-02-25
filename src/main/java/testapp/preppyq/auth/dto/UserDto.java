package testapp.preppyq.auth.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import testapp.preppyq.auth.entity.AuthProvider;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private Long id;
    private String email;
    private String mobile;
    private String fullName;
    private String avatarUrl;
    private AuthProvider provider;
    private Boolean emailVerified;
    private Boolean mobileVerified;
    private String role;
    private Instant createdAt;
}
