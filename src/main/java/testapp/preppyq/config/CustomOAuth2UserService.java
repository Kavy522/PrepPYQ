package testapp.preppyq.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import testapp.preppyq.auth.entity.User;
import testapp.preppyq.auth.service.GoogleOAuth2UserService;

import java.util.Collections;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final GoogleOAuth2UserService googleOAuth2UserService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        
        try {
            // Process the OAuth2 user and create/update in database
            User user = googleOAuth2UserService.processOAuth2User(oAuth2User);
            
            // Create a new OAuth2User with our custom attributes
            Map<String, Object> attributes = Map.of(
                    "sub", oAuth2User.getAttribute("sub"),
                    "email", oAuth2User.getAttribute("email"),
                    "name", oAuth2User.getAttribute("name"),
                    "picture", oAuth2User.getAttribute("picture"),
                    "userId", user.getId(),
                    "authorities", Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
            );

            return new DefaultOAuth2User(
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole())),
                    attributes,
                    "email"
            );
            
        } catch (Exception e) {
            log.error("Error processing OAuth2 user", e);
            throw new OAuth2AuthenticationException("Failed to process OAuth2 user: " + e.getMessage());
        }
    }
}
