package com.happytails.portal.security;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.happytails.portal.config.RecaptchaProperties;
import com.happytails.portal.exception.RecaptchaVerificationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecaptchaService {

    public static final String RECAPTCHA_HEADER = "X-Recaptcha-Token";

    private final RestTemplate restTemplate;
    private final RecaptchaProperties recaptchaProperties;

    public void verifyToken(String token, String remoteIp) {
        if (!recaptchaProperties.enabled()) {
            log.debug("reCAPTCHA verification is disabled via configuration.");
            return;
        }

        if (token == null || token.isBlank()) {
            throw new RecaptchaVerificationException("Missing X-Recaptcha-Token header.");
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("secret", recaptchaProperties.secretKey());
        formData.add("response", token);
        if (remoteIp != null && !remoteIp.isBlank()) {
            formData.add("remoteip", remoteIp);
        }

        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(formData, headers);

        RecaptchaVerifyResponse verificationResponse;
        try {
            ResponseEntity<RecaptchaVerifyResponse> responseEntity = restTemplate.postForEntity(
                recaptchaProperties.verifyUrl(),
                requestEntity,
                RecaptchaVerifyResponse.class
            );
            verificationResponse = responseEntity.getBody();
        } catch (RestClientException ex) {
            log.error("Failed to call Google reCAPTCHA verification endpoint", ex);
            throw new RecaptchaVerificationException("Unable to verify reCAPTCHA token with verification service.");
        }

        if (verificationResponse == null || !Boolean.TRUE.equals(verificationResponse.success())) {
            throw new RecaptchaVerificationException("reCAPTCHA token verification failed.");
        }

        Double score = verificationResponse.score();
        if (score == null || score < recaptchaProperties.minScore()) {
            throw new RecaptchaVerificationException(
                String.format("reCAPTCHA score %.2f is below required threshold %.2f.",
                    score != null ? score : 0.0,
                    recaptchaProperties.minScore())
            );
        }
    }

    public record RecaptchaVerifyResponse(
        Boolean success,
        Double score,
        String action,
        String hostname,
        @JsonProperty("error-codes") List<String> errorCodes
    ) {
    }
}
