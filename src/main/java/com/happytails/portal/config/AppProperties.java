package com.happytails.portal.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
    Cors cors,
    OAuth2 oauth2
) {
    public record Cors(List<String> allowedOrigins) {
    }

    public record OAuth2(String redirectUri) {
    }
}
