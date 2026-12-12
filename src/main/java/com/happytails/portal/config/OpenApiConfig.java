package com.happytails.portal.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI happyTailsOpenAPI() {
        final String bearerSchemeName = "bearerAuth";
        final String recaptchaHeaderName = "recaptchaToken";

        return new OpenAPI()
            .info(new Info()
                .title("Happy Tails Alliance — Volunteer & NGO Management Portal API")
                .version("v1.0.0")
                .description("""
                    RESTful backend API for Happy Tails Alliance connecting animal rescue NGOs,
                    volunteers, and citizens for rescue operations, shelter care, medical aid,
                    and adoption drives.
                    """)
                .contact(new Contact()
                    .name("Happy Tails Alliance Engineering")
                    .email("tech@happytails.org"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0")))
            .addSecurityItem(new SecurityRequirement().addList(bearerSchemeName))
            .components(new Components()
                .addSecuritySchemes(bearerSchemeName, new SecurityScheme()
                    .name(bearerSchemeName)
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT"))
                .addSecuritySchemes(recaptchaHeaderName, new SecurityScheme()
                    .name("X-Recaptcha-Token")
                    .type(SecurityScheme.Type.APIKEY)
                    .in(SecurityScheme.In.HEADER)
                    .description("Google reCAPTCHA v3 token required on public mutation endpoints")));
    }
}
