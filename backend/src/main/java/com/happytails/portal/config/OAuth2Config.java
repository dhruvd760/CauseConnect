package com.happytails.portal.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.oauth2")
@Getter
@Setter
public class OAuth2Config {
    private String redirectUri = "http://localhost:3000/oauth2/redirect";
}
