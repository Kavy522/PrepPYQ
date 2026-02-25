package testapp.preppyq.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import testapp.preppyq.auth.entity.AuthProvider;
import testapp.preppyq.auth.entity.User;
import testapp.preppyq.auth.repository.UserRepository;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleOAuth2UserService {

    private final UserRepository userRepository;

    @Transactional
    public User processOAuth2User(OAuth2User oAuth2User) {
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String picture = oAuth2User.getAttribute("picture");
        String googleId = oAuth2User.getAttribute("sub");

        log.info("Processing OAuth2 user: {}", email);

        // Check if user exists with this email
        User existingUser = userRepository.findByEmail(email).orElse(null);

        if (existingUser != null) {
            // User exists, check if they're using Google OAuth
            if (existingUser.getProvider() == AuthProvider.GOOGLE) {
                // Update Google info
                existingUser.setGoogleId(googleId);
                existingUser.setAvatarUrl(picture);
                existingUser.setEmailVerified(true);
                return userRepository.save(existingUser);
            } else if (existingUser.getProvider() == AuthProvider.LOCAL) {
                // Link Google account to existing local account
                existingUser.setProvider(AuthProvider.GOOGLE);
                existingUser.setGoogleId(googleId);
                existingUser.setAvatarUrl(picture);
                existingUser.setEmailVerified(true);
                return userRepository.save(existingUser);
            } else {
                throw new RuntimeException("Account already exists with mobile OTP. Please use mobile login.");
            }
        } else {
            // Create new user
            User newUser = User.builder()
                    .email(email)
                    .fullName(name != null ? name : email.split("@")[0])
                    .googleId(googleId)
                    .avatarUrl(picture)
                    .provider(AuthProvider.GOOGLE)
                    .emailVerified(true)
                    .mobileVerified(false)
                    .role("USER")
                    .build();

            return userRepository.save(newUser);
        }
    }

    @Transactional
    public User linkGoogleAccount(User user, OAuth2User oAuth2User) {
        String googleId = oAuth2User.getAttribute("sub");
        String picture = oAuth2User.getAttribute("picture");

        user.setProvider(AuthProvider.GOOGLE);
        user.setGoogleId(googleId);
        user.setAvatarUrl(picture);
        user.setEmailVerified(true);

        return userRepository.save(user);
    }
}
