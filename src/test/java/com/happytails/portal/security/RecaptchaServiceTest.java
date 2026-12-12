package com.happytails.portal.security;

import com.happytails.portal.config.RecaptchaProperties;
import com.happytails.portal.exception.RecaptchaVerificationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecaptchaServiceTest {

    @Mock
    private RestTemplate restTemplate;

    private static final String VERIFY_URL = "https://www.google.com/recaptcha/api/siteverify";

    @Test
    void verifyToken_whenDisabled_skipsVerification() {
        RecaptchaService service = new RecaptchaService(
            restTemplate,
            new RecaptchaProperties(false, "secret", VERIFY_URL, 0.5)
        );

        assertThatCode(() -> service.verifyToken(null, "127.0.0.1")).doesNotThrowAnyException();
        verifyNoInteractions(restTemplate);
    }

    @Test
    void verifyToken_whenTokenMissing_throwsRecaptchaVerificationException() {
        RecaptchaService service = new RecaptchaService(
            restTemplate,
            new RecaptchaProperties(true, "secret", VERIFY_URL, 0.5)
        );

        assertThatThrownBy(() -> service.verifyToken("  ", "127.0.0.1"))
            .isInstanceOf(RecaptchaVerificationException.class)
            .hasMessageContaining("Missing");
    }

    @Test
    void verifyToken_whenValidScore_succeeds() {
        RecaptchaService service = new RecaptchaService(
            restTemplate,
            new RecaptchaProperties(true, "secret", VERIFY_URL, 0.5)
        );

        when(restTemplate.postForEntity(
            eq(VERIFY_URL),
            any(),
            eq(RecaptchaService.RecaptchaVerifyResponse.class)
        )).thenReturn(ResponseEntity.ok(
            new RecaptchaService.RecaptchaVerifyResponse(true, 0.9, "submit", "localhost", List.of())
        ));

        assertThatCode(() -> service.verifyToken("valid-token", "127.0.0.1")).doesNotThrowAnyException();
    }

    @Test
    void verifyToken_whenScoreBelowThreshold_throwsRecaptchaVerificationException() {
        RecaptchaService service = new RecaptchaService(
            restTemplate,
            new RecaptchaProperties(true, "secret", VERIFY_URL, 0.5)
        );

        when(restTemplate.postForEntity(
            eq(VERIFY_URL),
            any(),
            eq(RecaptchaService.RecaptchaVerifyResponse.class)
        )).thenReturn(ResponseEntity.ok(
            new RecaptchaService.RecaptchaVerifyResponse(true, 0.2, "submit", "localhost", List.of())
        ));

        assertThatThrownBy(() -> service.verifyToken("low-score-token", "127.0.0.1"))
            .isInstanceOf(RecaptchaVerificationException.class)
            .hasMessageContaining("below required threshold");
    }
}
