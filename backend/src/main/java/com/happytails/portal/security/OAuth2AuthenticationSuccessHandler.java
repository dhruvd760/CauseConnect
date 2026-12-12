package com.happytails.portal.security;

import com.happytails.portal.config.OAuth2Config;
import com.happytails.portal.entity.User;
import com.happytails.portal.entity.enums.AuthProvider;
import com.happytails.portal.entity.enums.Role;
import com.happytails.portal.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final OAuth2Config oAuth2Config;

    @Override
    @Transactional
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {
        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String sub = oAuth2User.getAttribute("sub");

        if (email == null || email.isBlank()) {
            String errorUrl = UriComponentsBuilder.fromUriString(oAuth2Config.getRedirectUri())
                    .queryParam("error", "email_not_provided")
                    .build().toUriString();
            getRedirectStrategy().sendRedirect(request, response, errorUrl);
            return;
        }

        String normalizedEmail = email.toLowerCase();
        User user = userRepository.findByEmail(normalizedEmail)
                .map(existing -> {
                    if (existing.getProviderId() == null && sub != null) {
                        existing.setProviderId(sub);
                    }
                    if (existing.getFullName() == null || existing.getFullName().isBlank()) {
                        existing.setFullName(name != null ? name : normalizedEmail);
                    }
                    return userRepository.save(existing);
                })
                .orElseGet(() -> userRepository.save(User.builder()
                        .fullName(name != null && !name.isBlank() ? name : normalizedEmail)
                        .email(normalizedEmail)
                        .provider(AuthProvider.GOOGLE)
                        .providerId(sub)
                        .role(Role.VOLUNTEER)
                        .availableForRescue(false)
                        .build()));

        String accessToken = jwtService.generateAccessToken(user);
        String targetUrl = UriComponentsBuilder.fromUriString(oAuth2Config.getRedirectUri())
                .queryParam("token", accessToken)
                .build()
                .toUriString();

        clearAuthenticationAttributes(request);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
