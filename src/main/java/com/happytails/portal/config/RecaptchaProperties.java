package com.happytails.portal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "recaptcha")
public record RecaptchaProperties(
    boolean enabled,
    String secretKey,
    String verifyUrl,
    double minScore
) {
}
