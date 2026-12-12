package com.happytails.portal.dto.response;

public record SecurityQuestionResponse(
        String email,
        String securityQuestion
) {
}
