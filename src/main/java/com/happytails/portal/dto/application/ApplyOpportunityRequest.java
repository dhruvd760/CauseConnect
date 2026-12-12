package com.happytails.portal.dto.application;

import jakarta.validation.constraints.Size;

public record ApplyOpportunityRequest(
    @Size(max = 2000, message = "Motivation note must not exceed 2000 characters")
    String motivationNote
) {
}
