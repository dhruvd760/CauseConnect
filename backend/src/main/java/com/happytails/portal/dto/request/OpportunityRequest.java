package com.happytails.portal.dto.request;

import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record OpportunityRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200)
        String title,

        @NotBlank(message = "Description is required")
        String description,

        @NotNull(message = "Category is required")
        OpportunityCategory category,

        UrgencyLevel urgency,

        String locationAddress,

        @NotBlank(message = "City is required")
        String city,

        Double latitude,
        Double longitude,

        @NotNull(message = "Start date/time is required")
        LocalDateTime startDateTime,

        @NotNull(message = "End date/time is required")
        LocalDateTime endDateTime,

        @NotNull(message = "Application deadline is required")
        LocalDateTime applicationDeadline,

        @NotNull(message = "Max volunteers is required")
        @Min(value = 1, message = "Max volunteers must be at least 1")
        Integer maxVolunteers,

        @NotNull(message = "Credited hours is required")
        @Min(value = 0, message = "Credited hours must be non-negative")
        Double creditedHours,

        OpportunityStatus status,
        String bannerImageUrl,
        String requirements
) {
}
