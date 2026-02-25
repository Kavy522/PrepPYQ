package testapp.preppyq.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import testapp.preppyq.auth.dto.AuthResponse;
import testapp.preppyq.auth.dto.LoginRequest;
import testapp.preppyq.auth.dto.RegisterRequest;
import testapp.preppyq.auth.dto.UserDto;
import testapp.preppyq.auth.entity.User;
import testapp.preppyq.auth.repository.UserRepository;
import testapp.preppyq.common.error.BadRequestException;
import testapp.preppyq.auth.security.JwtService;
import testapp.preppyq.auth.security.AppUserDetailsService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String TOKEN_TYPE = "Bearer";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final AppUserDetailsService userDetailsService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email().toLowerCase())) {
            throw new BadRequestException("Email already registered");
        }

        User user = User.builder()
                .fullName(request.fullName())
                .email(request.email().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .role("ROLE_USER")
                .build();

        userRepository.save(user);
        String token = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(token)
                .tokenType(TOKEN_TYPE)
                .user(mapToUserDto(user))
                .build();
    }

    public AuthResponse authenticate(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password()));
        UserDetails userDetails = userDetailsService.loadUserByUsername(request.email().toLowerCase());
        User user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new BadRequestException("User not found"));
        String token = jwtService.generateToken(user);
        return AuthResponse.builder()
                .token(token)
                .tokenType(TOKEN_TYPE)
                .user(mapToUserDto(user))
                .build();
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
