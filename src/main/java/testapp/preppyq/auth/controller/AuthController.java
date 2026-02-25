package testapp.preppyq.auth.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import testapp.preppyq.auth.dto.*;
import testapp.preppyq.auth.entity.User;
import testapp.preppyq.auth.repository.UserRepository;
import testapp.preppyq.auth.security.JwtService;
import testapp.preppyq.auth.service.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final OtpService otpService;
    private final GoogleOAuth2UserService googleOAuth2UserService;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.authenticate(request);
    }

    @PostMapping("/otp/send")
    public ResponseEntity<ApiResponse<String>> sendOtp(@Valid @RequestBody OtpRequest request) {
        try {
            String sessionId = otpService.generateAndSendOtp(request.getMobile());
            return ResponseEntity.ok(ApiResponse.success("OTP sent successfully", sessionId));
        } catch (Exception e) {
            log.error("Error sending OTP", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/otp/verify")
    public ResponseEntity<ApiResponse<AuthResponse>> verifyOtp(@Valid @RequestBody OtpVerificationRequest request) {
        try {
            boolean isValid = otpService.verifyOtp(request.getMobile(), request.getOtp(), request.getSessionId());
            
            if (!isValid) {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error("Invalid OTP"));
            }

            // Get or create user
            User user = userRepository.findByMobile(request.getMobile())
                    .orElseGet(() -> User.builder()
                            .mobile(request.getMobile())
                            .fullName("User " + request.getMobile().substring(request.getMobile().length() - 4))
                            .provider(testapp.preppyq.auth.entity.AuthProvider.MOBILE_OTP)
                            .mobileVerified(true)
                            .emailVerified(false)
                            .role("USER")
                            .build());

            user.setMobileVerified(true);
            userRepository.save(user);

            // Generate JWT token
            String token = jwtService.generateToken(user);
            
            AuthResponse authResponse = AuthResponse.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .user(mapToUserDto(user))
                    .build();

            return ResponseEntity.ok(ApiResponse.success("OTP verified successfully", authResponse));
        } catch (Exception e) {
            log.error("Error verifying OTP", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/oauth2/success")
    public ResponseEntity<ApiResponse<AuthResponse>> oauth2Success(
            @AuthenticationPrincipal OAuth2User oAuth2User) {
        try {
            User user = googleOAuth2UserService.processOAuth2User(oAuth2User);
            String token = jwtService.generateToken(user);
            
            AuthResponse authResponse = AuthResponse.builder()
                    .token(token)
                    .tokenType("Bearer")
                    .user(mapToUserDto(user))
                    .build();

            return ResponseEntity.ok(ApiResponse.success("OAuth2 login successful", authResponse));
        } catch (Exception e) {
            log.error("Error processing OAuth2 user", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", mapToUserDto(user)));
    }

    @PostMapping("/link-google")
    public ResponseEntity<ApiResponse<UserDto>> linkGoogleAccount(
            @AuthenticationPrincipal User user,
            @AuthenticationPrincipal OAuth2User oAuth2User) {
        try {
            User updatedUser = googleOAuth2UserService.linkGoogleAccount(user, oAuth2User);
            return ResponseEntity.ok(ApiResponse.success("Google account linked successfully", mapToUserDto(updatedUser)));
        } catch (Exception e) {
            log.error("Error linking Google account", e);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage()));
        }
    }

    private UserDto mapToUserDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .fullName(user.getFullName())
                .avatarUrl(user.getAvatarUrl())
                .provider(user.getProvider())
                .emailVerified(user.getEmailVerified())
                .mobileVerified(user.getMobileVerified())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
