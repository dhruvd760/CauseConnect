package com.happytails.portal.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.happytails.portal.exception.RecaptchaVerificationException;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
public class RecaptchaService {

    private final boolean enabled;
    private final String secretKey;
    private final String verifyUrl;
    private final double minScore;
    private final RestClient restClient;

    public RecaptchaService(
            @Value("${recaptcha.enabled:true}") boolean enabled,
            @Value("${recaptcha.secret-key:}") String secretKey,
            @Value("${recaptcha.verify-url:https://www.google.com/recaptcha/api/siteverify}") String verifyUrl,
            @Value("${recaptcha.min-score:0.5}") double minScore
    ) {
        this.enabled = enabled;
        this.secretKey = secretKey;
        this.verifyUrl = verifyUrl;
        this.minScore = minScore;
        this.restClient = RestClient.create();
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void verifyToken(String token) {
        if (!enabled) {
            return;
        }
        if (token == null || token.isBlank()) {
            throw new RecaptchaVerificationException("Missing X-Recaptcha-Token header.");
        }
        if (secretKey == null || secretKey.isBlank()) {
            log.error("reCAPTCHA is enabled but RECAPTCHA_SECRET_KEY is not configured.");
            throw new RecaptchaVerificationException("reCAPTCHA verification is misconfigured.");
        }

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("secret", secretKey);
        formData.add("response", token);

        RecaptchaResponse response;
        try {
            response = restClient.post()
                    .uri(verifyUrl)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formData)
                    .retrieve()
                    .body(RecaptchaResponse.class);
        } catch (Exception ex) {
            log.warn("reCAPTCHA verification request failed: {}", ex.getMessage());
            throw new RecaptchaVerificationException("Unable to verify reCAPTCHA token. Please try again.");
        }

        if (response == null || !response.isSuccess()) {
            throw new RecaptchaVerificationException("reCAPTCHA verification failed.");
        }
        if (response.getScore() == null || response.getScore() < minScore) {
            throw new RecaptchaVerificationException("reCAPTCHA score is below the required threshold.");
        }
    }

    @Getter
    @Setter
    public static class RecaptchaResponse {
        private boolean success;
        private Double score;
        private String action;
        private String hostname;
        @JsonProperty("error-codes")
        private String[] errorCodes;
    }
}
