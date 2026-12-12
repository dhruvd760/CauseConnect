package com.happytails.portal.security;

import com.happytails.portal.config.AppProperties;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.UserRole;
import com.happytails.portal.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AppProperties appProperties;
    private final HttpCookieOAuth2AuthorizationRequestRepository authorizationRequestRepository;

    @Override
    @Transactional
    public void onAuthenticationSuccess(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) throws IOException, ServletException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        String email = oAuth2User.getAttribute("email");
        if (email == null || email.isBlank()) {
            String failureUrl = UriComponentsBuilder.fromUriString(resolveRedirectBaseUri())
                .queryParam("error", "Email not provided by OAuth2 provider")
                .build()
                .toUriString();
            authorizationRequestRepository.removeAuthorizationRequestCookies(request, response);
            getRedirectStrategy().sendRedirect(request, response, failureUrl);
            return;
        }

        String name = Optional.ofNullable((String) oAuth2User.getAttribute("name"))
            .filter(n -> !n.isBlank())
            .orElseGet(() -> email.substring(0, email.indexOf('@')));
        String providerId = Optional.ofNullable((String) oAuth2User.getAttribute("sub"))
            .orElse(oAuth2User.getName());

        User user = userRepository.findByEmailIgnoreCase(email)
            .map(existing -> linkExistingUser(existing, name, providerId))
            .orElseGet(() -> provisionNewGoogleUser(name, email, providerId));

        String accessToken = jwtService.generateAccessToken(user);

        String targetUrl = UriComponentsBuilder.fromUriString(resolveRedirectBaseUri())
            .queryParam("token", accessToken)
            .build()
            .toUriString();

        clearAuthenticationAttributes(request);
        authorizationRequestRepository.removeAuthorizationRequestCookies(request, response);
        log.info("Google OAuth2 login succeeded for user {}", user.getEmail());
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }

    private User linkExistingUser(User existing, String name, String providerId) {
        if (existing.getProviderId() == null) {
            existing.setProviderId(providerId);
        }
        if (existing.getFullName() == null || existing.getFullName().isBlank()) {
            existing.setFullName(name);
        }
        return userRepository.save(existing);
    }

    private User provisionNewGoogleUser(String name, String email, String providerId) {
        User newUser = User.builder()
            .fullName(name)
            .email(email.toLowerCase())
            .provider(AuthProvider.GOOGLE)
            .providerId(providerId)
            .role(UserRole.VOLUNTEER)
            .availableForRescue(false)
            .build();
        return userRepository.save(newUser);
    }

    private String resolveRedirectBaseUri() {
        if (appProperties.oauth2() != null && appProperties.oauth2().redirectUri() != null) {
            return appProperties.oauth2().redirectUri();
        }
        return "http://localhost:3000/oauth2/redirect";
    }
}
