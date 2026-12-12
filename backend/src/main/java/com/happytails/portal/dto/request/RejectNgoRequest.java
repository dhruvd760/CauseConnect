package com.happytails.portal.dto.request;

import jakarta.validation.constraints.NotBlank;

public record RejectNgoRequest(
        @NotBlank(message = "Rejection reason is required")
        String reason
) {
}
