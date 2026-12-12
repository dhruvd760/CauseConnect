package com.happytails.portal.dto.opportunity;

import com.happytails.portal.entity.enums.OpportunityCategory;
import com.happytails.portal.entity.enums.OpportunityStatus;
import com.happytails.portal.entity.enums.UrgencyLevel;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateOpportunityRequest(
    @NotBlank(message = "Title is required")
    @Size(max = 200)
    String title,

    @NotBlank(message = "Description is required")
    @Size(max = 4000)
    String description,

    @NotNull(message = "Category is required")
    OpportunityCategory category,

    @NotNull(message = "Urgency level is required")
    UrgencyLevel urgency,

    @NotBlank(message = "Location address is required")
    @Size(max = 500)
    String locationAddress,

    @NotBlank(message = "City is required")
    @Size(max = 100)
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
    @Positive(message = "Credited hours must be positive")
    Double creditedHours,

    OpportunityStatus status,

    @Size(max = 500)
    String bannerImageUrl
) {
}
