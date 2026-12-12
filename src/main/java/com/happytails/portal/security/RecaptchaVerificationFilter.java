package com.happytails.portal.security;

import com.happytails.portal.exception.RecaptchaVerificationException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;
import java.util.Set;

@Component
public class RecaptchaVerificationFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_POST_PATHS = Set.of(
        "/api/v1/auth/register",
        "/api/v1/auth/login",
        "/api/v1/ngos/register",
        "/api/v1/emergencies",
        "/api/v1/cases"
    );

    private final RecaptchaService recaptchaService;
    private final HandlerExceptionResolver handlerExceptionResolver;

    public RecaptchaVerificationFilter(
        RecaptchaService recaptchaService,
        @Qualifier("handlerExceptionResolver") HandlerExceptionResolver handlerExceptionResolver
    ) {
        this.recaptchaService = recaptchaService;
        this.handlerExceptionResolver = handlerExceptionResolver;
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        if (!HttpMethod.POST.matches(request.getMethod())) {
            return true;
        }
        String path = normalizePath(request.getServletPath());
        return !PROTECTED_POST_PATHS.contains(path);
    }

    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        try {
            String recaptchaToken = request.getHeader(RecaptchaService.RECAPTCHA_HEADER);
            recaptchaService.verifyToken(recaptchaToken, request.getRemoteAddr());
            filterChain.doFilter(request, response);
        } catch (RecaptchaVerificationException ex) {
            handlerExceptionResolver.resolveException(request, response, null, ex);
        }
    }

    private String normalizePath(String servletPath) {
        if (servletPath != null && servletPath.length() > 1 && servletPath.endsWith("/")) {
            return servletPath.substring(0, servletPath.length() - 1);
        }
        return servletPath;
    }
}
